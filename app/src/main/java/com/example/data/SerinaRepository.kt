package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SerinaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Real-Time Catalog Observations ---
    fun observeMenuItems(): Flow<List<MenuItem>> =
        db.collection("menu_items")
            .snapshots()
            .map { snap ->
                snap.toObjects(MenuItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<MenuItem> { it.featured }.thenBy { it.category }.thenBy { it.name })
            }
            .logFirestoreErrors(OperationType.LIST, "menu_items")

    fun observeDeals(): Flow<List<Deal>> =
        db.collection("deals")
            .snapshots()
            .map { snap ->
                snap.toObjects(Deal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.active }
            }
            .logFirestoreErrors(OperationType.LIST, "deals")

    fun observeHalls(): Flow<List<Hall>> =
        db.collection("halls")
            .snapshots()
            .map { snap ->
                snap.toObjects(Hall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.priceRs }
            }
            .logFirestoreErrors(OperationType.LIST, "halls")

    // --- Customer Scoped Observations ---
    fun observeUserOrders(userId: String): Flow<List<Order>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "orders", userId)
        )
    }

    fun observeUserBookings(userId: String): Flow<List<Booking>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        emitAll(
            db.collection("bookings")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "bookings", userId)
        )
    }

    // --- Admin Observations ---
    fun observeAllOrders(): Flow<List<Order>> =
        db.collection("orders")
            .snapshots()
            .map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders")

    fun observeAllBookings(): Flow<List<Booking>> =
        db.collection("bookings")
            .snapshots()
            .map { snap ->
                snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "bookings")

    fun observeRiders(): Flow<List<Rider>> =
        db.collection("riders")
            .snapshots()
            .map { snap ->
                snap.toObjects(Rider::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.name }
            }
            .logFirestoreErrors(OperationType.LIST, "riders")

    // --- Customer Mutations ---
    suspend fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        paymentRef: String?,
        cartItems: List<CartItem>,
        notes: String?
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty()) { "Cart is empty" }
            val trimmedName = customerName.trim().take(100)
            val trimmedPhone = phone.trim().take(30)
            val trimmedAddress = address.trim().take(300)
            require(trimmedName.isNotEmpty()) { "Please enter your name" }
            require(trimmedPhone.length >= 6) { "Please enter a valid phone number" }
            require(trimmedAddress.length >= 3) { "Please enter your Kasur delivery address" }

            val subtotal = cartItems.sumOf { it.lineTotalRs }
            val total = subtotal + DELIVERY_FEE_RS
            val summary = cartItems.joinToString(", ") { "${it.quantity}x ${it.title}" }.take(500)
            val itemsList = cartItems.take(30).map { "${it.quantity}x ${it.title} (${formatRs(it.lineTotalRs)})" }

            val docRef = db.collection("orders").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "customerName" to trimmedName,
                "phone" to trimmedPhone,
                "address" to trimmedAddress,
                "paymentMethod" to paymentMethod,
                "paymentRef" to paymentRef?.trim()?.take(80)?.ifEmpty { null },
                "itemsSummary" to summary,
                "itemsList" to itemsList,
                "subtotalRs" to subtotal,
                "deliveryFeeRs" to DELIVERY_FEE_RS,
                "totalRs" to total,
                "status" to OrderStatus.ORDER_RECEIVED.name,
                "etaMins" to 28L,
                "riderProgress" to 0.12,
                "notes" to notes?.trim()?.take(300)?.ifEmpty { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Invalid order ID" }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createBooking(
        customerName: String,
        phone: String,
        eventType: String,
        eventDate: String,
        eventTime: String,
        guestCount: Long,
        hall: Hall,
        foodMenuSelection: String,
        decorationRequired: Boolean,
        budgetRs: Long,
        notes: String?
    ): Result<String> {
        var path = "bookings"
        return try {
            val uid = requireUserId()
            val trimmedName = customerName.trim().take(100)
            val trimmedPhone = phone.trim().take(30)
            require(trimmedName.isNotEmpty()) { "Please enter your name" }
            require(trimmedPhone.length >= 6) { "Please enter a valid phone number" }
            require(eventDate.trim().length >= 4) { "Please enter an event date" }
            require(eventTime.trim().length >= 2) { "Please enter an event time" }
            require(guestCount in 5..5000) { "Guests must be between 5 and 5000" }

            val docRef = db.collection("bookings").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "customerName" to trimmedName,
                "phone" to trimmedPhone,
                "eventType" to eventType,
                "eventDate" to eventDate.trim().take(40),
                "eventTime" to eventTime.trim().take(40),
                "guestCount" to guestCount,
                "hallId" to hall.id.ifBlank { "big_hall" },
                "hallName" to hall.name.take(100),
                "hallPriceRs" to hall.priceRs,
                "foodMenuSelection" to foodMenuSelection.trim().take(200),
                "decorationRequired" to decorationRequired,
                "budgetRs" to budgetRs.coerceIn(0L, 50_000_000L),
                "notes" to notes?.trim()?.take(400)?.ifEmpty { null },
                "status" to BookingStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Mutations ---
    suspend fun saveMenuItem(item: MenuItem): Result<Unit> {
        var path = "menu_items"
        return try {
            requireUserId()
            val cleanName = item.name.trim().take(100)
            require(cleanName.isNotEmpty()) { "Dish name is required" }
            val isNew = item.id.isBlank()
            val docRef = if (isNew) {
                db.collection("menu_items").document()
            } else {
                db.collection("menu_items").document(item.id)
            }
            path = docRef.path
            if (isNew) {
                val payload = mapOf(
                    "name" to cleanName,
                    "urduName" to item.urduName.trim().take(100),
                    "category" to item.category,
                    "priceRs" to item.priceRs.coerceIn(0L, 100_000L),
                    "description" to item.description.trim().take(400),
                    "rating" to item.rating.coerceIn(0.0, 5.0),
                    "ratingCount" to item.ratingCount.coerceIn(0L, 1_000_000L),
                    "imageKey" to item.imageKey.take(60),
                    "available" to item.available,
                    "featured" to item.featured,
                    "prepMins" to item.prepMins.coerceIn(0L, 240L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "name" to cleanName,
                    "urduName" to item.urduName.trim().take(100),
                    "category" to item.category,
                    "priceRs" to item.priceRs.coerceIn(0L, 100_000L),
                    "description" to item.description.trim().take(400),
                    "available" to item.available,
                    "featured" to item.featured,
                    "prepMins" to item.prepMins.coerceIn(0L, 240L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(itemId: String): Result<Unit> {
        val path = "menu_items/$itemId"
        return try {
            requireUserId()
            db.collection("menu_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDeal(deal: Deal): Result<Unit> {
        var path = "deals"
        return try {
            requireUserId()
            val cleanTitle = deal.title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Deal title is required" }
            val safeDealPrice = deal.dealPriceRs.coerceIn(1L, 200_000L)
            val safeOldPrice = maxOf(safeDealPrice, deal.oldPriceRs.coerceIn(safeDealPrice, 300_000L))
            val isNew = deal.id.isBlank()
            val docRef = if (isNew) {
                db.collection("deals").document()
            } else {
                db.collection("deals").document(deal.id)
            }
            path = docRef.path
            if (isNew) {
                val payload = mapOf(
                    "title" to cleanTitle,
                    "urduTitle" to deal.urduTitle.trim().take(100),
                    "category" to deal.category,
                    "description" to deal.description.trim().take(400),
                    "dealPriceRs" to safeDealPrice,
                    "oldPriceRs" to safeOldPrice,
                    "imageKey" to deal.imageKey.take(60),
                    "badge" to deal.badge.trim().take(40).ifEmpty { "HOT DEAL" },
                    "expiresAtMillis" to (if (deal.expiresAtMillis > 0L) deal.expiresAtMillis else System.currentTimeMillis() + 86_400_000L),
                    "active" to deal.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to cleanTitle,
                    "urduTitle" to deal.urduTitle.trim().take(100),
                    "category" to deal.category,
                    "description" to deal.description.trim().take(400),
                    "dealPriceRs" to safeDealPrice,
                    "oldPriceRs" to safeOldPrice,
                    "badge" to deal.badge.trim().take(40).ifEmpty { "HOT DEAL" },
                    "active" to deal.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDeal(dealId: String): Result<Unit> {
        val path = "deals/$dealId"
        return try {
            requireUserId()
            db.collection("deals").document(dealId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addRider(name: String, phone: String, bikeNumber: String): Result<Unit> {
        var path = "riders"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            val cleanPhone = phone.trim().take(30)
            val cleanBike = bikeNumber.trim().take(30)
            require(cleanName.isNotEmpty() && cleanPhone.length >= 6 && cleanBike.length >= 2) {
                "Enter valid rider name, phone, and bike number"
            }
            val docRef = db.collection("riders").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "bikeNumber" to cleanBike,
                    "rating" to 4.9,
                    "available" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun assignRiderAndStatus(
        orderId: String,
        status: OrderStatus,
        rider: Rider? = null
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "etaMins" to status.defaultEta.toLong(),
                "riderProgress" to status.defaultProgress,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (rider != null) {
                updates["riderId"] = rider.id.ifBlank { "assigned" }
                updates["riderName"] = rider.name
                updates["riderPhone"] = rider.phone
                updates["riderBikeNumber"] = rider.bikeNumber
            }
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultDataToCloud(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            SeedData.defaultMenuItems.forEach { item ->
                val ref = db.collection("menu_items").document(item.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to item.name,
                        "urduName" to item.urduName,
                        "category" to item.category,
                        "priceRs" to item.priceRs,
                        "description" to item.description,
                        "rating" to item.rating,
                        "ratingCount" to item.ratingCount,
                        "imageKey" to item.imageKey,
                        "available" to item.available,
                        "featured" to item.featured,
                        "prepMins" to item.prepMins,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultDeals.forEach { deal ->
                val ref = db.collection("deals").document(deal.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to deal.title,
                        "urduTitle" to deal.urduTitle,
                        "category" to deal.category,
                        "description" to deal.description,
                        "dealPriceRs" to deal.dealPriceRs,
                        "oldPriceRs" to deal.oldPriceRs,
                        "imageKey" to deal.imageKey,
                        "badge" to deal.badge,
                        "expiresAtMillis" to deal.expiresAtMillis,
                        "active" to deal.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultHalls.forEach { hall ->
                val ref = db.collection("halls").document(hall.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to hall.name,
                        "urduName" to hall.urduName,
                        "capacity" to hall.capacity,
                        "priceRs" to hall.priceRs,
                        "description" to hall.description,
                        "features" to hall.features,
                        "imageKey" to hall.imageKey,
                        "available" to hall.available,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultRiders.forEach { rider ->
                val ref = db.collection("riders").document(rider.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to rider.name,
                        "phone" to rider.phone,
                        "bikeNumber" to rider.bikeNumber,
                        "rating" to rider.rating,
                        "available" to rider.available,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "batch_seed")
            Result.failure(e)
        }
    }
}
