package com.example.textapp

import android.annotation.SuppressLint
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MainScreen(vedioViewModel: VideoViewModel) {
    val uiState by vedioViewModel.uiState.collectAsState()

    val splitProgress by animateFloatAsState(
        targetValue = if (uiState.isSplit) 1.25f else 0.001f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "split animation"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidthPx = constraints.maxWidth

        Row(modifier = Modifier.fillMaxSize()) {
            // Left image that grows
            Image(
                painterResource(R.drawable.img),
                contentDescription = null,
                modifier = Modifier.weight(splitProgress).fillMaxHeight()
            )

            // PermissionWrapper that shrinks from 100% to remaining width
            PermissionWrapper(modifier = Modifier.weight(1f), vedioViewModel)
        }

        // Animated vertical bar
        if (splitProgress > 0.001f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .offset {
                        // Calculate position based on actual weight ratio
                        val leftWidth = screenWidthPx * (splitProgress / (splitProgress + 1f))
                        IntOffset(leftWidth.toInt(), 0)
                    }
                    .background(Color.Gray)
            )
        }
    }
}