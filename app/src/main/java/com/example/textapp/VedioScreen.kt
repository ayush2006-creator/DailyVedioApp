package com.example.textapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.daily.model.CallState
import co.daily.view.VideoView

@Composable
fun VideoScreen(
    callUrl: String,
    viewModel: VideoViewModel = viewModel() // Get instance of ViewModel
) {
    // Observe the state from the ViewModel in a lifecycle-aware manner
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Use LaunchedEffect to call the join function once when the screen is first composed
    LaunchedEffect(key1 = callUrl) {
        viewModel.joinCall(callUrl)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Render UI based on the observed state
        val videoTrack = uiState.videoTrack
        if (videoTrack != null) {
            AndroidView(
                factory = { ctx -> VideoView(ctx) },
                update = { view ->
                    // Update the view whenever the track changes
                    view.track = videoTrack

                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Display a status message based on the call state
            Text(
                text = when (uiState.callState) {
                    CallState.initialized -> "Initializing..."
                    CallState.joining -> "Joining call..."
                    CallState.joined -> "Waiting for another participant..."
                    CallState.leaving -> "Leaving..."
                    CallState.left -> "Call ended"
                },
                color = Color.White
            )
        }
    }
}