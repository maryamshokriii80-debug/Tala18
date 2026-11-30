package ir.tala18.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var dao: GoldDao
    private lateinit var list: LinearLayout
    private val money = NumberFormat.getNumberInstance(Locale("fa", "IR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dao = AppDatabase(this).dao()
        render()
    }

    private fun render() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(0xFFFFFBF2.toInt())
        }
        val title = TextView(this).apply {
            text = "طلا ۱۸ عیار"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(0xFF79551A.toInt())
        }
        page.addView(title, matchWrap())
        val subtitle = TextView(this).apply {
            text = "ثبت و آرشیو قیمت هر گرم طلا"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        page.addView(subtitle, matchWrap())

        val add = Button(this).apply {
            text = "ثبت قیمت جدید"
            setOnClickListener { showAddDialog() }
        }
        page.addView(add, matchWrap())

        page.addView(TextView(this).apply {
            text = "سوابق ثبت‌شده"
            textSize = 19f
            setTextColor(0xFF79551A.toInt())
            setPadding(0, 24, 0, 12)
        }, matchWrap())

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        page.addView(scroll, LinearWeight())
        setContentView(page)
        refreshList()
    }

    private fun showAddDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
        }
        val price = EditText(this).apply {
            hint = "قیمت هر گرم به تومان"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        val note = EditText(this).apply { hint = "توضیحات (اختیاری)" }
        box.addView(price, matchWrap())
        box.addView(note, matchWrap())
        AlertDialog.Builder(this)
            .setTitle("ثبت قیمت طلا")
            .setView(box)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره") { _, _ ->
                val value = price.text.toString().trim().toLongOrNull()
                if (value == null || value <= 0) {
                    AlertDialog.Builder(this).setMessage("لطفاً قیمت معتبر وارد کنید.")
                        .setPositiveButton("باشه", null).show()
                } else {
                    dao.insert(value, note.text.toString())
                    refreshList()
                }
            }.show()
    }

    private fun refreshList() {
        list.removeAllViews()
        val records = dao.all()
        if (records.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "هنوز قیمتی ثبت نشده است."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, 24, 0, 24)
            }, matchWrap())
        }
        records.forEach { record ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 14, 18, 14)
                setBackgroundColor(0xFFFFFFFF.toInt())
                layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
            }
            card.addView(TextView(this).apply {
                text = "هر گرم: ${money.format(record.price)} تومان"
                textSize = 18f
                setTextColor(0xFF5C4318.toInt())
            }, matchWrap())
            card.addView(TextView(this).apply {
                text = JalaliDate.format(record.createdAt) +
                    if (record.note.isBlank()) "" else "\n${record.note}"
                textSize = 13f
                setPadding(0, 6, 0, 4)
            }, matchWrap())
            card.addView(Button(this).apply {
                text = "حذف"
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setMessage("این سابقه حذف شود؟")
                        .setNegativeButton("انصراف", null)
                        .setPositiveButton("حذف") { _, _ ->
                            dao.delete(record.id)
                            refreshList()
                        }.show()
                }
            }, matchWrap())
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 14 }
            list.addView(card, params)
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun LinearWeight() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
    )
}
