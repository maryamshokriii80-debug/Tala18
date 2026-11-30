package ir.tala18.app.util

import java.time.LocalDate

// تبدیل تاریخ میلادی به شمسی؛ الگوریتم جلالی برای نمایش تاریخ آرشیو
object JalaliDate {
    fun format(date: LocalDate): String {
        val g = intArrayOf(date.year, date.monthValue, date.dayOfMonth)
        val gdm = intArrayOf(0,31, if (isLeap(g[0])) 29 else 28,31,30,31,30,31,31,30,31,30,31)
        var gy = g[0] - 1600
        var gm = g[1] - 1
        var gd = g[2] - 1
        var gDayNo = 365 * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
        for (i in 0 until gm) gDayNo += gdm[i + 1]
        gDayNo += gd
        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053
        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461
        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (jDayNo < 186) {
            jm = 1 + jDayNo / 31
            jd = 1 + jDayNo % 31
        } else {
            jm = 7 + (jDayNo - 186) / 30
            jd = 1 + (jDayNo - 186) % 30
        }
        return "%04d/%02d/%02d".format(jy, jm, jd)
    }

    private fun isLeap(y: Int) = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)
}
