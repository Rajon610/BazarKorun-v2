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
        assertEquals(7, summary.recentDays.size)
        assertEquals(320.0, summary.recentDays[5].amount, 0.01)
        assertEquals(650.0, summary.recentDays[6].amount, 0.01)
        assertTrue(summary.recentDays[6].isToday)
    }

    @Test
    fun `daily sales summary supports 15d 30d and custom date range filters`() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 27, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tenDaysAgo = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -10) }
        val twoDaysAgo = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) }

        val orders = listOf(
            Order(
                id = "o_old",
                totalAmount = 500.0,
                status = OrderStatus.DELIVERED.name,
                createdAt = Timestamp(Date(tenDaysAgo.timeInMillis))
            ),
            Order(
                id = "o_mid",
                totalAmount = 300.0,
                status = OrderStatus.CONFIRMED.name,
                createdAt = Timestamp(Date(twoDaysAgo.timeInMillis))
            ),
            Order(
                id = "o_today",
                totalAmount = 200.0,
                status = OrderStatus.PENDING.name,
                createdAt = Timestamp(Date(nowCal.timeInMillis))
            )
        )

        val summary15 = computeDailySalesSummary(
            orders = orders,
            nowMillis = nowCal.timeInMillis,
            timeZone = tz,
            rangeDays = 15
        )
        assertEquals(15, summary15.recentDays.size)
        assertEquals(1000.0, summary15.rangeRevenue, 0.01)
        assertEquals(3, summary15.rangeOrderCount)

        val customSummary = computeDailySalesSummary(
            orders = orders,
            nowMillis = nowCal.timeInMillis,
            timeZone = tz,
            customStartMillis = twoDaysAgo.timeInMillis,
            customEndMillis = nowCal.timeInMillis
        )
        assertEquals(3, customSummary.recentDays.size)
        assertEquals(500.0, customSummary.rangeRevenue, 0.01)
        assertEquals(2, customSummary.rangeOrderCount)
    }

    @Test
    fun `product bulk offer discount applies only when threshold quantity is met`() {
        val tomatoWithOffer = DefaultCatalog.products
            .first { it.id == "prod_tomato" }
            .copy(
                pricePerBaseUnit = 80.0,
                offerMinQuantity = 1000L,
                offerDiscountAmount = 10.0,
                offerLabel = "১ কেজিতে ১০৳ ছাড়"
            )
        // Below threshold (500g): regular price 40 BDT
        assertEquals(40, tomatoWithOffer.calculatePriceForQuantity(500))
        // At threshold (1000g): 80 - 10 = 70 BDT
        assertEquals(70, tomatoWithOffer.calculatePriceForQuantity(1000))
        assertEquals("১ কেজিতে ১০৳ ছাড়", tomatoWithOffer.offerBadgeText())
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

        val nameAndPhoneOnly = com.example.data.model.validateSignUpDraft(
            name = "রাফি আহমেদ",
            phone = "01711000000"
        )
        assertTrue(nameAndPhoneOnly.isSuccess)
        assertNull(nameAndPhoneOnly.getOrThrow().deliveryArea)
        assertEquals("", nameAndPhoneOnly.getOrThrow().addressNote)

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
    fun `saved customer info and pending order draft support optional null deliveryArea`() {
        val saved = com.example.data.local.SavedCustomerInfo(
            name = "তানভীর",
            phone = "01711000000",
            addressNote = "বটতলা রোড",
            deliveryArea = null
        )
        assertNull(saved.deliveryArea)
        assertEquals("বটতলা রোড", saved.addressNote)

        val draft = com.example.data.model.PendingOrderDraft(
            customerName = "তানভীর",
            customerPhone = "01711000000",
            deliveryArea = null,
            addressNote = "বটতলা রোড",
            latitude = null,
            longitude = null,
            locationAddress = ""
        )
        assertNull(draft.deliveryArea)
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
        assertEquals("01784636496", DefaultCatalog.defaultStoreSettings.prepaymentNumber)
        assertTrue(DefaultCatalog.defaultStoreSettings.appDownloadUrl.startsWith("https://"))
    }

    @Test
    fun `prepayment wallet builds formatted Send Money payment method labels`() {
        assertEquals("01784636496", com.example.data.model.PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER)
        assertEquals("ক্যাশ অন ডেলিভারি", com.example.data.model.PrepaymentWallet.COD_PAYMENT_METHOD)
        assertEquals(
            "প্রিপেমেন্ট - বিকাশ (সেন্ড মানি)",
            com.example.data.model.PrepaymentWallet.BKASH.buildPaymentMethodTitle()
        )
        assertEquals(
            "প্রিপেমেন্ট - নগদ (সেন্ড মানি)",
            com.example.data.model.PrepaymentWallet.NAGAD.buildPaymentMethodTitle()
        )
        assertEquals(
            "প্রিপেমেন্ট - রকেট (সেন্ড মানি)",
            com.example.data.model.PrepaymentWallet.ROCKET.buildPaymentMethodTitle()
        )
    }

    @Test
    fun `pending order draft stores prepayment wallet sender and transaction id`() {
        val draft = com.example.data.model.PendingOrderDraft(
            customerName = "নাদিম হাসান",
            customerPhone = "01711000000",
            deliveryArea = null,
            addressNote = "বটতলা",
            latitude = null,
            longitude = null,
            locationAddress = "",
            paymentType = "PREPAYMENT",
            paymentWallet = "নগদ",
            paymentNumber = "01784636496",
            paymentSenderPhone = "01812345678",
            paymentTransactionId = "TRX99887766"
        )
        assertEquals("PREPAYMENT", draft.paymentType)
        assertEquals("নগদ", draft.paymentWallet)
        assertEquals("01784636496", draft.paymentNumber)
        assertEquals("01812345678", draft.paymentSenderPhone)
        assertEquals("TRX99887766", draft.paymentTransactionId)
    }

    @Test
    fun `qr code generator builds valid square matrix with three finder patterns`() {
        val matrix = com.example.util.QrCodeGenerator.encodeQrMatrix(DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL)
        val n = matrix.size
        assertTrue(n >= 21)
        assertEquals(1, n % 4)
        assertTrue(matrix.all { it.size == n })

        // Verify top-left, top-right, and bottom-left 7x7 finder corners and centers
        assertTrue(matrix[0][0])
        assertTrue(matrix[3][3])
        assertTrue(!matrix[1][1])

        assertTrue(matrix[0][n - 1])
        assertTrue(matrix[3][n - 4])
        assertTrue(!matrix[1][n - 2])

        assertTrue(matrix[n - 1][0])
        assertTrue(matrix[n - 4][3])
        assertTrue(!matrix[n - 2][1])
    }

    @Test
    fun `github release direct download url builder normalizes repo and apk filename`() {
        assertEquals(
            "https://github.com/mdrajon/bazarkorun/releases/latest/download/app-debug.apk",
            DefaultCatalog.buildGitHubReleaseDirectUrl("mdrajon/bazarkorun", "app-debug.apk")
        )
        assertEquals(
            "https://github.com/mdrajon/bazarkorun/releases/latest/download/bazar.apk",
            DefaultCatalog.buildGitHubReleaseDirectUrl("https://github.com/mdrajon/bazarkorun/", "bazar.apk")
        )
        assertEquals(
            DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL,
            DefaultCatalog.buildGitHubReleaseDirectUrl("invalidrepo", "app-debug.apk")
        )
    }

    @Test
    fun `store settings resolves per-wallet numbers and enabled toggles cleanly`() {
        val settings = com.example.data.model.StoreSettings(
            enableCod = true,
            enableBkash = true,
            bkashNumber = "01711111111",
            enableNagad = false,
            nagadNumber = "01822222222",
            enableRocket = true,
            rocketNumber = ""
        )
        assertEquals("01711111111", settings.numberForWallet(com.example.data.model.PrepaymentWallet.BKASH))
        assertEquals("01822222222", settings.numberForWallet(com.example.data.model.PrepaymentWallet.NAGAD))
        assertEquals("01784636496", settings.numberForWallet(com.example.data.model.PrepaymentWallet.ROCKET))
        assertTrue(settings.isWalletEnabled(com.example.data.model.PrepaymentWallet.BKASH))
        assertTrue(!settings.isWalletEnabled(com.example.data.model.PrepaymentWallet.NAGAD))
        assertTrue(settings.isWalletEnabled(com.example.data.model.PrepaymentWallet.ROCKET))
    }

    @Test
    fun `theme preset lookup and hex color sanitization normalize valid values`() {
        assertEquals(
            com.example.data.model.AppThemePreset.MIDNIGHT_GOLD,
            com.example.data.model.AppThemePreset.fromKey("midnight_gold")
        )
        assertEquals(
            com.example.data.model.AppThemePreset.EMERALD,
            com.example.data.model.AppThemePreset.fromKey("unknown_preset")
        )
        assertEquals("#15803D", com.example.data.model.sanitizeHexColor("15803d", "#000000"))
        assertEquals("#AABBCCDD", com.example.data.model.sanitizeHexColor(" #aabbccdd ", "#000000"))
        assertEquals("#000000", com.example.data.model.sanitizeHexColor("not-a-hex", "#000000"))
    }

    @Test
    fun `app update version comparison and github repo extraction detect newer releases accurately`() {
        assertTrue(com.example.data.model.compareSemanticVersions("v1.2.0", "1.0") > 0)
        assertTrue(com.example.data.model.compareSemanticVersions("1.0.0", "1.0") == 0)
        assertTrue(com.example.data.model.compareSemanticVersions("1.0", "1.1") < 0)

        val settingsWithHigherCode = com.example.data.model.StoreSettings(
            latestVersionCode = 2L,
            latestVersionName = "1.0"
        )
        assertTrue(settingsWithHigherCode.hasAppUpdate(currentVersionCode = 1L, currentVersionName = "1.0"))

        val settingsUpToDate = com.example.data.model.StoreSettings(
            latestVersionCode = 1L,
            latestVersionName = "1.0"
        )
        assertTrue(!settingsUpToDate.hasAppUpdate(currentVersionCode = 1L, currentVersionName = "1.0"))

        assertEquals(
            "mdrajon/bazarkorun",
            com.example.util.AppUpdateHelper.extractGitHubOwnerRepo(
                "https://github.com/mdrajon/bazarkorun/releases/latest/download/app-debug.apk"
            )
        )
        assertNull(
            com.example.util.AppUpdateHelper.extractGitHubOwnerRepo(
                DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL
            )
        )
    }

    @Test
    fun `store settings defaults profile theme to follow_app with customizable labels and visibility`() {
        val defaults = com.example.data.model.StoreSettings()
        assertEquals("follow_app", defaults.profileThemeMode)
        assertTrue(defaults.showProfileNoticeBtn)
        assertTrue(defaults.showProfileInviteBtn)
        assertTrue(defaults.showProfileUpdateBtn)
        assertEquals("মেনু ও সেটিংস", defaults.profileMenuTitle)

        val customized = defaults.copy(
            profileThemeMode = "light",
            profileBgColorHex = "#FFF8FA",
            profileDefaultName = "প্রিয় ক্রেতা",
            showProfileInviteBtn = false
        )
        assertEquals("light", customized.profileThemeMode)
        assertEquals("#FFF8FA", customized.profileBgColorHex)
        assertEquals("প্রিয় ক্রেতা", customized.profileDefaultName)
        assertTrue(!customized.showProfileInviteBtn)
    }

    @Test
    fun `linked kg rate and pack price converters stay reciprocally accurate`() {
        // 80 BDT/kg for 250g pack -> 20 BDT
        val packPrice = com.example.data.model.computePackPriceFromKgRate(80.0, 250L, "gram")
        assertEquals(20.0, packPrice, 0.01)
        // Reverse: 20 BDT for 250g -> 80 BDT/kg
        val kgRate = com.example.data.model.computeKgRateFromPack(20.0, 250L, "gram")
        assertEquals(80.0, kgRate, 0.01)
        // 500g pack at 100 BDT/kg -> 50 BDT
        assertEquals(50.0, com.example.data.model.computePackPriceFromKgRate(100.0, 500L, "gram"), 0.01)
    }

    @Test
    fun `sortProducts orders items by custom, price ascending, price descending, and name`() {
        val p1 = DefaultCatalog.products[0].copy(id = "a", name = "টমেটো", pricePerBaseUnit = 100.0, minQuantity = 1000L, minQuantityUnit = "gram", sortOrder = 3L)
        val p2 = DefaultCatalog.products[0].copy(id = "b", name = "আলু", pricePerBaseUnit = 40.0, minQuantity = 1000L, minQuantityUnit = "gram", sortOrder = 1L)
        val p3 = DefaultCatalog.products[0].copy(id = "c", name = "পটল", pricePerBaseUnit = 60.0, minQuantity = 1000L, minQuantityUnit = "gram", sortOrder = 2L)
        val list = listOf(p1, p2, p3)

        assertEquals(listOf("b", "c", "a"), com.example.data.model.sortProducts(list, "custom").map { it.id })
        assertEquals(listOf("b", "c", "a"), com.example.data.model.sortProducts(list, "price_asc").map { it.id })
        assertEquals(listOf("a", "c", "b"), com.example.data.model.sortProducts(list, "price_desc").map { it.id })
        assertEquals(listOf("b", "a", "c"), com.example.data.model.sortProducts(list, "name_asc").map { it.id })
    }

    @Test
    fun `computeProductRatingsMap aggregates averages and review counts cleanly`() {
        val reviews = listOf(
            com.example.data.model.ProductReview(id = "r1", productId = "prod_tomato", rating = 5),
            com.example.data.model.ProductReview(id = "r2", productId = "prod_tomato", rating = 4),
            com.example.data.model.ProductReview(id = "r3", productId = "prod_potato", rating = 3),
            com.example.data.model.ProductReview(id = "r4", productId = "", rating = 5)
        )
        val map = com.example.data.model.computeProductRatingsMap(reviews)
        assertEquals(2, map.size)
        assertEquals(4.5, map["prod_tomato"]!!.average, 0.01)
        assertEquals(2, map["prod_tomato"]!!.count)
        assertEquals(3.0, map["prod_potato"]!!.average, 0.01)
        assertEquals(1, map["prod_potato"]!!.count)
    }

    @Test
    fun `sdui engine round trips APP_REVIEWS and custom PROMO_CARD sections`() {
        val customSections = com.example.util.SduiEngine.defaultLayout() + com.example.util.SduiSection(
            id = "promo_eid",
            type = com.example.util.SduiSectionType.PROMO_CARD,
            visible = true,
            title = "রমজান স্পেশাল",
            subtitle = "সকল শাকসবজিতে ১০% ছাড়",
            badgeText = "অফার",
            ctaText = "দেখুন",
            accentHex = "#0D9488",
            actionType = com.example.util.SduiActionType.OPEN_NOTICE
        )
        val json = com.example.util.SduiEngine.toJson(customSections)
        assertTrue(com.example.util.SduiEngine.isValidLayoutJson(json))
        val reparsed = com.example.util.SduiEngine.parseOrDefault(json)
        assertTrue(reparsed.any { it.type == com.example.util.SduiSectionType.APP_REVIEWS })
        val promo = reparsed.firstOrNull { it.id == "promo_eid" }
        assertTrue(promo != null)
        assertEquals("রমজান স্পেশাল", promo!!.title)
        assertEquals(com.example.util.SduiActionType.OPEN_NOTICE, promo.actionType)
    }

    @Test
    fun `referral code resolver and store settings delivery rules behave predictably`() {
        val derived = com.example.data.model.resolveReferralCode("uid123456789", "")
        assertTrue(derived.startsWith("BK"))
        assertEquals("CUSTOM1", com.example.data.model.resolveReferralCode("uid123", " custom1 "))

        val settings = com.example.data.model.StoreSettings(
            deliveryFeeBdt = 40.0,
            freeDeliveryMinOrderBdt = 500.0,
            minOrderAmountBdt = 100.0
        )
        assertEquals("ডেলিভারি সার্ভিস চালু আছে", settings.shopOpenLabel)
        assertEquals(40.0, settings.calculateDeliveryFee(300.0), 0.01)
        assertEquals(0.0, settings.calculateDeliveryFee(500.0), 0.01)
        assertEquals("৳40 ডেলিভারি চার্জ", settings.resolveDeliveryChargeText(300.0))
        assertEquals(settings.freeDeliveryBadgeText, settings.resolveDeliveryChargeText(500.0))
    }

    @Test
    fun `category tree helper builds 3-level hierarchy, descendants, breadcrumbs, and matches`() {
        val root = com.example.data.model.Category(id = "c_root", name = "পাতা ও শাক", level = 0L, sortOrder = 1L)
        val sub = com.example.data.model.Category(id = "c_sub", name = "দেশি শাক", parentId = "c_root", level = 1L, sortOrder = 1L)
        val subSub = com.example.data.model.Category(id = "c_subsub", name = "লাল শাক", parentId = "c_sub", level = 2L, sortOrder = 1L)
        val other = com.example.data.model.Category(id = "c_other", name = "মসলা", level = 0L, sortOrder = 2L)
        val tree = listOf(other, subSub, sub, root)

        val roots = com.example.data.model.CategoryTreeHelper.roots(tree)
        assertEquals(listOf("c_root", "c_other"), roots.map { it.id })
        assertEquals(listOf("c_sub"), com.example.data.model.CategoryTreeHelper.childrenOf(tree, "c_root").map { it.id })
        assertEquals(listOf("c_subsub"), com.example.data.model.CategoryTreeHelper.childrenOf(tree, "c_sub").map { it.id })
        assertEquals(setOf("c_root", "c_sub", "c_subsub"), com.example.data.model.CategoryTreeHelper.descendantIds(tree, "c_root"))

        val flat = com.example.data.model.CategoryTreeHelper.flattenWithDepth(tree)
        assertEquals(listOf("c_root" to 0, "c_sub" to 1, "c_subsub" to 2, "c_other" to 0), flat.map { it.first.id to it.second })

        val product = DefaultCatalog.products.first().copy(
            categoryId = "c_root",
            categoryName = "পাতা ও শাক",
            subCategoryId = "c_sub",
            subCategory = "দেশি শাক",
            subSubCategoryId = "c_subsub",
            subSubCategory = "লাল শাক"
        )
        assertTrue(com.example.data.model.CategoryTreeHelper.productMatchesCategory(product, "c_root", tree))
        assertTrue(com.example.data.model.CategoryTreeHelper.productMatchesCategory(product, "c_sub", tree))
        assertTrue(com.example.data.model.CategoryTreeHelper.productMatchesCategory(product, "c_subsub", tree))
        assertTrue(!com.example.data.model.CategoryTreeHelper.productMatchesCategory(product, "c_other", tree))
        assertEquals(
            listOf("পাতা ও শাক", "দেশি শাক", "লাল শাক"),
            com.example.data.model.CategoryTreeHelper.breadcrumbNames(
                tree,
                product.categoryId,
                product.subCategoryId,
                product.subSubCategoryId
            )
        )
    }

    @Test
    fun `selling units and custom display price headline convert accurately`() {
        assertTrue(com.example.data.model.SELLING_UNIT_OPTIONS.size >= 8)

        // 120 BDT/kg displayed as 500 gram (half kg) -> ৳60 / আধা কেজি (৫০০ গ্রাম)
        val tomato = DefaultCatalog.products.first { it.id == "prod_tomato" }.copy(
            pricePerBaseUnit = 120.0,
            unitType = "kg",
            unitLabel = "কেজি",
            displayPriceQuantity = 500L,
            displayPriceUnit = "gram",
            displayPriceLabel = ""
        )
        assertEquals("৳60 / ৫০০ গ্রাম (আধা কেজি)", tomato.priceHeadline())

        // 50 BDT per half_kg -> 250g pack should cost 25 BDT
        val packPriceHalfKg = com.example.data.model.computePackPriceFromUnitRate(50.0, "half_kg", 250L, "gram")
        assertEquals(25.0, packPriceHalfKg, 0.01)
        assertEquals(50.0, com.example.data.model.computeUnitRateFromPack(25.0, "half_kg", 250L, "gram"), 0.01)

        // 120 BDT/dozen -> 6 pieces should cost 60 BDT
        val sixPieces = com.example.data.model.computeUnitPrice(120.0, "dozen", 6L, "piece")
        assertEquals(60.0, sixPieces, 0.01)
    }

    @Test
    fun `customer intent engine analyzes searches, taps, and orders to rank personalized products`() {
        val snapshot = com.example.data.local.CustomerBehaviorSnapshot(
            searchTerms = listOf("লাল শাক অফার"),
            categoryTaps = mapOf("cat_leafy" to 3),
            viewedProductIds = listOf("prod_potato"),
            cartedProductIds = listOf("prod_spinach")
        )
        val categories = DefaultCatalog.categories
        val products = DefaultCatalog.products
        val banners = DefaultCatalog.offerBanners
        val orders = listOf(
            Order(
                id = "ord_hist",
                items = listOf(mapOf("productId" to "prod_tomato", "name" to "টমেটো"))
            )
        )

        val bundle = com.example.util.CustomerIntentEngine.analyze(
            snapshot = snapshot,
            products = products,
            categories = categories,
            banners = banners,
            myOrders = orders,
            customHeadline = "কাস্টম পছন্দ হেডলাইন"
        )
        assertTrue(bundle.isPersonalizedFromActivity)
        assertEquals("কাস্টম পছন্দ হেডলাইন", bundle.mindsetHeadline)
        assertTrue(bundle.traits.isNotEmpty())
        assertTrue(bundle.recommendedProducts.isNotEmpty())
        assertTrue(bundle.recommendedBanners.isNotEmpty())
        assertTrue(bundle.recommendedProducts.any { it.product.id == "prod_spinach" || it.product.id == "prod_tomato" })
    }

    @Test
    fun `section copy codec, sdui personalized sections, and qr placement matching work accurately`() {
        val copy = com.example.util.AppSectionCopy(
            personalizedTitle = "স্পেশাল পছন্দ",
            categoriesScreenTitle = "সব ক্যাটাগরি",
            cartHeadline = "দ্রুত চেকআউট",
            qrSectionTitle = "আমাদের QR লিংক"
        )
        val copyJson = com.example.util.SectionCopyCodec.toJson(copy)
        val reparsedCopy = com.example.util.SectionCopyCodec.parseOrDefault(copyJson)
        assertEquals("স্পেশাল পছন্দ", reparsedCopy.personalizedTitle)
        assertEquals("সব ক্যাটাগরি", reparsedCopy.categoriesScreenTitle)
        assertEquals("দ্রুত চেকআউট", reparsedCopy.cartHeadline)
        assertEquals("আমাদের QR লিংক", reparsedCopy.qrSectionTitle)

        val sections = com.example.util.SduiEngine.defaultLayout()
        assertTrue(sections.any { it.type == com.example.util.SduiSectionType.PERSONALIZED_FOR_YOU })
        assertTrue(sections.any { it.type == com.example.util.SduiSectionType.QR_LINKS })
        val edited = sections.map {
            if (it.type == com.example.util.SduiSectionType.PERSONALIZED_FOR_YOU) {
                it.copy(headline = "আপনার পছন্দের তালিকা", description = "সার্চ অনুযায়ী সাজানো")
            } else it
        }
        val reparsedSections = com.example.util.SduiEngine.parseOrDefault(com.example.util.SduiEngine.toJson(edited))
        val personalizedSec = reparsedSections.first { it.type == com.example.util.SduiSectionType.PERSONALIZED_FOR_YOU }
        assertEquals("আপনার পছন্দের তালিকা", personalizedSec.headline)
        assertEquals("সার্চ অনুযায়ী সাজানো", personalizedSec.description)

        val homeQr = com.example.data.model.QrLinkItem(id = "q1", title = "হোম QR", placement = "home", active = true)
        val allQr = com.example.data.model.QrLinkItem(id = "q2", title = "সব পেজ QR", placement = "all", active = true)
        val disabledQr = com.example.data.model.QrLinkItem(id = "q3", title = "বন্ধ QR", placement = "all", active = false)
        assertTrue(homeQr.matchesPlacement("home"))
        assertTrue(!homeQr.matchesPlacement("payment"))
        assertTrue(allQr.matchesPlacement("profile"))
        assertTrue(allQr.matchesPlacement("payment"))
        assertTrue(!disabledQr.matchesPlacement("home"))
    }
}





