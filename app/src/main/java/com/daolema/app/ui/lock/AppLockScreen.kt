package com.daolema.app.ui.lock

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.daolema.app.security.BiometricHelper
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppLockScreen(
    pinLength: Int,
    biometricEnabled: Boolean,
    appTitle: String = "导了吗",
    onPinSubmit: (String) -> Boolean,
    onBiometricUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val activity = LocalActivity.current as? FragmentActivity
    val scope = rememberCoroutineScope()

    val effectivePinLen = pinLength.coerceIn(4, 6)
    var input by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    fun triggerShake() {
        scope.launch {
            shakeOffset.snapTo(0f)
            for (target in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    fun submitPin() {
        if (input.length >= 4) {
            if (!onPinSubmit(input)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                errorText = "PIN 码错误，请重试"
                input = ""
                triggerShake()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, biometricEnabled) {
        if (!biometricEnabled || activity == null) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            BiometricHelper.authenticate(
                activity = activity,
                onSuccess = onBiometricUnlock,
                onError = { message ->
                    if (message.isNotBlank()) errorText = message
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = DesignTokens.Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(colors.accentPrimary.copy(alpha = 0.14f))
                .border(1.dp, colors.accentPrimary.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = colors.accentPrimary
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.lg))

        Text(
            text = appTitle,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = errorText ?: "请输入 PIN 码",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (errorText != null) colors.danger else colors.textSecondary
        )

        Spacer(Modifier.height(DesignTokens.Spacing.xl))

        Row(
            modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(effectivePinLen) { index ->
                val filled = index < input.length
                val dotColor by animateColorAsState(
                    targetValue = when {
                        errorText != null -> colors.danger
                        filled -> colors.accentPrimary
                        else -> colors.bgTertiary
                    },
                    animationSpec = AppMotion.quickFade(140),
                    label = "pin_dot_$index"
                )
                val dotScale by animateFloatAsState(
                    targetValue = if (filled) 1.15f else 1f,
                    animationSpec = AppMotion.playfulSpring(),
                    label = "pin_dot_scale_$index"
                )
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, if (filled) dotColor else colors.borderDefault, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.xxxl))

        val keypadRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("bio", "0", "del")
        )

        keypadRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { key ->
                    when (key) {
                        "bio" -> KeypadButton(
                            onClick = {
                                if (activity != null) {
                                    BiometricHelper.authenticate(
                                        activity = activity,
                                        onSuccess = onBiometricUnlock,
                                        onError = { message ->
                                            if (message.isNotBlank()) errorText = message
                                        }
                                    )
                                }
                            },
                            enabled = biometricEnabled && activity != null
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = "生物识别解锁",
                                modifier = Modifier.size(28.dp),
                                tint = if (biometricEnabled) colors.accentPrimary else colors.textDisabled
                            )
                        }
                        "del" -> KeypadButton(
                            onClick = {
                                if (input.isNotEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    input = input.dropLast(1)
                                    errorText = null
                                }
                            },
                            enabled = input.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "删除",
                                modifier = Modifier.size(22.dp),
                                tint = if (input.isNotEmpty()) colors.textPrimary else colors.textDisabled
                            )
                        }
                        else -> KeypadButton(
                            onClick = {
                                if (input.length < effectivePinLen) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    errorText = null
                                    input += key
                                    if (input.length == effectivePinLen) {
                                        submitPin()
                                    }
                                }
                            },
                            enabled = input.length < effectivePinLen
                        ) {
                            Text(
                                text = key,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.90f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "keypad_scale"
    )

    Box(
        modifier = Modifier
            .padding(8.dp)
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(if (isPressed && enabled) colors.bgTertiary else colors.bgSecondary)
            .border(1.dp, colors.borderDefault, CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
