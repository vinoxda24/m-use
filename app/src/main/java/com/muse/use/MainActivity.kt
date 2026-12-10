package com.muse.use

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Edge = Color.White.copy(alpha = 0.50f)
private val Badge = Color(0xFF38BDF8)
private val GlassBrush = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.05f))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Badge)) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF070B1D)) {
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
                    listOf(Color(0xFF0A1030), Color(0xFF070B1D), Color(0xFF0B0620))
                )
            )
    ) {
        // Ambient glows like the HTML radial gradients
        Box(Modifier.size(340.dp).offset(x = (-90).dp, y = (-110).dp)
            .background(Brush.radialGradient(listOf(Color(0xFF3B5BFF).copy(alpha = .50f), Color.Transparent)), CircleShape))
        Box(Modifier.size(320.dp).align(Alignment.TopEnd).offset(x = 110.dp, y = 40.dp)
            .background(Brush.radialGradient(listOf(Color(0xFFA855F7).copy(alpha = .38f), Color.Transparent)), CircleShape))
        Box(Modifier.size(360.dp).align(Alignment.BottomCenter).offset(y = 150.dp)
            .background(Brush.radialGradient(listOf(Color(0xFF14B8A6).copy(alpha = .32f), Color.Transparent)), CircleShape))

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
                GlassCircle(
                    Modifier.clickable {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    }
                ) { Icon(Icons.Filled.Search, "Cari akun", tint = Color.White) }
                Spacer(Modifier.width(12.dp))
                GlassCircle { Icon(Icons.Filled.Settings, null, tint = Color.White) }
            }
            AnimatedVisibility(visible = searchOpen) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
                            .background(GlassBrush).border(1.dp, Edge, RoundedCornerShape(999.dp))
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, null, tint = Color.White.copy(alpha = .7f))
                        Spacer(Modifier.width(10.dp))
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
                        Icon(
                            Icons.Filled.Close, "Tutup pencarian",
                            tint = Color.White.copy(alpha = .7f),
                            modifier = Modifier.clickable { searchOpen = false; query = "" }
                        )
                    }
                }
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
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(GlassBrush)
            .border(1.dp, Edge, RoundedCornerShape(28.dp)).padding(18.dp),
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
