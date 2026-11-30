package ir.tala18.app

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object JalaliDate {
    // Displays local date/time in a readable format; date conversion can be added later.
    fun format(timestamp: Long): String =
        SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale("fa", "IR")).format(Date(timestamp))
}
