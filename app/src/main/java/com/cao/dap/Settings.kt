package com.cao.dap

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PetKind(val label: String, val alias: String) {
    CAPY("Capybara", "com.cao.dap.LauncherCapy"),
    OTTER("Rái cá", "com.cao.dap.LauncherOtter"),
    BOTH("Cả hai", "com.cao.dap.LauncherBoth"),
}

/** Thú cưng đang nuôi. Đổi thú cưng thì đổi luôn icon ngoài màn hình chính. */
object PetChoice {
    var kind by mutableStateOf(PetKind.CAPY)
        private set

    fun init(context: Context) {
        val name = prefs(context).getString("pet", PetKind.CAPY.name)
        kind = PetKind.entries.firstOrNull { it.name == name } ?: PetKind.CAPY
    }

    fun choose(context: Context, k: PetKind) {
        if (k == kind) return
        kind = k
        prefs(context).edit().putString("pet", k.name).apply()
        LauncherIcon.apply(context, k)
    }

    private fun prefs(context: Context) = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
}

/** Mỗi icon là một activity-alias; bật cái cần dùng, tắt mấy cái còn lại. */
object LauncherIcon {
    fun apply(context: Context, k: PetKind) {
        val pm = context.packageManager
        // Bật cái mới trước để lúc nào cũng còn ít nhất một icon.
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, k.alias),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        PetKind.entries.filter { it != k }.forEach {
            pm.setComponentEnabledSetting(
                ComponentName(context.packageName, it.alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}

@Composable
fun SettingsScreen(onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {}
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Đóng", tint = Color.White)
            }
            Text("Cài đặt", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(Modifier.height(20.dp))
        Text("Thú cưng", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            "Bé sống cạnh đĩa than. Đổi thú cưng thì icon ngoài màn hình chính cũng đổi theo.",
            fontSize = 12.sp, color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PetKind.entries.forEach { k ->
                PetCard(k, selected = PetChoice.kind == k, accent = accent, modifier = Modifier.weight(1f)) {
                    PetChoice.choose(context, k)
                }
            }
        }
        if (PetChoice.kind == PetKind.BOTH) {
            Spacer(Modifier.height(8.dp))
            Text("Mẹo: thử pause nhạc rồi xem hai đứa ngủ 🤫", fontSize = 12.sp, color = accent)
        }

        Spacer(Modifier.height(28.dp))
        Text("Giao diện", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        ThemeRow("Mặc định", "Xanh lá kiểu Spotify", Color(0xFF1ED760), selected = CapyMode.theme == 0, accent = accent) {
            CapyMode.set(context, 0)
        }
        ThemeRow("Capy", "Nâu cam ấm áp", Color(0xFFE39A55), selected = CapyMode.theme == 1, accent = accent) {
            CapyMode.set(context, 1)
        }
        ThemeRow("Giáng sinh", "Đỏ ấm và xanh thông 🎄", Color(0xFFE5484D), selected = CapyMode.theme == 2, accent = accent) {
            CapyMode.set(context, 2)
        }
        ThemeRow("Sắp có", "Đang phát triển", Color(0xFF555555), selected = false, accent = accent, enabled = false) {}
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PetCard(k: PetKind, selected: Boolean, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(2.dp, if (selected) accent else Color.Transparent, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(72.dp)) { drawPetPortrait(k) }
        Spacer(Modifier.height(6.dp))
        Text(k.label, color = if (selected) accent else Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ThemeRow(
    name: String, desc: String, swatch: Color, selected: Boolean, accent: Color,
    enabled: Boolean = true, onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(2.dp, if (selected) accent else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp)
            .alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(26.dp).clip(RoundedCornerShape(50)).background(swatch))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Color.White, fontSize = 15.sp)
            Text(desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        if (selected) Text("✓", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
