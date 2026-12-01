package com.example.util

/**
 * Auto-generates an English name from a product's Bengali name.
 *
 * Strategy: look up each Bengali word in a dictionary of real English
 * words first (আলু -> Potato, পেঁয়াজ -> Onion). Brand names and unknown
 * words fall back to Bengali -> Latin transliteration (সেনা -> Sena).
 * Quantity/unit words (কেজি, গ্রাম, প্যাকেট, ২ ...) are dropped, and any
 * trailing description after "," or "—" is ignored, so the result is a
 * clean product name. The generated value is only a suggestion: the admin
 * editor always leaves it editable.
 */
object EnglishNameGenerator {

    private val dictionary = mapOf(
        // Vegetables / সবজি
        "আলু" to "Potato",
        "পেঁয়াজ" to "Onion",
        "দেশি" to "Deshi",
        "পেঁপে" to "Papaya",
        "কাঁচা" to "Raw",
        "পাকা" to "Ripe",
        "টমেটো" to "Tomato",
        "বেগুন" to "Brinjal",
        "গোল" to "Round",
        "লম্বা" to "Long",
        "ফুলকপি" to "Cauliflower",
        "বাঁধাকপি" to "Cabbage",
        "গাজর" to "Carrot",
        "শসা" to "Cucumber",
        "খিরাই" to "Cucumber",
        "করলা" to "Bitter Gourd",
        "ঢেঁড়স" to "Okra",
        "ভেন্ডি" to "Okra",
        "লাউ" to "Bottle Gourd",
        "কুমড়া" to "Pumpkin",
        "মিষ্টি" to "Sweet",
        "পটল" to "Pointed Gourd",
        "ঝিঙে" to "Ridge Gourd",
        "চিচিঙ্গা" to "Snake Gourd",
        "কলা" to "Banana",
        "লেবু" to "Lemon",
        "কাগজি" to "Kagzi",
        "মরিচ" to "Chili",
        "কাঁচা মরিচ" to "Green Chili",
        "শুকনো" to "Dry",
        "ধনেপাতা" to "Coriander Leaves",
        "ধনিয়া" to "Coriander",
        "পুদিনা" to "Mint",
        "লাল" to "Red",
        "শাক" to "Spinach",
        "পালং" to "Spinach",
        "কলমি" to "Water Spinach",
        "ডাটা" to "Stem Amaranth",
        "মুলা" to "Radish",
        "শালগম" to "Turnip",
        "বিট" to "Beetroot",
        "বরবটি" to "Long Beans",
        "সিম" to "Hyacinth Beans",
        "মটরশুঁটি" to "Green Peas",
        "মটর" to "Peas",
        "ছোলা" to "Chickpeas",
        "লতি" to "Taro Stem",
        "কচু" to "Taro",
        "ওল" to "Yam",
        "সজনে" to "Drumstick",
        "ডাঁটা" to "Drumstick",
        "চালকুমড়া" to "Ash Gourd",
        "তরমুজ" to "Watermelon",
        "পেঁয়াজকলি" to "Onion Stalk",
        "আদা" to "Ginger",
        "রসুন" to "Garlic",
        "হলুদ" to "Turmeric",
        "জিরা" to "Cumin",
        "গরম" to "Garam",
        "মসলা" to "Spices",
        "তেজপাতা" to "Bay Leaf",
        "দারুচিনি" to "Cinnamon",
        "এলাচ" to "Cardamom",
        "লবঙ্গ" to "Clove",
        "গোলমরিচ" to "Black Pepper",
        "সরিষা" to "Mustard",
        "তিল" to "Sesame",
        "মেথি" to "Fenugreek",
        "কালোজিরা" to "Nigella Seeds",
        "পাঁচফোড়ন" to "Panch Phoron",
        // Lentils, rice, flour / ডাল, চাল, আটা
        "ডাল" to "Lentils",
        "মসুর" to "Red Lentils",
        "মুসরির" to "Red Lentils",
        "মুগ" to "Mung Lentils",
        "মাষকলাই" to "Urad Dal",
        "খেসারি" to "Grass Pea Dal",
        "চাল" to "Rice",
        "আটা" to "Flour",
        "ময়দা" to "Refined Flour",
        "সুজি" to "Semolina",
        "চিনি" to "Sugar",
        "লবণ" to "Salt",
        "তেল" to "Oil",
        "সয়াবিন" to "Soybean",
        "সরিষার" to "Mustard",
        "ঘি" to "Ghee",
        "দুধ" to "Milk",
        "ডিম" to "Egg",
        "মাছ" to "Fish",
        "শুটকি" to "Dried Fish",
        "চিংড়ি" to "Shrimp",
        "টেস্টিং" to "Testing",
        "সল্ট" to "Salt",
        // Grocery / মুদি
        "নুডলস" to "Noodles",
        "চা" to "Tea",
        "কফি" to "Coffee",
        "বিস্কুট" to "Biscuits",
        "সাবান" to "Soap",
        "শ্যাম্পু" to "Shampoo",
        "পাউডার" to "Powder",
        "ক্রিম" to "Cream",
        "লোশন" to "Lotion",
        "তেল" to "Oil",
        "পেস্ট" to "Paste",
        "ব্রাশ" to "Brush",
        "ডিটারজেন্ট" to "Detergent",
        "সরবত" to "Sherbet",
        "জুস" to "Juice",
        "মধু" to "Honey",
        "খেজুর" to "Dates",
        "বাদাম" to "Nuts",
        "কিসমিস" to "Raisins",
        "নারিকেল" to "Coconut",
        "সুপারি" to "Betel Nut",
        "পান" to "Betel Leaf",
        "গুঁড়া" to "Powder",
        "গুড়া" to "Powder",
        "গুঁড়ো" to "Powder",
        "প্যাকেট" to "Packet",
        "বোতল" to "Bottle",
        "টিন" to "Tin",
        "বক্স" to "Box",
        "জার" to "Jar",
        "ছোট" to "Small",
        "বড়" to "Big",
        "মাঝারি" to "Medium",
        "প্রিমিয়াম" to "Premium",
        "স্পেশাল" to "Special",
        "অরিজিনাল" to "Original",
        "ন্যাচারাল" to "Natural",
        "হারবাল" to "Herbal",
        "ফ্রেশ" to "Fresh",
        "সিজনিং" to "Seasoning",
        "সুপার" to "Super",
        "ম্যাজিক" to "Magic",
        "স্বাদ" to "Taste",
        "স্বাদে" to "Taste",
        "ধামাকা" to "Dhamaka"
    )

