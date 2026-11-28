package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailySalesBar
import com.example.data.model.DailySalesSummary
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.computeDailySalesSummary
import com.example.data.model.formatTaka
import com.example.data.model.isActiveOrder
import com.example.data.model.nextAction
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private enum class ActiveOrderFilter(val labelBn: String) {
    ALL("সব সক্রিয়"),
    PENDING("পেন্ডিং"),
    CONFIRMED("কনফার্মড"),
    DELIVERING("ডেলিভারি চলছে")
}

private enum class DashboardRangePreset(val days: Int, val labelBn: String) {
    DAYS_7(7, "৭ দিন"),
    DAYS_15(15, "১৫ দিন"),
    DAYS_30(30, "৩০ দিন"),
    CUSTOM(0, "কাস্টম তারিখ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    orders: List<Order>,
    registeredCustomersCount: Int,
    unreadMessagesCount: Int,
    isBusy: Boolean,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onOpenCustomerThread: (String) -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenAllOrders: () -> Unit,
    onOpenInbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRangePreset by remember { mutableStateOf(DashboardRangePreset.DAYS_7) }
    var customStartMillis by remember { mutableStateOf<Long?>(null) }
    var customEndMillis by remember { mutableStateOf<Long?>(null) }
    var showDateRangePicker by remember { mutableStateOf(false) }

    val summary = remember(orders, selectedRangePreset, customStartMillis, customEndMillis) {
        if (selectedRangePreset == DashboardRangePreset.CUSTOM &&
            customStartMillis != null &&
            customEndMillis != null
        ) {
            computeDailySalesSummary(
                orders = orders,
                customStartMillis = customStartMillis,
                customEndMillis = customEndMillis
            )
        } else {
            val days = if (selectedRangePreset == DashboardRangePreset.CUSTOM) 7 else selectedRangePreset.days
            computeDailySalesSummary(orders = orders, rangeDays = days)
        }
    }

    val activeOrders = remember(orders) {
        orders.filter { OrderStatus.fromRaw(it.status).isActiveOrder() }
    }
    var selectedFilter by remember { mutableStateOf(ActiveOrderFilter.ALL) }

    val filteredOrders = remember(activeOrders, selectedFilter) {
        when (selectedFilter) {
            ActiveOrderFilter.ALL -> activeOrders
            ActiveOrderFilter.PENDING -> activeOrders.filter { it.status == OrderStatus.PENDING.name }
            ActiveOrderFilter.CONFIRMED -> activeOrders.filter { it.status == OrderStatus.CONFIRMED.name }
            ActiveOrderFilter.DELIVERING -> activeOrders.filter { it.status == OrderStatus.DELIVERING.name }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen")
    ) {
        item {
            DailySalesHeroCard(
                summary = summary,
                unreadMessagesCount = unreadMessagesCount,
                onOpenInbox = onOpenInbox
            )
        }

        // Date Range Filter Presets + Custom Date Range Picker
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                DashboardRangePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = selectedRangePreset == preset,
                        onClick = {
                            if (preset == DashboardRangePreset.CUSTOM) {
                                showDateRangePicker = true
                            } else {
                                selectedRangePreset = preset
                            }
                        },
                        leadingIcon = if (preset == DashboardRangePreset.CUSTOM) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                if (preset == DashboardRangePreset.CUSTOM &&
                                    selectedRangePreset == DashboardRangePreset.CUSTOM
                                ) {
                                    summary.periodLabel
                                } else {
                                    preset.labelBn
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("dashboard_range_${preset.name.lowercase()}")
                    )
                }
            }
        }

        item {
            RecentDailySalesChartCard(
                chartTitle = summary.chartTitle,
                bars = summary.recentDays
            )
        }

        item {
            Card(
                onClick = onOpenCustomers,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_customers_shortcut")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "নিবন্ধিত গ্রাহক ($registeredCustomersCount জন)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সকল গ্রাহকের নাম, মোবাইল ও ঠিকানা দেখুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "গ্রাহক তালিকা",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "সক্রিয় কাস্টমার অর্ডার (${activeOrders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "অর্ডার স্ট্যাটাস দ্রুত আপডেট করুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onOpenAllOrders,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("সব অর্ডার (${orders.size})")
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                ActiveOrderFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        ActiveOrderFilter.ALL -> activeOrders.size
                        ActiveOrderFilter.PENDING -> summary.pendingCount
                        ActiveOrderFilter.CONFIRMED -> summary.confirmedCount
                        ActiveOrderFilter.DELIVERING -> summary.deliveringCount
                    }
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text("${filter.labelBn} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("dashboard_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "এই মুহূর্তে কোনো সক্রিয় অর্ডার নেই",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "নতুন অর্ডার এলে এখানে সাথে সাথে দেখাবে এবং স্ট্যাটাস আপডেট করা যাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                ActiveDashboardOrderCard(
                    order = order,
                    isBusy = isBusy,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onOpenCustomerThread = onOpenCustomerThread
                )
            }
        }
    }

    if (showDateRangePicker) {
        val dateRangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = customStartMillis,
            initialSelectedEndDateMillis = customEndMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val s = dateRangeState.selectedStartDateMillis
                        val e = dateRangeState.selectedEndDateMillis ?: s
                        if (s != null && e != null) {
                            // DatePicker emits UTC midnight; convert calendar date to local start-of-day
                            val utcOffset = TimeZone.getDefault().getOffset(s)
                            customStartMillis = s - utcOffset
                            customEndMillis = e - TimeZone.getDefault().getOffset(e)
                            selectedRangePreset = DashboardRangePreset.CUSTOM
                        }
                        showDateRangePicker = false
                    },
                    enabled = dateRangeState.selectedStartDateMillis != null
                ) {
                    Text("প্রয়োগ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("বাতিল")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangeState,
                title = {
                    Text(
                        text = "তারিখ নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                modifier = Modifier.height(420.dp)
            )
        }
    }
}

