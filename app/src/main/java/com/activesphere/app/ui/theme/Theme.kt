package com.activesphere.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * ActiveSphereTheme can be used to define themes consistent across the app
 */
@Composable
fun ActiveSphereTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        typography = Typography,
        content = content
    )
}