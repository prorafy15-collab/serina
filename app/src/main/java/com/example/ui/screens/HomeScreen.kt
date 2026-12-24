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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Deal
import com.example.data.MenuItem
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.currentKasurStatus
import com.example.data.formatRs
import com.example.data.resolveFoodDrawable
import com.example.ui.components.CartIconButton
import com.example.ui.components.FoodPhoto
import com.example.ui.components.OpenClosedPill
import com.example.ui.components.PriceDisplay
import com.example.ui.components.RatingPill
import com.example.ui.components.RoyalCardBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SerinaLogoEmblem
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.MutedGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalYellow
import com.example.ui.theme.WarmGray
import kotlinx.coroutines.delay

private data class HomeCategoryItem(
    val key: String,
    val urdu: String,
    val icon: ImageVector
)

private val homeCategories = listOf(
    HomeCategoryItem("Nashta", "ناشتہ", Icons.Rounded.WbSunny),
    HomeCategoryItem("Desi", "دیسی", Icons.Rounded.Restaurant),
    HomeCategoryItem("BBQ", "باربی کیو", Icons.Rounded.OutdoorGrill),
    HomeCategoryItem("Karahi", "کڑاہی", Icons.Rounded.LocalFireDepartment),
    HomeCategoryItem("Fast Food", "فاسٹ فوڈ", Icons.Rounded.Fastfood),
    HomeCategoryItem("Chinese", "چائنیز", Icons.Rounded.RamenDining),
    HomeCategoryItem("Drinks", "مشروبات", Icons.Rounded.LocalBar),
    HomeCategoryItem("Chai", "چائے", Icons.Rounded.Coffee)
)

