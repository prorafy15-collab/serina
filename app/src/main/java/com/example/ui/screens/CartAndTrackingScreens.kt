package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItem
import com.example.data.DELIVERY_FEE_RS
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.PAYMENT_METHODS
import com.example.data.formatRs
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FoodPhoto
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

@Composable
fun CartScreen(
    cart: List<CartItem>,
    subtotalRs: Long,
    totalRs: Long,
    defaultName: String,
    isBusy: Boolean,
    onUpdateQty: (String, Int) -> Unit,
    onPlaceOrder: (name: String, phone: String, address: String, payment: String, ref: String?, notes: String?) -> Unit,
    onBack: () -> Unit,
    onBrowseMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(defaultName.ifBlank { "" }) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PAYMENT_METHODS.first()) }
    var paymentRef by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RoyalYellow)
            }
            Column {
                Text("Your Order Cart", style = MaterialTheme.typography.headlineMedium, color = RoyalYellow)
                Text("آپ کی ٹوکری • Fast Kasur Delivery", style = MaterialTheme.typography.bodySmall, color = WarmGray)
            }
        }

        if (cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.ShoppingBag,
                    title = "Your cart is empty",
                    description = "Add fresh Nihari, Karahi, BBQ or Shahi Deals from our menu to place an order.",
                    action = {
                        Button(
                            onClick = onBrowseMenu,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalYellow,
                                contentColor = ObsidianBlack
                            )
                        ) {
                            Text("Explore Menu", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cart, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FoodPhoto(
                                imageKey = item.imageKey,
                                contentDescription = item.title,
                                modifier = Modifier.size(68.dp),
                                gradientOverlay = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatRs(item.unitPriceRs)} each",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmGray
                                )
                                Text(
                                    text = formatRs(item.lineTotalRs),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalYellow,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElevatedGraphite)
                            ) {
                                IconButton(onClick = { onUpdateQty(item.id, -1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = RoyalYellow, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onUpdateQty(item.id, 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = RoyalYellow, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Delivery Details Form
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Delivery Details • ترسیل کی تفصیل", style = MaterialTheme.typography.titleMedium, color = RoyalYellow)
                            SerinaTextField(
                                value = name,
                                onValueChange = { name = it; validationError = null },
                                label = "Full Name (نام)",
                                testTag = "cart_name_input"
                            )
                            SerinaTextField(
                                value = phone,
                                onValueChange = { phone = it; validationError = null },
                                label = "Phone Number (e.g. 0300-1234567)",
                                testTag = "cart_phone_input"
                            )
                            SerinaTextField(
                                value = address,
                                onValueChange = { address = it; validationError = null },
                                label = "Kasur Delivery Address (مکمل پتہ)",
                                testTag = "cart_address_input"
                            )
                            SerinaTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = "Kitchen / Rider Notes (Optional)",
                                testTag = "cart_notes_input"
                            )
                        }
                    }
                }

                // Payment Method
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Payment, contentDescription = null, tint = RoyalYellow)
                                Text("Payment Method • ادائیگی", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PAYMENT_METHODS) { method ->
                                    val selected = method == paymentMethod
                                    FilterChip(
                                        selected = selected,
                                        onClick = { paymentMethod = method },
                                        label = {
                                            Text(
                                                text = method,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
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
                            if (paymentMethod != "Cash on Delivery") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianBlack,
                                    border = BorderStroke(1.dp, RoyalYellow.copy(alpha = 0.4f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Send $paymentMethod to: 0300-4821900 (SERINA RESTAURANT)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalYellow
                                        )
                                        Text(
                                            text = "Enter your transaction ID below so our team can confirm fast.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmGray
                                        )
                                    }
                                }
                                SerinaTextField(
                                    value = paymentRef,
                                    onValueChange = { paymentRef = it },
                                    label = "$paymentMethod Transaction ID (Optional)",
                                    testTag = "cart_txn_input"
                                )
                            }
                        }
                    }
                }

                // Bill Summary
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Order Summary", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                            BillRow("Subtotal", formatRs(subtotalRs))
                            BillRow("Kasur Delivery Charges", formatRs(DELIVERY_FEE_RS))
                            GoldDivider(Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total", style = MaterialTheme.typography.titleLarge, color = IvoryWhite, fontWeight = FontWeight.Bold)
                                Text(formatRs(totalRs), style = MaterialTheme.typography.titleLarge, color = RoyalYellow, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                if (validationError != null) {
                    item {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusRed,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            when {
                                name.trim().isEmpty() -> validationError = "Please enter your name."
                                phone.trim().length < 6 -> validationError = "Please enter a valid phone number."
                                address.trim().length < 3 -> validationError = "Please enter your Kasur delivery address."
                                else -> onPlaceOrder(
                                    name,
                                    phone,
                                    address,
                                    paymentMethod,
                                    paymentRef.takeIf { paymentMethod != "Cash on Delivery" },
                                    notes
                                )
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalYellow,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("place_order_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianBlack, strokeWidth = 2.5.dp)
                        } else {
                            Text(
                                text = "Place Order • ${formatRs(totalRs)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun LiveTrackingScreen(
    orders: List<Order>,
    selectedOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeOrder = orders.find { it.id == selectedOrderId } ?: orders.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("tracking_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RoyalYellow)
            }
            Column {
                Text("Live Rider Tracking", style = MaterialTheme.typography.headlineMedium, color = RoyalYellow)
                Text("لائیو رائیڈر ٹریکنگ • Kasur City", style = MaterialTheme.typography.bodySmall, color = WarmGray)
            }
        }

        if (activeOrder == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.DeliveryDining,
                    title = "No orders yet",
                    description = "Place your first order to track our royal rider live across Kasur City!"
                )
            }
        } else {
            val status = OrderStatus.fromRaw(activeOrder.status)

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (orders.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(orders, key = { it.id }) { order ->
                                val selected = order.id == activeOrder.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectOrder(order.id) },
                                    label = { Text("Order • ${formatRs(order.totalRs)}") },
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
                                    )
                                )
                            }
                        }
                    }
                }

                // Stylized Live Kasur Map with Moving Rider
                item {
                    LiveKasurMapCard(
                        progress = activeOrder.riderProgress.toFloat().coerceIn(0f, 1f),
                        status = status,
                        etaMins = activeOrder.etaMins.toInt()
                    )
                }

                // ETA Hero Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (status == OrderStatus.CANCELLED) ElevatedGraphite else RoyalYellow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (status == OrderStatus.CANCELLED) StatusRed else ObsidianBlack
                                )
                                Text(
                                    text = when (status) {
                                        OrderStatus.DELIVERED -> "Enjoy your royal meal! شکریہ"
                                        OrderStatus.CANCELLED -> "This order was cancelled."
                                        else -> "Rider will reach in ${activeOrder.etaMins} mins"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (status == OrderStatus.CANCELLED) WarmGray else ObsidianBlack.copy(alpha = 0.85f)
                                )
                            }
                            if (status != OrderStatus.CANCELLED && status != OrderStatus.DELIVERED) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianBlack
                                ) {
                                    Text(
                                        text = "${activeOrder.etaMins}m",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = RoyalYellow,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Rider Info Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = CircleShape,
                                color = RoyalYellow.copy(alpha = 0.16f),
                                border = BorderStroke(1.5.dp, RoyalYellow)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (activeOrder.riderName != null) Icons.Rounded.Person else Icons.Rounded.DirectionsBike,
                                        contentDescription = "Rider photo",
                                        tint = RoyalYellow,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeOrder.riderName ?: "Assigning Serina Rider…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Bike: ${activeOrder.riderBikeNumber ?: "Kasur Express Pending"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGold
                                )
                                Text(
                                    text = "Phone: ${activeOrder.riderPhone ?: "0300-4821900"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmGray
                                )
                            }
                            val callNumber = activeOrder.riderPhone ?: "03004821900"
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$callNumber"))
                                        context.startActivity(intent)
                                    },
                                shape = CircleShape,
                                color = RoyalYellow
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call rider", tint = ObsidianBlack)
                                }
                            }
                        }
                    }
                }

                // Order Status Stepper
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Order Progress", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                            val steps = listOf(
                                OrderStatus.ORDER_RECEIVED,
                                OrderStatus.PREPARING,
                                OrderStatus.RIDER_PICKED_UP,
                                OrderStatus.ON_THE_WAY,
                                OrderStatus.DELIVERED
                            )
                            steps.forEachIndexed { idx, step ->
                                val completed = status.stepIndex >= step.stepIndex && status != OrderStatus.CANCELLED
                                val isCurrent = status == step
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(32.dp),
                                        shape = CircleShape,
                                        color = if (completed) RoyalYellow else ElevatedGraphite,
                                        border = BorderStroke(1.dp, if (isCurrent) IvoryWhite else GoldBorder)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (completed) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = ObsidianBlack,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WarmGray
                                                )
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = step.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (completed) IvoryWhite else WarmGray,
                                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                                        )
                                        Text(
                                            text = step.urduLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (completed) MutedGold else WarmGray.copy(alpha = 0.7f)
                                        )
                                    }
                                    if (isCurrent && status != OrderStatus.DELIVERED) {
                                        RoyalCardBadge(text = "LIVE")
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Summary & Cancel Action
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalSurface,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Order Details", style = MaterialTheme.typography.titleMedium, color = RoyalYellow)
                            Text(activeOrder.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = IvoryWhite)
                            Text("Deliver to: ${activeOrder.address}", style = MaterialTheme.typography.bodySmall, color = WarmGray)
                            Text("Payment: ${activeOrder.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = MutedGold)
                            GoldDivider(Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Amount", style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                Text(formatRs(activeOrder.totalRs), style = MaterialTheme.typography.titleMedium, color = RoyalYellow, fontWeight = FontWeight.Bold)
                            }
                            if (status == OrderStatus.ORDER_RECEIVED) {
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { onCancelOrder(activeOrder.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, StatusRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cancel Order", color = StatusRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveKasurMapCard(
    progress: Float,
    status: OrderStatus,
    etaMins: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "rider_progress"
    )
    val pulse = rememberInfiniteTransition(label = "rider_pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Restart),
        label = "pulse_ring"
    )
    val drift by pulse.animateFloat(
        initialValue = -0.02f,
        targetValue = 0.02f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "rider_drift"
    )
    val effectiveProgress = if (status == OrderStatus.ON_THE_WAY || status == OrderStatus.RIDER_PICKED_UP) {
        (animatedProgress + drift).coerceIn(0.08f, 0.96f)
    } else animatedProgress

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0E1115),
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle Kasur city street grid
                val gridColor = Color(0xFF1E242D)
                for (i in 1..6) {
                    drawLine(gridColor, Offset(0f, h * i / 7f), Offset(w, h * i / 7f), strokeWidth = 1.5f)
                    drawLine(gridColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), strokeWidth = 1.5f)
                }

                // Main arterial roads
                drawLine(Color(0xFF28303B), Offset(w * 0.05f, h * 0.72f), Offset(w * 0.95f, h * 0.25f), strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(Color(0xFF222933), Offset(w * 0.25f, 0f), Offset(w * 0.72f, h), strokeWidth = 8f)

                val p0 = Offset(w * 0.14f, h * 0.74f)
                val p1 = Offset(w * 0.38f, h * 0.30f)
                val p2 = Offset(w * 0.66f, h * 0.62f)
                val p3 = Offset(w * 0.86f, h * 0.26f)

                // Dashed planned route
                val routePath = Path().apply {
                    moveTo(p0.x, p0.y)
                    cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
                }
                drawPath(
                    path = routePath,
                    color = RoyalYellow.copy(alpha = 0.28f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)))
                )

                // Compute rider point along cubic Bezier
                val t = effectiveProgress
                val u = 1f - t
                val rx = u * u * u * p0.x + 3 * u * u * t * p1.x + 3 * u * t * t * p2.x + t * t * t * p3.x
                val ry = u * u * u * p0.y + 3 * u * u * t * p1.y + 3 * u * t * t * p2.y + t * t * t * p3.y
                val riderPt = Offset(rx, ry)

                // Traveled glowing trail
                val trailSteps = 24
                val traveledPath = Path().apply {
                    moveTo(p0.x, p0.y)
                    for (s in 1..trailSteps) {
                        val st = t * s / trailSteps
                        val su = 1f - st
                        val sx = su * su * su * p0.x + 3 * su * su * st * p1.x + 3 * su * st * st * p2.x + st * st * st * p3.x
                        val sy = su * su * su * p0.y + 3 * su * su * st * p1.y + 3 * su * st * st * p2.y + st * st * st * p3.y
                        lineTo(sx, sy)
                    }
                }
                drawPath(
                    path = traveledPath,
                    color = RoyalYellow,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )

                // Origin: Serina Restaurant pin
                drawCircle(RoyalYellow.copy(alpha = 0.22f), radius = 26f, center = p0)
                drawCircle(ObsidianBlack, radius = 16f, center = p0)
                drawCircle(RoyalYellow, radius = 11f, center = p0)

                // Destination: Customer Home pin
                drawCircle(StatusGreen.copy(alpha = 0.24f), radius = 26f, center = p3)
                drawCircle(ObsidianBlack, radius = 16f, center = p3)
                drawCircle(StatusGreen, radius = 11f, center = p3)

                // Moving Rider beacon
                drawCircle(
                    color = RoyalYellow.copy(alpha = (1.9f - pulseScale).coerceIn(0f, 0.55f)),
                    radius = 22f * pulseScale,
                    center = riderPt
                )
                drawCircle(ObsidianBlack, radius = 18f, center = riderPt)
                drawCircle(RoyalYellow, radius = 14f, center = riderPt)
            }

            // Legend badges overlay
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianBlack.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, GoldBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = RoyalYellow, modifier = Modifier.size(14.dp))
                    Text("Kasur City • Live Route", style = MaterialTheme.typography.labelSmall, color = IvoryWhite)
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianBlack.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, StatusGreen.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(14.dp))
                    Text("Your Doorstep • ${etaMins}m", style = MaterialTheme.typography.labelSmall, color = IvoryWhite)
                }
            }
        }
    }
}

@Composable
fun SerinaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String = "",
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ObsidianBlack,
            unfocusedContainerColor = ObsidianBlack,
            focusedBorderColor = RoyalYellow,
            unfocusedBorderColor = GoldBorder,
            focusedLabelColor = RoyalYellow,
            unfocusedLabelColor = WarmGray,
            focusedTextColor = IvoryWhite,
            unfocusedTextColor = IvoryWhite,
            cursorColor = RoyalYellow
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
private fun BillRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = WarmGray)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = IvoryWhite, fontWeight = FontWeight.SemiBold)
    }
}
