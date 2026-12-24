package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralNeon
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Hogyan játszd?",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium,
                color = VinylGold
            )
            Text(
                text = "Csak egy dal kell, s egy jó barát...",
                style = MaterialTheme.typography.titleMedium,
                color = WarmCream.copy(alpha = 0.85f)
            )
            RuleItem(
                icon = Icons.Rounded.VisibilityOff,
                tint = VinylGold,
                title = "1. Szpojlervédelem",
                body = "Minden kör elején átadod a telefont. A zenei részlet közvetlenül az alkalmazáson belül indul el, miközben a képernyő elrejti a címet, az előadót és az évszámot."
            )
            RuleItem(
                icon = Icons.Rounded.AutoAwesome,
                tint = MintTurntable,
                title = "2. Idővonal és Évszám-csapda",
                body = "Pontos elhelyezés = +2 pont és a kártya az idővonaladon marad. Ha csak 1 évvel tévedtél a szomszédos kártyához képest, az Évszám-csapda +1 részpontot ment. Ha az előadót is bemondtad: +1 bónusz!"
            )
            RuleItem(
                icon = Icons.Rounded.SwapHoriz,
                tint = MintTurntable,
                title = "Csere zseton",
                body = "Nem ismerős a szám? Kérj helyette újat a pakliból!"
            )
            RuleItem(
                icon = Icons.Rounded.ElectricBolt,
                tint = CoralNeon,
                title = "Duplázás (All-in)",
                body = "Biztos vagy benne? Aktiváld tippelés előtt: találatnál dupla pont (+4 pt), téves tippnél -1 pont és elég a kártya."
            )
            RuleItem(
                icon = Icons.Rounded.Bolt,
                tint = VinylGold,
                title = "Lopás / Blokkolás",
                body = "Miután az aktív játékos rögzítette a helyet, a többiek rátehetik a zsetonjukat egy másik pozícióra. Ha ő hibázik és te találsz, tiéd a kártya (+2 pt)!"
            )
            RuleItem(
                icon = Icons.Rounded.Timer,
                tint = ElectricViolet,
                title = "Intro-párbaj & Hangszeres",
                body = "Különleges körökben 3 másodperces intro-időzítővel vagy karaoke/hangszeres tipp segítségével kell eltalálni a korszakot."
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VinylGold,
                    contentColor = ObsidianCanvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Értettem, játsszunk!", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RuleItem(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QuitGameDialog(
    onConfirmQuit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = "Kilépés a meccsből?",
                color = WarmCream,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "A folyamatban lévő játszma állása elveszik. Biztosan vissza akarsz térni a beállításokhoz?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmQuit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralNeon,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Kilépés", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Folytatás", color = WarmCream)
            }
        }
    )
}
