package com.example.gerakpulih.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.ui.theme.ForestGreen

/** Judul layar, dengan tombol kembali bila [onBack] diisi. */
@Composable
fun ScreenTitle(text: String, onBack: (() -> Unit)? = null) {
    Column {
        if (onBack != null) TextButton(onClick = onBack) { Text("← Kembali") }
        Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

/** Kartu putih bersudut 24dp, bisa diklik bila [onClick] diisi. */
@Composable
fun WhiteCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = CardDefaults.cardColors(containerColor = Color.White)
    val shape = MaterialTheme.shapes.large
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors) { Column(Modifier.padding(16.dp), content = content) }
    } else {
        Card(modifier = modifier, shape = shape, colors = colors) { Column(Modifier.padding(16.dp), content = content) }
    }
}

/** Kartu hijau tua untuk ringkasan. */
@Composable
fun GreenCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = ForestGreen, contentColor = Color.White),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

/** Tombol utama: kapsul hijau tua setinggi 56dp. */
@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, shape = CircleShape, modifier = modifier.fillMaxWidth().height(56.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

/** Tombol pilihan: hijau tua bila terpilih, bergaris bila tidak. */
@Composable
fun ChoiceButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (selected) {
        Button(onClick = onClick, shape = CircleShape, modifier = modifier.height(48.dp)) { Text(text) }
    } else {
        OutlinedButton(onClick = onClick, shape = CircleShape, modifier = modifier.height(48.dp)) { Text(text) }
    }
}

/** Kartu putih berisi angka besar (repetisi, sudut, durasi). */
@Composable
fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    WhiteCard(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun Side.label(): String = if (this == Side.LEFT) "Lengan kiri" else "Lengan kanan"

/** 78 detik -> "01:18". */
fun formatTime(sec: Int): String = "%02d:%02d".format(sec / 60, sec % 60)