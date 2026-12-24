package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FOOD_CATEGORIES
import com.example.data.MenuItem
import com.example.data.formatRs
import com.example.ui.components.CartIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FoodPhoto
import com.example.ui.components.RatingPill
import com.example.ui.components.RoyalCardBadge
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.MutedGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalYellow
import com.example.ui.theme.WarmGray

@Composable
fun MenuScreen(
    menuItems: List<MenuItem>,
    selectedCategory: String,
    searchQuery: String,
    cartCount: Int,
    onCategorySelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onDishClick: (MenuItem) -> Unit,
    onQuickAdd: (MenuItem) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(menuItems, selectedCategory, searchQuery) {
        menuItems.filter { item ->
            val matchesCat = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.urduName.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Royal Menu",
                    style = MaterialTheme.typography.headlineLarge,
                    color = RoyalYellow
                )
                Text(
                    text = "تازہ دیسی کھانے اور شاہی ناشتہ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGold
                )
            }
            CartIconButton(count = cartCount, onClick = onOpenCart)
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search dishes… تلاش کریں", color = WarmGray) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = RoyalYellow) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = WarmGray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = RoyalSurface,
                unfocusedContainerColor = RoyalSurface,
                focusedBorderColor = RoyalYellow,
                unfocusedBorderColor = GoldBorder,
                focusedTextColor = IvoryWhite,
                unfocusedTextColor = IvoryWhite,
                cursorColor = RoyalYellow
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("menu_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FOOD_CATEGORIES) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onCategorySelect(cat) },
                    label = {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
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
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("menu_chip_${cat.lowercase().replace(' ', '_')}")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.RestaurantMenu,
                        title = "No dishes found",
                        description = if (selectedCategory == "Chinese") {
                            "Chinese cuisine category is ready — new wok dishes launching soon in Kasur!"
                        } else {
                            "Try another category or clear your search filter."
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.name } }) { item ->
                    MenuItemCard(
                        item = item,
                        onClick = { onDishClick(item) },
                        onQuickAdd = { onQuickAdd(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("menu_card_${item.id.ifBlank { item.name }}"),
        shape = RoundedCornerShape(18.dp),
        color = RoyalSurface,
        border = BorderStroke(1.dp, if (item.available) GoldBorder else WarmGray.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.size(104.dp)) {
                FoodPhoto(
                    imageKey = item.imageKey,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    gradientOverlay = false
                )
                RatingPill(
                    rating = item.rating,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoyalCardBadge(
                        text = if (item.available) item.category else "COMING SOON",
                        containerColor = if (item.available) RoyalYellow.copy(alpha = 0.2f) else ElevatedGraphite,
                        contentColor = if (item.available) RoyalYellow else WarmGray
                    )
                    if (item.available) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = WarmGray,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${item.prepMins}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGray
                            )
                        }
                    }
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.urduName.isNotBlank()) {
                    Text(
                        text = item.urduName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGold,
                        maxLines = 1
                    )
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatRs(item.priceRs),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (item.available) RoyalYellow else WarmGray
                    )
                    if (item.available) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onQuickAdd)
                                .testTag("quick_add_${item.id.ifBlank { item.name }}"),
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalYellow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add ${item.name}",
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailSheet(
    item: MenuItem,
    onDismiss: () -> Unit,
    onAddToCart: (MenuItem, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quantity by remember(item.id) { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RoyalSurface,
        contentColor = IvoryWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                FoodPhoto(
                    imageKey = item.imageKey,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize()
                )
                RoyalCardBadge(
                    text = if (item.available) item.category else "COMING SOON",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBlack.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = RoyalYellow, modifier = Modifier.size(16.dp))
                        Text(
                            text = "%.1f (${item.ratingCount} reviews)".format(item.rating),
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryWhite
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryWhite
                )
                if (item.urduName.isNotBlank()) {
                    Text(
                        text = item.urduName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedGold
                    )
                }
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmGray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Price per serving", style = MaterialTheme.typography.labelSmall, color = WarmGray)
                    Text(
                        text = formatRs(item.priceRs),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalYellow
                    )
                }

                // 48dp accessible Quantity Stepper
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedGraphite,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.testTag("detail_qty_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = RoyalYellow)
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = IvoryWhite,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { if (quantity < 25) quantity++ },
                            modifier = Modifier.testTag("detail_qty_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = RoyalYellow)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onAddToCart(item, quantity)
                    onDismiss()
                },
                enabled = item.available,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalYellow,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = ElevatedGraphite,
                    disabledContentColor = WarmGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("detail_add_to_cart_button")
            ) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (item.available) {
                        "Add to Cart • ${formatRs(item.priceRs * quantity)}"
                    } else {
                        "Coming Soon to Kasur Kitchen"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
