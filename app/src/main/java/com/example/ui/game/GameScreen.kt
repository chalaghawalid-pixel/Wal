package com.example.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.PlayerProfile
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.playerProfile.collectAsStateWithLifecycle()

    // Smooth pulse animations for buttons and texts
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B19)) // Space dark background
    ) {
        // 1. Permanent ambient star canvas background scrolling smoothly
        StarsBackground(stars = viewModel.stars, viewModel = viewModel)

        // 2. Switch UI states
        AnimatedContent(
            targetState = viewModel.gameStateState,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
            },
            label = "ScreenTransition"
        ) { state ->
            when (state) {
                GameState.MainMenu -> MainMenuScreen(
                    profile = profile,
                    pulseScale = pulseScale,
                    onPlayClick = { viewModel.startNewGame() },
                    onShopClick = { viewModel.setGameState(GameState.Shop) }
                )
                GameState.Playing -> PlayingField(
                    viewModel = viewModel,
                    profile = profile
                )
                GameState.GameOver -> GameOverScreen(
                    viewModel = viewModel,
                    pulseScale = pulseScale
                )
                GameState.Shop -> ShopScreen(
                    viewModel = viewModel,
                    profile = profile
                )
            }
        }
    }
}

// --- AMBIENT CONSTANT STARS BACKGROUND ---
@Composable
fun StarsBackground(
    stars: List<Star>,
    viewModel: GameViewModel
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = size.width / viewModel.canvasWidth
        val scaleY = size.height / viewModel.canvasHeight

        for (star in stars) {
            val drawX = star.x * scaleX
            val drawY = star.y * scaleY
            val drawRad = star.size * scaleX

            drawCircle(
                color = Color.White,
                radius = drawRad,
                center = Offset(drawX, drawY),
                alpha = star.alpha
            )
        }
    }
}

