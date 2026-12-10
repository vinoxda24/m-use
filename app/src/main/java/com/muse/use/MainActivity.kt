package com.muse.use

import android.app.WallpaperManager
import android.os.Bundle
import android.os.Handler
import android.os.Build
import android.os.Looper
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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NeueEinstellung = FontFamily(
    Font(R.font.neue_thin, FontWeight.Thin),
    Font(R.font.neue_extra_light, FontWeight.ExtraLight),
    Font(R.font.neue_light, FontWeight.Light),
    Font(R.font.neue_regular, FontWeight.Normal),
    Font(R.font.neue_medium, FontWeight.Medium),
    Font(R.font.neue_semi_bold, FontWeight.SemiBold),
    Font(R.font.neue_bold, FontWeight.Bold),
    Font(R.font.neue_extra_bold, FontWeight.ExtraBold),
    Font(R.font.neue_black, FontWeight.Black),
)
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
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                    CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = NeueEinstellung)) {
                        LiquidGlassScreen()
                    }
                }
            }
        }
    }
}


// Warna cahaya ngikut wallpaper HP: ambil warna dominan wallpaper sistem
// (primary/secondary/tertiary), fallback ungu/biru kalau tidak tersedia.
@Composable
private fun rememberWallpaperColors(): List<Color> {
    val context = LocalContext.current
    val fallback = listOf(Color(0xFF7C3AED), Color(0xFF2563EB), Color(0xFF9333EA))
    var colors by remember { mutableStateOf(fallback) }
    DisposableEffect(context) {
        val wm = WallpaperManager.getInstance(context)
        fun refresh() {
            val wc = if (Build.VERSION.SDK_INT >= 27) runCatching {
                wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            }.getOrNull() else null
            if (wc != null) {
                colors = listOf(
                    Color(wc.primaryColor.toArgb()),
                    wc.secondaryColor?.let { Color(it.toArgb()) } ?: fallback[1],
                    wc.tertiaryColor?.let { Color(it.toArgb()) } ?: fallback[2],
                )
            }
        }
        refresh()
        val listener = WallpaperManager.OnColorsChangedListener { _, which ->
            if (which and WallpaperManager.FLAG_SYSTEM != 0) refresh()
        }
        if (Build.VERSION.SDK_INT >= 27) runCatching { wm.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper())) }
        onDispose { if (Build.VERSION.SDK_INT >= 27) runCatching { wm.removeOnColorsChangedListener(listener) } }
    }
    return colors
}

@Composable
private fun LiquidGlassScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            // Lapisan paling bawah: wallpaper HP (windowShowWallpaper).
            // Di atasnya scrim gelap lebih pekat biar teks tetap kebaca,
            // lalu cahaya dinamis + glass.
            .background(Color.Black.copy(alpha = 0.45f))
    ) {
        val transition = rememberInfiniteTransition(label = "salt-glass")
        val phase by transition.animateFloat(0f, (Math.PI * 2).toFloat(),
            infiniteRepeatable(tween(40000, easing = LinearEasing), RepeatMode.Restart), label = "phase")
        DynamicLightBackground(phase, rememberWallpaperColors())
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
                            .saltGlass(phase, 999.dp)
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text("Cari akun…", color = Color.White.copy(alpha = .72f), fontSize = 15.sp)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.fillMaxWidth().focusRequester(searchFocus),
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 15.sp, fontFamily = NeueEinstellung),
                                cursorBrush = SolidColor(Badge),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                            )
                        }
                    }
                }
                if (searchOpen) Spacer(Modifier.width(12.dp))
                GlassCircle(phase,
                    Modifier.clickable {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    }
                ) { Icon(Icons.Filled.Search, "Cari akun", tint = Color.White) }
                Spacer(Modifier.width(12.dp))
                GlassCircle(phase) { Icon(Icons.Filled.Settings, null, tint = Color.White) }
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
                items(shown) { (name, status, color) -> AccountCard(name, status, color, phase) }
                item { Spacer(Modifier.height(96.dp)) }
            }
        }

        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp).fillMaxWidth()
                .saltGlass(phase, 999.dp)
                .padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Home, null, tint = Badge)
            Icon(Icons.Filled.Person, null, tint = Color.White.copy(alpha = .92f))
            Box(Modifier.size(46.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8)))),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, null, tint = Color.White)
            }
            Icon(Icons.Filled.Search, null, tint = Color.White.copy(alpha = .92f))
            Icon(Icons.Filled.Settings, null, tint = Color.White.copy(alpha = .92f))
        }
    }
}

