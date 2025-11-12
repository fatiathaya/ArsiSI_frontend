// file: com/example/arsisi_frontend/MainActivity.kt

package com.example.arsisi_frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge // Kita tetap pakai ini, bagus!
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.arsisi_frontend.navigation.AppNavHost // <- IMPORT INI
import com.example.arsisi_frontend.ui.theme.ArsiSI_frontendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Tetap aktifkan Edge-to-Edge untuk UI modern
        enableEdgeToEdge()

        setContent {
            // 2. Terapkan tema kustom kita
            ArsiSI_frontendTheme {

                // 3. Buat Surface dasar
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background // Ini akan menjadi ArsiBeige
                ) {
                    // 4. LANGSUNG panggil AppNavHost
                    //    AppNavHost (dari NavGraph.kt) sudah memiliki Scaffold-nya sendiri
                    //    untuk mengatur BottomBar dan konten layar.
                    AppNavHost()
                }
            }
        }
    }
}

// 5. Fungsi Greeting() dan GreetingPreview() di bawah ini
//    bisa kamu HAPUS. Keduanya hanya template.