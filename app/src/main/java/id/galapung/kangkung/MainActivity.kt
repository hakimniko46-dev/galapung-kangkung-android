package id.galapung.kangkung

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Cream = Color(0xFFF4EBDD)
private val Brown = Color(0xFF594735)
private val DarkBrown = Color(0xFF35291F)
private val CardCream = Color(0xFFFFFCF6)

data class Participant(
    val id: Long, val name: String, val session: String,
    val lot: String, val ticket: String, val payment: String, val createdAt: String
)

class Db(context: Context) : SQLiteOpenHelper(context, "galapung.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE participants(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL, session TEXT NOT NULL,
            lot TEXT DEFAULT '', ticket TEXT DEFAULT '',
            payment TEXT DEFAULT '', created_at TEXT NOT NULL
        )""")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(name: String, session: String, lot: String, ticket: String, payment: String) {
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        writableDatabase.execSQL(
            "INSERT INTO participants(name,session,lot,ticket,payment,created_at) VALUES(?,?,?,?,?,?)",
            arrayOf(name, session, lot, ticket, payment, date)
        )
    }
    fun all(month: String = ""): List<Participant> {
        val result = mutableListOf<Participant>()
        val c = readableDatabase.rawQuery(
            "SELECT id,name,session,lot,ticket,payment,created_at FROM participants WHERE created_at LIKE ? ORDER BY id DESC",
            arrayOf(if (month.isBlank()) "%" else "$month%")
        )
        c.use {
            while (it.moveToNext()) result.add(Participant(
                it.getLong(0), it.getString(1), it.getString(2),
                it.getString(3) ?: "", it.getString(4) ?: "",
                it.getString(5) ?: "", it.getString(6)
            ))
        }
        return result
    }
    fun updatePayment(id: Long, payment: String) {
        writableDatabase.execSQL("UPDATE participants SET payment=? WHERE id=?", arrayOf(payment, id))
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Db(this)
        setContent { App(db) }
    }
}

@Composable
fun App(db: Db) {
    var role by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableStateOf("home") }
    var refresh by remember { mutableIntStateOf(0) }
    var month by remember { mutableStateOf(SimpleDateFormat("yyyy-MM", Locale.US).format(Date())) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Brown, onPrimary = Color.White, background = Cream, surface = CardCream
    )) {
        Surface(Modifier.fillMaxSize(), color = Cream) {
            if (role == null) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("GALAPUNG KANGKUNG", style = MaterialTheme.typography.headlineSmall,
                        color = DarkBrown, fontWeight = FontWeight.Bold)
                    Text("Pendataan Peserta Pemancingan", color = Brown)
                    Spacer(Modifier.height(24.dp))
                    Text("Masuk sebagai", fontWeight = FontWeight.SemiBold)
                    Button(onClick = { role = "Admin" }, modifier = Modifier.fillMaxWidth()) { Text("Admin") }
                    OutlinedButton(onClick = { role = "Pengelola" }, modifier = Modifier.fillMaxWidth()) { Text("Pengelola") }
                    Spacer(Modifier.height(8.dp))
                    Text("Catatan: prototipe awal belum memakai kata sandi atau sinkronisasi online.",
                        style = MaterialTheme.typography.bodySmall, color = Brown)
                }
            } else {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("GALAPUNG KANGKUNG", fontWeight = FontWeight.Bold,
                                color = DarkBrown, style = MaterialTheme.typography.titleLarge)
                            Text("Masuk: $role", color = Brown, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Keluar", color = Brown, modifier = Modifier.clickable { role = null })
                    }
                    Spacer(Modifier.height(18.dp))
                    when (page) {
                        "home" -> {
                            Text("Dashboard", style = MaterialTheme.typography.headlineSmall, color = DarkBrown)
                            Spacer(Modifier.height(12.dp))
                            BigButton("Input Peserta") { page = "input" }
                            BigButton("Daftar Hari Ini") { page = "list" }
                            BigButton("Riwayat Bulanan") { page = "history" }
                            BigButton("Rekap Pemasukan") { page = "report" }
                        }
                        "input" -> InputPage(
                            onBack = { page = "home" },
                            onSave = { n, s, l, t, p -> db.add(n, s, l, t, p); refresh++; page = "list" }
                        )
                        "list" -> {
                            Header("Daftar Peserta Hari Ini") { page = "home" }
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            val rows = remember(refresh) { db.all(today) }
                            ParticipantList(rows, onPayment = { id, p -> db.updatePayment(id, p); refresh++ })
                        }
                        "history" -> {
                            Header("Riwayat Bulanan") { page = "home" }
                            OutlinedTextField(month, { month = it }, label = { Text("Bulan (YYYY-MM)") },
                                modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Spacer(Modifier.height(8.dp))
                            ParticipantList(remember(refresh, month) { db.all(month) }, onPayment = { id, p -> db.updatePayment(id, p); refresh++ })
                        }
                        "report" -> {
                            Header("Rekap Pemasukan") { page = "home" }
                            OutlinedTextField(month, { month = it }, label = { Text("Bulan (YYYY-MM)") },
                                modifier = Modifier.fillMaxWidth(), singleLine = true)
                            val rows = remember(refresh, month) { db.all(month) }
                            val paid = rows.count { it.payment == "Lunas" }
                            val unpaid = rows.count { it.payment == "Belum Lunas" }
                            val income = rows.filter { it.payment == "Lunas" }.sumOf {
                                when (it.ticket) { "Reguler" -> 130000; "SS" -> 20000; "Komplit" -> 150000; else -> 0 }
                            }
                            Spacer(Modifier.height(12.dp))
                            SummaryCard("Peserta terdaftar", rows.size.toString())
                            SummaryCard("Sudah lunas", paid.toString())
                            SummaryCard("Belum lunas", unpaid.toString())
                            SummaryCard("Pemasukan tiket tercatat", "Rp ${"% ,d".format(Locale.US, income).replace(',', '.')}")
                            Text("Pemasukan hanya menghitung tiket yang terisi dan berstatus Lunas.",
                                color = Brown, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BigButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).height(52.dp),
        shape = RoundedCornerShape(12.dp)) { Text(label) }
}
@Composable
fun Header(title: String, back: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("‹  Kembali", color = Brown, modifier = Modifier.clickable { back() })
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = DarkBrown, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(12.dp))
}
@Composable
fun InputPage(onBack: () -> Unit, onSave: (String,String,String,String,String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var session by remember { mutableStateOf("Sesi 1 – Siang") }
    var lot by remember { mutableStateOf("") }
    var ticket by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Column {
        Header("Input Peserta", onBack)
        OutlinedTextField(name, { name = it; error = false }, label = { Text("Nama peserta *") },
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (error) Text("Nama wajib diisi.", color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Text("Sesi *", fontWeight = FontWeight.SemiBold)
        listOf("Sesi 1 – Siang").forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = session == item, onClick = { session = item })
                Text(item)
            }
        }
        OutlinedTextField(lot, { lot = it }, label = { Text("Nomor lapak (boleh kosong)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Text("Jenis tiket (boleh kosong)", fontWeight = FontWeight.SemiBold)
        listOf("Belum ditentukan", "Reguler", "SS", "Komplit").forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = (if (ticket.isBlank()) "Belum ditentukan" else ticket) == item,
                    onClick = { ticket = if (item == "Belum ditentukan") "" else item })
                Text(item)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Status pembayaran (boleh kosong)", fontWeight = FontWeight.SemiBold)
        listOf("Belum ditentukan", "Lunas", "Belum Lunas").forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = (if (payment.isBlank()) "Belum ditentukan" else payment) == item,
                    onClick = { payment = if (item == "Belum ditentukan") "" else item })
                Text(item)
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { if (name.isBlank()) error = true else onSave(name.trim(), session, lot.trim(), ticket, payment) },
            modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(12.dp)) {
            Text("SIMPAN PESERTA")
        }
    }
}
@Composable
fun ParticipantList(rows: List<Participant>, onPayment: (Long,String) -> Unit) {
    if (rows.isEmpty()) {
        Text("Belum ada data peserta untuk periode ini.", color = Brown)
    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(rows) { p ->
            Card(colors = CardDefaults.cardColors(containerColor = CardCream), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${p.name}  •  ${p.session}", fontWeight = FontWeight.Bold, color = DarkBrown)
                    Text("Lapak: ${p.lot.ifBlank { "Belum diisi" }}  |  Tiket: ${p.ticket.ifBlank { "Belum diisi" }}",
                        color = Brown)
                    Text("Tanggal: ${p.createdAt}", style = MaterialTheme.typography.bodySmall, color = Brown)
                    var expanded by remember { mutableStateOf(false) }
                    Text("Pembayaran: ${p.payment.ifBlank { "Belum ditentukan" }}  ·  Ubah",
                        color = Brown, modifier = Modifier.clickable { expanded = true })
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("", "Lunas", "Belum Lunas").forEach { value ->
                            DropdownMenuItem(text = { Text(if (value.isBlank()) "Kosongkan" else value) },
                                onClick = { onPayment(p.id, value); expanded = false })
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SummaryCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardCream)) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Brown)
            Text(value, color = DarkBrown, fontWeight = FontWeight.Bold)
        }
    }
}
