package com.example.medical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.medical.data.MedicalDatabase
import com.example.medical.data.PatientEntity
import com.example.medical.ui.theme.MEDICALTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MEDICALTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(title = { Text("medical - Gestión integral") })
                    }
                ) { innerPadding ->
                    MedicalDashboard(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MedicalDashboard(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Hospital", "Médicos", "Pacientes")

    Column(modifier = modifier.fillMaxSize()) {
        HeaderMetricsCard()

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> HospitalSection()
            1 -> DoctorsSection()
            else -> PatientsSection()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MEDICALTheme {
        MedicalDashboard()
    }
}

@Composable
fun HeaderMetricsCard() {
    val gradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF315EF8), Color(0xFF34A8FF))
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(brush = gradient)
                .padding(16.dp)
        ) {
            Text(
                text = "Resumen general de la sede",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem("Pacientes", "124")
                MetricItem("Médicos", "18")
                MetricItem("Ingresos hoy", "32")
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String) {
    Column {
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.White.copy(alpha = 0.92f))
    }
}

@Composable
fun HospitalSection() {
    val areaInfo = listOf(
        HospitalArea("Urgencias", "24 horas", "Ingreso continuo para casos críticos."),
        HospitalArea("Consulta externa", "06:00 - 20:00", "Atención programada por agenda médica."),
        HospitalArea("Laboratorio", "06:30 - 18:00", "Toma de muestras y resultados el mismo día."),
        HospitalArea("Farmacia", "07:00 - 22:00", "Entrega de medicamentos formulados.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionTitle("Información de sede y horarios de ingreso")
        }
        item {
            IconInfoCard(
                title = "Sede central",
                subtitle = "Horario de ingreso a la sede: 05:30 - 21:30",
                icon = { Icon(Icons.Default.Apartment, contentDescription = null) }
            )
        }
        items(areaInfo) { area ->
            InfoCard(
                title = area.name,
                content = "Horario: ${area.schedule}\n${area.description}",
                icon = { Icon(Icons.Default.AccessTime, contentDescription = null) }
            )
        }
    }
}

@Composable
fun DoctorsSection() {
    val doctors = listOf(
        Doctor(
            name = "Dra. Ana Ruiz",
            specialty = "Medicina Interna",
            schedule = "Lunes a Viernes 07:00 - 15:00",
            assignedPatients = 42
        ),
        Doctor(
            name = "Dr. Carlos Mejía",
            specialty = "Pediatría",
            schedule = "Lunes, Miércoles y Viernes 08:00 - 16:00",
            assignedPatients = 37
        ),
        Doctor(
            name = "Dra. Laura Díaz",
            specialty = "Cardiología",
            schedule = "Martes y Jueves 09:00 - 17:00",
            assignedPatients = 23
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Panel para médicos") }
        items(doctors) { doctor ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Badge, contentDescription = null)
                        Text(text = doctor.name, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Especialidad: ${doctor.specialty}")
                    Text(text = "Horario de consulta: ${doctor.schedule}")
                    Text(text = "Pacientes asignados: ${doctor.assignedPatients}")
                }
            }
        }
    }
}