@Composable
fun HomeScreen(
    menuItems: List<MenuItem>,
    deals: List<Deal>,
    activeOrder: Order?,
    cartCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenMenu: (String) -> Unit,
    onOpenDeals: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenTracking: (String) -> Unit,
    onDishClick: (MenuItem) -> Unit,
    onQuickAddDish: (MenuItem) -> Unit,
    onAddDeal: (Deal) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = remember { currentKasurStatus() }
    val featuredItems = remember(menuItems) {
        menuItems.filter { it.featured && it.available }.ifEmpty { menuItems.take(6) }
    }
    val bannerDeals = remember(deals) {
        deals.filter { it.active }.take(4)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Luxury Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SerinaLogoEmblem(size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_name),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoyalYellow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Kasur City • قصور",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGray,
                            maxLines = 1
                        )
                        OpenClosedPill(status = status)
                    }
                }
                CartIconButton(count = cartCount, onClick = onOpenCart)
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = WarmGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Session timings hint + Search bar
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalSurface,
                    border = BorderStroke(0.8.dp, GoldBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = status.sessionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalYellow,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = status.nextChangeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGray
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search menu",
                            tint = RoyalYellow
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            TextButton(onClick = { onOpenMenu("All") }) {
                                Text("Go", color = RoyalYellow, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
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
                        .testTag("home_search_input")
                )
            }
        }

        // Active Order Live Banner (jumps straight to Live Rider Tracking!)
        if (activeOrder != null) {
            val orderStatus = OrderStatus.fromRaw(activeOrder.status)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenTracking(activeOrder.id) }
                        .testTag("active_order_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = RoyalYellow
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = ObsidianBlack
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DeliveryDining,
                                    contentDescription = "Live Rider",
                                    tint = RoyalYellow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LIVE • ${orderStatus.label}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianBlack
                            )
                            Text(
                                text = "ETA ${activeOrder.etaMins} mins • Tap to track rider on map",
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianBlack.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Track",
                            tint = ObsidianBlack
                        )
                    }
                }
            }
        }

        // 2. Hero Offers Banner Slider
        if (bannerDeals.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { bannerDeals.size })
                LaunchedEffect(pagerState.pageCount) {
                    while (true) {
                        delay(4200L)
                        if (pagerState.pageCount > 1) {
                            val next = (pagerState.currentPage + 1) % pagerState.pageCount
                            pagerState.animateScrollToPage(next)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { page ->
                        val deal = bannerDeals[page]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(198.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onOpenDeals() }
                        ) {
                            Image(
                                painter = painterResource(id = resolveFoodDrawable(deal.imageKey)),
                                contentDescription = deal.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                ObsidianBlack.copy(alpha = 0.94f),
                                                ObsidianBlack.copy(alpha = 0.62f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                RoyalCardBadge(text = deal.badge)
                                Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                                    Text(
                                        text = deal.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IvoryWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = deal.urduTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedGold,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    PriceDisplay(
                                        priceRs = deal.dealPriceRs,
                                        oldPriceRs = deal.oldPriceRs
                                    )
                                }
                                Button(
                                    onClick = { onAddDeal(deal) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalYellow,
                                        contentColor = ObsidianBlack
                                    ),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text(
                                        text = "Order Deal",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(bannerDeals.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .height(6.dp)
                                    .width(if (selected) 24.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) RoyalYellow else WarmGray.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }
        }

        // 3. Four Main Royal Quick Action Buttons (2x2 Grid)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_food_order),
                        urdu = "کھانا آرڈر کریں",
                        icon = Icons.Rounded.RestaurantMenu,
                        primaryStyle = true,
                        onClick = { onOpenMenu("All") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_food_order_button")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_todays_deals),
                        urdu = "آج کی ڈیلز",
                        icon = Icons.Rounded.LocalOffer,
                        primaryStyle = false,
                        onClick = onOpenDeals,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_deals_button")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_book_function),
                        urdu = "تقریب بک کریں",
                        icon = Icons.Rounded.Celebration,
                        primaryStyle = false,
                        onClick = onOpenEvents,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_book_event_button")
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_contact_us),
                        urdu = "رابطہ کریں",
                        icon = Icons.Rounded.Call,
                        primaryStyle = false,
                        onClick = onOpenContact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_contact_button")
                    )
                }
            }
        }

        // 4. Categories Horizontal Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Categories",
                    subtitle = "ناشتہ سے باربی کیو تک ہر شاہی ڈش",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    trailingAction = {
                        TextButton(onClick = { onOpenMenu("All") }) {
                            Text("View All", color = RoyalYellow, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(homeCategories, key = { it.key }) { cat ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenMenu(cat.key) }
                                .testTag("cat_${cat.key.lowercase().replace(' ', '_')}"),
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalSurface,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(84.dp)
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = RoyalYellow.copy(alpha = 0.14f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = cat.icon,
                                            contentDescription = cat.key,
                                            tint = RoyalYellow,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = cat.key,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = cat.urdu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Royal Signature Dishes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Royal Signatures",
                    subtitle = "Kasur's most loved dishes",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featuredItems, key = { it.id.ifBlank { it.name } }) { dish ->
                        Surface(
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onDishClick(dish) },
                            shape = RoundedCornerShape(20.dp),
                            color = RoyalSurface,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(132.dp)
                                        .padding(8.dp)
                                ) {
                                    FoodPhoto(
                                        imageKey = dish.imageKey,
                                        contentDescription = dish.name,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    RatingPill(
                                        rating = dish.rating,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    )
                                    RoyalCardBadge(
                                        text = dish.category,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = dish.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = dish.urduName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedGold,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatRs(dish.priceRs),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalYellow
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .clickable { onQuickAddDish(dish) },
                                            shape = CircleShape,
                                            color = Color.Transparent
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(RoyalYellow),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Add ${dish.name}",
                                                        tint = ObsidianBlack,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Grand Banquet Promo Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(148.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenEvents() }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_royal_banquet_hall),
                    contentDescription = "Serina Grand Banquet Hall",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.92f), ObsidianBlack.copy(alpha = 0.3f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    RoyalCardBadge(text = "WEDDINGS & EVENTS")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Book Your Function",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalYellow
                    )
                    Text(
                        text = "Nikkah • Barat • Walima • Qawwali Night",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    urdu: String,
    icon: ImageVector,
    primaryStyle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (primaryStyle) RoyalYellow else ElevatedGraphite,
        border = if (primaryStyle) null else BorderStroke(1.dp, GoldBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = if (primaryStyle) ObsidianBlack else RoyalYellow.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = RoyalYellow,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (primaryStyle) ObsidianBlack else IvoryWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = urdu,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (primaryStyle) ObsidianBlack.copy(alpha = 0.72f) else MutedGold,
                    maxLines = 1
                )
            }
        }
    }
}