    private val dropWords = setOf(
        "কেজি", "কেজির", "গ্রাম", "গ্রামের", "মিলি", "লিটার", "লিটারের",
        "পিস", "পিসের", "ডজন", "আঁটি", "বান্ডিল", "প্যাক", "প্যাকের",
        "০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯",
        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9"
    )

    private val consonants = mapOf(
        'ক' to "k", 'খ' to "kh", 'গ' to "g", 'ঘ' to "gh", 'ঙ' to "ng",
        'চ' to "ch", 'ছ' to "chh", 'জ' to "j", 'ঝ' to "jh", 'ঞ' to "n",
        'ট' to "t", 'ঠ' to "th", 'ড' to "d", 'ঢ' to "dh", 'ণ' to "n",
        'ত' to "t", 'থ' to "th", 'দ' to "d", 'ধ' to "dh", 'ন' to "n",
        'প' to "p", 'ফ' to "ph", 'ব' to "b", 'ভ' to "bh", 'ম' to "m",
        'য' to "y", 'র' to "r", 'ল' to "l", 'শ' to "sh", 'ষ' to "sh",
        'স' to "s", 'হ' to "h",
        'ৎ' to "t"
    )

    private val vowels = mapOf(
        'অ' to "a", 'আ' to "a", 'ই' to "i", 'ঈ' to "i", 'উ' to "u",
        'ঊ' to "u", 'ঋ' to "ri", 'এ' to "e", 'ঐ' to "oi", 'ও' to "o",
        'ঔ' to "ou"
    )

