package com.example

import com.example.data.DefaultCatalog
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.computeDailySalesSummary
import com.example.data.model.formatTaka
import com.example.data.model.nextAction
import com.example.ui.CartController
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

class BazarCatalogTest {

    @Test
    fun `minimum quantity pricing calculates gram to kg accurately`() {
        val tomato = DefaultCatalog.products.first { it.id == "prod_tomato" }
        // 80 BDT per kg, minQuantity = 250g -> 250g should cost ৳20
        assertEquals(20, tomato.calculatePriceForQuantity(250))
        assertEquals("250g", tomato.formatQuantity(250))
        assertEquals("1 kg", tomato.formatQuantity(1000))
        assertEquals("৳20", formatTaka(20))
    }

    @Test
    fun `cart controller enforces admin minimum quantity and removes below minimum`() {
        val controller = CartController()
        val potato = DefaultCatalog.products.first { it.id == "prod_potato" }
        // Potato minQuantity = 500g, step = 250g
        controller.addProduct(potato)
        assertEquals(1, controller.cartItems.value.size)
        assertEquals(500, controller.cartItems.value.first().quantity)

        controller.increment(potato.id)
        assertEquals(750, controller.cartItems.value.first().quantity)

        controller.decrement(potato.id)
        assertEquals(500, controller.cartItems.value.first().quantity)

        // Decrementing below minimum removes item from cart
        controller.decrement(potato.id)
        assertTrue(controller.cartItems.value.isEmpty())
    }

    @Test
    fun `daily sales summary computes active counts, today revenue, and recent buckets`() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 27, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val yesterdayCal = (nowCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }

        val orders = listOf(
            Order(
                id = "o1",
                totalAmount = 250.0,
                status = OrderStatus.PENDING.name,
                createdAt = Timestamp(Date(nowCal.timeInMillis))
            ),
            Order(
                id = "o2",
                totalAmount = 400.0,
                status = OrderStatus.DELIVERED.name,
                createdAt = Timestamp(Date(nowCal.timeInMillis))
            ),
            Order(
                id = "o3",
                totalAmount = 150.0,
                status = OrderStatus.CANCELLED.name,
                createdAt = Timestamp(Date(nowCal.timeInMillis))
            ),
            Order(
                id = "o4",
                totalAmount = 320.0,
                status = OrderStatus.CONFIRMED.name,
                createdAt = Timestamp(Date(yesterdayCal.timeInMillis))
            )
        )

        val summary = computeDailySalesSummary(
            orders = orders,
            nowMillis = nowCal.timeInMillis,
            timeZone = tz
        )

