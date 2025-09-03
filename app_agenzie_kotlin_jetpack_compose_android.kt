// ===============================
// PROGETTO ANDROID: ISTRUZIONI RAPIDE
// ===============================
// 1) Crea un nuovo progetto Android Studio (Minimum SDK: Android 8.0 Oreo o superiore)
//    Template: Empty Activity, Linguaggio: Kotlin.
// 2) Sostituisci il contenuto di settings.gradle, build.gradle (Project), build.gradle (Module)
//    e AndroidManifest.xml con gli snippet qui sotto.
// 3) Crea un file MainActivity.kt e incolla l'intero blocco Kotlin sottostante.
// 4) Esegui l'app.
//
// Nota: L'app usa Jetpack Compose Material 3, ViewModel e salva il PDF
// in una cartella interna dell'app (nessun permesso richiesto). Il percorso viene mostrato a video.
//
// ===============================
// settings.gradle.kts
// ===============================
//
// pluginManagement {
//     repositories {
//         google()
//         mavenCentral()
//         gradlePluginPortal()
//     }
// }
// dependencyResolutionManagement {
//     repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
//     repositories {
//         google()
//         mavenCentral()
//     }
// }
// rootProject.name = "AppAgenzie"
// include(":app")
//
// ===============================
// build.gradle.kts (Project)
// ===============================
//
// plugins {
//     id("com.android.application") version "8.5.2" apply false
//     id("org.jetbrains.kotlin.android") version "1.9.24" apply false
// }
//
// ===============================
// app/build.gradle.kts (Module)
// ===============================
//
// plugins {
//     id("com.android.application")
//     id("org.jetbrains.kotlin.android")
// }
//
// android {
//     namespace = "com.example.appagenzie"
//     compileSdk = 34
//
//     defaultConfig {
//         applicationId = "com.example.appagenzie"
//         minSdk = 26
//         targetSdk = 34
//         versionCode = 1
//         versionName = "1.0"
//     }
//
//     buildTypes {
//         release {
//             isMinifyEnabled = false
//             proguardFiles(
//                 getDefaultProguardFile("proguard-android-optimize.txt"),
//                 "proguard-rules.pro"
//             )
//         }
//     }
//     compileOptions {
//         sourceCompatibility = JavaVersion.VERSION_17
//         targetCompatibility = JavaVersion.VERSION_17
//     }
//     kotlinOptions {
//         jvmTarget = "17"
//     }
//     buildFeatures {
//         compose = true
//     }
//     composeOptions {
//         kotlinCompilerExtensionVersion = "1.5.14"
//     }
//     packaging {
//         resources {
//             excludes += "/META-INF/{AL2.0,LGPL2.1}"
//         }
//     }
// }
//
// dependencies {
//     val composeBom = platform("androidx.compose:compose-bom:2024.08.00")
//     implementation(composeBom)
//     androidTestImplementation(composeBom)
//
//     implementation("androidx.core:core-ktx:1.13.1")
//     implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
//     implementation("androidx.activity:activity-compose:1.9.2")
//     implementation("androidx.compose.ui:ui")
//     implementation("androidx.compose.ui:ui-tooling-preview")
//     implementation("androidx.compose.material3:material3:1.3.0")
//     implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
//     implementation("androidx.navigation:navigation-compose:2.7.7")
//     implementation("androidx.datastore:datastore-preferences:1.1.1") // opzionale se si vuole persistenza futura
//
//     debugImplementation("androidx.compose.ui:ui-tooling")
//     debugImplementation("androidx.compose.ui:ui-test-manifest")
//
//     testImplementation("junit:junit:4.13.2")
//     androidTestImplementation("androidx.test.ext:junit:1.2.1")
//     androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
//     androidTestImplementation("androidx.compose.ui:ui-test-junit4")
// }
//
// ===============================
// AndroidManifest.xml (in app/src/main/AndroidManifest.xml)
// ===============================
//
// <?xml version="1.0" encoding="utf-8"?>
// <manifest xmlns:android="http://schemas.android.com/apk/res/android">
//     <application
//         android:allowBackup="true"
//         android:icon="@mipmap/ic_launcher"
//         android:label="App Agenzie"
//         android:roundIcon="@mipmap/ic_launcher_round"
//         android:supportsRtl="true"
//         android:theme="@style/Theme.Material3.DayNight.NoActionBar">
//         <activity
//             android:name=".MainActivity"
//             android:exported="true">
//             <intent-filter>
//                 <action android:name="android.intent.action.MAIN" />
//                 <category android:name="android.intent.category.LAUNCHER" />
//             </intent-filter>
//         </activity>
//     </application>
// </manifest>
//
// ===============================
// MainActivity.kt (UNICO FILE KOTLIN)
// ===============================
package com.example.appagenzie

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.File
import java.io.FileOutputStream
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*

