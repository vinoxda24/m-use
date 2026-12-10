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
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.blur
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
    listOf(Color.White.copy(alpha = 0.018f), Color.White.copy(alpha = 0.008f))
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
            // Background hitam pekat seperti referensi Salt Player,
            // glow ungu redup kecil di atasnya.
            .background(Color.Black)
    ) {
        val transition = rememberInfiniteTransition(label = "salt-glass")
        val phase by transition.animateFloat(0f, (Math.PI * 2).toFloat(),
            infiniteRepeatable(tween(90000, easing = LinearEasing), RepeatMode.Restart), label = "phase")
        DynamicLightBackground(phase, listOf(Color(0xFF7C3AED), Color(0xFF6D28D9), Color(0xFF9333EA)))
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
                AnimatedVisibility(
                    visible = searchOpen, modifier = Modifier.weight(1f),
                    enter = expandHorizontally(tween(300)) + fadeIn(tween(300)),
                    exit = shrinkHorizontally(tween(250)) + fadeOut(tween(250))
                ) {
                    Row(
                        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(999.dp))
                            .liquidGlass(phase, 999.dp)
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
                GlassCircle(phase, onClick = {
                    searchOpen = !searchOpen
                    if (!searchOpen) query = ""
                }) { Icon(Icons.Filled.Search, "Cari akun", tint = Color.White) }
                Spacer(Modifier.width(12.dp))
                GlassCircle(phase) { Icon(Icons.Filled.Settings, null, tint = Color.White) }
            }
            Spacer(Modifier.height(22.dp))
            // Opsi tata letak kek Muse Multi: Card 1 lebar 1 kolom,
            // Card 2 tumpuk kecil 2 kolom, Card 3 kecil 3 kolom,
            // Card 4 list pendek 1 kolom. Label cukup "Card".
            var cardLayout by rememberSaveable { mutableStateOf(2) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Akun", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Card", color = Color.White.copy(alpha = .80f), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Row(Modifier.liquidGlass(phase, 999.dp).padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    (1..4).forEach { option ->
                        val selected = cardLayout == option
                        Box(
                            Modifier.size(28.dp)
                                .then(if (selected) Modifier.liquidGlass(phase, 999.dp, tint = Color(0xFFB7A6F2))
                                      else Modifier.clip(CircleShape))
                                .clickable { cardLayout = option },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$option", color = if (selected) Color.Black else Color.White,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // List kontak login: model tumpuk kecil 2 kolom, rincian akun
            // seperti screenshot Bos (nama, muse.ai, sesi/cookie, kuota
            // Weekly & Additional, sync, dibuka, durasi, terakhir, Buka).
            val accounts = listOf(
                AccountLogin("NFD", Color(0xFF0EA5E9), weekly = 100, additional = 0,
                    sync = "Sync 10 Des, 16:05", opened = "10x dibuka", duration = "2m",
                    lastOpened = "10-12-2026, 16:05"),
                AccountLogin("Fer do", Color(0xFFB7A6F2), weekly = 58, additional = 0,
                    sync = "Sync 10 Des, 17:50", opened = "34x dibuka", duration = "28m",
                    lastOpened = "10-12-2026, 17:50"),
                AccountLogin("Blackxda", Color(0xFFF59E0B), weekly = 42, additional = 0,
                    sync = "Sync 10 Des, 17:12", opened = "18x dibuka", duration = "14m",
                    lastOpened = "10-12-2026, 17:12"),
                AccountLogin("Eosxda", Color(0xFF2DD4BF), weekly = 91, additional = 12,
                    sync = "Sync 10 Des, 16:48", opened = "22x dibuka", duration = "19m",
                    lastOpened = "10-12-2026, 16:48"),
                AccountLogin("Rocky", Color(0xFF818CF8), weekly = 27, additional = 0,
                    sync = "Sync 10 Des, 15:30", opened = "7x dibuka", duration = "5m",
                    lastOpened = "10-12-2026, 15:30"),
            )
            val shown = accounts.filter { it.name.contains(query, ignoreCase = true) }
            LazyVerticalGrid(
                columns = GridCells.Fixed(when (cardLayout) { 1, 4 -> 1; 3 -> 3; else -> 2 }),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(shown) { account ->
                    if (cardLayout == 4) AccountRowShort(account, phase)
                    else AccountCard(account, phase, compact = cardLayout == 3)
                }
            }
        }

        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp).fillMaxWidth()
                .liquidGlass(phase, 999.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircle(phase, size = 40.dp) { Icon(Icons.Filled.Home, null, tint = Color.White) }
            GlassCircle(phase, size = 40.dp) { Icon(Icons.Filled.Person, null, tint = Color.White) }
            // Tombol utama: glass prominent bertint, ala .glassProminent.
            Box(Modifier.size(46.dp).liquidGlass(phase, 999.dp, tint = Badge),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, null, tint = Color.White)
            }
            GlassCircle(phase, size = 40.dp) { Icon(Icons.Filled.Search, null, tint = Color.White) }
            GlassCircle(phase, size = 40.dp) { Icon(Icons.Filled.Settings, null, tint = Color.White) }
        }
    }
}