// --- MAIN MENU OVERLAY ---
@Composable
fun MainMenuScreen(
    profile: PlayerProfile,
    pulseScale: Float,
    onPlayClick: () -> Unit,
    onShopClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Text(
                    text = "غزو الفضاء",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00E5FF),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "المركبة اللانهائية",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFECEFF1),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0x3300C853), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF00C853), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "صنعت بجودة الأركيد الكلاسيكية",
                        fontSize = 12.sp,
                        color = Color(0xFFB9F6CA),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Stats Center Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x7F102040)),
                border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "السجل الكوني للمركبة",
                        color = Color(0xFF00E5FF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFFF1744),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "أعلى رقم قياسي",
                                fontSize = 12.sp,
                                color = Color(0xFF90A4AE)
                            )
                            Text(
                                text = profile.highScore.toString(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD600),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "العملات الذهبية",
                                fontSize = 12.sp,
                                color = Color(0xFF90A4AE)
                            )
                            Text(
                                text = profile.totalCoins.toString(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Buttons Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Play Button
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(60.dp)
                        .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                        .testTag("submit_button"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF070B19),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "إقلاع الفوري",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF070B19)
                        )
                    }
                }

                // Shop / Customization Button
                OutlinedButton(
                    onClick = onShopClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E5FF)),
                    border = BorderStroke(2.dp, Color(0xFF00E5FF)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(56.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مستودع الترقيات والمركبات",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- ACTIVE GAMEPLAY CANVAS AND HUD ---
@Composable
fun PlayingField(
    viewModel: GameViewModel,
    profile: PlayerProfile
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    // Convert screen drags proportionally to coordinates
                    val targetX = viewModel.playerX + (dragAmount.x / size.width) * viewModel.canvasWidth
                    val targetY = viewModel.playerY + (dragAmount.y / size.height) * viewModel.canvasHeight
                    viewModel.setPlayerPosition(targetX, targetY)
                }
            }
            .pointerInput(Unit) {
                // Support quick pointer taps to guide placement instantly
                detectTapGestures { offset ->
                    val targetX = (offset.x / size.width) * viewModel.canvasWidth
                    val targetY = (offset.y / size.height) * viewModel.canvasHeight
                    viewModel.setPlayerPosition(targetX, targetY)
                }
            }
    ) {
        // Core WebGL / 2D Canvas Physics Renderer
        Canvas(modifier = Modifier.fillMaxSize().testTag("game_canvas")) {
            val scaleX = size.width / viewModel.canvasWidth
            val scaleY = size.height / viewModel.canvasHeight

            // 1. Render Gold Coins (animated spinning rings)
            for (coin in viewModel.coins) {
                val cx = coin.x * scaleX
                val cy = coin.y * scaleY
                val cr = coin.size * scaleX

                drawCircle(
                    color = Color(0xFFFFA000), // Dark Gold border
                    radius = cr + 3f * scaleX,
                    center = Offset(cx, cy)
                )
                rotate(coin.rotationAngle, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = Color(0xFFFFD54F), // Bright yellow face
                        topLeft = Offset(cx - cr, cy - cr),
                        size = Size(cr * 2f, cr * 1.4f)
                    )
                    // Coin star imprint
                    drawRect(
                        color = Color(0xFFF57C00),
                        topLeft = Offset(cx - 3f * scaleX, cy - 10f * scaleY),
                        size = Size(6f * scaleX, 20f * scaleY)
                    )
                    drawRect(
                        color = Color(0xFFF57C00),
                        topLeft = Offset(cx - 10f * scaleX, cy - 3f * scaleY),
                        size = Size(20f * scaleX, 6f * scaleY)
                    )
                }
            }

            // 2. Render Player Lasers (Cyan pills)
            for (l in viewModel.playerLasers) {
                val lx = l.x * scaleX
                val ly = l.y * scaleY
                val lWidth = 6f * scaleX
                val lHeight = 28f * scaleY

                drawRoundRect(
                    color = Color(0xFF00E5FF),
                    topLeft = Offset(lx - lWidth / 2f, ly - lHeight / 2f),
                    size = Size(lWidth, lHeight),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // glowing interior core
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(lx - lWidth * 0.4f / 2f, ly - lHeight * 0.8f / 2f),
                    size = Size(lWidth * 0.4f, lHeight * 0.8f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }

            // 3. Render Enemy Lasers (Red lasers)
            for (el in viewModel.enemyLasers) {
                val lx = el.x * scaleX
                val ly = el.y * scaleY
                val lWidth = 8f * scaleX
                val lHeight = 24f * scaleY

                drawRoundRect(
                    color = Color(0xFFFF1744),
                    topLeft = Offset(lx - lWidth / 2f, ly - lHeight / 2f),
                    size = Size(lWidth, lHeight),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }

            // 4. Render Rocky Craters Meteors
            for (m in viewModel.meteors) {
                val mx = m.x * scaleX
                val my = m.y * scaleY
                val mr = m.size * scaleX

                withTransform({
                    // Rotate the meteor rock coordinate space dynamically
                    rotate(m.currentAngle, pivot = Offset(mx, my))
                }) {
                    // Draw rugged crater polygon instead of simple flat circle
                    val path = Path()
                    val numPoints = 8
                    for (i in 0 until numPoints) {
                        val angleRad = Math.toRadians((i * (360f / numPoints)).toDouble()).toFloat()
                        val terrainFactor = 0.82f + 0.18f * cos(i * 2.3f)
                        val r = mr * terrainFactor
                        val px = mx + r * cos(angleRad)
                        val py = my + r * sin(angleRad)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path = path, color = Color(0xFF6D4C41)) // Slate Brown Rocky
                    drawPath(path = path, color = Color(0xFF3E2723), style = Stroke(width = 3f * scaleX))

                    // Overlay 3 small crater craters inside meteor
                    val crater1X = mx - mr * 0.3f
                    val crater1Y = my - mr * 0.2f
                    drawCircle(color = Color(0xFF4E342E), radius = mr * 0.22f, center = Offset(crater1X, crater1Y))
                    drawCircle(color = Color(0xFF3E2723), radius = mr * 0.18f, center = Offset(crater1X + 1f, crater1Y + 1f), style = Stroke(2f))

                    val crater2X = mx + mr * 0.4f
                    val crater2Y = my + mr * 0.3f
                    drawCircle(color = Color(0xFF4E342E), radius = mr * 0.18f, center = Offset(crater2X, crater2Y))

                    val crater3X = mx + mr * 0.05f
                    val crater3Y = my - mr * 0.5f
                    drawCircle(color = Color(0xFF4E342E), radius = mr * 0.15f, center = Offset(crater3X, crater3Y))
                }

                // Small HP bar overlay on damaged huge meteors
                if (m.hp > 1) {
                    val barW = mr * 1.4f
                    val barH = 5f * scaleY
                    val barX = mx - barW / 2f
                    val barY = my - mr - 10f * scaleY

                    drawRect(Color.DarkGray, Offset(barX, barY), Size(barW, barH))
                    val ratio = m.hp / when { m.size < 60f -> 1.0f; m.size < 85f -> 2.0f; else -> 3.0f }
                    drawRect(Color(0xFFE53935), Offset(barX, barY), Size(barW * ratio, barH))
                }
            }

            // 5. Render Enemy Spaceships
            for (enemy in viewModel.enemies) {
                val ex = enemy.x * scaleX
                val ey = enemy.y * scaleY
                val ew = enemy.width * scaleX
                val eh = enemy.height * scaleY

                val path = Path()
                if (enemy.type == EnemyType.Stationary) {
                    // Octagonal military shield aesthetic (Crimson / Violet)
                    path.moveTo(ex + ew / 2f, ey + eh) // bottom sharp beak
                    path.lineTo(ex, ey + eh * 0.4f)
                    path.lineTo(ex + ew * 0.1f, ey)
                    path.lineTo(ex + ew * 0.9f, ey)
                    path.lineTo(ex + ew, ey + eh * 0.4f)
                    path.close()

                    drawPath(path = path, color = Color(0xFF880E4F)) // Deep wine crimson
                    drawPath(path = path, color = Color(0xFFFF4081), style = Stroke(width = 2f * scaleX))

                    // Scanner core eye
                    val pulse = System.currentTimeMillis() % 1000f / 1000f
                    val eyeRadius = 10f * scaleX
                    drawCircle(
                        color = Color(0xFFFF1744),
                        radius = eyeRadius + pulse * 6f,
                        center = Offset(ex + ew / 2f, ey + eh * 0.4f),
                        alpha = 1.0f - pulse
                    )
                    drawCircle(
                        color = Color.White,
                        radius = eyeRadius * 0.6f,
                        center = Offset(ex + ew / 2f, ey + eh * 0.4f)
                    )
                } else {
                    // Twin Blade Sinuous fighters (Neon Orange & Indigo)
                    path.moveTo(ex + ew / 2f, ey + eh) // sharp tip pointing down
                    path.lineTo(ex, ey + eh * 0.15f)   // wing left tip
                    path.lineTo(ex + ew * 0.2f, ey)    // body left mid
                    path.lineTo(ex + ew * 0.5f, ey + eh * 0.3f) // tail indent
                    path.lineTo(ex + ew * 0.8f, ey)
                    path.lineTo(ex + ew, ey + eh * 0.15f)
                    path.close()

                    drawPath(path = path, color = Color(0xFF3F51B5)) // Blue-Indigo body
                    drawPath(path = path, color = Color(0xFFFF9100), style = Stroke(width = 2f * scaleX)) // Orange wing glow

                    // Thrusters flare upwards
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFF9100), Color(0x00FF9100))),
                        topLeft = Offset(ex + ew * 0.25f, ey - 15f * scaleY),
                        size = Size(ew * 0.15f, 15f * scaleY)
                    )
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFF9100), Color(0x00FF9100))),
                        topLeft = Offset(ex + ew * 0.6f, ey - 15f * scaleY),
                        size = Size(ew * 0.15f, 15f * scaleY)
                    )
                }

                // Health bar
                val healthBarW = ew * 0.8f
                val healthBarH = 4f * scaleY
                val hbX = ex + ew * 0.1f
                val hbY = ey - 10f * scaleY
                drawRect(Color(0x7F212121), Offset(hbX, hbY), Size(healthBarW, healthBarH))
                drawRect(Color(0xFF00E676), Offset(hbX, hbY), Size(healthBarW * (enemy.hp.toFloat() / enemy.maxHp), healthBarH))
            }

            // 6. Render Mini-Boss flagship
            viewModel.miniBoss?.let { boss ->
                val bx = boss.x * scaleX
                val by = boss.y * scaleY
                val bw = boss.width * scaleX
                val bh = boss.height * scaleY

                // Heavy armor body hexagon frame
                val path = Path()
                path.moveTo(bx + bw * 0.2f, by)
                path.lineTo(bx + bw * 0.8f, by)
                path.lineTo(bx + bw, by + bh * 0.4f)
                path.lineTo(bx + bw * 0.7f, by + bh) // Dual weapon mount right
                path.lineTo(bx + bw * 0.3f, by + bh) // Dual weapon mount left
                path.lineTo(bx, by + bh * 0.4f)
                path.close()

                // Radial metallic plating shader
                drawPath(
                    path = path,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF37474F), Color(0xFF102027)),
                        center = Offset(bx + bw / 2f, by + bh / 2f)
                    )
                )
                // Pulsating high energy grid lines (Shield armor is red/magenta)
                val scanState = (System.currentTimeMillis() % 1500f) / 1500f
                drawPath(
                    path = path,
                    color = Color(0xFFD500F9),
                    style = Stroke(width = 3f * scaleX)
                )

                // Render shields dome ring
                drawCircle(
                    color = Color(0x33D500F9),
                    radius = (bw / 2f) + 10f * scaleX * (1f + 0.05f * sin(scanState * 6.28f)),
                    center = Offset(bx + bw / 2f, by + bh / 2f),
                    style = Stroke(2f * scaleX)
                )

                // Laser guns barrels
                drawRect(Color(0xFF78909C), Offset(bx + bw * 0.22f, by + bh), Size(20f * scaleX, 25f * scaleY))
                drawRect(Color(0xFF78909C), Offset(bx + bw * 0.7f, by + bh), Size(20f * scaleX, 25f * scaleY))

                // Pulsing nuclear core engine
                drawCircle(
                    color = Color(0xFFD500F9),
                    radius = 20f * scaleX * (1f + 0.2f * sin(scanState * 10f)),
                    center = Offset(bx + bw / 2f, by + bh * 0.35f)
                )

                // BOSS HEALTH OVERLAY
                val hBarW = bw * 1.2f
                val hBarH = 8f * scaleY
                val hBarX = bx - bw * 0.1f
                val hBarY = by - 24f * scaleY

                // shadow backing
                drawRect(Color.DarkGray, Offset(hBarX, hBarY), Size(hBarW, hBarH))
                // green life bar
                val ratio = boss.hp.toFloat() / boss.maxHp
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFFFB300))),
                    topLeft = Offset(hBarX, hBarY),
                    size = Size(hBarW * ratio, hBarH)
                )
            }

            // 7. Render Spark Particles (Explosion fragments)
            for (p in viewModel.particles) {
                val px = p.x * scaleX
                val py = p.y * scaleY
                drawCircle(
                    color = Color(p.color),
                    radius = p.size * scaleX * p.alpha,
                    center = Offset(px, py),
                    alpha = p.alpha
                )
            }

            // 8. Render Player Spacecraft (Dependent on active skins)
            val px = viewModel.playerX * scaleX
            val py = viewModel.playerY * scaleY
            val pr = 55f * scaleX

            // Flash spacecraft on damage invulnerability state
            val renderShip = !viewModel.isInvulnerable || (System.currentTimeMillis() % 160 < 80)

            if (renderShip) {
                val skin = SkinsCatalog.getSkinById(viewModel.playerProfile.value.currentSkinId)
                val primaryColor = Color(skin.primaryColor)
                val secondaryColor = Color(skin.secondaryColor)

                // Rear rocket exhaust loop rendering
                val exhaustPulse = 1.0f + 0.3f * sin((System.currentTimeMillis() % 200).toFloat() / 200 * 6.28f)
                val exhaustWidth = 35f * scaleX
                val exhaustHeight = 55f * scaleY * exhaustPulse
                drawRect(
                    brush = Brush.verticalGradient(listOf(primaryColor, Color(0x00FF8C00))),
                    topLeft = Offset(px - exhaustWidth / 2f, py + 10f * scaleY),
                    size = Size(exhaustWidth, exhaustHeight)
                )

                // Render customized geometric spaceship shapes dependent on skin
                when (skin.id) {
                    0 -> {
                        // Cyan Delta Wing - pointed Arrow Spacecraft
                        val shipPath = Path()
                        shipPath.moveTo(px, py - pr) // pointy nose
                        shipPath.lineTo(px - pr, py + pr * 0.8f) // left wing tip
                        shipPath.lineTo(px - pr * 0.4f, py + pr * 0.3f) // left wing indent
                        shipPath.lineTo(px, py + pr * 0.6f) // tail indent
                        shipPath.lineTo(px + pr * 0.4f, py + pr * 0.3f) // right wing indent
                        shipPath.lineTo(px + pr, py + pr * 0.8f) // right wing tip
                        shipPath.close()

                        drawPath(path = shipPath, color = primaryColor)
                        drawPath(path = shipPath, color = Color.White, style = Stroke(width = 1.5f * scaleX))

                        // cockpit
                        drawOval(
                            color = Color.White,
                            topLeft = Offset(px - 10f * scaleX, py - pr * 0.4f),
                            size = Size(20f * scaleX, 35f * scaleY)
                        )
                    }
                    1 -> {
                        // Golden ring fighter
                        val shipPath = Path()
                        shipPath.moveTo(px, py - pr * 1.2f)
                        shipPath.lineTo(px - pr * 0.7f, py - pr * 0.3f)
                        shipPath.lineTo(px - pr * 1.3f, py + pr * 0.7f) // outer wings
                        shipPath.lineTo(px - pr * 0.4f, py + pr * 0.4f)
                        shipPath.lineTo(px, py + pr * 0.8f)
                        shipPath.lineTo(px + pr * 0.4f, py + pr * 0.4f)
                        shipPath.lineTo(px + pr * 1.3f, py + pr * 0.7f)
                        shipPath.lineTo(px + pr * 0.7f, py - pr * 0.3f)
                        shipPath.close()

                        drawPath(path = shipPath, color = primaryColor)
                        drawPath(path = shipPath, color = secondaryColor, style = Stroke(width = 2f * scaleX))

                        // Glowing plasma ring shields
                        drawCircle(
                            color = Color(0x33FFB300),
                            radius = pr * 1.4f,
                            center = Offset(px, py),
                            style = Stroke(width = 2f * scaleX)
                        )
                    }
                    2 -> {
                        // Fiery Phoenix Triple-Beaked Ship
                        val shipPath = Path()
                        shipPath.moveTo(px, py - pr * 1.4f) // Main central spear
                        shipPath.lineTo(px - pr * 0.5f, py - pr * 0.2f)
                        shipPath.lineTo(px - pr * 1.1f, py - pr * 0.5f) // Side sharp sub-spear L
                        shipPath.lineTo(px - pr * 1.4f, py + pr) // Outermost blade wing tips L
                        shipPath.lineTo(px - pr * 0.3f, py + pr * 0.2f)
                        shipPath.lineTo(px, py + pr * 0.5f)
                        shipPath.lineTo(px + pr * 0.3f, py + pr * 0.2f)
                        shipPath.lineTo(px + pr * 1.4f, py + pr)
                        shipPath.lineTo(px + pr * 1.1f, py - pr * 0.5f)
                        shipPath.lineTo(px + pr * 0.5f, py - pr * 0.2f)
                        shipPath.close()

                        drawPath(path = shipPath, color = primaryColor)
                        drawPath(path = shipPath, color = secondaryColor, style = Stroke(width = 2.5f * scaleX))

                        // Cockpit
                        drawCircle(color = Color.White, radius = 12f * scaleX, center = Offset(px, py - pr * 0.1f))
                    }
                    3 -> {
                        // Neon Aurora Phantom ship
                        val shipPath = Path()
                        shipPath.moveTo(px, py - pr * 1.1f)
                        shipPath.lineTo(px - pr * 1.2f, py - pr * 0.8f) // Forward swept dagger wings
                        shipPath.lineTo(px - pr * 0.8f, py + pr * 0.3f)
                        shipPath.lineTo(px - pr * 1.4f, py + pr * 0.9f) // double back fins
                        shipPath.lineTo(px - pr * 0.5f, py + pr * 0.5f)
                        shipPath.lineTo(px, py + pr * 0.9f)
                        shipPath.lineTo(px + pr * 0.5f, py + pr * 0.5f)
                        shipPath.lineTo(px + pr * 1.4f, py + pr * 0.9f)
                        shipPath.lineTo(px + pr * 0.8f, py + pr * 0.3f)
                        shipPath.lineTo(px + pr * 1.2f, py - pr * 0.8f)
                        shipPath.close()

                        drawPath(path = shipPath, color = primaryColor)
                        drawPath(path = shipPath, color = secondaryColor, style = Stroke(width = 2f * scaleX))

                        // Plasma engine beam lines
                        drawLine(
                            color = primaryColor,
                            start = Offset(px, py),
                            end = Offset(px, py - pr),
                            strokeWidth = 3f * scaleX
                        )
                    }
                }
            }
        }

        // 9. RE-FLUSH SCREEN FLASH HAPTICS WHEN TAKING DAMAGE
        LaunchedEffect(viewModel.currentHealth) {
            if (viewModel.gameStateState == GameState.Playing && viewModel.currentHealth > 0 && viewModel.currentHealth < viewModel.maxHealth) {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            }
        }

        // --- GAME INTERACTIVE HUD ---
        GameHud(viewModel)
    }
}