// ---------------- Models ----------------
data class Agenzia(
    val id: UUID = UUID.randomUUID(),
    var nome: String,
    var pagaOraria: Double = 0.0,
    var rimborsoKm: Double = 0.0
)

data class Attivita(
    val id: UUID = UUID.randomUUID(),
    val agenziaId: UUID,
    var data: LocalDate,
    var oraInizio: LocalTime,
    var oraFine: LocalTime,
    var luogo: String,
    var km: Double,
    var note: String
)

// --------------- ViewModel (in-memory) ---------------
class AgenzieViewModel : ViewModel() {
    var agenzie by mutableStateOf(listOf<Agenzia>())
        private set
    var attivita by mutableStateOf(listOf<Attivita>())
        private set

    fun creaAgenzia(nome: String, paga: Double, rimborso: Double) {
        agenzie = agenzie + Agenzia(nome = nome, pagaOraria = paga, rimborsoKm = rimborso)
    }

    fun modificaAgenzia(id: UUID, nome: String, paga: Double, rimborso: Double) {
        agenzie = agenzie.map { if (it.id == id) it.copy(nome = nome, pagaOraria = paga, rimborsoKm = rimborso) else it }
    }

    fun eliminaAgenzia(id: UUID) {
        agenzie = agenzie.filterNot { it.id == id }
        attivita = attivita.filterNot { it.agenziaId == id }
    }

    fun inserisciAttivita(a: Attivita) { attivita = attivita + a }

    fun modificaAttivita(a: Attivita) {
        attivita = attivita.map { if (it.id == a.id) a else it }
    }

    fun eliminaAttivita(id: UUID) { attivita = attivita.filterNot { it.id == id } }

    fun attivitaPerAgenzia(agenziaId: UUID): List<Attivita> = attivita.filter { it.agenziaId == agenziaId }
}

// --------------- UI ----------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { AppRoot() } }
    }
}

