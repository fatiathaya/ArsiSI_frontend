// file: ui/agenda/AgendaFormScreen.kt
// (Salin dan Ganti Seluruh File)

package com.example.arsisi_frontend.ui.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
// import androidx.compose.foundation.clickable (sudah tidak perlu)
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.arsisi_frontend.R
import com.example.arsisi_frontend.ui.theme.*
import androidx.compose.material3.TextFieldDefaults

// --- Import untuk Dropdown ---
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem

// --- Import untuk Picker (DIHAPUS) ---
// import androidx.compose.material3.DatePickerDialog ... (dihapus)
// import androidx.compose.material3.TimePicker ... (dihapus)
// ... dll ...


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaFormScreen(
    navController: NavController,
    viewModel: AgendaViewModel
) {
    val formState by viewModel.formUiState.collectAsState()
    val showConfirmDialog by viewModel.showConfirmDialog.collectAsState()
    val showSuccessDialog by viewModel.showSuccessDialog.collectAsState()

    val selectedReminder by viewModel.selectedReminder.collectAsState()
    val reminderOptions = viewModel.reminderOptions

    // --- State untuk Dropdown ---
    val kategoriOptions = viewModel.formKategoriOptions
    val prioritasOptions = viewModel.formPrioritasOptions

    // --- BLOK DIALOG PICKER (DIHAPUS) ---
    // if (showDatePicker) { ... } (dihapus)
    // if (showTimePicker) { ... } (dihapus)


    if (showSuccessDialog) {
        SuccessDialog()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Agenda Baru", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ArsiOrange,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = ArsiBeige
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        FormTextField(
                            label = "Judul Agenda",
                            value = formState.title,
                            onValueChange = viewModel::onTitleChange,
                            placeholder = "masukkan judul agenda"
                        )
                        FormTextField(
                            label = "Deskripsi",
                            value = formState.description,
                            onValueChange = viewModel::onDescriptionChange,
                            placeholder = "Tambahkan deskripsi atau catatan....",
                            singleLine = false,
                            minLines = 3
                        )

                        // --- DIPERBARUI: Kembali ke FormTextField Biasa ---
                        Row(Modifier.fillMaxWidth()) {
                            FormTextField(
                                label = "Tanggal",
                                value = formState.date,
                                onValueChange = viewModel::onDateChange, // <- Diperbarui
                                placeholder = "hh/bb/tt",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            FormTextField(
                                label = "Waktu",
                                value = formState.time,
                                onValueChange = viewModel::onTimeChange, // <- Diperbarui
                                placeholder = "--:--",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // --- AKHIR PERUBAHAN ---

                        FormDropdown(
                            label = "Kategori",
                            selectedOption = formState.category,
                            options = kategoriOptions,
                            onOptionSelected = { viewModel.onFormKategoriSelected(it) },
                            placeholder = "Pilih kategori..."
                        )

                        FormDropdown(
                            label = "Prioritas",
                            selectedOption = formState.priority,
                            options = prioritasOptions,
                            onOptionSelected = { viewModel.onFormPrioritasSelected(it) },
                            placeholder = "Pilih prioritas..."
                        )

                        // --- Bagian Reminder (RadioButton) ---
                        Text(
                            "Reminder",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        val reminderPairs = reminderOptions.chunked(2)
                        Column(Modifier.fillMaxWidth()) {
                            reminderPairs.forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                    pair.forEach { option ->
                                        Row(
                                            Modifier
                                                .weight(1f)
                                                .selectable(
                                                    selected = (selectedReminder == option),
                                                    onClick = { viewModel.onReminderSelected(option) },
                                                    role = Role.RadioButton
                                                )
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = (selectedReminder == option),
                                                onClick = { viewModel.onReminderSelected(option) },
                                                colors = RadioButtonDefaults.colors(selectedColor = ArsiBrown)
                                            )
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(start = 4.dp)
                                            )
                                        }
                                    }
                                    if (pair.size < 2) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }

                        // ... (Bagian Lampiran tidak berubah) ...
                        Text(
                            "Lampiran",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            LampiranButton(text = "Kamera", icon = Icons.Default.Info)
                            LampiranButton(text = "Galeri", icon = Icons.Default.Info)
                            LampiranButton(text = "File", icon = Icons.Default.Info)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.onSubmitClicked() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsiBrown),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tambahkan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- Dialog Konfirmasi & Sukses ---
        if (showConfirmDialog) {
            ConfirmationDialog(
                onDismiss = { viewModel.onDismissDialog() },
                onConfirm = {
                    viewModel.onConfirmSubmit()
                    navController.popBackStack()
                }
            )
        }

        if (showSuccessDialog) {
            SuccessDialog()
        }
    }
}


// --- COMPOSABLE HELPER DI BAWAH INI ---
// (Semua fungsi ini HARUS ada di file-mu)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    placeholder: String
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = !isExpanded }
        ) {
            OutlinedTextField(
                value = if (selectedOption.isEmpty()) placeholder else selectedOption,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(placeholder, color = ArsiGray) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(modifier = modifier.padding(bottom = 16.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = ArsiGray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = singleLine,
            minLines = minLines
        )
    }
}

@Composable
fun LampiranButton(text: String, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .border(1.dp, ArsiGray.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(ArsiBeige.copy(alpha = 0.5f))
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Icon(icon, contentDescription = text, tint = ArsiBrown)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}


@Composable
fun ConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = ArsiOrange,
                    modifier = Modifier.size(50.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Apakah Anda yakin ingin menambahkan agenda ini?",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ArsiGray.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("BATAL", color = ArsiGray)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = ArsiRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("YAKIN", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun SuccessDialog() {
    Dialog(onDismissRequest = { /* Dialog ini tidak bisa ditutup manual */ }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50), // Hijau Sukses
                    modifier = Modifier.size(60.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Agenda Berhasil ditambahkan",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}