// --- HUD DISPLAY COMPONENT ---
@Composable
fun BoxScope.GameHud(viewModel: GameViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp)
            .align(Alignment.TopCenter)
    ) {
        // High Score / Score Counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left block (Score metrics & Play Stage flag)
            Column {
                Text(
                    text = "النتيجة: ${viewModel.score}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                val stageLabel = when (viewModel.stage) {
                    1 -> "المرحلة الأولى: حقل النيازك"
                    2 -> "المرحلة الثانية: سفن الأسطول"
                    else -> "المرحلة الثالثة: سفينة القيادة"
                }
                Box(
                    modifier = Modifier
                        .background(Color(0xE0102040), shape = RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF00E5FF), shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stageLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF)
                    )
                }
            }

            // Right block (Collected gold counter using standard Star icon)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0x99000000), shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD600),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = viewModel.coinsCollectedThisRound.toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        // Center-Bottom HUD for player life hearts
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 56.dp)
                .background(Color(0x99000000), shape = RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until viewModel.maxHealth) {
                val isFilled = i < viewModel.currentHealth
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Health Heart",
                    tint = if (isFilled) Color(0xFFFF1744) else Color(0x33FFFFFF),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// --- GAME OVER SCREEN RESULTS SCREEN ---
@Composable
fun GameOverScreen(
    viewModel: GameViewModel,
    pulseScale: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            // Centered card layouts
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "انقطع الاتصال بالمركبة",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFF1744),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "دُمرت معالم الطاقة وانعدم الأكسجين",
                fontSize = 14.sp,
                color = Color(0xFF90A4AE),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Score details Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x991C0E1A)), // Dark burgundy
                border = BorderStroke(1.5.dp, Color(0xFFFF1744)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تفاصيل العملية العسكرية",
                        fontSize = 14.sp,
                        color = Color(0xFFFF8A80),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ResultRow(
                            title = "نقاط المغامرة المسجلة",
                            value = viewModel.score.toString(),
                            color = Color.White
                        )
                        ResultRow(
                            title = "العملات الذهبية المستخرجة",
                            value = "+${viewModel.coinsCollectedThisRound}",
                            color = Color(0xFFFFD600)
                        )
                        ResultRow(
                            title = "رصيد الذهب الكلي الحالي",
                            value = (viewModel.playerProfile.value.totalCoins + viewModel.coinsCollectedThisRound).toString(),
                            color = Color(0xFF00E5FF)
                        )
                        HorizontalDivider(color = Color(0x1BFFFFFF))
                        ResultRow(
                            title = "الرقم الكوني المحطم",
                            value = if (viewModel.score > viewModel.playerProfile.value.highScore) {
                                "رقم قياسي جديد! 🎉"
                            } else {
                                viewModel.playerProfile.value.highScore.toString()
                            },
                            color = Color(0xFFFFD600)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Restart buttons
            Button(
                onClick = { viewModel.startNewGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(60.dp)
                    .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF070B19))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "إعادة الإقلاع الفوري",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF070B19)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { viewModel.setGameState(GameState.MainMenu) },
                border = BorderStroke(1.5.dp, Color(0xFFECEFF1)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFECEFF1)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(52.dp)
            ) {
                Text(
                    text = "العودة لقائمة القيادة",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ResultRow(title: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 14.sp, color = Color(0xFFCFD8DC))
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// --- SHOP SCREEN OVERLAY ---
@Composable
fun ShopScreen(
    viewModel: GameViewModel,
    profile: PlayerProfile
) {
    var activeTabIsSkins by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header back + currency
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.setGameState(GameState.MainMenu) }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "مستودع الأسطول الفضائي",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0x33FFFF00), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD600),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = profile.totalCoins.toString(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // Tab switchers (Skins vs Upgrades)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .background(Color(0x33FFFFFF), shape = RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Button(
                    onClick = { activeTabIsSkins = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTabIsSkins) Color(0xFF00E5FF) else Color.Transparent
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text(
                        text = "مركبات الأجنحة (Skins)",
                        color = if (activeTabIsSkins) Color(0xFF070B19) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = { activeTabIsSkins = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!activeTabIsSkins) Color(0xFF00E5FF) else Color.Transparent
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text(
                        text = "ترقيات القدرات (Upgrades)",
                        color = if (!activeTabIsSkins) Color(0xFF070B19) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Feedback Toast overlay
            if (viewModel.shopMessage.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(Color(0xFF311B92), shape = RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = viewModel.shopMessage,
                        fontSize = 12.sp,
                        color = Color(0xFFB388FF),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Main Listing
            Box(modifier = Modifier.weight(1f)) {
                if (activeTabIsSkins) {
                    SkinsListing(viewModel = viewModel, profile = profile)
                } else {
                    UpgradesListing(viewModel = viewModel, profile = profile)
                }
            }
        }
    }
}

// --- TAB ACTIVE SKINS Hangars ---
@Composable
fun SkinsListing(
    viewModel: GameViewModel,
    profile: PlayerProfile
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        items(SkinsCatalog.skinsList) { skin ->
            val isOwned = profile.isSkinUnlocked(skin.id)
            val isEquipped = profile.currentSkinId == skin.id

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x33102040)),
                border = BorderStroke(
                    1.dp,
                    if (isEquipped) Color(0xFF00E5FF) else Color(0x33FFFFFF)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Preview representation
                    Canvas(
                        modifier = Modifier
                            .size(70.dp)
                            .background(Color(0x55000000), shape = RoundedCornerShape(12.dp))
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val pr = size.width * 0.3f
                        val primary = Color(skin.primaryColor)
                        val secondary = Color(skin.secondaryColor)

                        // Draw schematic representation of skin
                        when (skin.id) {
                            0 -> {
                                val shipPath = Path().apply {
                                    moveTo(cx, cy - pr)
                                    lineTo(cx - pr, cy + pr * 0.8f)
                                    lineTo(cx, cy + pr * 0.4f)
                                    lineTo(cx + pr, cy + pr * 0.8f)
                                    close()
                                }
                                drawPath(path = shipPath, color = primary)
                            }
                            1 -> {
                                val shipPath = Path().apply {
                                    moveTo(cx, cy - pr * 1.1f)
                                    lineTo(cx - pr * 1.1f, cy + pr * 0.8f)
                                    lineTo(cx, cy + pr * 0.7f)
                                    lineTo(cx + pr * 1.1f, cy + pr * 0.8f)
                                    close()
                                }
                                drawPath(path = shipPath, color = primary)
                                drawCircle(color = Color(0x55FFC107), radius = pr * 1.3f, center = Offset(cx, cy), style = Stroke(2f))
                            }
                            2 -> {
                                val shipPath = Path().apply {
                                    moveTo(cx, cy - pr * 1.2f)
                                    lineTo(cx - pr * 0.4f, cy)
                                    lineTo(cx - pr * 1.1f, cy + pr)
                                    lineTo(cx, cy + pr * 0.5f)
                                    lineTo(cx + pr * 1.1f, cy + pr)
                                    lineTo(cx + pr * 0.4f, cy)
                                    close()
                                }
                                drawPath(path = shipPath, color = primary)
                            }
                            3 -> {
                                val shipPath = Path().apply {
                                    moveTo(cx, cy - pr)
                                    lineTo(cx - pr * 1.2f, cy - pr * 0.5f)
                                    lineTo(cx - pr * 0.6f, cy + pr * 0.5f)
                                    lineTo(cx + pr * 0.6f, cy + pr * 0.5f)
                                    lineTo(cx + pr * 1.2f, cy - pr * 0.5f)
                                    close()
                                }
                                drawPath(path = shipPath, color = primary)
                                drawLine(color = secondary, start = Offset(cx, cy), end = Offset(cx, cy - pr * 0.7f), strokeWidth = 4f)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Description text items
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = skin.nameAr,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = skin.descriptionAr,
                            fontSize = 11.sp,
                            color = Color(0xFFECEFF1)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = skin.techStatsAr,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Purchase/equip CTA controls
                    Column(horizontalAlignment = Alignment.End) {
                        when {
                            isEquipped -> {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF00E5FF), shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "مكّب",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF070B19)
                                    )
                                }
                            }
                            isOwned -> {
                                Button(
                                    onClick = { viewModel.buySkin(skin.id, 0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x3300E5FF)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        text = "تركيب",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E5FF)
                                    )
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { viewModel.buySkin(skin.id, skin.cost) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9100)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "شراء دائم", fontSize = 10.sp, color = Color.White)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = skin.cost.toString(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB CAPABILITIES UPGRADES ---
@Composable
fun UpgradesListing(
    viewModel: GameViewModel,
    profile: PlayerProfile
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Upgrade 1: Firing Speed (Bolt rate)
        val fireRateLevel = profile.fireRateLevel
        val fireUpgradeCost = when (fireRateLevel) {
            1 -> 100
            2 -> 200
            3 -> 400
            4 -> 800
            else -> 0
        }

        UpgradeItemCard(
            title = "ترقية سرعة الإطلاق التلقائي",
            description = "تقلل الفاصل الزمني بين الطلقات النارية لتكسير النيازك بشكل فائق السرعة.",
            level = fireRateLevel,
            maxLevel = 5,
            cost = fireUpgradeCost,
            icon = Icons.Default.Build,
            iconColor = Color(0xFF00E5FF),
            onUpgradeClick = { viewModel.upgradeFireRate(fireUpgradeCost) }
        )

        // Upgrade 2: Health shield capacity
        val healthLevel = profile.healthLevel
        val healthUpgradeCost = when (healthLevel) {
            1 -> 100
            2 -> 200
            3 -> 400
            4 -> 800
            else -> 0
        }

        UpgradeItemCard(
            title = "رفع كفاءة دروع الطاقة",
            description = "تمنح المركبة قلوب صحة إدارية إضافية للنجاة من الهجمات الاصطدامية الكثيفة.",
            level = healthLevel,
            maxLevel = 5,
            cost = healthUpgradeCost,
            icon = Icons.Default.Favorite,
            iconColor = Color(0xFFFF1744),
            onUpgradeClick = { viewModel.upgradeHealth(healthUpgradeCost) }
        )
    }
}

@Composable
fun UpgradeItemCard(
    title: String,
    description: String,
    level: Int,
    maxLevel: Int,
    cost: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onUpgradeClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0x33102040)),
        border = BorderStroke(1.dp, Color(0x1DFFFFFF)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(iconColor.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "المستوى الحالي: $level / $maxLevel", fontSize = 11.sp, color = iconColor, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = description, fontSize = 12.sp, color = Color(0xFFECEFF1))
            Spacer(modifier = Modifier.height(16.dp))

            // Progress status display pips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..maxLevel) {
                        val active = i <= level
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (active) iconColor else Color(0x16FFFFFF))
                        )
                    }
                }

                if (level < maxLevel) {
                    Button(
                        onClick = onUpgradeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFF070B19), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = cost.toString(), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF070B19))
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF00C853), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "الحد الأقصى", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
