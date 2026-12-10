package com.muse.use

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Edge = Color.White.copy(alpha = 0.12f)
private val Badge = Color(0xFF38BDF8)
private val GlassBrush = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.03f))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Badge)) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF000000)) {
                    LiquidGlassScreen()
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF070708), Color(0xFF000000), Color(0xFF000000))
                )
            )
    ) {
        // Soft purple light spots bleeding through the translucent cards (Salt Player style)
        Box(Modifier.size(280.dp).align(Alignment.TopCenter).offset(y = 90.dp)
            .background(Brush.radialGradient(listOf(Color(0xFF6D5BD0).copy(alpha = .16f), Color.Transparent)), CircleShape))
        Box(Modifier.size(240.dp).align(Alignment.CenterStart).offset(x = (-60).dp, y = 40.dp)
            .background(Brush.radialGradient(listOf(Color(0xFF6D5BD0).copy(alpha = .12f), Color.Transparent)), CircleShape))
        GlassBubble3D()
        // Iridescent floor pool
        Box(Modifier.size(width = 340.dp, height = 90.dp).align(Alignment.BottomCenter).offset(y = (-70).dp)
            .background(Brush.radialGradient(listOf(Color(0xFF5EE7FF).copy(alpha = .20f), Color(0xFFFF5FD2).copy(alpha = .10f), Color.Transparent)), CircleShape))

        var searchOpen by remember { mutableStateOf(false) }
        var query by remember { mutableStateOf("") }
        val searchFocus = remember { FocusRequester() }
        LaunchedEffect(searchOpen) { if (searchOpen) searchFocus.requestFocus() }

        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(visible = searchOpen, modifier = Modifier.weight(1f)) {
                    Row(
                        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(999.dp))
                            .background(GlassBrush).border(1.dp, Edge, RoundedCornerShape(999.dp))
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text("Cari akun…", color = Color.White.copy(alpha = .55f), fontSize = 15.sp)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.fillMaxWidth().focusRequester(searchFocus),
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                                cursorBrush = SolidColor(Badge),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                            )
                        }
                    }
                }
                if (searchOpen) Spacer(Modifier.width(12.dp))
                GlassCircle(
                    Modifier.clickable {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    }
                ) { Icon(Icons.Filled.Search, "Cari akun", tint = Color.White) }
                Spacer(Modifier.width(12.dp))
                GlassCircle { Icon(Icons.Filled.Settings, null, tint = Color.White) }
            }
            Spacer(Modifier.height(22.dp))
            Text("Akun", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            val accounts = listOf(
                Triple("NFD", "Aktif sekarang", Color(0xFF0EA5E9)),
                Triple("Blackxda", "Siap dipakai", Color(0xFFF59E0B)),
                Triple("Eosxda", "Siap dipakai", Color(0xFF2DD4BF)),
                Triple("Rocky", "Siap dipakai", Color(0xFF818CF8)),
            )
            val shown = accounts.filter { it.first.contains(query, ignoreCase = true) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.weight(1f)) {
                items(shown) { (name, status, color) -> AccountCard(name, status, color) }
                item { Spacer(Modifier.height(96.dp)) }
            }
        }

        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp).fillMaxWidth()
                .clip(RoundedCornerShape(999.dp)).background(GlassBrush)
                .border(1.dp, Edge, RoundedCornerShape(999.dp))
                .padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Home, null, tint = Badge)
            Icon(Icons.Filled.Person, null, tint = Color.White.copy(alpha = .75f))
            Box(Modifier.size(46.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8)))),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, null, tint = Color.White)
            }
            Icon(Icons.Filled.Search, null, tint = Color.White.copy(alpha = .75f))
            Icon(Icons.Filled.Settings, null, tint = Color.White.copy(alpha = .75f))
        }
    }
}

