package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalStoreConfigCache
import com.example.data.model.StoreSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("বাজার করুন", appName)
  }

  @Test
  fun `local store config cache round trips dynamic SDUI and admin controls`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    LocalStoreConfigCache.clear(context)

    val custom = StoreSettings(
      shopOpenLabel = "এখন দ্রুত ডেলিভারি চলছে",
      deliveryFeeBdt = 35.0,
      freeDeliveryMinOrderBdt = 450.0,
      minOrderAmountBdt = 120.0,
      savedInfoCardTitle = "আমার ঠিকানা",
      logoutButtonLabel = "সাইন আউট",
      tabHomeLabel = "হোম",
      tabCategoriesLabel = "তালিকা",
      productSortMode = "price_asc",
      showCategoriesTab = false,
      showReferralSection = true,
      qrCustomTitle = "শেয়ার QR",
      socialFacebookUrl = "https://facebook.com/bazarkorun",
      launchPopupEnabled = true,
      launchPopupTitle = "স্বাগতম",
      launchPopupMessage = "আজ সব সবজিতে ছাড়"
    )
    LocalStoreConfigCache.saveStoreSettings(context, custom)
    val loaded = LocalStoreConfigCache.loadStoreSettings(context)

    assertEquals("এখন দ্রুত ডেলিভারি চলছে", loaded.shopOpenLabel)
    assertEquals(35.0, loaded.deliveryFeeBdt, 0.01)
    assertEquals(450.0, loaded.freeDeliveryMinOrderBdt, 0.01)
    assertEquals(120.0, loaded.minOrderAmountBdt, 0.01)
    assertEquals("আমার ঠিকানা", loaded.savedInfoCardTitle)
    assertEquals("সাইন আউট", loaded.logoutButtonLabel)
    assertEquals("তালিকা", loaded.tabCategoriesLabel)
    assertEquals("price_asc", loaded.productSortMode)
    assertFalse(loaded.showCategoriesTab)
    assertTrue(loaded.showReferralSection)
    assertEquals("শেয়ার QR", loaded.qrCustomTitle)
    assertEquals("https://facebook.com/bazarkorun", loaded.socialFacebookUrl)
    assertTrue(loaded.launchPopupEnabled)
    assertEquals("স্বাগতম", loaded.launchPopupTitle)
  }
}
