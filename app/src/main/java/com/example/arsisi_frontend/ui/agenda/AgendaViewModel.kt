// file: ui/agenda/AgendaViewModel.kt
// (Salin dan Ganti Seluruh File)

package com.example.arsisi_frontend.ui.agenda

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.arsisi_frontend.data.repository.Agenda
import com.example.arsisi_frontend.data.repository.AgendaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// State untuk UI form
data class AgendaFormUiState(
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val category: String = "",
    val priority: String = "",
    val attachedFileUri: Uri? = null
)

class AgendaViewModel(private val repository: AgendaRepository) : ViewModel() {

    // --- BARU: Daftar utama untuk menyimpan semua agenda (tidak terfilter) ---
    private var _masterAgendaList = listOf<Agenda>()

    // --- State untuk Layar Daftar Agenda (INI YANG DILIHAT UI) ---
    private val _agendas = MutableStateFlow<List<Agenda>>(emptyList())
    val agendas: StateFlow<List<Agenda>> = _agendas.asStateFlow()

    // --- State untuk Layar Form ---
    private val _formUiState = MutableStateFlow(AgendaFormUiState())
    val formUiState: StateFlow<AgendaFormUiState> = _formUiState.asStateFlow()

    // --- State untuk Dialog ---
    private val _showConfirmDialog = MutableStateFlow(false)
    val showConfirmDialog: StateFlow<Boolean> = _showConfirmDialog.asStateFlow()

    private val _showSuccessDialog = MutableStateFlow(false)
    val showSuccessDialog: StateFlow<Boolean> = _showSuccessDialog.asStateFlow()

    // --- State untuk Filter Sheet ---
    private val _showFilterSheet = MutableStateFlow(false)
    val showFilterSheet: StateFlow<Boolean> = _showFilterSheet.asStateFlow()

    val kategoriOptions = listOf("Semua Kategori", "Tugas", "Presentasi", "Meeting", "Ujian")
    val urutkanOptions = listOf("Paling dekat", "Semua", "Paling Jauh", "Prioritas Tinggi", "Prioritas Rendah")

    private val _selectedKategori = MutableStateFlow(kategoriOptions[0])
    val selectedKategori: StateFlow<String> = _selectedKategori.asStateFlow()

    private val _selectedUrutkan = MutableStateFlow(urutkanOptions[0])
    val selectedUrutkan: StateFlow<String> = _selectedUrutkan.asStateFlow()

    // --- State untuk Reminder ---
    val reminderOptions = listOf("5 menit sebelum", "30 menit sebelum", "1 hari sebelum", "1 jam sebelum")
    private val _selectedReminder = MutableStateFlow<String?>(null)
    val selectedReminder: StateFlow<String?> = _selectedReminder.asStateFlow()

    // --- State untuk Form Dropdown ---
    val formKategoriOptions = listOf("Tugas", "Presentasi", "Meeting", "Ujian")
    val formPrioritasOptions = listOf("Tinggi", "Sedang", "Rendah")


    init {
        loadAgendas()
    }

    private fun loadAgendas() {
        viewModelScope.launch {
            repository.getAgendas().collect { agendaList ->
                _masterAgendaList = agendaList // <- BARU: Simpan ke daftar utama
                applyFiltersAndSort(agendaList) // <- BARU: Terapkan filter saat memuat
            }
        }
    }

    // --- BARU: Fungsi untuk logika filter dan sort ---
    private fun applyFiltersAndSort(listToFilter: List<Agenda>) {
        var filteredList = listToFilter

        // 1. Terapkan filter Kategori
        val kategori = _selectedKategori.value
        if (kategori != "Semua Kategori") {
            filteredList = filteredList.filter { it.category == kategori }
        }

        // 2. Terapkan filter Urutkan (Sort)
        val priorityOrder = mapOf("Tinggi" to 1, "Sedang" to 2, "Rendah" to 3)

        when (_selectedUrutkan.value) {
            "Prioritas Tinggi" -> {
                filteredList = filteredList.sortedBy { priorityOrder[it.priority] ?: 4 }
            }
            "Prioritas Rendah" -> {
                filteredList = filteredList.sortedByDescending { priorityOrder[it.priority] ?: 4 }
            }
            "Paling dekat", "Paling Jauh", "Semua" -> {
                // Sorting berdasarkan tanggal ("Paling dekat") sangat sulit
                // karena datamu adalah String ("15 Nov") dan bisa diketik manual.
                // Untuk saat ini, kita biarkan urutan aslinya.
                // Jika kamu mengganti input tanggal menjadi DatePicker, kita bisa perbaiki ini.
            }
        }

        // 3. Perbarui _agendas yang dilihat UI
        _agendas.value = filteredList
    }


    // --- Event Handler untuk Form ---
    fun onTitleChange(title: String) { _formUiState.update { it.copy(title = title) } }
    fun onDescriptionChange(desc: String) { _formUiState.update { it.copy(description = desc) } }
    fun onDateChange(date: String) { _formUiState.update { it.copy(date = date) } }
    fun onTimeChange(time: String) { _formUiState.update { it.copy(time = time) } }
    fun onFormKategoriSelected(kategori: String) { _formUiState.update { it.copy(category = kategori) } }
    fun onFormPrioritasSelected(prioritas: String) { _formUiState.update { it.copy(priority = prioritas) } }
    fun onFileAttached(uri: Uri?) { _formUiState.update { it.copy(attachedFileUri = uri) } }
    fun onRemoveAttachment() { _formUiState.update { it.copy(attachedFileUri = null) } }

    fun onSubmitClicked() {
        _showConfirmDialog.value = true
    }

    fun onConfirmSubmit() {
        _showConfirmDialog.value = false

        viewModelScope.launch {
            val state = _formUiState.value
            repository.addAgenda(
                title = state.title,
                description = state.description,
                date = state.date,
                time = state.time,
                category = state.category,
                priority = state.priority
            )

            _showSuccessDialog.value = true
            delay(2000)
            _showSuccessDialog.value = false
            _formUiState.value = AgendaFormUiState()
            // Daftar akan diperbarui secara otomatis oleh 'loadAgendas'
        }
    }

    fun onDismissDialog() {
        _showConfirmDialog.value = false
        _showSuccessDialog.value = false
    }

    // --- Event Handler untuk Filter ---
    fun onFilterIconClicked() {
        _showFilterSheet.value = true
    }

    fun onDismissFilterSheet() {
        _showFilterSheet.value = false
    }

    fun onKategoriSelected(kategori: String) {
        _selectedKategori.value = kategori
    }

    fun onUrutkanSelected(urutan: String) {
        _selectedUrutkan.value = urutan
    }

    // --- DIPERBARUI: Terapkan filter ---
    fun onTerapkanFilterClicked() {
        onDismissFilterSheet()
        applyFiltersAndSort(_masterAgendaList) // Panggil fungsi helper kita

        println("Filter Terapkan: Kategori=${_selectedKategori.value}, Urutkan=${_selectedUrutkan.value}.")
    }

    // --- Event Handler untuk Reminder ---
    fun onReminderSelected(reminder: String) {
        if (_selectedReminder.value == reminder) {
            _selectedReminder.value = null
        } else {
            _selectedReminder.value = reminder
        }
    }
}

// --- ViewModel Factory ---
class AgendaViewModelFactory(
    private val repository: AgendaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AgendaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AgendaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}