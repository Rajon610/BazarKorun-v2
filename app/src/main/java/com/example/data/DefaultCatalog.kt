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
            title = "ফ্রেশ ও টাটকা সবজি পেতে এখনই অর্ডার করুন",
            subtitle = "প্রতিদিন সকালের বাছাইকৃত সবজি • ক্যাশ অন ডেলিভারি",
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
            subtitle = "সালাদ ও রান্নার ফ্রেশ সবজি সরাসরি পৌঁছে যাবে আপনার ঠিকানায়",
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
            description = "বগুড়ার বাছাইকৃত টাটকা দেশি লাল আলু। ভর্তা, ভাজি ও তরকারির জন্য সেরা স্বাদ।",
            benefits = "তাৎক্ষণিক শক্তি জোগায়, রক্তচাপ নিয়ন্ত্রণে সাহায্য করে এবং হজমশক্তি বাড়ায়।",
            nutrition = "প্রতি 100g: 77 kcal শক্তি, কার্বোহাইড্রেট 17g, ভিটামিন C ও পটাশিয়াম।",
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
            description = "বাগান থেকে সংগৃহীত রসালো ও পাকা লাল টমেটো। সালাদ ও তরকারিতে দারুণ স্বাদ আনে।",
            benefits = "ত্বক উজ্জ্বল রাখে, রোগ প্রতিরোধ ক্ষমতা বাড়ায় এবং হৃদযন্ত্র সুস্থ রাখে।",
            nutrition = "লাইকোপিন, ভিটামিন C, ভিটামিন K এবং ফোলেট সমৃদ্ধ।",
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
            description = "ঝাঁঝালো ও শুকনো বাছাইকৃত দেশি পেঁয়াজ। প্রতিদিনের রান্নার অপরিহার্য উপাদান।",
            benefits = "অ্যান্টিঅক্সিডেন্ট সমৃদ্ধ, রক্তে শর্করা নিয়ন্ত্রণে সহায়তা করে।",
            nutrition = "ভিটামিন B6, ভিটামিন C, কোয়ারসেটিন এবং ডায়েটারি ফাইবার।",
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
            description = "নরম, মিষ্টি ও কচকচে কমলা রঙের ফ্রেশ গাজর। সালাদ, জুস ও রান্নার জন্য উপযুক্ত।",
            benefits = "চোখের দৃষ্টিশক্তি ভালো রাখে এবং শরীরের রোগ প্রতিরোধ ক্ষমতা বাড়ায়।",
            nutrition = "বিটা-ক্যারোটিন, ভিটামিন A (100%+ দৈনিক চাহিদা), ফাইবার।",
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
            description = "সকালের ক্ষেত থেকে তোলা সম্পূর্ণ বিষমুক্ত ও সবুজ সতেজ পালং শাক।",
            benefits = "রক্তশূন্যতা দূর করে, হাড় মজবুত করে এবং কোষ্ঠকাঠিন্য কমায়।",
            nutrition = "আয়রন, ক্যালসিয়াম, ম্যাগনেসিয়াম, ভিটামিন A ও K।",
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
            description = "কচি ও টাটকা দেশি লাল শাক, যা অল্প সময়েই সুস্বাদু ভাজি তৈরি করে।",
            benefits = "রক্তে হিমোগ্লোবিন বাড়ায় এবং চুল ও ত্বকের স্বাস্থ্য রক্ষা করে।",
            nutrition = "আয়রন, ভিটামিন C, ক্যালসিয়াম ও অ্যান্টিঅক্সিডেন্ট।",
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
            description = "তীব্র সুগন্ধযুক্ত দেশি ধনেপাতা। ভর্তা, ডাল, মাছ ও মাংসে দারুণ ঘ্রাণ ছড়ায়।",
            benefits = "হজমশক্তি বৃদ্ধি করে, রক্তের কোলেস্টেরল কমাতে সাহায্য করে।",
            nutrition = "ভিটামিন A, C, K এবং প্রাকৃতিক এসেনশিয়াল অয়েল।",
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
            description = "একদম কচি, নরম ও মাঝারি সাইজের গাছের লাউ। ডাল বা চিংড়ি দিয়ে রান্নার জন্য অতুলনীয়।",
            benefits = "শরীর ঠান্ডা রাখে, ওজন কমাতে সাহায্য করে এবং পানিশূন্যতা দূর করে।",
            nutrition = "96% পানি, ভিটামিন C, জিঙ্ক এবং দ্রবণীয় ফাইবার।",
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
            description = "গাঢ় সবুজ ও কচি দেশি করলা। ভাজি ও চচ্চড়ির জন্য দারুণ।",
            benefits = "ডায়াবেটিস নিয়ন্ত্রণে অত্যন্ত কার্যকর এবং রক্ত পরিষ্কার রাখে।",
            nutrition = "ভিটামিন C, ফোলেট, পটাশিয়াম এবং চ্যারান্টিন।",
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
            description = "হাতে বাছাই করা নরম ও কচি ঢেঁড়স (ভেন্ডি)।",
            benefits = "হজমে সহায়ক, হৃদরোগের ঝুঁকি কমায় এবং গর্ভবতী মায়েদের জন্য উপকারী।",
            nutrition = "ফোলেট, ভিটামিন C, ভিটামিন K1 এবং প্রচুর ফাইবার।",
            inStock = true
        )
    )
}
