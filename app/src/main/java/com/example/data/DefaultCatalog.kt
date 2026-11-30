package com.example.data

import com.example.data.model.Category
import com.example.data.model.OfferBanner
import com.example.data.model.Product
import com.example.data.model.StoreSettings

object DefaultCatalog {
    const val DEFAULT_APP_DOWNLOAD_URL =
        "https://github.com/Rajon610/BazarKorun-v2/releases/latest/download/app-debug.apk"

    const val DEFAULT_APP_DRIVE_DOWNLOAD_URL =
        "https://drive.google.com/drive/folders/1G25pS7E9bjoI2q0xyZaLbjbC8SBhsFJp?usp=sharing"

    fun buildGitHubReleaseDirectUrl(ownerAndRepo: String, apkFileName: String = "app-debug.apk"): String {
        val cleanedRepo = ownerAndRepo
            .trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
            .substringBefore("/releases")
        val cleanApk = apkFileName.trim().ifEmpty { "app-debug.apk" }
        return if (cleanedRepo.contains("/")) {
            "https://github.com/$cleanedRepo/releases/latest/download/$cleanApk"
        } else {
            DEFAULT_APP_DOWNLOAD_URL
        }
    }

    val defaultStoreSettings = StoreSettings(
        shopOpen = true,
        announcementText = "পল্লী বিদ্যুৎ, কবরস্থান রোড, আর ই বি রোড ও বটতলায় সম্পূর্ণ ফ্রি ডেলিভারি চলছে!",
        prepaymentNumber = "01784636496",
        bkashNumber = "01784636496",
        nagadNumber = "01784636496",
        rocketNumber = "01784636496",
        appDownloadUrl = DEFAULT_APP_DOWNLOAD_URL,
        appDriveDownloadUrl = DEFAULT_APP_DRIVE_DOWNLOAD_URL
    )

    val offerBanners = listOf(
        OfferBanner(
            id = "banner_fresh_offer",
            title = "ফ্রেশ ও টাটকা পণ্য পেতে এখনই অর্ডার করুন",
            subtitle = "প্রতিদিন সকালের বাছাইকৃত পণ্য • ক্যাশ অন ডেলিভারি",
            badgeText = "ফ্রি ডেলিভারি",
            imageKey = "hero_veggies",
            linkedProductId = "prod_tomato",
            accentColorKey = "emerald",
            active = true,
            sortOrder = 0L
        ),
        OfferBanner(
            id = "banner_tomato_carrot",
            title = "টাটকা টমেটো ও মিষ্টি গাজরে বিশেষ ছাড়",
            subtitle = "সালাদ ও রান্নার ফ্রেশ পণ্য সরাসরি পৌঁছে যাবে আপনার ঠিকানায়",
            badgeText = "আজকের অফার",
            imageKey = "veg_roots",
            linkedProductId = "prod_carrot",
            accentColorKey = "mango",
            active = true,
            sortOrder = 1L
        ),
        OfferBanner(
            id = "banner_leafy_morning",
            title = "সকালের ক্ষেতের তাজা শাক-সবজি",
            subtitle = "পালং শাক, লাল শাক ও ধনেপাতা এখন একদম সতেজ অবস্থায়",
            badgeText = "সতেজ কালেকশন",
            imageKey = "veg_leafy",
            linkedProductId = "prod_spinach",
            accentColorKey = "teal",
            active = true,
            sortOrder = 2L
        )
    )

    val categories = listOf(
        Category(id = "cat_roots", name = "আলু ও মূল", iconKey = "grass", sortOrder = 1L),
        Category(id = "cat_leafy", name = "শাক-সবজি", iconKey = "eco", sortOrder = 2L),
        Category(id = "cat_gourds", name = "লাউ ও লতা", iconKey = "spa", sortOrder = 3L),
        Category(id = "cat_daily", name = "মসলা ও সালাদ", iconKey = "local_florist", sortOrder = 4L)
    )

    val products = listOf(
        Product(
            id = "prod_potato",
            name = "দেশি লাল আলু",
            categoryId = "cat_roots",
            categoryName = "আলু ও মূল",
            pricePerBaseUnit = 55.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 500L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_roots",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_tomato",
            name = "টাটকা লাল টমেটো",
            categoryId = "cat_daily",
            categoryName = "মসলা ও সালাদ",
            pricePerBaseUnit = 80.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 250L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_roots",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_onion",
            name = "দেশি পেঁয়াজ",
            categoryId = "cat_daily",
            categoryName = "মসলা ও সালাদ",
            pricePerBaseUnit = 95.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 500L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_roots",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_carrot",
            name = "মিষ্টি গাজর",
            categoryId = "cat_roots",
            categoryName = "আলু ও মূল",
            pricePerBaseUnit = 70.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 250L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_roots",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_spinach",
            name = "তাজা পালং শাক",
            categoryId = "cat_leafy",
            categoryName = "শাক-সবজি",
            pricePerBaseUnit = 30.0,
            unitType = "bunch",
            unitLabel = "আঁটি",
            minQuantity = 1L,
            stepQuantity = 1L,
            minQuantityUnit = "bunch",
            imageKey = "veg_leafy",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_red_amaranth",
            name = "দেশি লাল শাক",
            categoryId = "cat_leafy",
            categoryName = "শাক-সবজি",
            pricePerBaseUnit = 25.0,
            unitType = "bunch",
            unitLabel = "আঁটি",
            minQuantity = 1L,
            stepQuantity = 1L,
            minQuantityUnit = "bunch",
            imageKey = "veg_leafy",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_coriander",
            name = "ফ্রেশ ধনেপাতা",
            categoryId = "cat_leafy",
            categoryName = "শাক-সবজি",
            pricePerBaseUnit = 120.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 100L,
            stepQuantity = 50L,
            minQuantityUnit = "gram",
            imageKey = "veg_leafy",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_bottle_gourd",
            name = "কচি লাউ",
            categoryId = "cat_gourds",
            categoryName = "লাউ ও লতা",
            pricePerBaseUnit = 55.0,
            unitType = "piece",
            unitLabel = "পিস",
            minQuantity = 1L,
            stepQuantity = 1L,
            minQuantityUnit = "piece",
            imageKey = "veg_gourds",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_bitter_gourd",
            name = "তাজা করলা",
            categoryId = "cat_gourds",
            categoryName = "লাউ ও লতা",
            pricePerBaseUnit = 80.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 250L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_gourds",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        ),
        Product(
            id = "prod_okra",
            name = "কচি ঢেঁড়স",
            categoryId = "cat_gourds",
            categoryName = "লাউ ও লতা",
            pricePerBaseUnit = 65.0,
            unitType = "kg",
            unitLabel = "কেজি",
            minQuantity = 250L,
            stepQuantity = 250L,
            minQuantityUnit = "gram",
            imageKey = "veg_gourds",
            description = "",
            descriptionEn = "",
            headline = "",
            headlineEn = "",
            showOnHome = true,
            inStock = true
        )
    )
}