@Composable
private fun GlassCircle(phase: Float, onClick: (() -> Unit)? = null, size: androidx.compose.ui.unit.Dp = 48.dp, content: @Composable () -> Unit) {
    // Interactive glass: menyusut + shimmer halus saat ditekan, ala .interactive().
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, tween(150), label = "glass-press")
    var modifier = Modifier.size(size).graphicsLayer { scaleX = scale; scaleY = scale }
    if (onClick != null) modifier = modifier.clickable(interaction, indication = null, onClick = onClick)
    Box(modifier.liquidGlass(phase, 999.dp, pressed = pressed, emphasized = true), contentAlignment = Alignment.Center) { content() }
}

private data class AccountLogin(
    val name: String,
    val color: Color,
    val weekly: Int,
    val additional: Int,
    val sync: String,
    val opened: String,
    val duration: String,
    val lastOpened: String,
)

@Composable
private fun AccountCard(account: AccountLogin, phase: Float, compact: Boolean = false) {
    // Kartu kecil radius 16dp, glass konsisten v0.1.11-15 (base hitam
    // 0.58->0.48, overlay putih tipis, border 0.5dp, specular/rim redup).
    Column(
        Modifier.fillMaxWidth().liquidGlass(phase, 16.dp, emphasized = true).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(account.color, account.color.copy(alpha = .55f))))
                .border(0.5.dp, Edge, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Text(account.name.take(1), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
            Text(account.name, color = Color.White, fontSize = 15.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Filled.MoreVert, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text("muse.ai", color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
        if (compact) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusChip("● Sesi Aktif")
                StatusChip("Cookie Tersimpan")
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusChip("● Sesi Aktif")
                StatusChip("Cookie Tersimpan")
            }
        }
        // Kotak kuota token
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(0.5.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("Kuota Token", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(account.sync, color = Color.White.copy(alpha = .72f), fontSize = 10.sp)
            QuotaBar("Weekly", account.weekly)
            QuotaBar("Additional", account.additional)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(account.opened, color = Color.White, fontSize = 10.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.Schedule, null, tint = Color.White.copy(alpha = .72f),
                        modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(account.duration, color = Color.White.copy(alpha = .80f), fontSize = 10.sp, maxLines = 1)
                }
                Text(account.lastOpened, color = Color.White.copy(alpha = .72f), fontSize = 9.sp, maxLines = 1)
            }
            Box(Modifier.liquidGlass(phase, 999.dp, tint = Color(0xFFB7A6F2))
                .padding(horizontal = 14.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text("Buka", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AccountRowShort(account: AccountLogin, phase: Float) {
    // Card 4: list pendek 1 kolom.
    Row(
        Modifier.fillMaxWidth().liquidGlass(phase, 16.dp, emphasized = true).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).aspectRatio(1f).clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(account.color, account.color.copy(alpha = .55f))))
            .border(0.5.dp, Edge, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Text(account.name.take(1), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(account.name, color = Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.width(8.dp))
                Text("muse.ai · ● Sesi Aktif", color = Color.White.copy(alpha = .72f),
                    fontSize = 11.sp, maxLines = 1)
            }
            QuotaBar("Weekly", account.weekly)
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.liquidGlass(phase, 999.dp, tint = Color(0xFFB7A6F2))
            .padding(horizontal = 14.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
            Text("Buka", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusChip(text: String) {
    Box(Modifier.clip(RoundedCornerShape(999.dp))
        .background(Color.White.copy(alpha = 0.08f))
        .padding(horizontal = 6.dp, vertical = 3.dp)) {
        Text(text, color = Color.White.copy(alpha = .88f), fontSize = 8.sp, maxLines = 1)
    }
}

@Composable
private fun QuotaBar(label: String, percent: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("$percent% used", color = Color.White.copy(alpha = .80f), fontSize = 10.sp)
        }
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.08f))) {
            if (percent > 0) {
                Box(Modifier.fillMaxWidth(percent.coerceIn(0, 100) / 100f).fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    // Merah kalau >=90%, selain itu lavender seperti screenshot.
                    .background(if (percent >= 90) Color(0xFFF43F5E) else Color(0xFFB7A6F2)))
            }
        }
    }
}


@Composable
private fun DynamicLightBackground(phase: Float, lightColors: List<Color>) {
    Canvas(Modifier.fillMaxSize().blur(36.dp)) {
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
            w * (0.62f + 0.22f * kotlin.math.sin(phase.toDouble()).toFloat()),
            h * (0.30f + 0.15f * kotlin.math.cos(phase.toDouble()).toFloat()),
            w * 0.26f, 0.10f)
        // Glow biru berlawanan arah
        glow(lightColors[1],
            w * (0.32f + 0.20f * kotlin.math.cos((phase + 2.1f).toDouble()).toFloat()),
            h * (0.55f + 0.16f * kotlin.math.sin((phase + 2.1f).toDouble()).toFloat()),
            w * 0.22f, 0.07f)
        // Glow violet kecil di bawah. Frekuensi harus bilangan bulat dari phase
        // (1x) supaya posisi di akhir loop (phase=2π) persis sama dengan awal
        // (phase=0) — frekuensi pecahan bikin cahaya lompat saat loop restart.
        glow(lightColors[2],
            w * (0.52f + 0.24f * kotlin.math.sin((phase + 4.0f).toDouble()).toFloat()),
            h * (0.78f + 0.08f * kotlin.math.cos((phase + 4.0f).toDouble()).toFloat()),
            w * 0.18f, 0.06f)
    }
}

// Liquid Glass (skill liquid-glass, prinsip Apple diterjemahkan ke Compose):
// glass hanya untuk layer navigasi/kontrol (search, settings, bottom bar),
// kartu rincian akun kecil radius 16dp memakai glass yang sama. Semua elemen glass berbagi satu phase
// cahaya yang sama (setara GlassEffectContainer) supaya specular konsisten.
// Tint transparan + specular pool redup mengikuti cahaya + rim glint tepi atas
// + border gradien terang-gelap (refraksi tepi).
private fun Modifier.liquidGlass(
    phase: Float,
    radius: androidx.compose.ui.unit.Dp,
    pressed: Boolean = false,
    tint: Color? = null,
    emphasized: Boolean = false,
): Modifier {
    val shape = RoundedCornerShape(radius)
    val shift = 0.5f + 0.5f * kotlin.math.sin(phase.toDouble()).toFloat()
    return this
        .clip(shape)
        .background(Brush.linearGradient(
            if (tint != null) listOf(tint.copy(alpha = 0.55f), tint.copy(alpha = 0.42f))
            else if (emphasized) listOf(Color.Black.copy(alpha = 0.38f), Color.Black.copy(alpha = 0.28f))
            else listOf(Color.Black.copy(alpha = 0.58f), Color.Black.copy(alpha = 0.48f))))
        .background(Brush.linearGradient(
            if (emphasized) listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.02f))
            else listOf(Color.White.copy(alpha = 0.018f), Color.White.copy(alpha = 0.008f), Color.White.copy(alpha = 0.004f)),
            start = Offset(shift * 300f, 0f), end = Offset(300f - shift * 300f, 300f)))
        .border(if (emphasized) 0.75.dp else 0.5.dp, Brush.linearGradient(
            if (emphasized) listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.14f))
            else listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.02f), Color.White.copy(alpha = 0.04f))),
            shape)
        .drawWithContent {
            drawContent()
            val r = radius.toPx().coerceAtMost(size.height / 2f)
            // Focal specular pool bergerak
            val cx = size.width * (0.25f + 0.5f * shift)
            drawRoundRect(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = if (pressed) 0.09f else if (emphasized) 0.06f else 0.015f), Color.Transparent),
                    center = Offset(cx, 0f), radius = size.width * 0.55f),
                size = size, cornerRadius = CornerRadius(r, r))
            // Rim glint tepi atas
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (pressed) 0.11f else if (emphasized) 0.08f else 0.025f), Color.Transparent),
                    startY = 0f, endY = size.height * 0.35f),
                size = Size(size.width, size.height * 0.35f),
                cornerRadius = CornerRadius(r, r))
        }
}