@Composable
private fun DailySalesHeroCard(
    summary: DailySalesSummary,
    unreadMessagesCount: Int,
    onOpenInbox: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gradient = Brush.linearGradient(
        colors = listOf(primary, primary.copy(alpha = 0.84f), secondary.copy(alpha = 0.9f))
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(18.dp)
            .testTag("daily_sales_summary_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "বিক্রয় সারাংশ (${summary.periodLabel})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = summary.todayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "${summary.periodLabel} মোট অর্ডার মূল্য",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = formatTaka(summary.rangeRevenue),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("daily_sales_revenue_text")
                    )
                }
                if (unreadMessagesCount > 0) {
                    Surface(
                        onClick = onOpenInbox,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = "অপঠিত মেসেজ",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$unreadMessagesCount মেসেজ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SalesMetricTile(
                    label = "ডেলিভারি আদায়",
                    value = formatTaka(summary.rangeDeliveredRevenue),
                    caption = "${summary.rangeDeliveredCount} টি সম্পন্ন",
                    modifier = Modifier.weight(1f)
                )
                SalesMetricTile(
                    label = "সক্রিয় অর্ডার",
                    value = "${summary.activeOrderCount} টি",
                    caption = formatTaka(summary.totalActiveValue),
                    modifier = Modifier.weight(1f)
                )
                SalesMetricTile(
                    label = "আজকের অর্ডার",
                    value = "${summary.todayOrderCount} টি",
                    caption = formatTaka(summary.todayRevenue),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SalesMetricTile(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentDailySalesChartCard(
    chartTitle: String,
    bars: List<DailySalesBar>
) {
    val maxAmount = remember(bars) { bars.maxOfOrNull { it.amount }?.coerceAtLeast(1.0) ?: 1.0 }
    val primary = MaterialTheme.colorScheme.primary
    val mutedBar = MaterialTheme.colorScheme.primaryContainer
    val needsScroll = bars.size > 7

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Assessment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "বাতিল বাদে",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = if (needsScroll) Arrangement.spacedBy(10.dp) else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .then(if (needsScroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
            ) {
                bars.forEach { bar ->
                    val fraction = (bar.amount / maxAmount).toFloat().coerceIn(0f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = if (needsScroll) Modifier.width(48.dp) else Modifier.weight(1f)
                    ) {
                        Text(
                            text = formatTaka(bar.amount),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bar.isToday) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Canvas(
                            modifier = Modifier
                                .width(26.dp)
                                .height(64.dp)
                        ) {
                            val barHeight = if (bar.amount <= 0.0) {
                                4.dp.toPx()
                            } else {
                                (size.height * fraction).coerceAtLeast(10.dp.toPx())
                            }
                            drawRoundRect(
                                color = if (bar.isToday) primary else mutedBar,
                                topLeft = Offset(0f, size.height - barHeight),
                                size = Size(size.width, barHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = bar.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (bar.isToday) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveDashboardOrderCard(
    order: Order,
    isBusy: Boolean,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onOpenCustomerThread: (String) -> Unit
) {
    val currentStatus = OrderStatus.fromRaw(order.status)
    val nextStep = currentStatus.nextAction()
    val timeText = remember(order.createdAt) {
        order.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(date)
        } ?: "এইমাত্র"
    }

    val (badgeBg, badgeFg, statusIcon) = when (currentStatus) {
        OrderStatus.PENDING -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Rounded.Schedule
        )
        OrderStatus.CONFIRMED -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Rounded.ReceiptLong
        )
        OrderStatus.DELIVERING -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Rounded.LocalShipping
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.CheckCircle
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_order_card_${order.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName.ifBlank { "কাস্টমার" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "📞 ${order.customerPhone} • 📍 ${order.deliveryArea.ifBlank { "হোম ডেলিভারি" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "সময়: $timeText • ${order.paymentMethod}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = formatTaka(order.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentStatus.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (order.addressNote.isNotBlank()) {
                Text(
                    text = "ঠিকানা: ${order.addressNote}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = order.itemsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (nextStep != null) {
                    val (targetStatus, actionText) = nextStep
                    Button(
                        onClick = { onUpdateOrderStatus(order.id, targetStatus) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dashboard_advance_order_${order.id}")
                    ) {
                        Text(actionText, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { onUpdateOrderStatus(order.id, OrderStatus.CANCELLED) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("dashboard_cancel_order_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = "বাতিল",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("বাতিল", color = MaterialTheme.colorScheme.error)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    OrderStatus.PENDING,
                    OrderStatus.CONFIRMED,
                    OrderStatus.DELIVERING,
                    OrderStatus.DELIVERED
                ).forEach { st ->
                    FilterChip(
                        selected = currentStatus == st,
                        onClick = {
                            if (!isBusy && currentStatus != st) {
                                onUpdateOrderStatus(order.id, st)
                            }
                        },
                        label = { Text(st.labelBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                if (order.userId.isNotBlank()) {
                    FilterChip(
                        selected = false,
                        onClick = { onOpenCustomerThread(order.userId) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("মেসেজ") },
                        modifier = Modifier.testTag("dashboard_message_customer_${order.userId}")
                    )
                }
            }
        }
    }
}