@Composable
private fun GlassCircle(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.size(48.dp).clip(CircleShape).background(GlassBrush)
        .border(1.dp, Edge, CircleShape), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun AccountCard(name: String, status: String, color: Color) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GlassBrush)
            .border(1.dp, Edge, RoundedCornerShape(16.dp)).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(58.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = .55f))))
            .border(1.dp, Edge, CircleShape), contentAlignment = Alignment.Center) {
            Text(name.take(1), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(status, color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
        }
        Box(Modifier.size(10.dp).clip(CircleShape).background(Badge))
    }
}


@Composable
private fun GlassBubble3D() {
    val transition = rememberInfiniteTransition(label = "bubble-float")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble-phase"
    )
    Canvas(Modifier.fillMaxSize()) {
        // Small bubble drifting slowly in the empty area below the accounts,
        // so it never covers the account cards.
        val driftX = sin(phase) * size.minDimension * 0.045f
        val driftY = cos(phase) * size.minDimension * 0.060f
        val center = Offset(size.width * 0.72f + driftX, size.height * 0.73f + driftY)
        val radius = size.minDimension * 0.20f
        // Soft blue halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF6D5BD0).copy(alpha = .14f), Color.Transparent),
                center = center, radius = radius * 1.35f
            ), radius = radius * 1.35f, center = center
        )
        // Thin-film body: mostly clear, colour gathers toward rim (fresnel feel)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.Transparent,
                0.62f to Color(0xFF5EE7FF).copy(alpha = .03f),
                0.86f to Color(0xFFFF5FD2).copy(alpha = .10f),
                0.97f to Color(0xFFFFC94A).copy(alpha = .16f),
                1f to Color.White.copy(alpha = .22f),
                center = center, radius = radius
            ), radius = radius, center = center
        )
        // Iridescent fresnel rim
        val rim = Brush.sweepGradient(
            listOf(
                Color(0xFF5EE7FF), Color(0xFFFF5FD2), Color(0xFFFFC94A),
                Color(0xFF7DF3FF), Color(0xFFFF7AD9), Color(0xFF5EE7FF)
            ), center = center
        )
        drawCircle(brush = rim, radius = radius, center = center, style = Stroke(width = 3.5f))
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(Color.White.copy(alpha = .55f), Color.Transparent, Color(0xFF5EE7FF).copy(alpha = .45f), Color.Transparent, Color.White.copy(alpha = .55f)),
                center = center
            ),
            radius = radius - 7f, center = center, style = Stroke(width = 10f)
        )
        // Two studio window highlights
        drawArc(
            color = Color.White.copy(alpha = .85f), startAngle = 205f, sweepAngle = 52f, useCenter = false,
            topLeft = Offset(center.x - radius * .82f, center.y - radius * .82f),
            size = Size(radius * 1.64f, radius * 1.64f),
            style = Stroke(width = 9f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFBFF3FF).copy(alpha = .55f), startAngle = 118f, sweepAngle = 28f, useCenter = false,
            topLeft = Offset(center.x - radius * .78f, center.y - radius * .78f),
            size = Size(radius * 1.56f, radius * 1.56f),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
        // Small secondary bubbles
        listOf(
            Triple(size.width * .14f + cos(phase) * 14f, size.height * .72f + sin(phase) * 18f, 34f),
            Triple(size.width * .88f + sin(phase + 2f) * 10f, size.height * .60f + cos(phase + 2f) * 14f, 24f),
            Triple(size.width * .16f + sin(phase + 4f) * 8f, size.height * .16f + cos(phase + 4f) * 12f, 18f)
        ).forEach { (x, y, r) ->
            drawCircle(color = Color.White.copy(alpha = .35f), radius = r, center = Offset(x, y), style = Stroke(width = 2f))
            drawArc(color = Color.White.copy(alpha = .8f), startAngle = 200f, sweepAngle = 60f, useCenter = false,
                topLeft = Offset(x - r * .8f, y - r * .8f), size = Size(r * 1.6f, r * 1.6f),
                style = Stroke(width = 3f, cap = StrokeCap.Round))
        }
    }
}
