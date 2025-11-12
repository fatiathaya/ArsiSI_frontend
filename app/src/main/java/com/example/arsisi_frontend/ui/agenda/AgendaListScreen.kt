// file: ui/agenda/AgendaListScreen.kt
package com.example.arsisi_frontend.ui.agenda

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.arsisi_frontend.R
import com.example.arsisi_frontend.data.repository.Agenda
import com.example.arsisi_frontend.navigation.Screen
import com.example.arsisi_frontend.ui.theme.*

// --- BARU: Import untuk Bottom Sheet dan Dropdown ---
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaListScreen(
    navController: NavController,
    viewModel: AgendaViewModel
) {
    val agendas by viewModel.agendas.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Daftar", "Kalender", "Statistik")

    // --- BARU: Ambil State untuk Filter Sheet ---
    val showFilterSheet by viewModel.showFilterSheet.collectAsState()
    val selectedKategori by viewModel.selectedKategori.collectAsState()
    val kategoriOptions = viewModel.kategoriOptions
    val selectedUrutkan by viewModel.selectedUrutkan.collectAsState()
    val urutkanOptions = viewModel.urutkanOptions

    // Tampilkan Sheet jika state-nya true
    if (showFilterSheet) {
        FilterSortBottomSheet(
            viewModel = viewModel,
            selectedKategori = selectedKategori,
            kategoriOptions = kategoriOptions,
            selectedUrutkan = selectedUrutkan,
            urutkanOptions = urutkanOptions,
            onDismiss = { viewModel.onDismissFilterSheet() }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AgendaForm.route) },
                containerColor = ArsiOrangeLight,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Agenda")
            }
        },
        containerColor = ArsiBeige // Background utama
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. Header Oranye
            HeaderSection()

            // 2. Konten di bawah header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // 3. Search Bar dan Filter
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onFilterClicked = { viewModel.onFilterIconClicked() } // <-- DIPERBARUI
                )

                // 4. Tabs (Daftar, Kalender, Statistik)
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = ArsiBeige,
                    contentColor = ArsiBrown,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selectedContentColor = ArsiBrown,
                            unselectedContentColor = ArsiGray,
                            modifier = if (selectedTabIndex == index) {
                                Modifier
                                    .background(ArsiOrangeLight, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            } else {
                                Modifier
                            }
                        )
                    }
                }

                // 5. Konten berdasarkan Tab
                when (selectedTabIndex) {
                    0 -> AgendaDaftarTab(agendas)
                    1 -> AgendaKalenderTab()
                    2 -> AgendaStatistikTab()
                }
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                ArsiOrange,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Agenda & Reminder",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Kelola jadwal & deadline anda",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryCard("4", "Agenda Aktif", Modifier.weight(1f))
            Spacer(modifier = Modifier.width(16.dp))
            SummaryCard("67%", "Produktivitas", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun SummaryCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArsiOrangeCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ArsiBrown
            )
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = ArsiBrown.copy(alpha = 0.8f)
            )
        }
    }
}

// --- DIPERBARUI: Tanda (Signature) fungsi diubah ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClicked: () -> Unit // <-- Parameter baru
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Cari agenda....", color = ArsiGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = ArsiGray) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(24.dp)
            // Kita hapus 'colors' agar tidak error (seperti yang kita lakukan sebelumnya)
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onFilterClicked, // <-- DIPERBARUI
            modifier = Modifier
                .background(Color.White, CircleShape)
                .border(1.dp, ArsiGray.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = ArsiBrown)
        }
    }
}

@Composable
fun AgendaDaftarTab(agendas: List<Agenda>) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(agendas) { agenda ->
            AgendaItemCard(agenda)
        }
    }
}

@Composable
fun AgendaItemCard(agenda: Agenda) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ArsiRed.copy(alpha = 0.1f)
                ) {
                    Text(
                        "Prioritas ${agenda.priority}",
                        color = ArsiRed,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    agenda.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Tanggal",
                        tint = ArsiGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(agenda.date, style = MaterialTheme.typography.bodyMedium, color = ArsiGray)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(agenda.time, style = MaterialTheme.typography.bodyMedium, color = ArsiGray)
                }
            }
            Row {
                IconButton(onClick = { /* TODO: Navigasi Edit */ }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ArsiBlue)
                }
                IconButton(onClick = { /* TODO: Panggil ViewModel Delete */ }) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ArsiRed)
                }
            }
        }
    }
}

@Composable
fun AgendaKalenderTab() {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Text("Tampilan Kalender akan muncul di sini", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun AgendaStatistikTab() {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Text("Tampilan Statistik akan muncul di sini", style = MaterialTheme.typography.bodyLarge)
    }
}

// --- BARU: Composable untuk Bottom Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortBottomSheet(
    viewModel: AgendaViewModel,
    selectedKategori: String,
    kategoriOptions: List<String>,
    selectedUrutkan: String,
    urutkanOptions: List<String>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Filter & Sort",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            FilterDropdown(
                label = "Kategori",
                selectedOption = selectedKategori,
                options = kategoriOptions,
                onOptionSelected = { viewModel.onKategoriSelected(it) }
            )
            Spacer(modifier = Modifier.height(16.dp))

            FilterDropdown(
                label = "Urutkan",
                selectedOption = selectedUrutkan,
                options = urutkanOptions,
                onOptionSelected = { viewModel.onUrutkanSelected(it) }
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.onTerapkanFilterClicked() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ArsiOrangeLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Terapkan Filter", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(16.dp)) // Padding di bawah
        }
    }
}

// --- BARU: Composable untuk Dropdown ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column {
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
                value = selectedOption,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded)
                },
                // Kita tidak pakai 'colors' agar tidak error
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