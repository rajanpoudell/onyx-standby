package com.standby.amoled

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object NepaliDate {
    // 2080-01-01 BS = 2023-04-14 AD
    private val anchorAd = LocalDate.of(2023, 4, 14)
    private val anchorBsYear = 2080

    private val bsMonthDays = mapOf(
        2080 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2081 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 30, 29, 30, 29, 30),
        2082 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2083 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2084 to intArrayOf(31, 31, 32, 31, 32, 30, 30, 29, 30, 30, 29, 30),
        2085 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2086 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2087 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2088 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2089 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2090 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30)
    )

    private val monthsNp = arrayOf(
        "बैशाख", "जेठ", "असार", "श्रावण", "भदौ", "आश्विन",
        "कार्तिक", "मंसिर", "पौष", "माघ", "फाल्गुन", "चैत्र"
    )

    private val monthsEn = arrayOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    data class BsDate(val year: Int, val month: Int, val day: Int)

    fun fromAd(date: LocalDate = LocalDate.now()): BsDate? {
        var remaining = ChronoUnit.DAYS.between(anchorAd, date).toInt()
        if (remaining < 0) return null

        var year = anchorBsYear
        while (true) {
            val days = bsMonthDays[year] ?: return null
            val yearTotal = days.sum()
            if (remaining < yearTotal) {
                for (i in days.indices) {
                    if (remaining < days[i]) {
                        return BsDate(year = year, month = i + 1, day = remaining + 1)
                    }
                    remaining -= days[i]
                }
            }
            remaining -= yearTotal
            year++
        }
    }

    fun format(date: LocalDate = LocalDate.now(), devanagari: Boolean = true): String {
        val bs = fromAd(date) ?: return date.toString()
        val monthName = if (devanagari) monthsNp[bs.month - 1] else monthsEn[bs.month - 1]
        val dayStr = if (devanagari) toDevanagariDigits(bs.day.toString()) else bs.day.toString()
        val yearStr = if (devanagari) toDevanagariDigits(bs.year.toString()) else bs.year.toString()
        return "$dayStr $monthName $yearStr"
    }

    private fun toDevanagariDigits(input: String): String =
        input.map { ch -> if (ch in '0'..'9') ('०' + (ch - '0')) else ch }.joinToString("")
}
