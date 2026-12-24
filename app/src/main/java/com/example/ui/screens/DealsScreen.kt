package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DEAL_CATEGORIES
import com.example.data.Deal
import com.example.data.formatRs
import com.example.data.resolveFoodDrawable
import com.example.ui.components.CartIconButton
import com.example.ui.components.CountdownBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RoyalYellowGradientBrush
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.MutedGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalYellow

@Composable
fun DealsScreen(
    deals: List<Deal>,
    cartCount: Int,
    onAddDeal: (Deal) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(deals, selectedCategory) {
        deals.filter { deal ->
            deal.active && (selectedCategory == "All" || deal.category.equals(selectedCategory, ignoreCase = true))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Royal Offers & Deals",
                    style = MaterialTheme.typography.headlineLarge,
                    color = RoyalYellow
                )
                Text(
                    text = "آج کی خاص ڈیلز اور بچت آفرز",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGold
                )
            }
            CartIconButton(count = cartCount, onClick = onOpenCart)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DEAL_CATEGORIES) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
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
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.LocalOffer,
                        title = "No deals in this category",
                        description = "Check back soon or browse All Offers for sizzling combos!"
                    )
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.title } }) { deal ->
                    RoyalDealCard(
                        deal = deal,
                        onAddDeal = { onAddDeal(deal) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoyalDealCard(
    deal: Deal,
    onAddDeal: () -> Unit
) {
    val brush = RoyalYellowGradientBrush()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianBlack
                ) {
                    Text(
                        text = "${deal.badge.uppercase()} • ${deal.category}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalYellow,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                CountdownBadge(expiresAtMillis = deal.expiresAtMillis, darkStyle = true)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = resolveFoodDrawable(deal.imageKey)),
                    contentDescription = deal.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = deal.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = deal.urduTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianBlack.copy(alpha = 0.78f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = deal.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (deal.oldPriceRs > deal.dealPriceRs) {
                        Text(
                            text = formatRs(deal.oldPriceRs),
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = formatRs(deal.dealPriceRs),
                        style = MaterialTheme.typography.headlineLarge,
                        color = ObsidianBlack,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = onAddDeal,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianBlack,
                        contentColor = RoyalYellow
                    ),
                    border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("add_deal_${deal.id.ifBlank { deal.title }}")
                ) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Grab Deal", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
