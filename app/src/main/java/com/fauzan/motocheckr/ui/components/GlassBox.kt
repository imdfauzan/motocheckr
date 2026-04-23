package com.fauzan.motocheckr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fauzan.motocheckr.ui.theme.GlassAlphaDark
import com.fauzan.motocheckr.ui.theme.GlassAlphaLight

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 15.dp, // Reduced default blur
    cornerRadius: Dp = 20.dp, // Reduced corner radius per request
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val alpha = if (isDark) GlassAlphaDark else GlassAlphaLight
    val backgroundColor = if (isDark) Color.Black else Color.White
    
    // Fixed Layering: Separating blur from content to prevent text blur
    Box(modifier = modifier) {
        // Background layer with Blur
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(cornerRadius))
                .blur(blurRadius)
                .background(backgroundColor.copy(alpha = alpha))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
        )
        
        // Content layer (NO BLUR)
        Box(modifier = Modifier.matchParentSize()) {
            content()
        }
    }
}