    private val vowelSigns = mapOf(
        'া' to "a", 'ি' to "i", 'ী' to "i", 'ু' to "u", 'ূ' to "u",
        'ৃ' to "ri", 'ে' to "e", 'ৈ' to "oi", 'ো' to "o", 'ৌ' to "ou",
        'ৗ' to "ou"
    )

    /**
     * Transliterates one Bengali word into Latin letters (best effort).
     */
    fun transliterate(word: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < word.length) {
            val ch = word[i]
            when {
                vowels.containsKey(ch) -> out.append(vowels[ch])
                consonants.containsKey(ch) -> {
                    var base = consonants[ch]!!
                    // Look ahead: vowel sign, ya-phala, ra-phala, hasant, anusvara...
                    var j = i + 1
                    var suffix = ""
                    var dropInherentA = false
                    while (j < word.length) {
                        val next = word[j]
                        when {
                            next == '়' -> {
                                // Nukta: ড় -> r, ঢ় -> rh, য় -> y
                                // (base consonant + nukta is one sound).
                                when (ch) {
                                    'ড' -> base = "r"
                                    'ঢ' -> base = "rh"
                                    'য' -> base = "y"
                                }
                                dropInherentA = true; j++
                            }
                            next == '্' -> { dropInherentA = true; j++ }
                            vowelSigns.containsKey(next) -> { suffix += vowelSigns[next]!!; dropInherentA = true; j++ }
                            next == 'য' && j > 0 && word[j - 1] == '্' -> { suffix += "y"; j++ }
                            next == 'র' && j > 0 && word[j - 1] == '্' -> { suffix += "r"; j++ }
                            next == 'ং' -> { suffix += "ng"; j++ }
                            next == 'ঃ' -> { suffix += "h"; j++ }
                            next == 'ঁ' -> { suffix += "n"; j++ }
                            else -> break
                        }
                    }
                    out.append(base)
                    out.append(suffix)
                    if (!dropInherentA && !isVowelSignFollowing(word, j)) {
                        // Inherent 'a' is kept only mid-word; word-final
                        // consonants usually drop it in transliteration.
                        if (j < word.length) out.append("a")
                    }
                    i = j
                }
                ch == 'ং' -> out.append("ng")
                ch == 'ঃ' -> out.append("h")
                ch == 'ঁ' -> out.append("n")
                ch.isLetterOrDigit() -> out.append(ch)
                else -> Unit
            }
            i++
        }
        return out.toString()
    }

    private fun isVowelSignFollowing(word: String, index: Int): Boolean {
        if (index >= word.length) return false
        return vowelSigns.containsKey(word[index])
    }

    private fun titleCaseWord(word: String): String {
        if (word.isEmpty()) return word
        return word.replaceFirstChar { it.uppercaseChar() }
    }

    /**
     * Generates a clean English name for a Bengali product name.
     * Returns "" when nothing usable can be produced.
     */
    fun generateEnglishName(bengaliName: String): String {
        var core = bengaliName.trim()
        // Drop anything after a comma or em-dash: those are descriptions,
        // e.g. "টেস্টিং সল্ট, ডিমান্ড সুপার সিজনিং — মনোসোডিয়াম গ্লুটামেট".
        // (A plain hyphen is NOT a separator — names like "স্বাদ-এ" keep it.)
        core = core.substringBefore(",").substringBefore("—")
        // Drop parenthetical quantities like "(১ কেজি)" / "(250g)"
        core = core.replace(Regex("\\([^)]*\\)"), " ")
        val words = core.split(Regex("\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        val translated = words
            .filter { it !in dropWords && !it.all { c -> c.isDigit() || c in "০১২৩৪৫৬৭৮৯" } }
            .map { word ->
                val clean = word.trim('।', '.', ',', ';', ':')
                dictionary[clean] ?: dictionary.entries
                    .firstOrNull { clean.startsWith(it.key) && clean.length > it.key.length }
                    ?.let { (key, value) ->
                        val rest = clean.removePrefix(key)
                        val restText = if (rest.isBlank()) "" else " " + titleCaseWord(transliterate(rest))
                        value + restText
                    }
                    ?: titleCaseWord(transliterate(clean))
            }
            .filter { it.isNotBlank() }
        return translated.joinToString(" ").trim()
    }
}
