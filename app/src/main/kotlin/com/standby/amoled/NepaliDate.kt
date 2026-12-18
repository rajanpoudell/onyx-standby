package com.standby.amoled

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Immutable
data class BsMonthGrid(
    val year: Int,
    val month: Int,
    val todayDay: Int,
    val weeks: List<List<Int?>>
)

object NepaliDate {
    // Anchor: 2080-01-01 BS = 2023-04-14 AD
    private val anchorAd = LocalDate.of(2023, 4, 14)
    private val anchorBsYear = 2080

        private val bsMonthDays = mapOf(
        2080 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2081 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2082 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2083 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2084 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2085 to intArrayOf(31, 32, 31, 32, 30, 31, 30, 30, 29, 30, 30, 30),
        2086 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2087 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 30, 30, 30),
        2088 to intArrayOf(30, 31, 32, 32, 30, 31, 30, 30, 29, 30, 30, 30),
        2089 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2090 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2091 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 30, 29, 30, 30, 30),
        2092 to intArrayOf(30, 31, 32, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2093 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2094 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2095 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 30, 30, 30),
        2096 to intArrayOf(30, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2097 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2098 to intArrayOf(31, 31, 32, 31, 31, 31, 29, 30, 29, 30, 29, 31),
        2099 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 29, 30, 30, 30),
        2100 to intArrayOf(31, 32, 31, 32, 30, 31, 30, 29, 30, 29, 30, 30)
    )

    private val monthsNp = arrayOf(
        "बैशाख", "जेठ", "असार", "श्रावण", "भदौ", "आश्विन",
        "कार्तिक", "मंसिर", "पौष", "माघ", "फाल्गुन", "चैत्र"
    )

    private val monthsEn = arrayOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    val weekdayLabelsNp = listOf("आ", "सो", "मं", "बु", "बि", "शु", "श")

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

    fun buildBsMonthGrid(adDate: LocalDate = LocalDate.now()): BsMonthGrid? {
        val bs = fromAd(adDate) ?: return null
        val daysInMonth = bsMonthDays[bs.year]?.get(bs.month - 1) ?: return null

        // Offset BS day 1 back to its corresponding AD date to find weekday (Sun = 0 .. Sat = 6)
        val firstAdOfMonth = adDate.minusDays((bs.day - 1).toLong())
        val leadingBlanks = firstAdOfMonth.dayOfWeek.value % 7

        val cells = ArrayList<Int?>(leadingBlanks + daysInMonth + 6)
        repeat(leadingBlanks) { cells.add(null) }
        for (d in 1..daysInMonth) cells.add(d)
        while (cells.size % 7 != 0) cells.add(null)

        return BsMonthGrid(
            year = bs.year,
            month = bs.month,
            todayDay = bs.day,
            weeks = cells.chunked(7)
        )
    }

    fun formatHeader(bs: BsDate, devanagari: Boolean = true): String {
        val monthName = if (devanagari) monthsNp[bs.month - 1] else monthsEn[bs.month - 1]
        val yearStr = if (devanagari) toDevanagariDigits(bs.year.toString()) else bs.year.toString()
        return "$monthName $yearStr"
    }

    fun toDevanagariDigits(input: String): String =
        input.map { ch -> if (ch in '0'..'9') ('०' + (ch - '0')) else ch }.joinToString("")
}
