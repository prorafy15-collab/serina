package com.example.data

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.TimeZone

const val ADMIN_EMAIL = "kingrafy786tt@gmail.com"
const val DELIVERY_FEE_RS = 120L

val FOOD_CATEGORIES = listOf(
    "All", "Nashta", "Desi", "BBQ", "Karahi", "Fast Food", "Chinese", "Drinks", "Chai"
)

val DEAL_CATEGORIES = listOf(
    "All", "Daily Deals", "Family Deals", "Nashta Deals", "Weekend Offers"
)

val EVENT_TYPES = listOf(
    "Birthday Party", "Nikkah", "Barat", "Walima",
    "Qawwali Night", "Office Party", "School Function", "Custom Event"
)

val PAYMENT_METHODS = listOf(
    "Cash on Delivery", "JazzCash", "Easypaisa"
)

val FOOD_MENU_PACKAGES = listOf(
    "Shahi Nashta Package (Halwa Puri, Channay, Nihari, Chai)",
    "Royal Desi Feast (Mutton Karahi, Biryani, Seekh Kabab)",
    "Wedding Grand Dastarkhwan (Mutton Qorma, Pulao, BBQ, Dessert)",
    "BBQ Night Platter (Malai Boti, Tikka, Kabab, Naan, Raita)",
    "Custom Menu Selection (Call to finalize)"
)

fun resolveFoodDrawable(imageKey: String): Int = when (imageKey) {
    "nihari_biryani" -> R.drawable.img_nihari_biryani
    "bbq_karahi" -> R.drawable.img_bbq_karahi
    "royal_hall" -> R.drawable.img_royal_banquet_hall
    "serina_logo" -> R.drawable.ic_serina_logo
    else -> R.drawable.img_hero_desi_feast
}

fun formatRs(amount: Long): String {
    val formatted = "%,d".format(amount)
    return "Rs $formatted"
}

enum class OrderStatus(val label: String, val urduLabel: String, val stepIndex: Int, val defaultEta: Int, val defaultProgress: Double) {
    ORDER_RECEIVED("Order Received", "آرڈر موصول ہوا", 0, 28, 0.12),
    PREPARING("Preparing", "تیاری جاری ہے", 1, 20, 0.35),
    RIDER_PICKED_UP("Rider Picked Up", "رائیڈر نے اٹھا لیا", 2, 15, 0.62),
    ON_THE_WAY("On The Way", "راستے میں ہے", 3, 10, 0.82),
    DELIVERED("Delivered", "پہنچا دیا گیا", 4, 0, 1.0),
    CANCELLED("Cancelled", "منسوخ", -1, 0, 0.0);

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: ORDER_RECEIVED
    }
}

enum class BookingStatus(val label: String, val urduLabel: String, val stepIndex: Int) {
    PENDING("Pending", "زیر التواء", 0),
    CONFIRMED("Confirmed", "تصدیق شدہ", 1),
    ADVANCE_PAID("Advance Paid", "ایڈوانس ادا شدہ", 2),
    CANCELLED("Cancelled", "منسوخ", -1);

    companion object {
        fun fromRaw(raw: String): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

data class RestaurantHoursStatus(
    val openNow: Boolean,
    val sessionLabel: String,
    val urduSessionLabel: String,
    val nextChangeText: String
)

fun currentKasurStatus(): RestaurantHoursStatus {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
    val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    return when {
        minutes in 360 until 720 -> RestaurantHoursStatus(
            openNow = true,
            sessionLabel = "Nashta Time • Open",
            urduSessionLabel = "ناشتہ ٹائم • کھلا ہے",
            nextChangeText = "Morning session till 12:00 PM"
        )
        minutes >= 840 || minutes < 120 -> RestaurantHoursStatus(
            openNow = true,
            sessionLabel = "Evening & BBQ • Open",
            urduSessionLabel = "شام و ڈنر • کھلا ہے",
            nextChangeText = "Open late till 2:00 AM"
        )
        minutes in 120 until 360 -> RestaurantHoursStatus(
            openNow = false,
            sessionLabel = "Closed • Break",
            urduSessionLabel = "بند ہے • آرام کا وقت",
            nextChangeText = "Opens for Nashta at 6:00 AM"
        )
        else -> RestaurantHoursStatus(
            openNow = false,
            sessionLabel = "Closed • Afternoon Break",
            urduSessionLabel = "بند ہے • دوپہر کا وقفہ",
            nextChangeText = "Reopens at 2:00 PM"
        )
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class MenuItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val urduName: String = "",
    val category: String = "Desi",
    val priceRs: Long = 0L,
    val description: String = "",
    val rating: Double = 4.8,
    val ratingCount: Long = 100L,
    val imageKey: String = "hero_feast",
    val available: Boolean = true,
    val featured: Boolean = false,
    val prepMins: Long = 20L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Deal(
    @DocumentId val id: String = "",
    val title: String = "",
    val urduTitle: String = "",
    val category: String = "Daily Deals",
    val description: String = "",
    val dealPriceRs: Long = 0L,
    val oldPriceRs: Long = 0L,
    val imageKey: String = "bbq_karahi",
    val badge: String = "HOT DEAL",
    val expiresAtMillis: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Hall(
    @DocumentId val id: String = "",
    val name: String = "",
    val urduName: String = "",
    val capacity: Long = 100L,
    val priceRs: Long = 45000L,
    val description: String = "",
    val features: List<String> = emptyList(),
    val imageKey: String = "royal_hall",
    val available: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Rider(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val bikeNumber: String = "",
    val rating: Double = 4.9,
    val available: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    val paymentMethod: String = "Cash on Delivery",
    val paymentRef: String? = null,
    val itemsSummary: String = "",
    val itemsList: List<String> = emptyList(),
    val subtotalRs: Long = 0L,
    val deliveryFeeRs: Long = DELIVERY_FEE_RS,
    val totalRs: Long = 0L,
    val status: String = OrderStatus.ORDER_RECEIVED.name,
    val etaMins: Long = 25L,
    val riderId: String? = null,
    val riderName: String? = null,
    val riderPhone: String? = null,
    val riderBikeNumber: String? = null,
    val riderProgress: Double = 0.12,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val eventType: String = "Nikkah",
    val eventDate: String = "",
    val eventTime: String = "",
    val guestCount: Long = 100L,
    val hallId: String = "",
    val hallName: String = "",
    val hallPriceRs: Long = 0L,
    val foodMenuSelection: String = "",
    val decorationRequired: Boolean = true,
    val budgetRs: Long = 0L,
    val notes: String? = null,
    val status: String = BookingStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val id: String,
    val title: String,
    val urduTitle: String,
    val unitPriceRs: Long,
    val quantity: Int,
    val imageKey: String,
    val tag: String = "Menu"
) {
    val lineTotalRs: Long get() = unitPriceRs * quantity
}
