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
    val periodLabel: String,
    val chartTitle: String,
    val todayRevenue: Double,
    val todayDeliveredRevenue: Double,
    val todayOrderCount: Int,
    val todayDeliveredCount: Int,
    val todayCancelledCount: Int,
    val rangeRevenue: Double,
    val rangeDeliveredRevenue: Double,
    val rangeOrderCount: Int,
    val rangeDeliveredCount: Int,
    val rangeCancelledCount: Int,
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
    timeZone: TimeZone = TimeZone.getDefault(),
    rangeDays: Int = 7,
    customStartMillis: Long? = null,
    customEndMillis: Long? = null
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

    val todayStartMs = todayCal.timeInMillis
    val todayEndMs = (todayCal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis

    val safeRangeDays = rangeDays.coerceIn(1, 60)
    val dayBuckets: List<Triple<Date, Long, Long>>
    val isCustomRange = customStartMillis != null && customEndMillis != null
    val periodLabel: String
    val chartTitle: String

    if (isCustomRange) {
        val rawStart = minOf(customStartMillis!!, customEndMillis!!)
        val rawEnd = maxOf(customStartMillis, customEndMillis)
        val startCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = rawStart
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = rawEnd
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val built = mutableListOf<Triple<Date, Long, Long>>()
        val cursor = startCal.clone() as Calendar
        var steps = 0
        while (cursor.timeInMillis <= endCal.timeInMillis && steps < 60) {
            val s = cursor.timeInMillis
            val next = (cursor.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            built.add(Triple(cursor.time, s, next.timeInMillis))
            cursor.add(Calendar.DAY_OF_YEAR, 1)
            steps++
        }
        dayBuckets = built.ifEmpty {
            listOf(Triple(Date(todayStartMs), todayStartMs, todayEndMs))
        }
        val firstLbl = shortDayFmt.format(dayBuckets.first().first)
        val lastLbl = shortDayFmt.format(dayBuckets.last().first)
        periodLabel = if (firstLbl == lastLbl) fullDateFmt.format(dayBuckets.first().first) else "$firstLbl – $lastLbl"
        chartTitle = "কাস্টম তারিখ ($periodLabel) বিক্রয়ের চিত্র"
    } else {
        dayBuckets = ((safeRangeDays - 1) downTo 0).map { daysAgo ->
            val dayCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val startMs = dayCal.timeInMillis
            val endMs = (dayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            Triple(dayCal.time, startMs, endMs)
        }
        periodLabel = "গত $safeRangeDays দিন"
        chartTitle = "গত $safeRangeDays দিনের বিক্রয়ের চিত্র"
    }

    val rangeStartMs = dayBuckets.first().second
    val rangeEndMs = dayBuckets.last().third

    var todayRevenue = 0.0
    var todayDeliveredRevenue = 0.0
    var todayOrderCount = 0
    var todayDeliveredCount = 0
    var todayCancelledCount = 0

    var rangeRevenue = 0.0
    var rangeDeliveredRevenue = 0.0
    var rangeOrderCount = 0
    var rangeDeliveredCount = 0
    var rangeCancelledCount = 0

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

        if (createdMs in rangeStartMs until rangeEndMs) {
            if (status == OrderStatus.CANCELLED) {
                rangeCancelledCount++
            } else {
                rangeOrderCount++
                rangeRevenue += order.totalAmount
                if (status == OrderStatus.DELIVERED) {
                    rangeDeliveredCount++
                    rangeDeliveredRevenue += order.totalAmount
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

    val recentDays = dayBuckets.map { (date, startMs, _) ->
        val isToday = startMs == todayStartMs
        DailySalesBar(
            label = if (isToday) "আজ" else shortDayFmt.format(date),
            amount = bucketTotals[dayBuckets.indexOfFirst { it.second == startMs }],
            orderCount = bucketCounts[dayBuckets.indexOfFirst { it.second == startMs }],
            isToday = isToday
        )
    }

    return DailySalesSummary(
        todayLabel = fullDateFmt.format(Date(todayStartMs)),
        periodLabel = periodLabel,
        chartTitle = chartTitle,
        todayRevenue = todayRevenue,
        todayDeliveredRevenue = todayDeliveredRevenue,
        todayOrderCount = todayOrderCount,
        todayDeliveredCount = todayDeliveredCount,
        todayCancelledCount = todayCancelledCount,
        rangeRevenue = rangeRevenue,
        rangeDeliveredRevenue = rangeDeliveredRevenue,
        rangeOrderCount = rangeOrderCount,
        rangeDeliveredCount = rangeDeliveredCount,
        rangeCancelledCount = rangeCancelledCount,
        activeOrderCount = activeOrderCount,
        totalActiveValue = totalActiveValue,
        pendingCount = pendingCount,
        confirmedCount = confirmedCount,
        deliveringCount = deliveringCount,
        recentDays = recentDays
    )
}
