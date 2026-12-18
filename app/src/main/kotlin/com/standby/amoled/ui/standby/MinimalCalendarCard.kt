package com.standby.amoled.ui.standby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.standby.amoled.i18n.LocalStrings
import com.standby.amoled.ui.theme.AmoledBlack
import dev.shivathapaa.nepalidatepickerkmp.data.NepaliDateConverter
import dev.shivathapaa.nepalidatepickerkmp.data.SimpleDate
import java.time.LocalDate
import java.time.LocalDateTime

@Immutable
data class CalendarMonthGrid(
    val weeks: List<List<Int?>>
)

private val nepaliMonthsNp = arrayOf(
    "बैशाख", "जेठ", "असार", "श्रावण", "भदौ", "आश्विन",
    "कार्तिक", "मंसिर", "पौष", "माघ", "फाल्गुन", "चैत्र"
)

private val nepaliWeekdaysNp = listOf("आ", "सो", "मं", "बु", "बि", "शु", "श")

private fun toDevanagariDigits(input: String): String =
    input.map { ch -> if (ch in '0'..'9') ('०' + (ch - '0')) else ch }.joinToString("")

private fun buildBsGrid(todayAd: LocalDate): Pair<String, Pair<Int, List<List<Int?>>>> {
    val bsToday = NepaliDateConverter.convertEnglishToNepali(
        englishYear = todayAd.year,
        englishMonth = todayAd.monthValue,
        englishDay = todayAd.dayOfMonth
    )
    val daysInMonth = NepaliDateConverter.getTotalDaysInNepaliMonth(
        year = bsToday.year,
        month = bsToday.month
    )
    // Find weekday of BS day 1 using the Gregorian offset (Sunday = 0 .. Saturday = 6)
    val firstDayAd = todayAd.minusDays((bsToday.dayOfMonth - 1).toLong())
    val leadingBlanks = firstDayAd.dayOfWeek.value % 7

    val cells = ArrayList<Int?>(leadingBlanks + daysInMonth + 6)
    repeat(leadingBlanks) { cells.add(null) }
    for (d in 1..daysInMonth) cells.add(d)
    while (cells.size % 7 != 0) cells.add(null)

    val monthName = nepaliMonthsNp.getOrElse(bsToday.month - 1) { "" }
    val header = "$monthName ${toDevanagariDigits(bsToday.year.toString())}"

    return header to (bsToday.dayOfMonth to cells.chunked(7))
}

@Composable
fun MinimalCalendarCard(
    clockState: State<LocalDateTime>,
    palette: StandByPalette,
    isAodDimmed: Boolean,
    hasMediaPermission: Boolean,
    onRequestPermission: () -> Unit,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var cachedDate by remember { mutableStateOf(clockState.value.toLocalDate()) }
    val today = if (isActive) {
        clockState.value.toLocalDate().also { cachedDate = it }
    } else {
        cachedDate
    }

    val (monthHeader, dayAndWeeks) = remember(today.year, today.monthValue, today.dayOfMonth) {
        buildBsGrid(today)
    }
    val todayBsDay = dayAndWeeks.first
    val weeks = dayAndWeeks.second

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = if (isAodDimmed) AmoledBlack else palette.cardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (isAodDimmed) palette.cardBorder.copy(alpha = 0.55f) else palette.cardBorder
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
            val showPermissionHint = !hasMediaPermission && !isAodDimmed
            val rowCount = weeks.size.coerceAtLeast(5)

            val reservedHeightDp = if (showPermissionHint) 68f else 50f
            val availableGridHeightDp = (maxHeight.value - reservedHeightDp).coerceAtLeast(96f)
            val cellSizeDp = minOf(
                availableGridHeightDp / rowCount,
                (maxWidth.value / 7f)
            ).coerceIn(18f, 34f)

            val headerSp = (12.5f / fontScale.coerceAtMost(1.25f)).coerceIn(10f, 13f)
            val weekdaySp = (10.5f / fontScale.coerceAtMost(1.25f)).coerceIn(8.5f, 11f)
            val daySp = ((cellSizeDp * 0.48f) / fontScale.coerceAtMost(1.25f)).coerceIn(9.5f, 13.5f)
            val badgeSizeDp = (cellSizeDp * 0.88f).coerceIn(18f, 28f)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthHeader,
                        color = palette.accent,
                        fontSize = headerSp.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = if (isAodDimmed) 0.45f else 0.85f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    nepaliWeekdaysNp.forEach { label ->
                        Text(
                            text = label,
                            color = palette.secondaryText.copy(alpha = 0.72f),
                            fontSize = weekdaySp.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            week.forEach { day ->
                                val isToday = day == todayBsDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .size(cellSizeDp.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day != null) {
                                        val todayBg = when {
                                            !isToday -> Color.Transparent
                                            isAodDimmed -> palette.accent.copy(alpha = 0.22f)
                                            else -> palette.accent
                                        }
                                        val dayColor = when {
                                            isToday && isAodDimmed -> palette.accent
                                            isToday -> AmoledBlack
                                            else -> palette.primaryText.copy(
                                                alpha = if (isAodDimmed) 0.65f else 0.86f
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(badgeSizeDp.dp)
                                                .clip(CircleShape)
                                                .background(todayBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = toDevanagariDigits(day.toString()),
                                                color = dayColor,
                                                fontSize = daySp.sp,
                                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showPermissionHint) {
                    Text(
                        text = strings.calendarEnableMusicLink,
                        color = palette.secondaryText.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onRequestPermission)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
