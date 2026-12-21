package com.drag0n.remotecontrollerble.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    knobRadiusRatio: Float = 0.28f,
    onMove: (left: Byte, right: Byte) -> Unit
) {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    val knobColor = MaterialTheme.colorScheme.primary

    // Смещение стика от центра в пикселях
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(modifier = modifier.size(size)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val outerRadius = this.size.width / 2f
                    val knobRadius = outerRadius * knobRadiusRatio
                    // Максимальный ход центра стика, чтобы он не вылезал за границы круга
                    val maxDistance = outerRadius - knobRadius

                    detectDragGestures(
                        onDragStart = { touchPosition ->
                            val delta = touchPosition - center
                            knobOffset = clampOffset(delta, maxDistance)
                            val [left, right] = calculateTankSpeeds(knobOffset, maxDistance)
                            onMove(left, right)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val newOffset = knobOffset + dragAmount
                            knobOffset = clampOffset(newOffset, maxDistance)
                            val [left, right] = calculateTankSpeeds(knobOffset, maxDistance)
                            onMove(left, right)
                        },
                        onDragEnd = {
                            knobOffset = Offset.Zero
                            onMove(0, 0)
                        },
                        onDragCancel = {
                            knobOffset = Offset.Zero
                            onMove(0, 0)
                        }
                    )
                }
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = this.size.width / 2f
            val knobRadius = outerRadius * knobRadiusRatio

            // 1. Внешний круг-основание
            drawCircle(
                color = baseColor,
                radius = outerRadius,
                center = center
            )
            // 2. Тонкая обводка и перекрестие центра
            drawCircle(
                color = borderColor.copy(alpha = 0.4f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawLine(
                color = borderColor.copy(alpha = 0.25f),
                start = Offset(center.x, 16.dp.toPx()),
                end = Offset(center.x, this.size.height - 16.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = borderColor.copy(alpha = 0.25f),
                start = Offset(16.dp.toPx(), center.y),
                end = Offset(this.size.width - 16.dp.toPx(), center.y),
                strokeWidth = 1.dp.toPx()
            )

            // 3. Подвижный стик (ручка)
            drawCircle(
                color = knobColor,
                radius = knobRadius,
                center = center + knobOffset
            )
        }
    }
}

// Ограничивает движение стика пределами круга
private fun clampOffset(offset: Offset, maxDistance: Float): Offset {
    val distance = hypot(offset.x, offset.y)
    return if (distance <= maxDistance) {
        offset
    } else {
        val angle = atan2(offset.y, offset.x)
        Offset(
            x = cos(angle) * maxDistance,
            y = sin(angle) * maxDistance
        )
    }
}

// Переводит координаты X/Y стика в скорости левого и правого моторов (-127..127)
private fun calculateTankSpeeds(offset: Offset, maxDistance: Float): Pair<Byte, Byte> {
    if (maxDistance <= 0f) return 0.toByte() to 0.toByte()

    // Нормализуем от -1.0 до 1.0 (инвертируем Y, т.к. на экране верх — это минус)
    val normX = (offset.x / maxDistance).coerceIn(-1f, 1f)
    val normY = (-offset.y / maxDistance).coerceIn(-1f, 1f)

    // Небольшая мертвая зона в центре (8%), чтобы моторы не гудели в покое
    val throttle = if (kotlin.math.abs(normY) < 0.08f) 0f else normY
    val turn = if (kotlin.math.abs(normX) < 0.08f) 0f else normX

    // Классический танковый микшер
    val rawLeft = (throttle + turn).coerceIn(-1f, 1f)
    val rawRight = (throttle - turn).coerceIn(-1f, 1f)

    val leftByte = (rawLeft * 127f).roundToInt().coerceIn(-127, 127).toByte()
    val rightByte = (rawRight * 127f).roundToInt().coerceIn(-127, 127).toByte()

    return leftByte to rightByte
}


private fun mapToMotorRange(value: Float, minPwm: Int = 100, maxPwm: Int = 127): Byte {
    if (value == 0f) return 0
    val sign = if (value > 0f) 1 else -1
    val absVal = kotlin.math.abs(value).coerceIn(0f, 1f)
    val mapped = minPwm + absVal * (maxPwm - minPwm)
    return (sign * mapped.roundToInt()).coerceIn(-127, 127).toByte()
}