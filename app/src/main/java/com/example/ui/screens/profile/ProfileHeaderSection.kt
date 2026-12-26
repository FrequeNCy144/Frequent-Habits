package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tr
import com.example.ui.theme.*

@Composable
fun ProfileTopBar(
    language: String,
    accentColor: Color,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onModeStatusClick: (() -> Unit)? = null,
    onOverviewClick: (() -> Unit)? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = palette.accentLuminous

    Box(
        modifier = modifier.then(
            if (onOverviewClick != null) {
                Modifier.clickable(
                    interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = onOverviewClick
                )
            } else {
                Modifier
            }
        )
    ) {
        FrequencySubpageHeader(
            title = tr(language, "Erfolge", "მიღწევები", "成就", "Achievements", "Succès"),
            subtitle = subtitle,
            accentColor = accentColor,
            isMainTabTitle = true,
            leadingContent = if (onModeStatusClick != null) {
                {
                    FrequencyIconButton(
                        onClick = onModeStatusClick,
                        accentColor = accentColor,
                        testTag = "profile_mode_status_button"
                    ) { _ ->
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = tr(
                                language,
                                "Modus & Regeln",
                                "რეჟიმი და წესები",
                                "模式与规则",
                                "Mode & Rules",
                                "Mode & Règles"
                            ),
                            tint = effectiveAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            trailingContent = {
                FrequencyIconButton(
                    onClick = onSettingsClick,
                    accentColor = accentColor,
                    testTag = "profile_settings_button"
                ) { _ ->
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = tr(language, "Einstellungen", "პარამეტრები", "设置", "Settings", "Paramètres"),
                        tint = effectiveAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )
    }
}

@Composable
fun ProfileAvatarAndProgressCard(
    userName: String,
    profileImageUri: String?,
    accentColor: Color,
    totalUnlockedCount: Int,
    totalPossibleCount: Int,
    language: String,
    onEditNameClick: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar & Name
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .border(2.dp, accentColor, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(palette.cardBg)
                    .clickable { onEditNameClick() },
                contentAlignment = Alignment.Center
            ) {
                if (!profileImageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = profileImageUri,
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Picture Placeholder",
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onEditNameClick() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                if (userName.isBlank()) {
                    Text(
                        text = tr(language, "Name festlegen", "სახელის მითითება", "设置昵称", "Set Name", "Définir un nom"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 20.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Name",
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = userName,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 20.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Unlocked Count Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.CardShape
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Erfolge freigeschaltet", "მიღწევები განბლოკილია", "已解锁成就", "Achievements Unlocked", "Succès débloqués"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "$totalUnlockedCount / $totalPossibleCount",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) Color(0xFFD97706) else HabitYellow
                    )
                }
                val progressFraction = if (totalPossibleCount > 0) totalUnlockedCount.toFloat() / totalPossibleCount.toFloat() else 0f
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isEInk) Color(0xFFD97706) else HabitYellow,
                    trackColor = palette.elevatedBg
                )
            }
        }
    }
}
