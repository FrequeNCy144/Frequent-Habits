package com.example.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppCard
import com.example.ui.theme.TextSecondary
import com.example.tr

@Composable
fun StorySlotLockedDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onNavigateToSettings: () -> Unit,
    accentColor: Color,
    activeCount: Int,
    unlockedStorySlots: Int,
    language: String
) {
    if (!show) return

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = tr(language, "🔒 Slot gesperrt (Story-Modus)", "🔒 Slot Locked (Story Mode)"),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = tr(
                    language,
                    "Im Story-Modus kannst du erst eine weitere Gewohnheit erstellen, wenn du deinen nächsten Slot freigeschaltet hast:\n\n• Absolviere 30 Tage mit ≥ 85% Erfolgsquote\n• Aktuell: $activeCount / $unlockedStorySlots Slot belegt\n\nDu kannst in den Einstellungen auch jederzeit in das 'Freie Spiel' wechseln.",
                    "In Story Mode, you can only create another habit once you unlock your next slot:\n\n• Complete 30 days with ≥ 85% success rate\n• Currently: $activeCount / $unlockedStorySlots slot filled\n\nYou can also switch to 'Free Play' in settings at any time."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onNavigateToSettings,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Text(text = tr(language, "Zu den Einstellungen", "Go to Settings"), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = tr(language, "Verstanden", "Got it"), color = TextSecondary)
            }
        },
        containerColor = AppCard,
        shape = RoundedCornerShape(20.dp)
    )
}