@Composable
fun AppRoot(vm: AgenzieViewModel = viewModel()) {
    var agenziaSelezionataId by remember { mutableStateOf<UUID?>(null) }
    var showCrea by remember { mutableStateOf(false) }
    var showModifica by remember { mutableStateOf(false) }
    var showElimina by remember { mutableStateOf(false) }
    var showTariffe by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Gestione Agenzie") })
    }) { padding ->
        Column(Modifier.padding(padding).padding(12.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showCrea = true }) { Text("Crea Agenzia") }
                Button(onClick = { showModifica = true }, enabled = agenziaSelezionataId != null) { Text("Modifica Agenzia") }
                Button(onClick = { showElimina = true }, enabled = agenziaSelezionataId != null) { Text("Elimina Agenzia") }
                Button(onClick = { showTariffe = true }, enabled = agenziaSelezionataId != null) { Text("Imposta Tariffe") }
            }

            Spacer(Modifier.height(8.dp))

            // Selezione agenzia
            AgenziaDropdown(
                agenzie = vm.agenzie,
                selectedId = agenziaSelezionataId,
                onSelect = { agenziaSelezionataId = it }
            )

            Spacer(Modifier.height(12.dp))

            agenziaSelezionataId?.let { id ->
                Divider()
                Spacer(Modifier.height(8.dp))
                SezioneAttivita(vm = vm, agenziaId = id)
            }

            if (showCrea) DialogAgenzia(title = "Crea nuova agenzia", onDismiss = { showCrea = false }) { nome, paga, rimborso ->
                vm.creaAgenzia(nome, paga, rimborso)
                showCrea = false
            }
            if (showModifica && agenziaSelezionataId != null) {
                val ag = vm.agenzie.firstOrNull { it.id == agenziaSelezionataId }
                if (ag != null) DialogAgenzia(title = "Modifica agenzia", iniziale = ag, onDismiss = { showModifica = false }) { nome, paga, rimborso ->
                    vm.modificaAgenzia(ag.id, nome, paga, rimborso)
                    showModifica = false
                }
            }
            if (showElimina && agenziaSelezionataId != null) {
                AlertDialog(
                    onDismissRequest = { showElimina = false },
                    title = { Text("Eliminare agenzia?") },
                    text = { Text("L'agenzia e le sue attività saranno rimosse.") },
                    confirmButton = {
                        TextButton(onClick = {
                            vm.eliminaAgenzia(agenziaSelezionataId!!)
                            agenziaSelezionataId = null
                            showElimina = false
                        }) { Text("Elimina") }
                    },
                    dismissButton = { TextButton(onClick = { showElimina = false }) { Text("Annulla") } }
                )
            }
            if (showTariffe && agenziaSelezionataId != null) {
                val ag = vm.agenzie.firstOrNull { it.id == agenziaSelezionataId }
                if (ag != null) DialogTariffe(ag, onDismiss = { showTariffe = false }) { paga, rimborso ->
                    vm.modificaAgenzia(ag.id, ag.nome, paga, rimborso)
                    showTariffe = false
                }
            }
        }
    }
}

@Composable
fun AgenziaDropdown(agenzie: List<Agenzia>, selectedId: UUID?, onSelect: (UUID?) -> Unit) {
    var espanso by remember { mutableStateOf(false) }
    val selected = agenzie.firstOrNull { it.id == selectedId }

    ExposedDropdownMenuBox(expanded = espanso, onExpandedChange = { espanso = !espanso }) {
        OutlinedTextField(
            readOnly = true,
            value = selected?.nome ?: "Seleziona/Inserisci agenzia",
            onValueChange = {},
            label = { Text("Agenzia") },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = espanso, onDismissRequest = { espanso = false }) {
            agenzie.forEach { a ->
                DropdownMenuItem(text = { Text(a.nome) }, onClick = { onSelect(a.id); espanso = false })
            }
        }
    }
}

