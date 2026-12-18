package com.amiri.cockatielmanager

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF101316)
private val Panel = Color(0xFF1B2227)
private val Accent = Color(0xFFB6D7C2)
private val Muted = Color(0xFF9AA7AE)

data class Egg(val date: String, val note: String = "") {
    fun hatchRange(): String = try {
        val d = LocalDate.parse(date)
        val f = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.US)
        "${d.plusDays(18).format(f)} تا ${d.plusDays(21).format(f)}"
    } catch (_: Exception) { "برای محاسبه، تاریخ میلادی معتبر لازم است" }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CockatielApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CockatielApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("cockatiel_data", 0) }
    var eggs by remember {
        mutableStateOf(loadEggs(prefs.getString("eggs", null)))
    }
    var chicks by remember { mutableIntStateOf(prefs.getInt("chicks", 0)) }
    var showAdd by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    fun persist() {
        val arr = JSONArray()
        eggs.forEach { arr.put(JSONObject().put("date", it.date).put("note", it.note)) }
        prefs.edit().putString("eggs", arr.toString()).putInt("chicks", chicks).apply()
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, secondary = Accent, background = Bg,
            surface = Panel, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { date = ""; note = ""; showAdd = true },
                    containerColor = Accent, contentColor = Bg
                ) { Icon(Icons.Default.Add, contentDescription = "افزودن تخم") }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("COCKATIEL MANAGER", color = Accent, style = MaterialTheme.typography.labelLarge)
                    Text("دفتر پرنده‌های امیری", color = Color.White,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("نقره • کاکولی • خانواده", color = Muted)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("🥚", "تخم‌های ثبت‌شده", eggs.size.toString(), Modifier.weight(1f))
                        StatCard("🐣", "جوجه‌های متولدشده", chicks.toString(), Modifier.weight(1f))
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("پرونده والدین", color = Accent, fontWeight = FontWeight.Bold)
                            Text("نقره و کاکولی", color = Color.White, style = MaterialTheme.typography.titleLarge)
                            Text("اطلاعات تخم‌ها و جوجه‌ها را اینجا نگهداری کن.", color = Muted)
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("فهرست تخم‌ها", color = Color.White, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        Text("${eggs.size} عدد", color = Accent)
                    }
                }
                if (eggs.isEmpty()) {
                    item { Text("هنوز تخمی ثبت نشده است. با دکمه + اولین تخم را اضافه کن.", color = Muted) }
                } else {
                    itemsIndexed(eggs) { index, egg ->
                        Card(colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("تخم شماره ${index + 1}", color = Accent, fontWeight = FontWeight.Bold)
                                    Text("تاریخ ثبت: ${egg.date}", color = Color.White)
                                    Text("بازه تقریبی هچ: ${egg.hatchRange()}", color = Muted,
                                        style = MaterialTheme.typography.bodySmall)
                                    if (egg.note.isNotBlank()) Text("یادداشت: ${egg.note}", color = Muted)
                                }
                                IconButton(onClick = {
                                    eggs = eggs.toMutableList().also { it.removeAt(index) }
                                    persist()
                                }) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFE59A9A)) }
                            }
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ثبت تولد جوجه", color = Accent, fontWeight = FontWeight.Bold)
                            Text("هر بار که جوجه‌ای متولد شد، شمارنده را به‌روز کن.", color = Muted)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { if (chicks > 0) { chicks--; persist() } }) { Text("−") }
                                Text("$chicks", modifier = Modifier.padding(horizontal = 22.dp),
                                    style = MaterialTheme.typography.headlineSmall)
                                Button(onClick = { chicks++; persist() }) { Text("+ ثبت تولد") }
                            }
                        }
                    }
                }
                item {
                    Text("نکته: بازه ۱۸ تا ۲۱ روز فقط تخمین اولیه از تاریخ ثبت‌شده است؛ زمان واقعی به شروع خوابیدن منظم والدین روی تخم و شرایط نگهداری بستگی دارد. برای تاریخ دقیق‌تر، روز شروع خوابیدن مداوم را هم یادداشت کن.",
                        color = Muted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(70.dp))
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                containerColor = Panel,
                title = { Text("ثبت تخم جدید", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تاریخ را به میلادی وارد کن (مثلاً 2026-12-18).", color = Muted)
                        OutlinedTextField(value = date, onValueChange = { date = it },
                            label = { Text("تاریخ YYYY-MM-DD") }, singleLine = true)
                        OutlinedTextField(value = note, onValueChange = { note = it },
                            label = { Text("یادداشت (اختیاری)") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val valid = try { LocalDate.parse(date); true } catch (_: Exception) { false }
                        if (valid) {
                            eggs = eggs + Egg(date, note)
                            persist()
                            showAdd = false
                        }
                    }) { Text("ذخیره") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("انصراف") } }
            )
        }
    }
}

@Composable
fun StatCard(emoji: String, label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, style = MaterialTheme.typography.headlineSmall)
            Text(value, color = Color.White, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
            Text(label, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

fun loadEggs(raw: String?): List<Egg> {
    if (raw.isNullOrBlank()) {
        // Initial records supplied by the user; Jalali dates are preserved as labels.
        return listOf(Egg("۲۲ آذر ۱۴۰۵"), Egg("۲۴ آذر ۱۴۰۵"), Egg("۲۶ آذر ۱۴۰۵"))
    }
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Egg(o.optString("date"), o.optString("note"))
        }
    } catch (_: Exception) { emptyList() }
}
