package com.daolema.app.ui.home.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
fun RelapseRecoveryDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text("💫", fontSize = 48.sp) },
        title = { Text("新的开始") },
        text = { Text(message, textAlign = TextAlign.Center) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("重新出发 💪")
            }
        }
    )
}
