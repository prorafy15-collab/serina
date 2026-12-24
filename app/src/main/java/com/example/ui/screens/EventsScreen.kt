package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.EVENT_TYPES
import com.example.data.FOOD_MENU_PACKAGES
import com.example.data.Hall
import com.example.data.formatRs
import com.example.data.resolveFoodDrawable
import com.example.ui.components.GoldDivider
import com.example.ui.components.RoyalCardBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.MutedGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalYellow
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.WarmGray

@Composable
fun EventsScreen(
    halls: List<Hall>,
    userBookings: List<Booking>,
    defaultName: String,
    isBusy: Boolean,
    onSubmitBooking: (
        name: String,
        phone: String,
        eventType: String,
        date: String,
        time: String,
        guests: Long,
        hall: Hall,
        foodMenu: String,
        decoration: Boolean,
        budget: Long,
        notes: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHall by remember(halls) { mutableStateOf(halls.firstOrNull()) }
    var eventType by remember { mutableStateOf("Nikkah") }
    var name by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2027-01-25") }
    var time by remember { mutableStateOf("7:00 PM") }
    var guestsText by remember { mutableStateOf("200") }
    var foodMenu by remember { mutableStateOf(FOOD_MENU_PACKAGES[2]) }
    var decorationRequired by remember { mutableStateOf(true) }
    var budgetText by remember { mutableStateOf("250000") }
    var notes by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_royal_banquet_hall),
                    contentDescription = "Book Your Function at Serina Restaurant",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.35f), ObsidianBlack)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    RoyalCardBadge(text = "SERINA BANQUETS • KASUR")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Book Your Function",
                        style = MaterialTheme.typography.displayMedium,
                        color = RoyalYellow
                    )
                    Text(
                        text = "شادی، نکاح، ولیمہ، سالگرہ اور قوالی نائٹ کے لیے شاہی ہال",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryWhite
                    )
                }
            }
        }

        // Hall Selection Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Select Venue Hall",
                    subtitle = "Choose from our luxury halls & open lawn",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(halls, key = { it.id.ifBlank { it.name } }) { hall ->
                        val isSelected = selectedHall?.id == hall.id || (selectedHall == null && hall == halls.firstOrNull())
                        Surface(
                            modifier = Modifier
                                .width(275.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedHall = hall }
                                .testTag("hall_card_${hall.id}"),
                            shape = RoundedCornerShape(20.dp),
                            color = RoyalSurface,
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) RoyalYellow else GoldBorder)
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                                    Image(
                                        painter = painterResource(id = resolveFoodDrawable(hall.imageKey)),
                                        contentDescription = hall.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (isSelected) {
                                        RoyalCardBadge(
                                            text = "SELECTED",
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(10.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ObsidianBlack.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = RoyalYellow, modifier = Modifier.size(14.dp))
                                            Text("Up to ${hall.capacity} Guests", style = MaterialTheme.typography.labelSmall, color = IvoryWhite)
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(hall.name, style = MaterialTheme.typography.titleMedium, color = IvoryWhite, fontWeight = FontWeight.Bold)
                                    Text(hall.urduName, style = MaterialTheme.typography.labelSmall, color = MutedGold)
                                    Text(hall.description, style = MaterialTheme.typography.bodySmall, color = WarmGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = formatRs(hall.priceRs),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalYellow,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Booking Form
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = RoyalSurface,
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Celebration, contentDescription = null, tint = RoyalYellow)
                        Text("Event Reservation Form", style = MaterialTheme.typography.titleLarge, color = RoyalYellow)
                    }

                    Text("Event Type", style = MaterialTheme.typography.labelMedium, color = IvoryWhite)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EVENT_TYPES) { type ->
                            val selected = type == eventType
                            FilterChip(
                                selected = selected,
                                onClick = { eventType = type },
                                label = { Text(type, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalYellow,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedGraphite,
                                    labelColor = IvoryWhite
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GoldBorder,
                                    selectedBorderColor = RoyalYellow
                                )
                            )
                        }
                    }

                    SerinaTextField(value = name, onValueChange = { name = it; formError = null }, label = "Full Name (نام)", testTag = "event_name_input")
                    SerinaTextField(value = phone, onValueChange = { phone = it; formError = null }, label = "Phone Number (فون نمبر)", testTag = "event_phone_input")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SerinaTextField(
                            value = date,
                            onValueChange = { date = it },
                            label = "Event Date",
                            modifier = Modifier.weight(1f),
                            testTag = "event_date_input"
                        )
                        SerinaTextField(
                            value = time,
                            onValueChange = { time = it },
                            label = "Event Time",
                            modifier = Modifier.weight(1f),
                            testTag = "event_time_input"
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SerinaTextField(
                            value = guestsText,
                            onValueChange = { guestsText = it.filter { ch -> ch.isDigit() } },
                            label = "Guests Count",
                            modifier = Modifier.weight(1f),
                            testTag = "event_guests_input"
                        )
                        SerinaTextField(
                            value = budgetText,
                            onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                            label = "Budget (Rs)",
                            modifier = Modifier.weight(1f),
                            testTag = "event_budget_input"
                        )
                    }

                    Text("Food Menu Package", style = MaterialTheme.typography.labelMedium, color = IvoryWhite)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FOOD_MENU_PACKAGES) { pkg ->
                            val selected = pkg == foodMenu
                            FilterChip(
                                selected = selected,
                                onClick = { foodMenu = pkg },
                                label = { Text(pkg.substringBefore(" ("), maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalYellow,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedGraphite,
                                    labelColor = IvoryWhite
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GoldBorder,
                                    selectedBorderColor = RoyalYellow
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Royal Stage & Floral Decoration", style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                Text(if (decorationRequired) "Yes — Decor Required" else "No — Hall Only", style = MaterialTheme.typography.bodySmall, color = MutedGold)
                            }
                            Switch(
                                checked = decorationRequired,
                                onCheckedChange = { decorationRequired = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBlack,
                                    checkedTrackColor = RoyalYellow,
                                    uncheckedThumbColor = WarmGray,
                                    uncheckedTrackColor = ElevatedGraphite
                                )
                            )
                        }
                    }

                    SerinaTextField(value = notes, onValueChange = { notes = it }, label = "Special Requests / Custom Event Notes")

                    if (formError != null) {
                        Text(formError!!, style = MaterialTheme.typography.bodySmall, color = StatusRed)
                    }

                    Button(
                        onClick = {
                            val hall = selectedHall ?: halls.firstOrNull()
                            val guests = guestsText.toLongOrNull() ?: 0L
                            val budget = budgetText.toLongOrNull() ?: 0L
                            when {
                                hall == null -> formError = "Please select a hall."
                                name.trim().isEmpty() -> formError = "Please enter your name."
                                phone.trim().length < 6 -> formError = "Please enter a valid phone number."
                                guests !in 5..5000 -> formError = "Guests must be between 5 and 5000."
                                else -> onSubmitBooking(
                                    name, phone, eventType, date, time,
                                    guests, hall, foodMenu, decorationRequired, budget, notes
                                )
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("submit_booking_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianBlack, strokeWidth = 2.5.dp)
                        } else {
                            Text("Request Booking • بکنگ جمع کرائیں", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // My Bookings Status Tracker
        if (userBookings.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "My Function Bookings",
                    subtitle = "Pending → Confirmed → Advance Paid",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(userBookings, key = { it.id }) { booking ->
                BookingStatusCard(
                    booking = booking,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun BookingStatusCard(
    booking: Booking,
    modifier: Modifier = Modifier
) {
    val status = BookingStatus.fromRaw(booking.status)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RoyalSurface,
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.eventType, style = MaterialTheme.typography.titleMedium, color = IvoryWhite, fontWeight = FontWeight.Bold)
                    Text("${booking.hallName} • ${booking.guestCount} guests", style = MaterialTheme.typography.bodySmall, color = MutedGold)
                }
                RoyalCardBadge(
                    text = status.label,
                    containerColor = when (status) {
                        BookingStatus.ADVANCE_PAID -> StatusGreen
                        BookingStatus.CONFIRMED -> RoyalYellow
                        BookingStatus.CANCELLED -> StatusRed
                        else -> ElevatedGraphite
                    },
                    contentColor = if (status == BookingStatus.PENDING) RoyalYellow else ObsidianBlack
                )
            }
            Text("Date: ${booking.eventDate} at ${booking.eventTime}", style = MaterialTheme.typography.bodySmall, color = WarmGray)
            GoldDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ADVANCE_PAID).forEach { step ->
                    val done = status.stepIndex >= step.stepIndex && status != BookingStatus.CANCELLED
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (done) RoyalYellow else ElevatedGraphite),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ObsidianBlack, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (done) IvoryWhite else WarmGray
                        )
                    }
                }
            }
        }
    }
}
