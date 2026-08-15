package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.game.ActiveTile
import com.example.game.GameViewModel
import com.example.model.ThemeSkin
import com.example.model.TileType

@Composable
fun PianoTrackView(
    themeSkin: ThemeSkin,
    activeTiles: List<ActiveTile>,
    missedLane: Int?,
    onLaneDown: (Int) -> Unit,
    onLaneUp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeSkin.trackBrush)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val activePointers = mutableMapOf<PointerId, Int>()

                    while (true) {
                        val event = awaitPointerEvent()
                        val width = size.width.toFloat()
                        val laneWidth = width / 4f

                        event.changes.forEach { change ->
                            val lane = (change.position.x / laneWidth).toInt().coerceIn(0, 3)

                            if (change.pressed && !activePointers.containsKey(change.id)) {
                                activePointers[change.id] = lane
                                onLaneDown(lane)
                                change.consume()
                            } else if (!change.pressed && activePointers.containsKey(change.id)) {
                                val prevLane = activePointers.remove(change.id) ?: lane
                                onLaneUp(prevLane)
                                change.consume()
                            }
                        }
                    }
                }
            }
            .testTag("piano_track_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackWidth = size.width
            val trackHeight = size.height
            val laneWidth = trackWidth / 4f
            val hitLineY = trackHeight * GameViewModel.HIT_LINE_Y

            // 1. Draw Lane Divider Lines
            for (i in 1..3) {
                val x = i * laneWidth
                drawLine(
                    color = themeSkin.laneDividerColor,
                    start = Offset(x, 0f),
                    end = Offset(x, trackHeight),
                    strokeWidth = 2f
                )
            }

            // 2. Draw Judgment Hit Line & Glow
            drawHitLine(hitLineY, trackWidth, themeSkin.judgmentLineColor)

            // 3. Draw Target Circles on Hit Line for each lane
            for (i in 0..3) {
                val cx = (i + 0.5f) * laneWidth
                drawCircle(
                    color = themeSkin.judgmentLineColor.copy(alpha = 0.25f),
                    radius = 24f,
                    center = Offset(cx, hitLineY),
                    style = Stroke(width = 2.5f)
                )
            }

            // 4. Draw Falling Piano Tiles
            val firstUnhitTileId = activeTiles.firstOrNull { !it.isHit }?.noteEvent?.id

            activeTiles.forEach { tile ->
                val lane = tile.noteEvent.lane
                val tileX = lane * laneWidth + 6f
                val tileW = laneWidth - 12f
                val tileY = tile.positionY * trackHeight
                val tileH = tile.height * trackHeight

                when {
                    tile.isMissed || (missedLane == lane && !tile.isHit && tile.positionY > hitLineY / trackHeight - 0.2f) -> {
                        // Missed / Shattered Red Tile
                        drawShatteredTile(tileX, tileY, tileW, tileH)
                    }
                    tile.noteEvent.tileType == TileType.HOLD -> {
                        // Hold Tile (Long pill with glowing tail & progress)
                        drawHoldTile(
                            tileX = tileX,
                            tileY = tileY,
                            tileW = tileW,
                            tileH = tileH,
                            isHolding = tile.isHolding,
                            holdProgress = tile.holdProgress,
                            themeSkin = themeSkin
                        )
                    }
                    tile.noteEvent.tileType == TileType.BONUS -> {
                        // Golden Bonus Tile
                        drawBonusTile(tileX, tileY, tileW, tileH, themeSkin)
                    }
                    else -> {
                        // Standard Single Piano Tile
                        drawSingleTile(
                            tileX = tileX,
                            tileY = tileY,
                            tileW = tileW,
                            tileH = tileH,
                            isHit = tile.isHit,
                            isFirstTile = (tile.noteEvent.id == firstUnhitTileId && !tile.isHit),
                            themeSkin = themeSkin
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawHitLine(hitY: Float, width: Float, glowColor: Color) {
    // Outer soft glow
    drawLine(
        color = glowColor.copy(alpha = 0.35f),
        start = Offset(0f, hitY),
        end = Offset(width, hitY),
        strokeWidth = 8f
    )
    // Core sharp line
    drawLine(
        color = Color.White.copy(alpha = 0.9f),
        start = Offset(0f, hitY),
        end = Offset(width, hitY),
        strokeWidth = 2.5f
    )
}

private fun DrawScope.drawSingleTile(
    tileX: Float,
    tileY: Float,
    tileW: Float,
    tileH: Float,
    isHit: Boolean,
    isFirstTile: Boolean = false,
    themeSkin: ThemeSkin
) {
    val corner = CornerRadius(16f, 16f)

    if (isHit) {
        // Transparent hit ripple
        drawRoundRect(
            color = themeSkin.hitEffectGlowColor.copy(alpha = 0.4f),
            topLeft = Offset(tileX, tileY),
            size = Size(tileW, tileH),
            cornerRadius = corner
        )
    } else {
        // Tile body gradient
        drawRoundRect(
            brush = themeSkin.singleTileBrush,
            topLeft = Offset(tileX, tileY),
            size = Size(tileW, tileH),
            cornerRadius = corner
        )

        // Outer neon border (extra bright if first start tile)
        drawRoundRect(
            color = if (isFirstTile) Color.White else Color.White.copy(alpha = 0.25f),
            topLeft = Offset(tileX, tileY),
            size = Size(tileW, tileH),
            cornerRadius = corner,
            style = Stroke(width = if (isFirstTile) 3.5f else 2f)
        )

        // Top glossy highlight reflection
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(tileX + 8f, tileY + 6f),
            size = Size(tileW - 16f, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        if (isFirstTile) {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = (tileW * 0.24f).coerceIn(24f, 44f)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                setShadowLayer(12f, 0f, 0f, android.graphics.Color.CYAN)
            }
            drawContext.canvas.nativeCanvas.drawText(
                "START",
                tileX + tileW / 2f,
                tileY + tileH / 2f + (textPaint.textSize * 0.35f),
                textPaint
            )
        }
    }
}

private fun DrawScope.drawHoldTile(
    tileX: Float,
    tileY: Float,
    tileW: Float,
    tileH: Float,
    isHolding: Boolean,
    holdProgress: Float,
    themeSkin: ThemeSkin
) {
    val corner = CornerRadius(20f, 20f)

    // Tail body
    drawRoundRect(
        brush = themeSkin.holdTileBrush,
        topLeft = Offset(tileX + 8f, tileY),
        size = Size(tileW - 16f, tileH),
        cornerRadius = corner
    )

    // Active holding laser glow
    if (isHolding) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.7f),
            topLeft = Offset(tileX + 8f, tileY + (tileH * holdProgress)),
            size = Size(tileW - 16f, tileH * (1f - holdProgress)),
            cornerRadius = corner,
            style = Stroke(width = 3.5f)
        )
    }

    // Circular Head at bottom
    val headRadius = (tileW - 8f) / 2f
    val headCenter = Offset(tileX + tileW / 2f, tileY + tileH - headRadius)
    drawCircle(
        color = if (isHolding) Color.White else themeSkin.hitEffectGlowColor,
        radius = headRadius,
        center = headCenter
    )
    drawCircle(
        color = Color.White,
        radius = headRadius * 0.4f,
        center = headCenter
    )
}

private fun DrawScope.drawBonusTile(
    tileX: Float,
    tileY: Float,
    tileW: Float,
    tileH: Float,
    themeSkin: ThemeSkin
) {
    val corner = CornerRadius(16f, 16f)

    drawRoundRect(
        brush = themeSkin.bonusTileBrush,
        topLeft = Offset(tileX, tileY),
        size = Size(tileW, tileH),
        cornerRadius = corner
    )

    // Gold stroke
    drawRoundRect(
        color = Color(0xFFFFEE55),
        topLeft = Offset(tileX, tileY),
        size = Size(tileW, tileH),
        cornerRadius = corner,
        style = Stroke(width = 3f)
    )

    // Star icon center
    drawCircle(
        color = Color.White,
        radius = 10f,
        center = Offset(tileX + tileW / 2f, tileY + tileH / 2f)
    )
}

private fun DrawScope.drawShatteredTile(
    tileX: Float,
    tileY: Float,
    tileW: Float,
    tileH: Float
) {
    val corner = CornerRadius(16f, 16f)

    drawRoundRect(
        color = Color(0xFFFF1744).copy(alpha = 0.85f),
        topLeft = Offset(tileX, tileY),
        size = Size(tileW, tileH),
        cornerRadius = corner
    )

    // Shattered jagged lines
    val path = Path().apply {
        moveTo(tileX, tileY + tileH * 0.2f)
        lineTo(tileX + tileW * 0.5f, tileY + tileH * 0.5f)
        lineTo(tileX + tileW, tileY + tileH * 0.3f)
        moveTo(tileX + tileW * 0.5f, tileY + tileH * 0.5f)
        lineTo(tileX + tileW * 0.4f, tileY + tileH)
    }

    drawPath(
        path = path,
        color = Color.White,
        style = Stroke(width = 3f)
    )
}
