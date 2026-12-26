package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.AppBg
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun FolderPendingCatchUpBadge(
    folderId: Int,
    pendingCount: Int,
    amberTint: Color,
    isLightMode: Boolean,
    language: String,
    onClick: (() -> Unit)?
) {
    val isEInk = LocalEInkMode.current
    val badgeText = if (pendingCount == 1) {
        tr(language, "1 offen", "1 ღია", "1项待补", "1 open", "1 ouvert")
    } else {
        tr(language, "$pendingCount offen", "$pendingCount ღია", "${pendingCount}项待补", "$pendingCount open", "$pendingCount ouverts")
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(
                if (isEInk) AppBg else amberTint.copy(alpha = if (isLightMode) 0.14f else 0.18f)
            )
            .border(
                width = if (isEInk) 1.dp else 0.9.dp,
                color = if (isEInk) amberTint.copy(alpha = 0.85f) else amberTint.copy(alpha = 0.55f),
                shape = RoundedCornerShape(7.dp)
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else Modifier
            )
            .padding(horizontal = 6.dp, vertical = 1.dp)
            .testTag("folder_pending_badge_$folderId")
    ) {
        StreakFlameIcon(
            streak = 1,
            hasPendingPastDays = true,
            isPerfectDay = false,
            contentDescription = "Pending catch-up",
            size = 11.5.dp
        )
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            ),
            fontWeight = FontWeight.Bold,
            color = amberTint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun FolderEmptyBodyCard(
    themeColor: Color,
    coloredFolderCards: Boolean,
    language: String
) {
    val isEInk = LocalEInkMode.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            .background(
                color = when {
                    isEInk -> Color.White
                    coloredFolderCards -> Color.Black.copy(alpha = 0.15f)
                    else -> themeColor.copy(alpha = 0.03f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (isEInk) themeColor.copy(alpha = 0.65f) else themeColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 16.dp, horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = HabitIconMapping.getIcon("folder"),
                contentDescription = null,
                tint = if (isEInk) themeColor else themeColor.copy(alpha = 0.65f),
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = tr(language, "Dieser Ordner ist noch leer", "ეს საქაღალდე ჯერ ცარიელია", "此文件夹仍为空", "This folder is empty"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = tr(
                    language,
                    "Weise Gewohnheiten beim Erstellen oder Bearbeiten diesem Ordner zu.",
                    "მიაკუთვნეთ ჩვევები ამ საქაღალდეს მათი შექმნისას ან რედაქტირებისას.",
                    "在创建或编辑习惯时将其分配到此文件夹。",
                    "Assign habits to this folder when creating or editing them."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