@Composable
fun DialogAgenzia(
    title: String,
    iniziale: Agenzia? = null,
    onDismiss: () -> Unit,
    onConferma: (String, Double, Double) -> Unit
) {
    var nome by remember { mutableStateOf(iniziale?.nome ?: "") }
    var paga by remember { mutableStateOf(iniziale?.pagaOraria?.toString() ?: "0") }
    var rimborso by remember { mutableStateOf(iniziale?.rimborsoKm?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") })
                OutlinedTextField(value = paga, onValueChange = { paga = it }, label = { Text("Paga oraria (€)") })
                OutlinedTextField(value = rimborso, onValueChange = { rimborso = it }, label = { Text("Rimborso €/km") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val p = paga.toDoubleOrNull() ?: 0.0
                val r = rimborso.toDoubleOrNull() ?: 0.0
                onConferma(nome.ifBlank { "Senza nome" }, p, r)
            }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

@Composable
fun DialogTariffe(ag: Agenzia, onDismiss: () -> Unit, onSalva: (Double, Double) -> Unit) {
    var paga by remember { mutableStateOf(ag.pagaOraria.toString()) }
    var rimborso by remember { mutableStateOf(ag.rimborsoKm.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Imposta tariffe — ${ag.nome}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = paga, onValueChange = { paga = it }, label = { Text("Paga oraria (€)") })
                OutlinedTextField(value = rimborso, onValueChange = { rimborso = it }, label = { Text("Rimborso €/km") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSalva(paga.toDoubleOrNull() ?: 0.0, rimborso.toDoubleOrNull() ?: 0.0) }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

// ---------- Sezione Attività ----------
@Composable
fun SezioneAttivita(vm: AgenzieViewModel, agenziaId: UUID) {
    val context = LocalContext.current

    // campi attività
    var giorno by remember { mutableStateOf(LocalDate.now()) }
    var oraInizio by remember { mutableStateOf(LocalTime.of(9, 0)) }
    var oraFine by remember { mutableStateOf(LocalTime.of(17, 0)) }
    var luogo by remember { mutableStateOf("") }
    var km by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }

    Text("Attività", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Spacer(Modifier.height(6.dp))

    // Righe con elenchi a discesa
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownData(label = "Giorno", value = giorno) { giorno = it }
        DropdownOra(label = "Inizio", value = oraInizio) { oraInizio = it }
        DropdownOra(label = "Fine", value = oraFine) { oraFine = it }
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = luogo, onValueChange = { luogo = it }, label = { Text("Luogo") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = km, onValueChange = { km = it }, label = { Text("Km") }, modifier = Modifier.width(120.dp))
    }
    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        val k = km.replace(",", ".").toDoubleOrNull() ?: 0.0
        vm.inserisciAttivita(
            Attivita(
                agenziaId = agenziaId,
                data = giorno,
                oraInizio = oraInizio,
                oraFine = oraFine,
                luogo = luogo,
                km = k,
                note = note
            )
        )
        luogo = ""; km = "0"; note = "" // reset campi principali
    }) { Text("Inserisci") }

    Spacer(Modifier.height(16.dp))
    Divider()
    Spacer(Modifier.height(8.dp))

    // Vista attività + filtro
    SezioneListaAttivita(vm, agenziaId, context)
}

@Composable
fun DropdownData(label: String, value: LocalDate, onChange: (LocalDate) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownGenerico(
            label = "$label (G)",
            options = (1..31).map { it.toString().padStart(2, '0') },
            selected = value.dayOfMonth.toString().padStart(2, '0'),
            onSelect = { d -> onChange(value.withDayOfMonth(d.toInt())) },
            width = 90
        )
        DropdownGenerico(
            label = "$label (M)",
            options = (1..12).map { it.toString().padStart(2, '0') },
            selected = value.monthValue.toString().padStart(2, '0'),
            onSelect = { m -> onChange(value.withMonth(m.toInt())) },
            width = 100
        )
        val currentYear = LocalDate.now().year
        val years = (currentYear - 5..currentYear + 5).map { it.toString() }
        DropdownGenerico(
            label = "$label (A)",
            options = years,
            selected = value.year.toString(),
            onSelect = { y -> onChange(value.withYear(y.toInt())) },
            width = 110
        )
    }
}

@Composable
fun DropdownOra(label: String, value: LocalTime, onChange: (LocalTime) -> Unit) {
    val ore = (0..23).map { it.toString().padStart(2, '0') }
    val min = (0..55 step 5).map { it.toString().padStart(2, '0') }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownGenerico(label = "$label (h)", options = ore, selected = value.hour.toString().padStart(2, '0'), onSelect = { h -> onChange(value.withHour(h.toInt())) }, width = 100)
        DropdownGenerico(label = "$label (m)", options = min, selected = value.minute.toString().padStart(2, '0'), onSelect = { m -> onChange(value.withMinute(m.toInt())) }, width = 100)
    }
}

@Composable
fun DropdownGenerico(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit, width: Int) {
    var espanso by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = espanso, onExpandedChange = { espanso = !espanso }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.menuAnchor().width(width.dp)
        )
        ExposedDropdownMenu(expanded = espanso, onDismissRequest = { espanso = false }) {
            options.forEach { opt -> DropdownMenuItem(text = { Text(opt) }, onClick = { onSelect(opt); espanso = false }) }
        }
    }
}

