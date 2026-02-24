package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun RelapseRecoveryDialog(message: String, onDismiss: () -> Unit) {
    val colors = appColors()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = colors.accentTertiary
            )
        },
        title = { 
            Text(
                "新的开始",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = { 
            Text(
                message, 
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ) 
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier.size(DesignTokens.IconSize.sm),
                    tint = colors.accentPrimary
                )
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                Text(
                    "重新出发",
                    fontWeight = FontWeight.Bold,
                    color = colors.accentPrimary
                )
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}
