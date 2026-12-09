package com.cao.dap

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EqScreen(onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val green = colors.primary

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {}
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Đóng", tint = Color.White)
            }
            Text(
                "Equalizer", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = EqManager.enabled,
                onCheckedChange = { EqManager.toggleEnabled(it) },
                enabled = EqManager.ready,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = green,
                ),
            )
        }

        if (!EqManager.ready) {
            Spacer(Modifier.height(24.dp))
            Text("EQ chưa sẵn sàng. Phát thử một bài rồi mở lại nhé.", color = colors.onSurfaceVariant)
            return@Column
        }

        Spacer(Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (EqManager.currentPreset == -1) {
                item { PresetPill("Tùy chỉnh", selected = true) {} }
            }
            itemsIndexed(EqManager.presets) { i, p ->
                PresetPill(p.name, EqManager.currentPreset == i) { EqManager.usePreset(i) }
            }
        }

        Spacer(Modifier.height(20.dp))
        EqManager.freqsHz.forEachIndexed { i, hz ->
            val db = EqManager.gains.getOrElse(i) { 0f }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(fmtHz(hz), modifier = Modifier.width(48.dp), color = colors.onSurfaceVariant, fontSize = 13.sp)
                Slider(
                    value = db,
                    onValueChange = { EqManager.changeBand(i, it) },
                    valueRange = EqManager.MIN_DB..EqManager.MAX_DB,
                    enabled = EqManager.enabled,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = green,
                        inactiveTrackColor = colors.surfaceVariant,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    fmtDb(db), modifier = Modifier.width(60.dp),
                    textAlign = TextAlign.End, color = colors.onSurfaceVariant, fontSize = 13.sp,
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Khi tăng dải nào, app tự hạ đầu vào một chút để khỏi méo tiếng, nên có thể bro cần tăng âm lượng lên.",
            fontSize = 12.sp, color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { EqManager.reset() }) { Text("Đưa về phẳng", color = green) }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PresetPill(name: String, selected: Boolean, onClick: () -> Unit) {
    val green = MaterialTheme.colorScheme.primary
    Text(
        name,
        fontSize = 13.sp,
        color = if (selected) Color.Black else Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) green else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

private fun fmtHz(hz: Int): String = if (hz >= 1000) "${hz / 1000}k" else "$hz"

private fun fmtDb(db: Float): String = (if (db > 0f) "+" else "") + "%.1f dB".format(db)
