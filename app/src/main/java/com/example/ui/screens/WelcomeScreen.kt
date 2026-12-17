package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WelcomeScreen(
    onEnterApp: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenSecurityCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("welcome_screen")
    ) {
        // Full Screen Background Image: Kunjungan Ramai di RSUD Aeramo
        Image(
            painter = painterResource(id = R.drawable.img_rsud_aeramo_crowd),
            contentDescription = "Suasana Kunjungan di RSUD Aeramo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradient Vignette for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x55000000), Color.Transparent, Color(0xCC0B4F6C)),
                        startY = 0f,
                        endY = 1800f
                    )
                )
        )

        // Dynamic Organic Leaf Blowing Animation (3 leaves -> 2 leaves -> 1 leaf cycling, alternating left/right)
        LeafBlowingAnimation()

        // Responsive Safe-Area Content Overlay
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val isCompactHeight = maxHeight < 520.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Government Badge with Official Kabupaten Nagekeo Logo
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xEE0F172A),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_logo_nagekeo),
                            contentDescription = "Logo Kabupaten Nagekeo",
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "KABUPATEN NAGEKEO • RSUD AERAMO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 24.dp else 48.dp))

                // Bottom Content Panel (centered & bounded for tablets/large screens)
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xDD0F172A)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SIPANDU RSUD AERAMO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sistem Informasi Pelayanan Pengaduan & Aspirasi Pasien",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = onEnterApp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B4F6C)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("btn_enter_app")
                    ) {
                        Text(
                            text = "Masuk ke Aplikasi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenInfo,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xCCFFFFFF)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_welcome_sop")
                        ) {
                            Text("Maklumat & SOP", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onOpenSecurityCenter,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xCCFFFFFF)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_welcome_security")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pusat Siber", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeafBlowingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "organic_leaves")
    val p1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(4500, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "p1"
    )
    val p2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(5800, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "p2"
    )
    val p3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(6500, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "p3"
    )
    val cycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(12000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "cycle"
    )

    val leafGreen = Color(0xFF4ADE80)
    val leafBrown = Color(0xFFD97706)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val count = when {
            cycle < 0.35f -> 3
            cycle < 0.70f -> 2
            else -> 1
        }

        // Leaf 1: Drifts right to left with organic sine wave sway
        if (count >= 1) {
            val x = w * (1f - p1) + sin(p1 * 12f) * 60f
            val y = h * p1 * 0.85f + cos(p1 * 8f) * 40f
            drawLeaf(x, y, 22f, leafGreen, p1 * 360f)
        }

        // Leaf 2: Drifts left to right (alternating direction)
        if (count >= 2) {
            val x = w * p2 + sin(p2 * 10f) * 50f
            val y = h * (p2 * 0.75f + 0.1f) + cos(p2 * 9f) * 35f
            drawLeaf(x, y, 19f, leafBrown, -p2 * 300f)
        }

        // Leaf 3: Drifts diagonally across with random organic oscillation
        if (count >= 3) {
            val x = w * (1f - (p3 * 0.8f + 0.1f)) + sin(p3 * 14f) * 70f
            val y = h * (p3 * 0.9f) + cos(p3 * 11f) * 45f
            drawLeaf(x, y, 16f, leafGreen, p3 * 480f)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLeaf(
    x: Float,
    y: Float,
    size: Float,
    color: Color,
    rotation: Float
) {
    rotate(rotation, pivot = androidx.compose.ui.geometry.Offset(x, y)) {
        val path = Path().apply {
            moveTo(x, y - size)
            quadraticTo(x + size * 0.75f, y - size * 0.25f, x, y + size)
            quadraticTo(x - size * 0.75f, y - size * 0.25f, x, y - size)
            close()
        }
        drawPath(path = path, color = color)
    }
}
