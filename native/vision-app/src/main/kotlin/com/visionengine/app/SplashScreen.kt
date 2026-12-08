// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
package com.visionengine.app

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Brand colors: light teal is the Flutter shell's existing seed color
// (app/lib/main.dart ColorScheme.fromSeed teal #009688); dark teal is the
// night variant. No logo drawable exists yet (LOGO-DESIGN task in the PR
// body), so the splash shows the app name as text, not an invented mark.
private val SplashLightTeal = Color(0xFF009688)
private val SplashDarkTeal = Color(0xFF004D40)

@Composable
fun SplashScreen() {
    val background = if (isSystemInDarkTheme()) SplashDarkTeal else SplashLightTeal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Vision Engine",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
