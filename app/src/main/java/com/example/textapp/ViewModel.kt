package com.example.textapp

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import co.daily.CallClient
import co.daily.CallClientListener
import co.daily.model.CallJoinData
import co.daily.model.CallState
import co.daily.model.MediaStreamTrack
import co.daily.model.Participant
import co.daily.model.ParticipantLeftReason
import co.daily.model.RequestListenerWithData
import co.daily.model.RequestResultWithData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Data class to represent the entire UI state
data class VideoUiState(
    val callState: CallState = CallState.initialized,
    val videoTrack: MediaStreamTrack? = null,
    val isSplit: Boolean = false
)

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private var callClient: CallClient? = null

    // Private mutable state flow for the ViewModel to update
    private val _uiState = MutableStateFlow(VideoUiState())

    // Public immutable state flow for the UI to observe
    val uiState = _uiState.asStateFlow()

    private val callClientListener = object : CallClientListener {
        override fun onCallStateUpdated(state: CallState) {
            _uiState.update { it.copy(callState = state) }

            // Trigger split animation when joined
            if (state == CallState.joined) {
                startSplitAnimationTimer()
            }
        }

        override fun onParticipantJoined(participant: Participant) {
            handleParticipantUpdate(participant)
        }

        override fun onParticipantUpdated(participant: Participant) {
            handleParticipantUpdate(participant)
        }

        override fun onParticipantLeft(participant: Participant, reason: ParticipantLeftReason) {
            // If the participant with the video track leaves, clear it
            if (_uiState.value.videoTrack?.id == participant.media?.camera?.track?.id) {
                _uiState.update { it.copy(videoTrack = null) }
            }
        }
    }

    private fun startSplitAnimationTimer() {
        // Prevent multiple triggers
        if (_uiState.value.isSplit) return

        viewModelScope.launch {
            // Optional: Add a delay before starting the split animation
            delay(500) // 500ms delay, adjust as needed
            _uiState.update { it.copy(isSplit = true) }
        }
    }

    private fun handleParticipantUpdate(participant: Participant) {
        // Only interested in remote participants' video
        if (participant.info.isLocal == true) return

        val newTrack = participant.media?.camera?.track
        // Only update if the track is new and we don't have one yet
        if (_uiState.value.videoTrack == null && newTrack != null) {
            _uiState.update { it.copy(videoTrack = newTrack) }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun joinCall(url: String) {
        Log.d("VideoViewModel", "joinCall called with URL: $url")
        if (callClient != null) {
            Log.d("VideoViewModel", "CallClient already exists, skipping")
            return
        }

        Log.d("VideoViewModel", "Creating CallClient and preparing to join")

        viewModelScope.launch {
            try {
                val client = CallClient(getApplication()).apply {
                    addListener(callClientListener)
                }
                callClient = client

                val result = suspendCancellableCoroutine { continuation ->
                    client.join(url, null, null, object : RequestListenerWithData<CallJoinData> {
                        fun onSuccess(data: CallJoinData) {
                            continuation.resume(data)
                        }

                        fun onError(error: String) {
                            continuation.resumeWithException(Exception(error))
                        }

                        override fun onRequestResult(result: RequestResultWithData<CallJoinData>) {
                            // Handle result here if needed
                        }
                    })
                }

                Log.d("VideoViewModel", "Successfully joined call")
            } catch (e: Exception) {
                Log.e("VideoViewModel", "Failed to join call", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        callClient?.leave()
        callClient?.removeListener(callClientListener)
        callClient = null
    }
}