        assertEquals(650.0, summary.todayRevenue, 0.01)
        assertEquals(400.0, summary.todayDeliveredRevenue, 0.01)
        assertEquals(2, summary.todayOrderCount)
        assertEquals(1, summary.todayDeliveredCount)
        assertEquals(1, summary.todayCancelledCount)
        assertEquals(2, summary.activeOrderCount)
        assertEquals(570.0, summary.totalActiveValue, 0.01)
        assertEquals(1, summary.pendingCount)
        assertEquals(1, summary.confirmedCount)
        assertEquals(0, summary.deliveringCount)
        assertEquals(5, summary.recentDays.size)
        assertEquals(320.0, summary.recentDays[3].amount, 0.01)
        assertEquals(650.0, summary.recentDays[4].amount, 0.01)
        assertTrue(summary.recentDays[4].isToday)
    }

    @Test
    fun `order status nextAction advances workflow linearly and terminates cleanly`() {
        assertEquals(OrderStatus.CONFIRMED, OrderStatus.PENDING.nextAction()?.first)
        assertEquals(OrderStatus.DELIVERING, OrderStatus.CONFIRMED.nextAction()?.first)
        assertEquals(OrderStatus.DELIVERED, OrderStatus.DELIVERING.nextAction()?.first)
        assertNull(OrderStatus.DELIVERED.nextAction())
        assertNull(OrderStatus.CANCELLED.nextAction())
    }

    @Test
    fun `sign up draft validation requires non-empty name, valid BD phone, and address`() {
        val missingName = com.example.data.model.validateSignUpDraft(
            name = "   ",
            phone = "01711000000",
            area = com.example.data.model.DeliveryArea.POLLI_BIDYUT,
            address = "House 12"
        )
        assertTrue(missingName.isFailure)

        val missingPhone = com.example.data.model.validateSignUpDraft(
            name = "রাফি আহমেদ",
            phone = "  ",
            area = com.example.data.model.DeliveryArea.POLLI_BIDYUT,
            address = "House 12"
        )
        assertTrue(missingPhone.isFailure)

        val invalidPhone = com.example.data.model.validateSignUpDraft(
            name = "রাফি আহমেদ",
            phone = "12345",
            area = com.example.data.model.DeliveryArea.POLLI_BIDYUT,
            address = "House 12"
        )
        assertTrue(invalidPhone.isFailure)

        val optionalAddress = com.example.data.model.validateSignUpDraft(
            name = "রাফি আহমেদ",
            phone = "01711000000",
            area = com.example.data.model.DeliveryArea.BOTTOLA,
            address = ""
        )
        assertTrue(optionalAddress.isSuccess)
        assertEquals("", optionalAddress.getOrThrow().addressNote)

        val valid = com.example.data.model.validateSignUpDraft(
            name = "  রাফি আহমেদ  ",
            phone = " ০১৭১১-০০০০০০ ",
            area = com.example.data.model.DeliveryArea.REB_ROAD,
            address = "  বাড়ি ১২, আর ই বি রোড  "
        )
        assertTrue(valid.isSuccess)
        val draft = valid.getOrThrow()
        assertEquals("রাফি আহমেদ", draft.name)
        assertEquals("01711000000", draft.phone)
        assertEquals(com.example.data.model.DeliveryArea.REB_ROAD, draft.deliveryArea)
        assertEquals("বাড়ি ১২, আর ই বি রোড", draft.addressNote)
    }

    @Test
    fun `normalizeBdPhoneNumber converts local BD and Bengali digits to E164 format`() {
        assertEquals("+8801712345678", com.example.data.auth.normalizeBdPhoneNumber("01712345678"))
        assertEquals("+8801812345678", com.example.data.auth.normalizeBdPhoneNumber(" 01812-345678 "))
        assertEquals("+8801912345678", com.example.data.auth.normalizeBdPhoneNumber("+8801912345678"))
        assertEquals("+8801612345678", com.example.data.auth.normalizeBdPhoneNumber("8801612345678"))
        assertEquals("+8801784636496", com.example.data.auth.normalizeBdPhoneNumber("০১৭৮৪৬৩৬৪৯৬"))
        assertEquals("123456", com.example.data.auth.convertBengaliDigitsToAscii("১২৩৪৫৬"))
    }

    @Test
    fun `order model preserves optional GPS location fields safely`() {
        val withLocation = Order(
            id = "ord_loc",
            latitude = 23.8103,
            longitude = 90.4125,
            locationAddress = "বটতলা রোড"
        )
        assertEquals(23.8103, withLocation.latitude!!, 0.0001)
        assertEquals(90.4125, withLocation.longitude!!, 0.0001)
        assertEquals("বটতলা রোড", withLocation.locationAddress)

        val defaultOrder = Order(id = "ord_plain")
        assertNull(defaultOrder.latitude)
        assertNull(defaultOrder.longitude)
        assertEquals("", defaultOrder.locationAddress)
    }

    @Test
    fun `default offer banners provide multiple active slideshow entries`() {
        assertTrue(DefaultCatalog.offerBanners.size >= 3)
        assertTrue(DefaultCatalog.offerBanners.all { it.active && it.title.isNotBlank() })
        assertTrue(DefaultCatalog.defaultStoreSettings.shopOpen)
    }
}
