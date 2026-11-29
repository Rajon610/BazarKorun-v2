package com.example.data.local

import android.content.Context
import com.example.data.DefaultCatalog
import com.example.data.model.StoreSettings
import org.json.JSONObject

object LocalStoreConfigCache {
    private const val PREF_NAME = "bazar_korun_sdui_cache"
    private const val KEY_STORE_SETTINGS_JSON = "cached_store_settings_json"

    fun saveStoreSettings(context: Context, settings: StoreSettings) {
        runCatching {
            val obj = JSONObject().apply {
                put("shopOpen", settings.shopOpen)
                put("announcementText", settings.announcementText)
                put("prepaymentNumber", settings.prepaymentNumber)
                put("enableCod", settings.enableCod)
                put("enableBkash", settings.enableBkash)
                put("bkashNumber", settings.bkashNumber)
                put("enableNagad", settings.enableNagad)
                put("nagadNumber", settings.nagadNumber)
                put("enableRocket", settings.enableRocket)
                put("rocketNumber", settings.rocketNumber)
                put("appDownloadUrl", settings.appDownloadUrl)
                put("themePreset", settings.themePreset)
                put("darkThemeMode", settings.darkThemeMode)
                put("primaryColorHex", settings.primaryColorHex)
                put("secondaryColorHex", settings.secondaryColorHex)
                put("backgroundColorHex", settings.backgroundColorHex)
                put("surfaceColorHex", settings.surfaceColorHex)
                put("headerStartColorHex", settings.headerStartColorHex)
                put("headerEndColorHex", settings.headerEndColorHex)
                put("brandTitle", settings.brandTitle)
                put("brandSubtitle", settings.brandSubtitle)
                put("freeDeliveryBadgeText", settings.freeDeliveryBadgeText)
                put("showSearchBar", settings.showSearchBar)
                put("searchPlaceholder", settings.searchPlaceholder)
                put("showOfferBanners", settings.showOfferBanners)
                put("showNoticeBanner", settings.showNoticeBanner)
                put("noticeTitle", settings.noticeTitle)
                put("allCategoriesChipLabel", settings.allCategoriesChipLabel)
                put("shopClosedMessage", settings.shopClosedMessage)
                put("homeProductsTitle", settings.homeProductsTitle)
                put("cartTitle", settings.cartTitle)
                put("latestVersionCode", settings.latestVersionCode)
                put("latestVersionName", settings.latestVersionName)
                put("updateReleaseNotes", settings.updateReleaseNotes)
                put("forceUpdate", settings.forceUpdate)
                put("profileThemeMode", settings.profileThemeMode)
                put("profileBgColorHex", settings.profileBgColorHex)
                put("profileCardColorHex", settings.profileCardColorHex)
                put("profileAccentColorHex", settings.profileAccentColorHex)
                put("profileDefaultName", settings.profileDefaultName)
                put("profileDefaultSubtitle", settings.profileDefaultSubtitle)
                put("profileMenuTitle", settings.profileMenuTitle)
                put("profileNoticeBtnLabel", settings.profileNoticeBtnLabel)
                put("profileInviteBtnLabel", settings.profileInviteBtnLabel)
                put("profileDeliveryCardTitle", settings.profileDeliveryCardTitle)
                put("profileDeliveryCardSubtitle", settings.profileDeliveryCardSubtitle)
                put("showProfileNoticeBtn", settings.showProfileNoticeBtn)
                put("showProfileInviteBtn", settings.showProfileInviteBtn)
                put("showProfileUpdateBtn", settings.showProfileUpdateBtn)
                put("deliveryFeeBdt", settings.deliveryFeeBdt)
                put("freeDeliveryMinOrderBdt", settings.freeDeliveryMinOrderBdt)
                put("minOrderAmountBdt", settings.minOrderAmountBdt)
                put("sduiLayoutJson", settings.sduiLayoutJson)
                put("sectionCopyJson", settings.sectionCopyJson)
                put("shopOpenLabel", settings.shopOpenLabel)
                put("savedInfoCardTitle", settings.savedInfoCardTitle)
                put("logoutButtonLabel", settings.logoutButtonLabel)
                put("tabHomeLabel", settings.tabHomeLabel)
                put("tabCategoriesLabel", settings.tabCategoriesLabel)
                put("tabCartLabel", settings.tabCartLabel)
                put("tabMessagesLabel", settings.tabMessagesLabel)
                put("tabProfileLabel", settings.tabProfileLabel)
                put("productSortMode", settings.productSortMode)
                put("showProductRatings", settings.showProductRatings)
                put("showAppReviewsSection", settings.showAppReviewsSection)
                put("appReviewsSectionTitle", settings.appReviewsSectionTitle)
                put("showCategoriesTab", settings.showCategoriesTab)
                put("showCartTab", settings.showCartTab)
                put("showMessagesTab", settings.showMessagesTab)
                put("showCartDeliveryRuleBanner", settings.showCartDeliveryRuleBanner)
                put("showProfileOrdersSection", settings.showProfileOrdersSection)
                put("showReferralSection", settings.showReferralSection)
                put("qrCustomTitle", settings.qrCustomTitle)
                put("qrCustomHint", settings.qrCustomHint)
                put("socialFacebookUrl", settings.socialFacebookUrl)
                put("socialWhatsAppNumber", settings.socialWhatsAppNumber)
                put("socialYouTubeUrl", settings.socialYouTubeUrl)
                put("socialWebsiteUrl", settings.socialWebsiteUrl)
                put("showSocialLinks", settings.showSocialLinks)
                put("launchPopupEnabled", settings.launchPopupEnabled)
                put("launchPopupTitle", settings.launchPopupTitle)
                put("launchPopupMessage", settings.launchPopupMessage)
                put("launchPopupImageBase64", settings.launchPopupImageBase64.orEmpty())
                put("launchPopupCtaText", settings.launchPopupCtaText)
            }
            context.applicationContext
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STORE_SETTINGS_JSON, obj.toString())
                .apply()
        }
    }

    fun loadStoreSettings(context: Context): StoreSettings {
        val defaults = DefaultCatalog.defaultStoreSettings
        val raw = runCatching {
            context.applicationContext
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_STORE_SETTINGS_JSON, null)
        }.getOrNull() ?: return defaults

        if (raw.isBlank()) return defaults
        return runCatching {
            val obj = JSONObject(raw)
            defaults.copy(
                shopOpen = obj.optBoolean("shopOpen", defaults.shopOpen),
                announcementText = obj.optString("announcementText", defaults.announcementText),
                prepaymentNumber = obj.optString("prepaymentNumber", defaults.prepaymentNumber),
                enableCod = obj.optBoolean("enableCod", defaults.enableCod),
                enableBkash = obj.optBoolean("enableBkash", defaults.enableBkash),
                bkashNumber = obj.optString("bkashNumber", defaults.bkashNumber),
                enableNagad = obj.optBoolean("enableNagad", defaults.enableNagad),
                nagadNumber = obj.optString("nagadNumber", defaults.nagadNumber),
                enableRocket = obj.optBoolean("enableRocket", defaults.enableRocket),
                rocketNumber = obj.optString("rocketNumber", defaults.rocketNumber),
                appDownloadUrl = obj.optString("appDownloadUrl", defaults.appDownloadUrl),
                themePreset = obj.optString("themePreset", defaults.themePreset),
                darkThemeMode = obj.optString("darkThemeMode", defaults.darkThemeMode),
                primaryColorHex = obj.optString("primaryColorHex", defaults.primaryColorHex),
                secondaryColorHex = obj.optString("secondaryColorHex", defaults.secondaryColorHex),
                backgroundColorHex = obj.optString("backgroundColorHex", defaults.backgroundColorHex),
                surfaceColorHex = obj.optString("surfaceColorHex", defaults.surfaceColorHex),
                headerStartColorHex = obj.optString("headerStartColorHex", defaults.headerStartColorHex),
                headerEndColorHex = obj.optString("headerEndColorHex", defaults.headerEndColorHex),
                brandTitle = obj.optString("brandTitle", defaults.brandTitle),
                brandSubtitle = obj.optString("brandSubtitle", defaults.brandSubtitle),
                freeDeliveryBadgeText = obj.optString("freeDeliveryBadgeText", defaults.freeDeliveryBadgeText),
                showSearchBar = obj.optBoolean("showSearchBar", defaults.showSearchBar),
                searchPlaceholder = obj.optString("searchPlaceholder", defaults.searchPlaceholder),
                showOfferBanners = obj.optBoolean("showOfferBanners", defaults.showOfferBanners),
                showNoticeBanner = obj.optBoolean("showNoticeBanner", defaults.showNoticeBanner),
                noticeTitle = obj.optString("noticeTitle", defaults.noticeTitle),
                allCategoriesChipLabel = obj.optString("allCategoriesChipLabel", defaults.allCategoriesChipLabel),
                shopClosedMessage = obj.optString("shopClosedMessage", defaults.shopClosedMessage),
                homeProductsTitle = obj.optString("homeProductsTitle", defaults.homeProductsTitle),
                cartTitle = obj.optString("cartTitle", defaults.cartTitle),
                latestVersionCode = obj.optLong("latestVersionCode", defaults.latestVersionCode),
                latestVersionName = obj.optString("latestVersionName", defaults.latestVersionName),
                updateReleaseNotes = obj.optString("updateReleaseNotes", defaults.updateReleaseNotes),
                forceUpdate = obj.optBoolean("forceUpdate", defaults.forceUpdate),
                profileThemeMode = obj.optString("profileThemeMode", defaults.profileThemeMode),
                profileBgColorHex = obj.optString("profileBgColorHex", defaults.profileBgColorHex),
                profileCardColorHex = obj.optString("profileCardColorHex", defaults.profileCardColorHex),
                profileAccentColorHex = obj.optString("profileAccentColorHex", defaults.profileAccentColorHex),
                profileDefaultName = obj.optString("profileDefaultName", defaults.profileDefaultName),
                profileDefaultSubtitle = obj.optString("profileDefaultSubtitle", defaults.profileDefaultSubtitle),
                profileMenuTitle = obj.optString("profileMenuTitle", defaults.profileMenuTitle),
                profileNoticeBtnLabel = obj.optString("profileNoticeBtnLabel", defaults.profileNoticeBtnLabel),
                profileInviteBtnLabel = obj.optString("profileInviteBtnLabel", defaults.profileInviteBtnLabel),
                profileDeliveryCardTitle = obj.optString("profileDeliveryCardTitle", defaults.profileDeliveryCardTitle),
                profileDeliveryCardSubtitle = obj.optString("profileDeliveryCardSubtitle", defaults.profileDeliveryCardSubtitle),
                showProfileNoticeBtn = obj.optBoolean("showProfileNoticeBtn", defaults.showProfileNoticeBtn),
                showProfileInviteBtn = obj.optBoolean("showProfileInviteBtn", defaults.showProfileInviteBtn),
                showProfileUpdateBtn = obj.optBoolean("showProfileUpdateBtn", defaults.showProfileUpdateBtn),
                deliveryFeeBdt = obj.optDouble("deliveryFeeBdt", defaults.deliveryFeeBdt).takeIf { !it.isNaN() } ?: 0.0,
                freeDeliveryMinOrderBdt = obj.optDouble("freeDeliveryMinOrderBdt", defaults.freeDeliveryMinOrderBdt).takeIf { !it.isNaN() } ?: 0.0,
                minOrderAmountBdt = obj.optDouble("minOrderAmountBdt", defaults.minOrderAmountBdt).takeIf { !it.isNaN() } ?: 0.0,
                sduiLayoutJson = obj.optString("sduiLayoutJson", defaults.sduiLayoutJson),
                sectionCopyJson = obj.optString("sectionCopyJson", defaults.sectionCopyJson),
                shopOpenLabel = obj.optString("shopOpenLabel", defaults.shopOpenLabel),
                savedInfoCardTitle = obj.optString("savedInfoCardTitle", defaults.savedInfoCardTitle),
                logoutButtonLabel = obj.optString("logoutButtonLabel", defaults.logoutButtonLabel),
                tabHomeLabel = obj.optString("tabHomeLabel", defaults.tabHomeLabel),
                tabCategoriesLabel = obj.optString("tabCategoriesLabel", defaults.tabCategoriesLabel),
                tabCartLabel = obj.optString("tabCartLabel", defaults.tabCartLabel),
                tabMessagesLabel = obj.optString("tabMessagesLabel", defaults.tabMessagesLabel),
                tabProfileLabel = obj.optString("tabProfileLabel", defaults.tabProfileLabel),
                productSortMode = obj.optString("productSortMode", defaults.productSortMode),
                showProductRatings = obj.optBoolean("showProductRatings", defaults.showProductRatings),
                showAppReviewsSection = obj.optBoolean("showAppReviewsSection", defaults.showAppReviewsSection),
                appReviewsSectionTitle = obj.optString("appReviewsSectionTitle", defaults.appReviewsSectionTitle),
                showCategoriesTab = obj.optBoolean("showCategoriesTab", defaults.showCategoriesTab),
                showCartTab = obj.optBoolean("showCartTab", defaults.showCartTab),
                showMessagesTab = obj.optBoolean("showMessagesTab", defaults.showMessagesTab),
                showCartDeliveryRuleBanner = obj.optBoolean("showCartDeliveryRuleBanner", defaults.showCartDeliveryRuleBanner),
                showProfileOrdersSection = obj.optBoolean("showProfileOrdersSection", defaults.showProfileOrdersSection),
                showReferralSection = obj.optBoolean("showReferralSection", defaults.showReferralSection),
                qrCustomTitle = obj.optString("qrCustomTitle", defaults.qrCustomTitle),
                qrCustomHint = obj.optString("qrCustomHint", defaults.qrCustomHint),
                socialFacebookUrl = obj.optString("socialFacebookUrl", defaults.socialFacebookUrl),
                socialWhatsAppNumber = obj.optString("socialWhatsAppNumber", defaults.socialWhatsAppNumber),
                socialYouTubeUrl = obj.optString("socialYouTubeUrl", defaults.socialYouTubeUrl),
                socialWebsiteUrl = obj.optString("socialWebsiteUrl", defaults.socialWebsiteUrl),
                showSocialLinks = obj.optBoolean("showSocialLinks", defaults.showSocialLinks),
                launchPopupEnabled = obj.optBoolean("launchPopupEnabled", defaults.launchPopupEnabled),
                launchPopupTitle = obj.optString("launchPopupTitle", defaults.launchPopupTitle),
                launchPopupMessage = obj.optString("launchPopupMessage", defaults.launchPopupMessage),
                launchPopupImageBase64 = obj.optString("launchPopupImageBase64", "").ifBlank { null },
                launchPopupCtaText = obj.optString("launchPopupCtaText", defaults.launchPopupCtaText)
            )
        }.getOrElse { defaults }
    }

    fun clear(context: Context) {
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        }
    }
}