@Composable
fun SezioneListaAttivita(vm: AgenzieViewModel, agenziaId: UUID, context: Context) {
    val ag = vm.agenzie.firstOrNull { it.id == agenziaId }
    val tutte = vm.attivitaPerAgenzia(agenziaId).sortedBy { it.data }

    // Filtri
    var dal by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var al by remember { mutableStateOf(LocalDate.now()) }

    Text("Visualizzazione attività", fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownData("Dal", dal) { dal = it }
        DropdownData("Al", al) { al = it }
    }
    Spacer(Modifier.height(8.dp))

    var filtroApplicato by remember { mutableStateOf(false) }
    val filtrate = remember(tutte, dal, al, filtroApplicato) {
        if (!filtroApplicato) tutte else tutte.filter { it.data in dal..al }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { filtroApplicato = true }) { Text("Applica filtro") }
        OutlinedButton(onClick = { filtroApplicato = false }) { Text("Cancella filtro") }
        Spacer(Modifier.weight(1f))
        Button(onClick = {
            val path = esportaPdf(context, ag, filtrate)
            // Snackbar semplice: in assenza, mostriamo un dialogo.
            mostraDialogoInfo = true
            ultimoPercorsoPdf = path
        }) { Text("Esporta PDF") }
    }

    Spacer(Modifier.height(8.dp))

    // Lista attività
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f, fill = false)) {
        items(filtrate, key = { it.id }) { item ->
            Card { CardAttivita(item,
                onModifica = { vm.modificaAttivita(it) },
                onElimina = { vm.eliminaAttivita(item.id) }
            ) }
        }
    }

    // Totali
    val totMin = filtrate.sumOf { Duration.between(it.oraInizio, it.oraFine).toMinutes().coerceAtLeast(0) }
    val ore = totMin / 60
    val min = totMin % 60
    val totKm = filtrate.sumOf { it.km }

    val paga = ag?.pagaOraria ?: 0.0
    val rimborso = ag?.rimborsoKm ?: 0.0
    val totaleCompenso = paga * (totMin / 60.0) + rimborso * totKm

    Spacer(Modifier.height(12.dp))
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Totali periodo", fontWeight = FontWeight.Bold)
            Text("Ore lavorate: ${ore}h ${min}m")
            Text("Km totali: ${"%.2f".format(totKm)} km")
            Text("Compenso stimato: € ${"%.2f".format(totaleCompenso)}")
        }
    }

    // Dialogo percorso PDF
    if (mostraDialogoInfo) AlertDialog(
        onDismissRequest = { mostraDialogoInfo = false },
        title = { Text("PDF esportato") },
        text = { Text(ultimoPercorsoPdf) },
        confirmButton = { TextButton(onClick = { mostraDialogoInfo = false }) { Text("OK") } }
    )
}

// Stato per mostrare info PDF (semplice gestione a livello file)
private var mostraDialogoInfo by mutableStateOf(false)
private var ultimoPercorsoPdf by mutableStateOf("")

@Composable
fun CardAttivita(a: Attivita, onModifica: (Attivita) -> Unit, onElimina: () -> Unit) {
    var edit by remember { mutableStateOf(false) }
    Column(Modifier.padding(12.dp)) {
        Text(a.data.format(DateTimeFormatter.ISO_DATE), fontWeight = FontWeight.Bold)
        Text("${a.oraInizio} - ${a.oraFine} | ${a.luogo}")
        Text("Km: ${a.km}")
        if (a.note.isNotBlank()) Text("Note: ${a.note}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { edit = true }) { Text("Modifica") }
            TextButton(onClick = onElimina) { Text("Elimina") }
        }
    }

    if (edit) DialogModificaAttivita(a, onDismiss = { edit = false }) { aggiornata ->
        onModifica(aggiornata); edit = false
    }
}

