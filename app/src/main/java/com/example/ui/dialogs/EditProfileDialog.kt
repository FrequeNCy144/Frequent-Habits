package com.example.ui.dialogs
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.theme.*

@Composable
fun EditProfileDialog(
    userName: String,
    profileImageUri: String,
    language: String,
    accentColor: Color = PrimaryViolet,
    onSaveName: (String) -> Unit,
    onChangePhoto: () -> Unit,
    onDismiss: () -> Unit
) {
    var tempUserName by remember(userName) { mutableStateOf(userName) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
        ) { palette ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = tr(language, "Profil bearbeiten", "პროფილის რედაქტირება", "编辑个人主页", "Edit Profile", "Modifier le profil"),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = CircleShape,
                        color = palette.elevatedBg,
                        border = BorderStroke(if (palette.isEInk) 1.5.dp else 2.dp, palette.accent)
                    ) {
                        if (profileImageUri.isNotEmpty()) {
                            AsyncImage(
                                model = profileImageUri,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Avatar Placeholder",
                                    tint = palette.accentLuminous,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    FrequencySecondaryButton(
                        text = tr(language, "Foto ändern", "ფოტოს შეცვლა", "更换照片", "Change photo", "Changer la photo"),
                        onClick = onChangePhoto,
                        accentColor = accentColor,
                        textColor = palette.accentLuminous,
                        iconPainter = painterResource(id = R.drawable.ic_camera),
                        iconTint = palette.accentLuminous,
                        borderColor = palette.accent.copy(alpha = if (palette.isEInk) 0.75f else 0.7f),
                        minHeight = 44.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "edit_profile_change_photo_button"
                    )
                }

                AppTextField(
                    value = tempUserName,
                    onValueChange = { tempUserName = it },
                    labelText = tr(language, "Name", "სახელი", "名称", "Name", "Nom"),
                    placeholderText = tr(language, "Dein Name...", "შენი სახელი...", "你的名字...", "Your name...", "Votre nom..."),
                    singleLine = true,
                    containerColor = palette.inputBg,
                    testTag = "edit_profile_name_input"
                )

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        onSaveName(tempUserName)
                        onDismiss()
                    },
                    accentColor = accentColor,
                    dismissTestTag = "edit_profile_cancel_button",
                    confirmTestTag = "edit_profile_save_button"
                )
            }
        }
    }
}
