package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

@Composable
fun SyncErrorDialog(
    errorLog: String,
    isEInk: Boolean = false,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val resolvedEInk = isEInk || palette.isEInk
    var copied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .padding(vertical = 16.dp)
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.DialogShape,
                    borderColor = if (resolvedEInk) Color.Black else FailedRed.copy(alpha = 0.45f),
                    borderWidth = if (resolvedEInk) 1.5.dp else 1.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (resolvedEInk) Color.Black else FailedRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Sync-Fehler aufgetreten",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (resolvedEInk) Color.Black else TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Bei der Synchronisation mit deinem WebDAV-Server ist ein Fehler aufgetreten. Du kannst das Fehlerprotokoll kopieren und teilen:",
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 13.sp,
                    color = if (resolvedEInk) Color.Black else TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(
                            color = if (resolvedEInk) Color(0xFFF3F4F6) else palette.inputBg,
                            shape = FrequencyShapes.ControlShape
                        )
                        .border(
                            width = 1.dp,
                            color = if (resolvedEInk) Color.Black else palette.border,
                            shape = FrequencyShapes.ControlShape
                        )
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = errorLog.ifBlank { "Kein detailliertes Fehlerprotokoll verfügbar." },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = if (resolvedEInk) Color.Black else TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrequencyPrimaryButton(
                        text = if (copied) "In Zwischenablage kopiert! ✓" else "Fehlerprotokoll kopieren",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("WebDAV Sync Fehlerprotokoll", errorLog)
                            clipboard.setPrimaryClip(clip)
                            copied = true
                            Toast.makeText(context, "Fehlerprotokoll in Zwischenablage kopiert! 📋", Toast.LENGTH_SHORT).show()
                        },
                        accentColor = accentColor,
                        containerColor = if (resolvedEInk) Color.Black else FailedRed,
                        contentColor = Color.White,
                        iconVector = Icons.Default.ContentCopy,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FrequencySecondaryButton(
                        text = "Schließen",
                        onClick = onDismiss,
                        accentColor = accentColor,
                        textColor = if (resolvedEInk) Color.Black else TextPrimary,
                        borderColor = if (resolvedEInk) Color.Black else palette.border,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
