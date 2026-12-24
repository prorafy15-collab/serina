package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ADMIN_EMAIL
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.DEAL_CATEGORIES
import com.example.data.Deal
import com.example.data.FOOD_CATEGORIES
import com.example.data.MenuItem
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Rider
import com.example.data.formatRs
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldDivider
import com.example.ui.components.RoyalCardBadge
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

private val ADMIN_TABS = listOf("Orders", "Bookings", "Menu", "Deals", "Riders")

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    userEmail: String,
    menuItems: List<MenuItem>,
    deals: List<Deal>,
    orders: List<Order>,
    bookings: List<Booking>,
    riders: List<Rider>,
    isBusy: Boolean,
    onSeedCloud: () -> Unit,
    onSaveMenuItem: (MenuItem, () -> Unit) -> Unit,
    onDeleteMenuItem: (String) -> Unit,
    onSaveDeal: (Deal, () -> Unit) -> Unit,
    onDeleteDeal: (String) -> Unit,
    onAddRider: (String, String, String, () -> Unit) -> Unit,
    onUpdateOrder: (String, OrderStatus, Rider?) -> Unit,
    onUpdateBooking: (String, BookingStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("Orders") }
    var editingDish by remember { mutableStateOf<MenuItem?>(null) }
    var showAddDish by remember { mutableStateOf(false) }
    var editingDeal by remember { mutableStateOf<Deal?>(null) }
    var showAddDeal by remember { mutableStateOf(false) }
    var showAddRider by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = RoyalYellow, modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Admin Panel", style = MaterialTheme.typography.headlineLarge, color = RoyalYellow)
                Text("Manage dishes, deals, orders, halls & riders", style = MaterialTheme.typography.bodySmall, color = WarmGray)
            }
        }

        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Lock,
                    title = "Management Access Only",
                    description = "Signed in as $userEmail. Only Serina Restaurant management ($ADMIN_EMAIL) can edit prices, add deals, approve event bookings, and assign riders."
                )
            }
            return@Column
        }

        // Summary KPI Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { AdminKpiCard("Orders", orders.size.toString()) }
            item { AdminKpiCard("Bookings", bookings.size.toString()) }
            item { AdminKpiCard("Dishes", menuItems.size.toString()) }
            item { AdminKpiCard("Deals", deals.size.toString()) }
            item { AdminKpiCard("Riders", riders.size.toString()) }
        }

        Spacer(Modifier.height(10.dp))

        // Sync Cloud Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSeedCloud,
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RoyalYellow),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = RoyalYellow, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sync Default Menu to Cloud", color = RoyalYellow, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Section Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ADMIN_TABS) { tab ->
                val selected = tab == activeTab
                FilterChip(
                    selected = selected,
                    onClick = { activeTab = tab },
                    label = { Text(tab, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalYellow,
                        selectedLabelColor = ObsidianBlack,
                        containerColor = RoyalSurface,
                        labelColor = IvoryWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = GoldBorder,
                        selectedBorderColor = RoyalYellow
                    ),
                    modifier = Modifier.testTag("admin_tab_${tab.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                "Orders" -> {
                    if (orders.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ReceiptLong,
                                title = "No live orders yet",
                                description = "Customer food orders will appear here instantly for kitchen prep and rider assignment."
                            )
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            AdminOrderCard(order = order, riders = riders, onUpdate = onUpdateOrder)
                        }
                    }
                }
                "Bookings" -> {
                    if (bookings.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AdminPanelSettings,
                                title = "No function bookings yet",
                                description = "Event requests (Nikkah, Barat, Walima, Birthdays) appear here for approval."
                            )
                        }
                    } else {
                        items(bookings, key = { it.id }) { booking ->
                            AdminBookingCard(booking = booking, onUpdate = onUpdateBooking)
                        }
                    }
                }
                "Menu" -> {
                    item {
                        Button(
                            onClick = { showAddDish = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add New Food Dish", fontWeight = FontWeight.Bold)
                        }
                    }
                    items(menuItems, key = { it.id.ifBlank { it.name } }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalSurface,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = IvoryWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.category} • ${formatRs(item.priceRs)}", style = MaterialTheme.typography.bodySmall, color = RoyalYellow)
                                }
                                IconButton(onClick = { editingDish = item }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${item.name}", tint = RoyalYellow)
                                }
                                IconButton(onClick = { if (item.id.isNotBlank()) onDeleteMenuItem(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete ${item.name}", tint = StatusRed)
                                }
                            }
                        }
                    }
                }
                "Deals" -> {
                    item {
                        Button(
                            onClick = { showAddDeal = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add New Offer / Deal", fontWeight = FontWeight.Bold)
                        }
                    }
                    items(deals, key = { it.id.ifBlank { it.title } }) { deal ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalSurface,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(deal.title, style = MaterialTheme.typography.titleSmall, color = IvoryWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${deal.category} • ${formatRs(deal.dealPriceRs)} (was ${formatRs(deal.oldPriceRs)})", style = MaterialTheme.typography.bodySmall, color = RoyalYellow)
                                }
                                IconButton(onClick = { editingDeal = deal }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit deal", tint = RoyalYellow)
                                }
                                IconButton(onClick = { if (deal.id.isNotBlank()) onDeleteDeal(deal.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete deal", tint = StatusRed)
                                }
                            }
                        }
                    }
                }
                "Riders" -> {
                    item {
                        Button(
                            onClick = { showAddRider = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add Delivery Rider", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (riders.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.DirectionsBike,
                                title = "No riders in cloud yet",
                                description = "Tap 'Sync Default Menu to Cloud' above or add your own Kasur delivery riders."
                            )
                        }
                    } else {
                        items(riders, key = { it.id.ifBlank { it.name } }) { rider ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = RoyalSurface,
                                border = BorderStroke(1.dp, GoldBorder)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.DirectionsBike, contentDescription = null, tint = RoyalYellow)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rider.name, style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                        Text("${rider.bikeNumber} • ${rider.phone}", style = MaterialTheme.typography.bodySmall, color = MutedGold)
                                    }
                                    RoyalCardBadge(
                                        text = if (rider.available) "ACTIVE" else "BUSY",
                                        containerColor = if (rider.available) StatusGreen else ElevatedGraphite,
                                        contentColor = if (rider.available) ObsidianBlack else WarmGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDish || editingDish != null) {
        DishEditorDialog(
            initial = editingDish,
            onDismiss = { showAddDish = false; editingDish = null },
            onSave = { item -> onSaveMenuItem(item) { showAddDish = false; editingDish = null } }
        )
    }

    if (showAddDeal || editingDeal != null) {
        DealEditorDialog(
            initial = editingDeal,
            onDismiss = { showAddDeal = false; editingDeal = null },
            onSave = { deal -> onSaveDeal(deal) { showAddDeal = false; editingDeal = null } }
        )
    }

    if (showAddRider) {
        AddRiderDialog(
            onDismiss = { showAddRider = false },
            onSave = { n, p, b -> onAddRider(n, p, b) { showAddRider = false } }
        )
    }
}

@Composable
private fun AdminKpiCard(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalSurface,
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(
            modifier = Modifier.width(88.dp).padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = RoyalYellow, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = WarmGray)
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: Order,
    riders: List<Rider>,
    onUpdate: (String, OrderStatus, Rider?) -> Unit
) {
    val status = OrderStatus.fromRaw(order.status)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RoyalSurface,
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${order.customerName} • ${order.phone}", style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                    Text(order.address, style = MaterialTheme.typography.bodySmall, color = WarmGray)
                }
                RoyalCardBadge(text = status.label)
            }
            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MutedGold)
            Text("Total: ${formatRs(order.totalRs)} • ${order.paymentMethod}", style = MaterialTheme.typography.labelMedium, color = RoyalYellow)
            if (order.riderName != null) {
                Text("Assigned Rider: ${order.riderName} (${order.riderBikeNumber})", style = MaterialTheme.typography.bodySmall, color = StatusGreen)
            }
            GoldDivider()
            Text("Update Status:", style = MaterialTheme.typography.labelSmall, color = WarmGray)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(OrderStatus.ORDER_RECEIVED, OrderStatus.PREPARING, OrderStatus.RIDER_PICKED_UP, OrderStatus.ON_THE_WAY, OrderStatus.DELIVERED)) { step ->
                    FilterChip(
                        selected = status == step,
                        onClick = { onUpdate(order.id, step, null) },
                        label = { Text(step.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalYellow,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = ElevatedGraphite,
                            labelColor = IvoryWhite
                        )
                    )
                }
            }
            if (riders.isNotEmpty()) {
                Text("Assign Rider:", style = MaterialTheme.typography.labelSmall, color = WarmGray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(riders, key = { it.id }) { rider ->
                        OutlinedButton(
                            onClick = {
                                val nextStatus = if (status.stepIndex < OrderStatus.RIDER_PICKED_UP.stepIndex) OrderStatus.RIDER_PICKED_UP else status
                                onUpdate(order.id, nextStatus, rider)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalYellow.copy(alpha = 0.6f))
                        ) {
                            Text("${rider.name} (${rider.bikeNumber})", color = RoyalYellow, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBookingCard(
    booking: Booking,
    onUpdate: (String, BookingStatus) -> Unit
) {
    val status = BookingStatus.fromRaw(booking.status)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RoyalSurface,
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${booking.eventType} • ${booking.customerName}", style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                    Text("${booking.hallName} • ${booking.guestCount} guests • ${booking.eventDate}", style = MaterialTheme.typography.bodySmall, color = MutedGold)
                }
                RoyalCardBadge(text = status.label)
            }
            Text("Phone: ${booking.phone} • Budget: ${formatRs(booking.budgetRs)}", style = MaterialTheme.typography.bodySmall, color = WarmGray)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ADVANCE_PAID, BookingStatus.CANCELLED)) { step ->
                    FilterChip(
                        selected = status == step,
                        onClick = { onUpdate(booking.id, step) },
                        label = { Text(step.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalYellow,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = ElevatedGraphite,
                            labelColor = IvoryWhite
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DishEditorDialog(
    initial: MenuItem?,
    onDismiss: () -> Unit,
    onSave: (MenuItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var urduName by remember { mutableStateOf(initial?.urduName ?: "") }
    var priceText by remember { mutableStateOf(initial?.priceRs?.toString() ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Desi") }
    var available by remember { mutableStateOf(initial?.available ?: true) }
    val validCats = remember { FOOD_CATEGORIES.filter { it != "All" } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalSurface,
        title = { Text(if (initial == null) "Add Dish" else "Edit Dish", color = RoyalYellow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SerinaTextField(value = name, onValueChange = { name = it }, label = "Dish Name")
                SerinaTextField(value = urduName, onValueChange = { urduName = it }, label = "Urdu Name (Optional)")
                SerinaTextField(value = priceText, onValueChange = { priceText = it.filter { c -> c.isDigit() } }, label = "Price (Rs)")
                SerinaTextField(value = description, onValueChange = { description = it }, label = "Description")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(validCats) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalYellow, selectedLabelColor = ObsidianBlack)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Available", color = IvoryWhite)
                    Switch(
                        checked = available,
                        onCheckedChange = { available = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalYellow)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    if (name.isNotBlank() && price >= 0L) {
                        onSave(
                            (initial ?: MenuItem()).copy(
                                name = name,
                                urduName = urduName,
                                category = category,
                                priceRs = price,
                                description = description.ifBlank { "Freshly prepared at Serina Restaurant, Kasur." },
                                available = available,
                                imageKey = when (category) {
                                    "BBQ", "Karahi" -> "bbq_karahi"
                                    "Nashta", "Desi" -> "nihari_biryani"
                                    else -> "hero_feast"
                                }
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack)
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmGray) } }
    )
}

@Composable
private fun DealEditorDialog(
    initial: Deal?,
    onDismiss: () -> Unit,
    onSave: (Deal) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var urduTitle by remember { mutableStateOf(initial?.urduTitle ?: "") }
    var dealPrice by remember { mutableStateOf(initial?.dealPriceRs?.toString() ?: "") }
    var oldPrice by remember { mutableStateOf(initial?.oldPriceRs?.toString() ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var badge by remember { mutableStateOf(initial?.badge ?: "HOT DEAL") }
    var category by remember { mutableStateOf(initial?.category ?: "Daily Deals") }
    val validCats = remember { DEAL_CATEGORIES.filter { it != "All" } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalSurface,
        title = { Text(if (initial == null) "Add Deal" else "Edit Deal", color = RoyalYellow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SerinaTextField(value = title, onValueChange = { title = it }, label = "Deal Title")
                SerinaTextField(value = urduTitle, onValueChange = { urduTitle = it }, label = "Urdu Title")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SerinaTextField(value = dealPrice, onValueChange = { dealPrice = it.filter { c -> c.isDigit() } }, label = "Deal Rs", modifier = Modifier.weight(1f))
                    SerinaTextField(value = oldPrice, onValueChange = { oldPrice = it.filter { c -> c.isDigit() } }, label = "Old Rs", modifier = Modifier.weight(1f))
                }
                SerinaTextField(value = badge, onValueChange = { badge = it }, label = "Badge (e.g. SAVE 20%)")
                SerinaTextField(value = description, onValueChange = { description = it }, label = "Included Items")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(validCats) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalYellow, selectedLabelColor = ObsidianBlack)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dPrice = dealPrice.toLongOrNull() ?: 0L
                    val oPrice = maxOf(dPrice, oldPrice.toLongOrNull() ?: dPrice)
                    if (title.isNotBlank() && dPrice > 0L) {
                        onSave(
                            (initial ?: Deal()).copy(
                                title = title,
                                urduTitle = urduTitle,
                                category = category,
                                dealPriceRs = dPrice,
                                oldPriceRs = oPrice,
                                badge = badge.ifBlank { "HOT DEAL" },
                                description = description.ifBlank { "Limited time royal offer at Serina Restaurant!" },
                                imageKey = "bbq_karahi",
                                active = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack)
            ) { Text("Save Deal", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmGray) } }
    )
}

@Composable
private fun AddRiderDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bike by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalSurface,
        title = { Text("Add Delivery Rider", color = RoyalYellow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SerinaTextField(value = name, onValueChange = { name = it }, label = "Rider Full Name")
                SerinaTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                SerinaTextField(value = bike, onValueChange = { bike = it }, label = "Bike Number (e.g. KSR-4421)")
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank() && phone.length >= 6 && bike.length >= 2) onSave(name, phone, bike) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalYellow, contentColor = ObsidianBlack)
            ) { Text("Add Rider", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmGray) } }
    )
}
