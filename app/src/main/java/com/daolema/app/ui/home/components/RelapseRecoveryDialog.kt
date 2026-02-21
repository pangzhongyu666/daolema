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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.AppColors

@Composable
fun RelapseRecoveryDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgSecondary,
        titleContentColor = AppColors.TextPrimary,
        textContentColor = AppColors.TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = AppColors.AccentTertiary
            )
        },
        title = { Text("新的开始") },
        text = { Text(message, textAlign = TextAlign.Center) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AppColors.AccentPrimary
                )
                Spacer(Modifier.width(4.dp))
                Text("重新出发", color = AppColors.AccentPrimary)
            }
        }
    )
}
