package com.daolema.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing

/**
 * 统一的物理动效规范：
 * 让应用交互拥有有机的弹性与呼吸感，而非机械线性过渡。
 */
object AppMotion {
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> gentleSpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessLow
    )

    fun <T> playfulSpring() = spring<T>(
        dampingRatio = 0.58f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> quickFade(durationMillis: Int = 180) = tween<T>(
        durationMillis = durationMillis,
        easing = FastOutSlowInEasing
    )
}
