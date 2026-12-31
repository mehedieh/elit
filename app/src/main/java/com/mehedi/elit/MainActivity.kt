package com.mehedi.elit

import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mehedi.elit.ui.ElitApp
import com.mehedi.elit.ui.ElitTheme

/**
 * ELit is light-only, whatever the system theme is.
 *
 * The black rendering on a dark-mode phone was Android/Nothing OS
 * "Force dark": with a light theme and no dark variant, the OS
 * algorithmically inverts the UI. Defences, in order:
 *  1. `android:forceDarkAllowed=false` in values + values-night themes.
 *  2. `decorView.isForceDarkAllowed = false` here (per-view opt-out).
 *  3. Light system-bar styles pinned explicitly (the no-arg
 *     enableEdgeToEdge() follows the system dark setting for bar icons).
 *  4. Compose side: ElitTheme always uses a lightColorScheme.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Light bars with dark icons, even when the phone is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
            )
        )
        window.decorView.isForceDarkAllowed = false
        // Light canvas behind Compose too (splash / overscroll / transitions).
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.rgb(0xF3, 0xF3, 0xF5)))
        setContent {
            ElitTheme {
                ElitApp()
            }
        }
    }
}
