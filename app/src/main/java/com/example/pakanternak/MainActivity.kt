package com.example.pakanternak

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/* =====================
   DATASTORE SETUP
===================== */
private val Context.dataStore by preferencesDataStore(name = "jadwal_ayam")
private val JADWAL_KEY = stringPreferencesKey("jadwal_data")

/* =====================
   COLOR PALETTE
===================== */
val PremiumGreen = Color(0xFF1E3A2F)
val PremiumGold = Color(0xFFD4AF37)
val BackgroundCream = Color(0xFFF9F9F7)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1C19)
val TextSecondary = Color(0xFF6F7975)

/* =====================
   MODEL DATA
===================== */
@Serializable
data class JadwalHarianAyam(
    val id: Int,
    val hari: String,
    val perawatan: List<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                JadwalPerawatanAyamApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalPerawatanAyamApp() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var jadwalList by remember { mutableStateOf(listOf<JadwalHarianAyam>()) }

    /* ===== LOAD DATA (AMAN, TIDAK CRASH) ===== */
    LaunchedEffect(Unit) {
        val json = context.dataStore.data.first()[JADWAL_KEY]
        if (!json.isNullOrEmpty()) {
            try {
                jadwalList = Json.decodeFromString<List<JadwalHarianAyam>>(json)
            } catch (e: Exception) {
                jadwalList = emptyList()
            }
        }
    }

    val daftarHari = listOf(
        "Senin", "Selasa", "Rabu",
        "Kamis", "Jumat", "Sabtu", "Minggu"
    )
    val daftarPerawatan = listOf(
        "Pemberian Pakan",
        "Pemberian Vaksin",
        "Pemberian Vitamin"
    )

    var hariDipilih by remember { mutableStateOf("") }
    var perawatanDipilih by remember { mutableStateOf(setOf<String>()) }
    var expanded by remember { mutableStateOf(false) }

    fun simpanData(list: List<JadwalHarianAyam>) {
        scope.launch {
            context.dataStore.edit {
                it[JADWAL_KEY] = Json.encodeToString(list)
            }
        }
    }

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 24.dp, bottom = 16.dp)
            ) {
                Text(
                    text = "FARM TRACKER",
                    color = PremiumGold,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Jadwal Ayam Petarung",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PremiumGreen
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
        ) {

            /* ===== FORM INPUT ===== */
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {

                    // Dropdown Hari
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = hariDipilih,
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Pilih Hari") },
                            trailingIcon = {
                                Icon(
                                    if (expanded) Icons.Default.KeyboardArrowUp
                                    else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            daftarHari.forEach { hari ->
                                DropdownMenuItem(
                                    text = { Text(hari) },
                                    onClick = {
                                        hariDipilih = hari
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Checkbox Perawatan
                    daftarPerawatan.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    perawatanDipilih =
                                        if (item in perawatanDipilih)
                                            perawatanDipilih - item
                                        else perawatanDipilih + item
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = item in perawatanDipilih,
                                onCheckedChange = null
                            )
                            Text(item)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Button Simpan
                    Button(
                        onClick = {
                            if (hariDipilih.isNotBlank() && perawatanDipilih.isNotEmpty()) {
                                val baru = JadwalHarianAyam(
                                    id = jadwalList.size + 1,
                                    hari = hariDipilih,
                                    perawatan = perawatanDipilih.toList()
                                )
                                jadwalList = jadwalList + baru
                                simpanData(jadwalList)
                                hariDipilih = ""
                                perawatanDipilih = emptySet()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Jadwal")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            /* ===== LIST JADWAL ===== */
            LazyColumn {
                items(jadwalList) { jadwal ->
                    LuxuryJadwalCard(jadwal)
                }
            }
        }
    }
}

/* =====================
   CARD JADWAL
===================== */
@Composable
fun LuxuryJadwalCard(jadwal: JadwalHarianAyam) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = jadwal.hari,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            jadwal.perawatan.forEach {
                Text(
                    text = "• $it",
                    color = TextSecondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFinal() {
    JadwalPerawatanAyamApp()
}