@Composable
private fun GlassCircle(phase: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.size(48.dp).saltGlass(phase, 999.dp), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun AccountCard(name: String, status: String, color: Color, phase: Float) {
    Row(
        Modifier.fillMaxWidth().saltGlass(phase, 16.dp).padding(18.dp),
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
            Text(status, color = Color.White.copy(alpha = .80f), fontSize = 13.sp)
        }
        Box(Modifier.size(10.dp).clip(CircleShape).background(Badge))
    }
}



@Composable
private fun DynamicLightBackground(phase: Float, lightColors: List<Color>) {
    Canvas(Modifier.fillMaxSize()) {
        fun glow(color: Color, cx: Float, cy: Float, radius: Float, alpha: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }
        val w = size.width; val h = size.height
        // Glow ungu besar jalan pelan diagonal, seperti cahaya dinamis Salt Player
        glow(lightColors[0],
            w * (0.72f + 0.28f * kotlin.math.sin(phase.toDouble()).toFloat()),
            h * (0.22f + 0.18f * kotlin.math.cos(phase.toDouble()).toFloat()),
            w * 0.42f, 0.30f)
        // Glow biru berlawanan arah
        glow(lightColors[1],
            w * (0.18f + 0.24f * kotlin.math.cos((phase + 2.1f).toDouble()).toFloat()),
            h * (0.55f + 0.20f * kotlin.math.sin((phase + 2.1f).toDouble()).toFloat()),
            w * 0.38f, 0.24f)
        // Glow violet kecil di bawah. Frekuensi harus bilangan bulat dari phase
        // (1x) supaya posisi di akhir loop (phase=2π) persis sama dengan awal
        // (phase=0) — frekuensi pecahan bikin cahaya lompat saat loop restart.
        glow(lightColors[2],
            w * (0.55f + 0.30f * kotlin.math.sin((phase + 4.0f).toDouble()).toFloat()),
            h * (0.88f + 0.08f * kotlin.math.cos((phase + 4.0f).toDouble()).toFloat()),
            w * 0.30f, 0.20f)
    }
}

// Glass ala Salt Player: tint transparan + specular pool bergerak mengikuti cahaya
// dinamis + rim glint di tepi atas + border gradien terang-gelap (refraksi tepi).
private fun Modifier.saltGlass(phase: Float, radius: androidx.compose.ui.unit.Dp): Modifier {
    val shape = RoundedCornerShape(radius)
    val shift = 0.5f + 0.5f * kotlin.math.sin(phase.toDouble()).toFloat()
    return this
        .clip(shape)
        .background(Brush.linearGradient(
            listOf(Color.Black.copy(alpha = 0.48f), Color.Black.copy(alpha = 0.36f))))
        .background(Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.04f)),
            start = Offset(shift * 300f, 0f), end = Offset(300f - shift * 300f, 300f)))
        .border(1.dp, Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.20f))),
            shape)
        .drawWithContent {
            drawContent()
            val r = radius.toPx().coerceAtMost(size.height / 2f)
            // Focal specular pool bergerak
            val cx = size.width * (0.25f + 0.5f * shift)
            drawRoundRect(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, 0f), radius = size.width * 0.55f),
                size = size, cornerRadius = CornerRadius(r, r))
            // Rim glint tepi atas
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    startY = 0f, endY = size.height * 0.35f),
                size = Size(size.width, size.height * 0.35f),
                cornerRadius = CornerRadius(r, r))
        }
}
