package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.GlassTone

@Composable
internal fun FloatingCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassCircleButton(
        onClick = onClick,
        contentDescription = contentDescription,
        tone = GlassTone.Clear,
        size = 48.dp,
        modifier = modifier.testTag(testTag)
    ) {
        content()
    }
}
