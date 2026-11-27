package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DailySalesBar(
    val label: String,
    val amount: Double,
    val orderCount: Int,
    val isToday: Boolean
)

data class DailySalesSummary(
    val todayLabel: String,
    val todayRevenue: Double,
    val todayDeliveredRevenue: Double,
    val todayOrderCount: Int,
    val todayDeliveredCount: Int,
    val todayCancelledCount: Int,
    val activeOrderCount: Int,
    val totalActiveValue: Double,
    val pendingCount: Int,
    val confirmedCount: Int,
    val deliveringCount: Int,
    val recentDays: List<DailySalesBar>
)

fun OrderStatus.isActiveOrder(): Boolean =
    this == OrderStatus.PENDING || this == OrderStatus.CONFIRMED || this == OrderStatus.DELIVERING

fun OrderStatus.nextAction(): Pair<OrderStatus, String>? = when (this) {
    OrderStatus.PENDING -> OrderStatus.CONFIRMED to "কনফার্ম করুন"
    OrderStatus.CONFIRMED -> OrderStatus.DELIVERING to "ডেলিভারিতে পাঠান"
    OrderStatus.DELIVERING -> OrderStatus.DELIVERED to "ডেলিভারি সম্পন্ন"
    OrderStatus.DELIVERED, OrderStatus.CANCELLED -> null
}

fun computeDailySalesSummary(
    orders: List<Order>,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
): DailySalesSummary {
    val todayCal = Calendar.getInstance(timeZone).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val fullDateFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).apply {
        this.timeZone = timeZone
    }
    val shortDayFmt = SimpleDateFormat("dd/MM", Locale.ENGLISH).apply {
        this.timeZone = timeZone
    }

    val dayBuckets = (4 downTo 0).map { daysAgo ->
        val dayCal = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        val startMs = dayCal.timeInMillis
        val endMs = (dayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        Triple(dayCal.time, startMs, endMs)
    }

    val todayStartMs = dayBuckets.last().second
    val todayEndMs = dayBuckets.last().third

    var todayRevenue = 0.0
    var todayDeliveredRevenue = 0.0
    var todayOrderCount = 0
    var todayDeliveredCount = 0
    var todayCancelledCount = 0

    var activeOrderCount = 0
    var totalActiveValue = 0.0
    var pendingCount = 0
    var confirmedCount = 0
    var deliveringCount = 0

    val bucketTotals = DoubleArray(dayBuckets.size)
    val bucketCounts = IntArray(dayBuckets.size)

    for (order in orders) {
        val status = OrderStatus.fromRaw(order.status)
        if (status.isActiveOrder()) {
            activeOrderCount++
            totalActiveValue += order.totalAmount
            when (status) {
                OrderStatus.PENDING -> pendingCount++
                OrderStatus.CONFIRMED -> confirmedCount++
                OrderStatus.DELIVERING -> deliveringCount++
                else -> Unit
            }
        }

        val createdMs = order.createdAt?.toDate()?.time ?: continue
        if (createdMs in todayStartMs until todayEndMs) {
            if (status == OrderStatus.CANCELLED) {
                todayCancelledCount++
            } else {
                todayOrderCount++
                todayRevenue += order.totalAmount
                if (status == OrderStatus.DELIVERED) {
                    todayDeliveredCount++
                    todayDeliveredRevenue += order.totalAmount
                }
            }
        }

        if (status != OrderStatus.CANCELLED) {
            for (idx in dayBuckets.indices) {
                val (_, startMs, endMs) = dayBuckets[idx]
                if (createdMs in startMs until endMs) {
                    bucketTotals[idx] += order.totalAmount
                    bucketCounts[idx]++
                    break
                }
            }
        }
    }

    val recentDays = dayBuckets.mapIndexed { idx, (date, _, _) ->
        val isToday = idx == dayBuckets.lastIndex
        DailySalesBar(
            label = if (isToday) "আজ" else shortDayFmt.format(date),
            amount = bucketTotals[idx],
            orderCount = bucketCounts[idx],
            isToday = isToday
        )
    }

    return DailySalesSummary(
        todayLabel = fullDateFmt.format(Date(todayStartMs)),
        todayRevenue = todayRevenue,
        todayDeliveredRevenue = todayDeliveredRevenue,
        todayOrderCount = todayOrderCount,
        todayDeliveredCount = todayDeliveredCount,
        todayCancelledCount = todayCancelledCount,
        activeOrderCount = activeOrderCount,
        totalActiveValue = totalActiveValue,
        pendingCount = pendingCount,
        confirmedCount = confirmedCount,
        deliveringCount = deliveringCount,
        recentDays = recentDays
    )
}
