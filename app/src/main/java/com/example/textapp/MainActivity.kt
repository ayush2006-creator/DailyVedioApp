package com.example.textapp

import android.Manifest
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.textapp.ui.theme.TextAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Remove the uninitialized declaration from here.

        setContent {
            TextAppTheme {
                // 2. Initialize the ViewModel directly inside setContent using viewModel().
                // I also corrected the typo from "vedeo" to "video".
                val videoViewModel: VideoViewModel = viewModel()

                // 3. Pass the initialized instance to your screen.
                MainScreen(videoViewModel)
            }
        }
    }
}


@Composable
fun PermissionWrapper(modifier: Modifier,videoViewModel: VideoViewModel) {
    // Define the permissions your app requires.
    val requiredPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.INTERNET,
        Manifest.permission.MODIFY_AUDIO_SETTINGS
    )

    // Create a state variable to track if all permissions have been granted.
    var hasPermissions by remember { mutableStateOf(false) }

    // Create the permissions launcher.
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        // When the user responds, check if all requested permissions were granted.
        val allGranted = permissionsMap.values.all { it }
        if (allGranted) {
            hasPermissions = true
        }
    }

    // This effect runs once when the composable is first displayed.
    LaunchedEffect(key1 = Unit) {
        // Launch the permission request.
        permissionsLauncher.launch(requiredPermissions)
    }

    // Display UI based on the permission status.
    Scaffold (modifier){ paddingValues ->
        Column(
            modifier = Modifier.fillMaxWidth()

                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (hasPermissions) {
                // If permissions are granted, show the main app screen.
                val roomUrl = "https://assignment.daily.co/veAtJuIS1rCfy8yHDQbl"
                VideoScreen(callUrl = roomUrl,videoViewModel)
                // A secondary effect that triggers the callback once `hasPermissions` becomes true.

            } else {
                // If permissions are not granted, show a rationale.
                PermissionRationaleScreen {
                    // Allow the user to retry the permission request.
                    permissionsLauncher.launch(requiredPermissions)
                }
            }
        }
    }
}


@Composable
fun PermissionRationaleScreen(onRequestPermissions: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Video and Audio permissions are required for this app to function. Please grant them to continue.",
            textAlign = TextAlign.Center
        )
        Button(onClick = onRequestPermissions) {
            Text("Grant Permissions")
        }
    }
}