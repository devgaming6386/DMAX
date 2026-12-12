package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.DevaMaxApp
import com.example.viewmodel.DevaMaxViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DevaMaxViewModel by viewModels()
    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleViewIntent(intent)
        updatePipParams(autoEnter = false)

        setContent {
            DevaMaxApp(
                viewModel = viewModel,
                isInPipMode = isInPipMode,
                onEnterPip = ::triggerPipMode,
                onVideoPlayingChanged = { activeVideo -> updatePipParams(autoEnter = activeVideo) }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleViewIntent(intent)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    override fun onStop() {
        super.onStop()
        if (!isInPictureInPictureMode) {
            viewModel.onAppBackgrounded()
        }
    }

    private fun buildPipParams(autoEnter: Boolean): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val videoSize = viewModel.playbackState.value.videoSize
        val ratio = if (videoSize.width > 0 && videoSize.height > 0) {
            val aspect = videoSize.width.toFloat() / videoSize.height.toFloat()
            when {
                aspect > 2.39f -> Rational(239, 100)
                aspect < 0.42f -> Rational(100, 239)
                else -> Rational(videoSize.width, videoSize.height)
            }
        } else {
            Rational(16, 9)
        }
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(ratio)
        val decor = window?.decorView
        if (decor != null && decor.width > 0 && decor.height > 0) {
            val rect = Rect()
            decor.getGlobalVisibleRect(rect)
            builder.setSourceRectHint(rect)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(autoEnter)
            builder.setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    private fun updatePipParams(autoEnter: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = buildPipParams(autoEnter) ?: return
            runCatching { setPictureInPictureParams(params) }
        }
    }

    private fun triggerPipMode() {
        val params = buildPipParams(autoEnter = true) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { enterPictureInPictureMode(params) }
        }
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            viewModel.handleIncomingViewUri(uri, intent.type)
        }
    }
}
