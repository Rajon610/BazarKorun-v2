package com.example.util

/**
 * ছাড়ের নিয়ম (পরিবর্তন #২১-গ — চূড়ান্ত নিয়ম, ২০২৬-১২-০১) — এক জায়গায়
 * হিসাব, যাতে কার্টে দেখানো ছাড় আর অর্ডার করার সময় কাটা ছাড় সবসময় একই হয়।
 *
 * নিয়ম:
 * - শুধু একক (সিঙ্গেল) অর্ডারের মোটের উপর ছাড়: প্রতি ৫০০ টাকায় ১০ টাকা।
 *   ছাড় = ১০ × floor(অর্ডারের মোট ÷ ৫০০): ৫০০→১০ টাকা, ১০০০→২০ টাকা,
 *   ১৫০০→৩০ টাকা, এভাবে।
 * - মোট/লাইফটাইম কেনাকাটার হিসাব নেই — আগের অর্ডার কিছু গোনা হয় না।
 * - রানিং অর্ডারে শুধু এই অর্ডারের হিসাবে নাজ দেখাবে: পরের ৫০০-এর
 *   মাইলফলক পর্যন্ত বাকি টাকা ও তখনকার ছাড়।
 * - ছাড়ের কথা কার্ট/চেকআউট ছাড়া আর কোথাও (প্রোফাইল/ব্যানার) লেখা থাকবে না।
 * - ছাড়ের হার/পরিমাণ এডমিন প্যানেল থেকে বদলানো যায় (#২১-ঘ) — সেটিংস
 *   StoreSettings.discountEnabled / discountBlockBdt / discountAmountBdt-তে
 *   থাকে; এখানে ডিফল্ট মান শুধু সেটিংস না থাকলে ব্যবহার হয়।
 */
object LoyaltyDiscount {
    /** ছাড় চালু কি না — ডিফল্ট চালু। */
    const val DEFAULT_ENABLED: Boolean = true

    /** ছাড়ের এক ধাপ (টাকা) — ডিফল্ট ৫০০। */
    const val DEFAULT_BLOCK_BDT: Long = 500L

    /** এক ধাপে ছাড়ের পরিমাণ (টাকা) — ডিফল্ট ১০। */
    const val DEFAULT_AMOUNT_BDT: Long = 10L

    /**
     * এই অর্ডারে প্রযোজ্য ছাড় (টাকা, পূর্ণসংখ্যায়)।
     * ছাড় বন্ধ থাকলে, বা ধাপ/পরিমাণ অবৈধ হলে ০।
     */
    fun discountForOrder(
        runningTotal: Double,
        enabled: Boolean = DEFAULT_ENABLED,
        blockBdt: Long = DEFAULT_BLOCK_BDT,
        amountBdt: Long = DEFAULT_AMOUNT_BDT
    ): Int {
        if (!enabled || blockBdt <= 0L || amountBdt <= 0L || runningTotal < blockBdt) return 0
        val blocks = (runningTotal / blockBdt.toDouble()).toInt()
        return (blocks * amountBdt).toInt()
    }

    /**
     * এই অর্ডারে পরের মাইলফলক পর্যন্ত বাকি টাকা ও তখনকার ছাড়।
     * যেমন মোট ৩৫০ হলে (১৫০, ১০) — আর ১৫০ টাকা নিলে ১০ টাকা ছাড়।
     * মোট ঠিক মাইলফলকে (যেমন ৫০০) থাকলে পরের মাইলফলক দেখাবে (৫০০, ২০)।
     * ছাড় বন্ধ থাকলে বা ধাপ/পরিমাণ অবৈধ হলে null।
     */
    fun nextMilestone(
        runningTotal: Double,
        enabled: Boolean = DEFAULT_ENABLED,
        blockBdt: Long = DEFAULT_BLOCK_BDT,
        amountBdt: Long = DEFAULT_AMOUNT_BDT
    ): Pair<Int, Int>? {
        if (!enabled || blockBdt <= 0L || amountBdt <= 0L) return null
        val safeTotal = runningTotal.coerceAtLeast(0.0)
        val blocks = (safeTotal / blockBdt.toDouble()).toInt()
        val nextBlocks = blocks + 1L
        val remaining = (nextBlocks * blockBdt - safeTotal).toInt().coerceAtLeast(1)
        val discountAtNext = (nextBlocks * amountBdt).toInt()
        return remaining to discountAtNext
    }

    /** ছাড়ের লেবেল — যেমন "ছাড় (প্রতি ৳৫০০-এ ৳১০)"। */
    fun discountLabel(blockBdt: Long = DEFAULT_BLOCK_BDT, amountBdt: Long = DEFAULT_AMOUNT_BDT): String =
        "ছাড় (প্রতি ৳$blockBdt-এ ৳$amountBdt)"
}
