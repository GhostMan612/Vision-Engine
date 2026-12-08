// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.visionengine.R
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The launcher theme (brand-teal windowBackground) is applied from
        // the manifest; switch to the app theme before the content inflates.
        setTheme(R.style.Theme_VisionEngine)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    // Branded launch screen: shown for ~1.2s over the app content, then
    // fades out over 400ms. AppRoot is untouched (AppRootTest renders it
    // directly), so the splash state lives here, not in AppRoot.
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1200)
        showSplash = false
    }
    Box(modifier = Modifier.fillMaxSize()) {
        AppRoot()
        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(400)),
        ) {
            SplashScreen()
        }
    }
}