@Composable
fun DialogModificaAttivita(orig: Attivita, onDismiss: () -> Unit, onSalva: (Attivita) -> Unit) {
    var data by remember { mutableStateOf(orig.data) }
    var inizio by remember { mutableStateOf(orig.oraInizio) }
    var fine by remember { mutableStateOf(orig.oraFine) }
    var luogo by remember { mutableStateOf(orig.luogo) }
    var km by remember { mutableStateOf(orig.km.toString()) }
    var note by remember { mutableStateOf(orig.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica attività") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownData("Data", data) { data = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownOra("Inizio", inizio) { inizio = it }
                    DropdownOra("Fine", fine) { fine = it }
                }
                OutlinedTextField(value = luogo, onValueChange = { luogo = it }, label = { Text("Luogo") })
                OutlinedTextField(value = km, onValueChange = { km = it }, label = { Text("Km") })
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") })
            }
        },
        confirmButton = { TextButton(onClick = {
            onSalva(orig.copy(data = data, oraInizio = inizio, oraFine = fine, luogo = luogo, km = km.replace(",", ".").toDoubleOrNull() ?: 0.0, note = note))
        }) { Text("Salva") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

// -------- PDF Export (PdfDocument semplice) --------
fun esportaPdf(context: Context, ag: Agenzia?, elenco: List<Attivita>): String {
    val doc = PdfDocument()
    val paint = Paint()
    val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
    val normalPaint = Paint().apply { textSize = 12f }

    var y = 40
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 in pt approx
    val page = doc.startPage(pageInfo)
    val canvas: Canvas = page.canvas

    fun drawText(text: String, x: Int, yPos: Int, p: Paint = normalPaint) { canvas.drawText(text, x.toFloat(), yPos.toFloat(), p) }

    drawText("Rapporto attività — ${ag?.nome ?: "Agenzia"}", 40, y, titlePaint); y += 24
    drawText("Paga oraria: € ${"%.2f".format(ag?.pagaOraria ?: 0.0)} | Rimborso €/km: ${"%.2f".format(ag?.rimborsoKm ?: 0.0)}", 40, y); y += 20
    drawText("Data     Inizio  Fine   Luogo                Km   Note", 40, y); y += 16
    drawText("-------------------------------------------------------------------", 40, y); y += 14

    val df = DateTimeFormatter.ISO_DATE
    elenco.forEach { a ->
        val riga = "${a.data.format(df)}  ${a.oraInizio}  ${a.oraFine}  ${a.luogo.take(18).padEnd(18)}  ${"%.2f".format(a.km)}  ${a.note.take(20)}"
        drawText(riga, 40, y)
        y += 14
        if (y > 780) {
            doc.finishPage(page)
        }
    }

    // Totali
    val totMin = elenco.sumOf { Duration.between(it.oraInizio, it.oraFine).toMinutes().coerceAtLeast(0) }
    val totKm = elenco.sumOf { it.km }
    val totale = (ag?.pagaOraria ?: 0.0) * (totMin / 60.0) + (ag?.rimborsoKm ?: 0.0) * totKm
    y += 10
    drawText("Tot ore: ${"%.2f".format(totMin/60.0)} | Tot km: ${"%.2f".format(totKm)} | Totale: € ${"%.2f".format(totale)}", 40, y)

    doc.finishPage(page)

    val outDir = File(context.filesDir, "report").apply { mkdirs() }
    val file = File(outDir, "report_${System.currentTimeMillis()}.pdf")
    FileOutputStream(file).use { doc.writeTo(it) }
    doc.close()
    return file.absolutePath
}
