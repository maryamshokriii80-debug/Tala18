package ir.tala18.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.room.Room
import ir.tala18.app.data.*
import ir.tala18.app.util.JalaliDate
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val Navy = Color(0xFF0B1424)
private val Panel = Color(0xFF142238)
private val Gold = Color(0xFFD8B45A)
private val Muted = Color(0xFF9EACC0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "tala18.db").build()
        setContent { TalaApp(db.goldDao()) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TalaApp(dao: GoldDao) {
    val records by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var price by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    val titles = listOf("داشبورد", "پیش‌بینی", "نمودارها", "تحلیل آماری", "آرشیو")

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, secondary = Gold, background = Navy, surface = Panel,
        onPrimary = Navy, onBackground = Color.White, onSurface = Color.White
    )) {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(
                containerColor = Navy,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("طلای ۱۸ عیار", color = Gold, fontWeight = FontWeight.Bold) },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Navy)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Panel) {
                        titles.forEachIndexed { index, title ->
                            NavigationBarItem(
                                selected = tab == index, onClick = { tab = index },
                                icon = { Icon(listOf(Icons.Default.Home, Icons.Default.AutoGraph, Icons.Default.ShowChart, Icons.Default.Analytics, Icons.Default.Archive)[index], null) },
                                label = { Text(title) }
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (tab == 0 || tab == 4) FloatingActionButton(onClick = { showAdd = true }, containerColor = Gold, contentColor = Navy) {
                        Icon(Icons.Default.Add, contentDescription = "ثبت قیمت")
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                    when (tab) {
                        0 -> {
                            Text("داشبورد قیمت", color = Muted)
                            Spacer(Modifier.height(12.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                    Text("آخرین قیمت ثبت‌شده هر گرم", color = Muted)
                                    Text(records.firstOrNull()?.priceToman?.let { "%,d تومان".format(it) } ?: "داده‌ای ثبت نشده", color = Gold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Text(records.firstOrNull()?.let { "ثبت ${it.dateIso} - ${it.time} | منبع: ${it.source}" } ?: "برای شروع، قیمت را دستی ثبت کنید.", color = Muted)
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("آخرین رکوردها", color = Color.White, fontWeight = FontWeight.Bold)
                            RecordList(records.take(5), dao)
                        }
                        1 -> InfoPanel("پیش‌بینی قیمت", "برای پیش‌بینی معتبر به تاریخچه کافی و مدل آزموده‌شده نیاز است. این نسخه فعلاً پیش‌بینی ساختگی نمایش نمی‌دهد.")
                        2 -> InfoPanel("نمودارها", "پس از ثبت داده‌های تاریخی، نمایش نمودار در نسخه بعدی فعال می‌شود. هیچ داده فرضی رسم نمی‌شود.")
                        3 -> {
                            val avg = if (records.isEmpty()) null else records.map { it.priceToman }.average().toLong()
                            InfoPanel("تحلیل آماری", "تعداد رکوردها: ${records.size}\nمیانگین قیمت ثبت‌شده: ${avg?.let { "%,d تومان".format(it) } ?: "—"}")
                        }
                        4 -> {
                            OutlinedTextField(search, { search = it }, label = { Text("جستجو بر اساس تاریخ میلادی یا شمسی") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            val filtered = records.filter { search.isBlank() || it.dateIso.contains(search) || JalaliDate.format(LocalDate.parse(it.dateIso)).contains(search) }
                            RecordList(filtered, dao)
                        }
                    }
                }
            }
            if (showAdd) {
                AlertDialog(
                    onDismissRequest = { showAdd = false },
                    title = { Text("ثبت قیمت طلای ۱۸ عیار") },
                    text = {
                        Column {
                            Text("قیمت هر گرم به تومان؛ فقط داده‌ای که خودتان وارد می‌کنید ذخیره می‌شود.", color = Muted)
                            OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("قیمت (تومان)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            OutlinedTextField(note, { note = it }, label = { Text("منبع / توضیحات") })
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val value = price.toLongOrNull()
                            if (value != null && value > 0) {
                                scope.launch {
                                    val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                                    val date = LocalDate.now().toString()
                                    val source = note.ifBlank { "ثبت دستی" }
                                    if (dao.duplicateCount(date, now, value) == 0)
                                        dao.insert(GoldRecord(dateIso = date, time = now, priceToman = value, source = source))
                                    showAdd = false; price = ""; note = ""
                                }
                            }
                        }) { Text("ذخیره") }
                    },
                    dismissButton = { TextButton(onClick = { showAdd = false }) { Text("انصراف") } }
                )
            }
        }
    }
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(title, color = Gold, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(body, color = Color.White)
        }
    }
}

@Composable
private fun RecordList(items: List<GoldRecord>, dao: GoldDao) {
    val scope = rememberCoroutineScope()
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = { it.id }) { record ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("%,d تومان".format(record.priceToman), color = Gold, fontWeight = FontWeight.Bold)
                        Text("${JalaliDate.format(LocalDate.parse(record.dateIso))} | ${record.time}", color = Muted)
                        Text("منبع: ${record.source}", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { scope.launch { dao.delete(record) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFE57373))
                    }
                }
            }
        }
    }
}
