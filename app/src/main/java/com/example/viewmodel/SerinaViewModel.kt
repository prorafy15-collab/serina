package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ADMIN_EMAIL
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CartItem
import com.example.data.DELIVERY_FEE_RS
import com.example.data.Deal
import com.example.data.Hall
import com.example.data.MenuItem
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Rider
import com.example.data.SeedData
import com.example.data.SerinaRepository
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SerinaViewModel(
    private val repository: SerinaRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String,
    emailVerified: Boolean
) : ViewModel() {

    val isAdminUser: Boolean =
        emailVerified && currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true)

    private fun <T> Flow<List<T>>.toUiStateFlow(
        tag: String,
        fallbackOnEmpty: List<T>? = null
    ): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { list ->
            val resolved = if (list.isEmpty() && fallbackOnEmpty != null) fallbackOnEmpty else list
            UiState.Success(resolved)
        }.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Stream error in $tag", root)
            if (fallbackOnEmpty != null) {
                emit(UiState.Success(fallbackOnEmpty))
            } else {
                emit(UiState.Error(root.message ?: "Unable to load $tag"))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Public catalog streams (gracefully display authentic starter catalog if cloud not seeded yet)
    val menuItemsState: StateFlow<UiState<List<MenuItem>>> =
        repository.observeMenuItems().toUiStateFlow("menu", SeedData.defaultMenuItems)

    val dealsState: StateFlow<UiState<List<Deal>>> =
        repository.observeDeals().toUiStateFlow("deals", SeedData.defaultDeals)

    val hallsState: StateFlow<UiState<List<Hall>>> =
        repository.observeHalls().toUiStateFlow("halls", SeedData.defaultHalls)

    // Customer-scoped orders & bookings
    val userOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeUserOrders(currentUserId).toUiStateFlow("your orders")

    val userBookingsState: StateFlow<UiState<List<Booking>>> =
        repository.observeUserBookings(currentUserId).toUiStateFlow("your bookings")

    // Admin-only live streams (only attach when verified admin)
    val adminOrdersState: StateFlow<UiState<List<Order>>> =
        if (isAdminUser) repository.observeAllOrders().toUiStateFlow("all orders")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminBookingsState: StateFlow<UiState<List<Booking>>> =
        if (isAdminUser) repository.observeAllBookings().toUiStateFlow("all bookings")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminRidersState: StateFlow<UiState<List<Rider>>> =
        if (isAdminUser) repository.observeRiders().toUiStateFlow("riders")
        else MutableStateFlow(UiState.Success(emptyList()))

    // Local shopping cart state
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    val cartCount: StateFlow<Int> = _cart
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val cartSubtotal: StateFlow<Long> = _cart
        .map { items -> items.sumOf { it.lineTotalRs } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0L)

    val cartTotal: StateFlow<Long> = cartSubtotal
        .map { sub -> if (sub > 0L) sub + DELIVERY_FEE_RS else 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0L)

    // Active tracked order ID
    private val _activeTrackOrderId = MutableStateFlow<String?>(null)
    val activeTrackOrderId: StateFlow<String?> = _activeTrackOrderId.asStateFlow()

    // UI Feedback messages
    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    // --- Cart Actions ---
    fun addToCart(item: MenuItem, quantity: Int = 1) {
        if (!item.available) {
            emitMessage("${item.name} is coming soon!")
            return
        }
        val key = item.id.ifBlank { item.name }
        _cart.update { current ->
            val existing = current.find { it.id == key }
            if (existing != null) {
                current.map {
                    if (it.id == key) it.copy(quantity = (it.quantity + quantity).coerceAtMost(25)) else it
                }
            } else {
                current + CartItem(
                    id = key,
                    title = item.name,
                    urduTitle = item.urduName,
                    unitPriceRs = item.priceRs,
                    quantity = quantity.coerceIn(1, 25),
                    imageKey = item.imageKey,
                    tag = item.category
                )
            }
        }
        emitMessage("Added ${item.name} to cart")
    }

    fun addDealToCart(deal: Deal) {
        val key = "deal_${deal.id.ifBlank { deal.title }}"
        _cart.update { current ->
            val existing = current.find { it.id == key }
            if (existing != null) {
                current.map {
                    if (it.id == key) it.copy(quantity = (it.quantity + 1).coerceAtMost(10)) else it
                }
            } else {
                current + CartItem(
                    id = key,
                    title = deal.title,
                    urduTitle = deal.urduTitle,
                    unitPriceRs = deal.dealPriceRs,
                    quantity = 1,
                    imageKey = deal.imageKey,
                    tag = "Deal"
                )
            }
        }
        emitMessage("Deal added: ${deal.title}")
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        _cart.update { current ->
            current.mapNotNull { item ->
                if (item.id == itemId) {
                    val next = item.quantity + delta
                    if (next <= 0) null else item.copy(quantity = next.coerceAtMost(25))
                } else item
            }
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun selectOrderForTracking(orderId: String) {
        _activeTrackOrderId.value = orderId
    }

    // --- Order & Booking Submissions ---
    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        paymentRef: String?,
        notes: String?,
        onSuccess: (String) -> Unit
    ) {
        val items = _cart.value
        if (items.isEmpty()) {
            emitMessage("Your cart is empty")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val result = repository.placeOrder(
                customerName = customerName,
                phone = phone,
                address = address,
                paymentMethod = paymentMethod,
                paymentRef = paymentRef,
                cartItems = items,
                notes = notes
            )
            _busy.value = false
            result.onSuccess { orderId ->
                _cart.value = emptyList()
                _activeTrackOrderId.value = orderId
                emitMessage("Order placed! Tracking rider live...")
                onSuccess(orderId)
            }.onFailure { err ->
                emitMessage(err.message ?: "Failed to place order")
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
                .onSuccess { emitMessage("Order cancelled") }
                .onFailure { emitMessage(it.message ?: "Unable to cancel order") }
        }
    }

    fun createBooking(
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
        notes: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.createBooking(
                customerName = customerName,
                phone = phone,
                eventType = eventType,
                eventDate = eventDate,
                eventTime = eventTime,
                guestCount = guestCount,
                hall = hall,
                foodMenuSelection = foodMenuSelection,
                decorationRequired = decorationRequired,
                budgetRs = budgetRs,
                notes = notes
            )
            _busy.value = false
            result.onSuccess {
                emitMessage("Function booking submitted! Status: Pending")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.message ?: "Failed to submit booking")
            }
        }
    }

    // --- Admin Actions ---
    fun seedCloudCatalog() {
        if (!isAdminUser) {
            emitMessage("Only authorized admins can sync the cloud menu")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            repository.seedDefaultDataToCloud()
                .onSuccess { emitMessage("Synced full Serina menu, deals, halls & riders to cloud!") }
                .onFailure { emitMessage(it.message ?: "Failed to sync catalog") }
            _busy.value = false
        }
    }

    fun saveMenuItem(item: MenuItem, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.saveMenuItem(item)
                .onSuccess {
                    emitMessage(if (item.id.isBlank()) "Added ${item.name}" else "Updated ${item.name}")
                    onDone()
                }
                .onFailure { emitMessage(it.message ?: "Failed to save dish") }
            _busy.value = false
        }
    }

    fun deleteMenuItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteMenuItem(itemId)
                .onSuccess { emitMessage("Dish removed") }
                .onFailure { emitMessage(it.message ?: "Failed to remove dish") }
        }
    }

    fun saveDeal(deal: Deal, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.saveDeal(deal)
                .onSuccess {
                    emitMessage(if (deal.id.isBlank()) "Deal published!" else "Deal updated!")
                    onDone()
                }
                .onFailure { emitMessage(it.message ?: "Failed to save deal") }
            _busy.value = false
        }
    }

    fun deleteDeal(dealId: String) {
        viewModelScope.launch {
            repository.deleteDeal(dealId)
                .onSuccess { emitMessage("Deal deleted") }
                .onFailure { emitMessage(it.message ?: "Failed to delete deal") }
        }
    }

    fun addRider(name: String, phone: String, bikeNumber: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            repository.addRider(name, phone, bikeNumber)
                .onSuccess {
                    emitMessage("Rider $name added")
                    onDone()
                }
                .onFailure { emitMessage(it.message ?: "Failed to add rider") }
            _busy.value = false
        }
    }

    fun updateOrderAndRider(orderId: String, status: OrderStatus, rider: Rider? = null) {
        viewModelScope.launch {
            repository.assignRiderAndStatus(orderId, status, rider)
                .onSuccess {
                    val extra = if (rider != null) " • Rider: ${rider.name}" else ""
                    emitMessage("Order -> ${status.label}$extra")
                }
                .onFailure { emitMessage(it.message ?: "Failed to update order") }
        }
    }

    fun updateBookingStatus(bookingId: String, status: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, status)
                .onSuccess { emitMessage("Booking -> ${status.label}") }
                .onFailure { emitMessage(it.message ?: "Failed to update booking") }
        }
    }

    private fun emitMessage(message: String) {
        _snackbar.tryEmit(message)
    }

    private companion object {
        const val TAG = "SerinaVM"
    }
}
