package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.SelfieRepository
import com.example.ui.CameraViewModel
import com.example.ui.CameraViewModelFactory
import com.example.ui.SomiCameraApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { SelfieRepository(database.selfiePhotoDao()) }

    private val viewModel: CameraViewModel by viewModels {
        CameraViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // SomiCameraApp handles the camera preview, soft light border, 
                    // floating frosted sliders, local photo history, and custom share flows.
                    SomiCameraApp(viewModel = viewModel)
                }
            }
        }
    }
}
