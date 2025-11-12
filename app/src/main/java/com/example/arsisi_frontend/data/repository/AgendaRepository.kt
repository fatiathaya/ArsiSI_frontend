// file: data/repository/AgendaRepository.kt
// (Salin dan Ganti Seluruh File)

package com.example.arsisi_frontend.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// 1. Data class Agenda (tidak berubah)
data class Agenda(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val category: String,
    val priority: String
)

// 2. Interface Repository (tidak berubah)
interface AgendaRepository {
    fun getAgendas(): Flow<List<Agenda>>
    suspend fun addAgenda(
        title: String,
        description: String,
        date: String,
        time: String,
        category: String,
        priority: String
    )
}

// 3. Implementasi FAKE diperbarui dengan LEBIH BANYAK DATA
class FakeAgendaRepositoryImpl : AgendaRepository {

    // Kita buat daftar awal yang bisa diubah
    private val _fakeAgendas = MutableStateFlow(
        listOf(
            Agenda(
                id = "1",
                title = "Deadline Tugas Basis Data",
                description = "Mengerjakan ERD dan Normalisasi",
                date = "15 Nov",
                time = "23:59",
                category = "Tugas",
                priority = "Tinggi"
            ),
            Agenda(
                id = "2",
                title = "Meeting Proyek ArsiSI",
                description = "Review sprint 2",
                date = "16 Nov",
                time = "10:00",
                category = "Meeting",
                priority = "Sedang"
            ),
            Agenda(
                id = "3",
                title = "Presentasi PTB",
                description = "Demo aplikasi",
                date = "18 Nov",
                time = "09:00",
                category = "Presentasi",
                priority = "Tinggi"
            ),
            Agenda(
                id = "4",
                title = "Ujian Keamanan Data",
                description = "Belajar enkripsi",
                date = "20 Nov",
                time = "13:00",
                category = "Ujian",
                priority = "Rendah"
            ),
            Agenda(
                id = "5",
                title = "Beli Kado Ulang Tahun",
                description = "Jangan lupa!",
                date = "17 Nov",
                time = "19:00",
                category = "Tugas", // Kita anggap ini "Tugas" pribadi
                priority = "Sedang"
            )
        )
    )

    override fun getAgendas(): Flow<List<Agenda>> {
        return _fakeAgendas.asStateFlow()
    }

    override suspend fun addAgenda(
        title: String,
        description: String,
        date: String,
        time: String,
        category: String,
        priority: String
    ) {
        val newAgenda = Agenda(
            id = System.currentTimeMillis().toString(),
            title = title,
            description = description,
            date = date,
            time = time,
            category = category,
            priority = priority
        )

        _fakeAgendas.update { currentList ->
            // Menambahkan item baru di atas
            listOf(newAgenda) + currentList
        }

        println("Agenda baru ditambahkan ke FAKE repository: $title")
    }
}