@Composable
fun PatientsSection() {
    val context = LocalContext.current
    val database = remember { MedicalDatabase.getDatabase(context) }
    val patientDao = remember { database.patientDao() }
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    val patients by patientDao.searchPatients(searchQuery).collectAsState(initial = emptyList())
    var formState by remember { mutableStateOf(PatientFormState()) }
    var formMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Historia del paciente para el médico") }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar por nombre o documento") },
                singleLine = true
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Registrar nuevo paciente", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = formState.name,
                        onValueChange = { formState = formState.copy(name = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nombre completo") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formState.document,
                        onValueChange = { formState = formState.copy(document = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Documento") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formState.age,
                        onValueChange = { formState = formState.copy(age = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Edad") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        )
                    )
                    OutlinedTextField(
                        value = formState.diagnosis,
                        onValueChange = { formState = formState.copy(diagnosis = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Diagnóstico") }
                    )
                    OutlinedTextField(
                        value = formState.treatment,
                        onValueChange = { formState = formState.copy(treatment = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tratamiento") }
                    )
                    OutlinedTextField(
                        value = formState.medicalHistory,
                        onValueChange = { formState = formState.copy(medicalHistory = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Historia clínica") }
                    )
                    OutlinedTextField(
                        value = formState.doctorNote,
                        onValueChange = { formState = formState.copy(doctorNote = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nota médica") }
                    )
                    OutlinedTextField(
                        value = formState.admissionDate,
                        onValueChange = { formState = formState.copy(admissionDate = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Fecha de ingreso (dd/mm/aaaa)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formState.admissionTime,
                        onValueChange = { formState = formState.copy(admissionTime = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Hora de ingreso (hh:mm)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formState.venueEntryWindow,
                        onValueChange = { formState = formState.copy(venueEntryWindow = it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Horario de ingreso sede") }
                    )
                    Button(
                        onClick = {
                            val parsedAge = formState.age.toIntOrNull()
                            if (formState.name.isBlank() || formState.document.isBlank() || parsedAge == null) {
                                formMessage = "Completa nombre, documento y edad válida."
                                return@Button
                            }
                            coroutineScope.launch {
                                patientDao.insertPatient(
                                    PatientEntity(
                                        name = formState.name.trim(),
                                        document = formState.document.trim(),
                                        age = parsedAge,
                                        diagnosis = formState.diagnosis.trim(),
                                        treatment = formState.treatment.trim(),
                                        medicalHistory = formState.medicalHistory.trim(),
                                        doctorNote = formState.doctorNote.trim(),
                                        admissionDate = formState.admissionDate.trim(),
                                        admissionTime = formState.admissionTime.trim(),
                                        venueEntryWindow = formState.venueEntryWindow.trim()
                                    )
                                )
                                formMessage = "Paciente registrado en historial local."
                                formState = PatientFormState()
                            }
                        }
                    ) {
                        Text("Guardar paciente")
                    }
                    if (formMessage.isNotBlank()) {
                        Text(formMessage, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Text(
                text = "Resultados: ${patients.size}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        items(patients) { patient ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Person, contentDescription = null)
                        Text(
                            text = "${patient.name} (${patient.age} años) - Doc: ${patient.document}",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LabeledInfo(icon = Icons.Default.MedicalServices, label = "Diagnóstico", value = patient.diagnosis)
                    LabeledInfo(icon = Icons.Default.EventAvailable, label = "Tratamiento", value = patient.treatment)
                    LabeledInfo(icon = Icons.Default.AccessTime, label = "Hora de ingreso", value = "${patient.admissionDate} - ${patient.admissionTime}")
                    LabeledInfo(icon = Icons.Default.Apartment, label = "Horario de ingreso sede", value = patient.venueEntryWindow)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Historia clínica:")
                    Text(text = patient.medicalHistory, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Nota médica:")
                    Text(text = patient.doctorNote, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(vertical = 4.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun IconInfoCard(title: String, subtitle: String, icon: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column {
                Text(text = title, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle)
            }
        }
    }
}

@Composable
fun InfoCard(title: String, content: String, icon: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column {
                Text(text = title, fontWeight = FontWeight.SemiBold)
                Text(text = content)
            }
        }
    }
}

@Composable
fun LabeledInfo(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null)
        Column {
            Text(text = "$label:", fontWeight = FontWeight.Medium)
            Text(text = value)
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
}

data class HospitalArea(
    val name: String,
    val schedule: String,
    val description: String
)

data class Doctor(
    val name: String,
    val specialty: String,
    val schedule: String,
    val assignedPatients: Int
)

data class PatientFormState(
    val name: String = "",
    val document: String = "",
    val age: String = "",
    val diagnosis: String = "",
    val treatment: String = "",
    val medicalHistory: String = "",
    val doctorNote: String = "",
    val admissionDate: String = "",
    val admissionTime: String = "",
    val venueEntryWindow: String = "Ingreso sede entre 05:30 y 21:30"
)