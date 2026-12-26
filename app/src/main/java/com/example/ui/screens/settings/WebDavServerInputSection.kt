package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

private enum class WebDavHelpField {
    SERVER_URL,
    USERNAME,
    SYNC_FOLDER,
    PASSWORD
}

@Composable
fun WebDavServerInputSection(
    lang: String,
    serverUrl: String,
    onServerUrlChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    syncFolder: String,
    onSyncFolderChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onToggleShowPassword: () -> Unit,
    onOpenQrScanner: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp

    var activeHelpField by remember { mutableStateOf<WebDavHelpField?>(null) }

    // Quick Nextcloud QR Setup Card
    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(strokeWidth, if (isEInk) palette.border else effectiveAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenQrScanner() }
            .testTag("scan_nextcloud_qr_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(effectiveAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = onAccentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(lang, "Nextcloud QR-Code scannen", "Nextcloud QR სკანირება", "扫描 Nextcloud 二维码", "Scan Nextcloud QR Code", "Scanner le QR Code Nextcloud"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary
                )
                Text(
                    text = tr(lang, "Unter Sicherheit → Neues App-Passwort", "უსაფრთხოება → აპის პაროლი", "在 Nextcloud 安全设置中生成", "Under Security → New App Password", "Sous Sécurité → Nouveau mot de passe"),
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 11.sp,
                    color = palette.mutedMeta
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
    }

    // Section Header
    Text(
        text = tr(lang, "Server-Verbindung", "სერვერის კავშირი", "服务器连接", "Server Connection", "Connexion au serveur"),
        fontFamily = FrequencyDisplayFontFamily,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = iconTint
    )

    // Field 1: Server URL / Domain with Info Button
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabelWithInfo(
            label = tr(lang, "Server URL oder Domain", "სერვერის URL ან დომენი", "服务器 URL 或域名", "Server URL or Domain", "URL du serveur ou domaine"),
            onInfoClick = { activeHelpField = WebDavHelpField.SERVER_URL },
            testTag = "info_button_server_url",
            accentColor = accentColor
        )

        AppTextField(
            value = serverUrl,
            onValueChange = onServerUrlChange,
            placeholderText = "cloud.example.com",
            singleLine = true,
            accentColor = accentColor,
            leadingIcon = {
                Icon(Icons.Default.Dns, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            },
            testTag = "webdav_url_input"
        )
    }

    // Field 2: Username / E-Mail (stacked vertically for full width)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabelWithInfo(
            label = tr(lang, "Benutzer / E-Mail", "მომხმარებელი / ელფოსტა", "用户名 / 邮箱", "User / Email", "Utilisateur / E-mail"),
            onInfoClick = { activeHelpField = WebDavHelpField.USERNAME },
            testTag = "info_button_username",
            accentColor = accentColor
        )
        AppTextField(
            value = username,
            onValueChange = onUsernameChange,
            placeholderText = "user@example.com",
            singleLine = true,
            accentColor = accentColor,
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            },
            testTag = "webdav_user_input"
        )
    }

    // Field 3: Sync Folder (stacked vertically for full width)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabelWithInfo(
            label = tr(lang, "Sync-Ordner", "საქაღალდე", "同步目录", "Sync Folder", "Dossier de sync"),
            onInfoClick = { activeHelpField = WebDavHelpField.SYNC_FOLDER },
            testTag = "info_button_sync_folder",
            accentColor = accentColor
        )
        AppTextField(
            value = syncFolder,
            onValueChange = onSyncFolderChange,
            placeholderText = "Habits",
            singleLine = true,
            accentColor = accentColor,
            leadingIcon = {
                Icon(Icons.Default.Folder, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            },
            testTag = "webdav_folder_input"
        )
    }

    // Field 4: Password / App-Token with Info Button (No redundant subtitle text)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabelWithInfo(
            label = tr(lang, "Passwort / App-Token", "პაროლი / აპის ტოკენი", "密码 / App Token", "Password / App Token", "Mot de passe / Token"),
            onInfoClick = { activeHelpField = WebDavHelpField.PASSWORD },
            testTag = "info_button_password",
            accentColor = accentColor
        )
        AppTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholderText = "••••••••••••",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            accentColor = accentColor,
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            },
            trailingIcon = {
                IconButton(onClick = onToggleShowPassword) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = TextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            testTag = "webdav_password_input"
        )
    }

    // Dedicated Field Help Dialog
    when (activeHelpField) {
        WebDavHelpField.SERVER_URL -> {
            FieldHelpDialog(
                title = tr(lang, "Server-URL oder Domain", "სერვერის მისამართი", "服务器地址说明", "Server URL or Domain", "URL du serveur ou domaine"),
                icon = Icons.Default.Dns,
                onDismiss = { activeHelpField = null },
                confirmText = tr(lang, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                accentColor = accentColor
            ) {
                HelpPoint(
                    title = tr(lang, "Was gehört hier rein?", "რა უნდა ჩაიწეროს?", "该字段填写什么？", "What goes here?", "Que mettre ici ?"),
                    desc = tr(
                        lang,
                        "Gib einfach die Web-Adresse deines Cloud-Speichers ein (z. B. cloud.beispiel.de oder https://mein-nas.de).",
                        "შეიყვანეთ თქვენი ღრუბლოვანი საცავის მისამართი (მაგ. cloud.example.com).",
                        "直接输入您云盘的域名或网址（例如 cloud.example.com 或 https://my-nas.org）。",
                        "Simply enter the web address of your cloud storage (e.g. cloud.example.com or https://my-nas.org).",
                        "Entrez simplement l'adresse web de votre stockage cloud (ex. cloud.example.com)."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Automatische Erkennung", "ავტო-ამოცნობა", "智能自动检测", "Auto-Detection", "Détection automatique"),
                    desc = tr(
                        lang,
                        "Du musst keinen komplizierten Pfad wie '/remote.php/dav/files/...' eingeben! Die App erkennt Nextcloud, ownCloud und Standard-WebDAV automatisch im Hintergrund.",
                        "რთული გზების მითითება საჭირო არაა. აპლიკაცია ავტომატურად პოულობს WebDAV მისამართს.",
                        "无需手动输入冗长的路径（如 /remote.php/dav/...），系统在后台全自动探测 Nextcloud 与标准 WebDAV。",
                        "No need to enter complex paths like '/remote.php/dav/...'. The app auto-detects Nextcloud, ownCloud, and generic WebDAV in the background.",
                        "Pas besoin de saisir des chemins complexes. L'application résout automatiquement Nextcloud et WebDAV en arrière-plan."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "HTTPS & Eigene Ports", "HTTPS და პორტები", "HTTPS 协议与端口", "HTTPS & Custom Ports", "HTTPS et ports"),
                    desc = tr(
                        lang,
                        "Das sichere 'https://' wird automatisch vorangestellt. Wenn dein NAS einen speziellen Port nutzt (z. B. Synology Port 5006), hänge ihn einfach an: mein-nas.de:5006.",
                        "https:// ავტომატურად დაემატება. თუ NAS იყენებს სპეციალურ პორტს, მიუთითეთ იგი (მაგ. mein-nas.de:5006).",
                        "系统会自动补充 https:// 安全协议。若群晖等 NAS 采用自定义端口，可在域名后直接添加（如 nas.local:5006）。",
                        "Secure 'https://' is prefixed automatically. If your NAS uses a custom port, simply append it: mynas.com:5006.",
                        "https:// est ajouté automatiquement. Si votre NAS utilise un port particulier, ajoutez-le : mon-nas.fr:5006."
                    ),
                    accentColor = accentColor
                )
            }
        }
        WebDavHelpField.USERNAME -> {
            FieldHelpDialog(
                title = tr(lang, "Benutzername & E-Mail", "მომხმარებელი და ელფოსტა", "用户名与邮箱", "Username & Email", "Nom d'utilisateur et e-mail"),
                icon = Icons.Default.Person,
                onDismiss = { activeHelpField = null },
                confirmText = tr(lang, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                accentColor = accentColor
            ) {
                HelpPoint(
                    title = tr(lang, "Nextcloud", "Nextcloud", "Nextcloud 网盘", "Nextcloud", "Nextcloud"),
                    desc = tr(
                        lang,
                        "Bei Nextcloud kannst du deinen Benutzernamen (z. B. 'alex') ODER deine hinterlegte E-Mail-Adresse verwenden. Beides wird voll unterstützt.",
                        "Nextcloud-ზე შეგიძლიათ გამოიყენოთ როგორც მომხმარებლის სახელი, ისე რეგისტრირებული ელფოსტა.",
                        "在 Nextcloud 中，您可以输入用户名（如 alex）或账户绑定的登录邮箱，两者均可完美识别。",
                        "For Nextcloud, you can use either your username (e.g. 'alex') OR your registered email address. Both are fully supported.",
                        "Pour Nextcloud, vous pouvez utiliser votre nom d'utilisateur OU votre adresse e-mail."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Andere Server (Synology, QNAP, NAS, Apache)", "სხვა სერვერები (NAS)", "其他 NAS 服务器", "Other Servers (Synology, QNAP, NAS)", "Autres serveurs (NAS, Synology)"),
                    desc = tr(
                        lang,
                        "Wichtig: Bei den meisten anderen WebDAV-Servern funktioniert KEINE E-Mail-Adresse! Trage dort den tatsächlichen System-Benutzernamen deines Server-Benutzerkontos ein.",
                        "ყურადღება: სხვა NAS სერვერებზე ელფოსტა არ იმუშავებს! შეიყვანეთ სერვერის სისტემური სახელი.",
                        "重要提示：群晖 (Synology)、威联通 (QNAP) 或自建 Apache 服务器通常不支持邮箱登录，请务必填写系统的本地用户名。",
                        "Important: Most other WebDAV servers do NOT accept email addresses! Enter the exact system username of your server account.",
                        "Important : La plupart des autres serveurs NAS n'acceptent PAS les e-mails ! Entrez le nom d'utilisateur système exact."
                    ),
                    accentColor = accentColor
                )
            }
        }
        WebDavHelpField.SYNC_FOLDER -> {
            FieldHelpDialog(
                title = tr(lang, "Sync-Ordner", "სინქრონიზაციის საქაღალდე", "同步目录设置", "Sync Folder", "Dossier de synchronisation"),
                icon = Icons.Default.Folder,
                onDismiss = { activeHelpField = null },
                confirmText = tr(lang, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                accentColor = accentColor
            ) {
                HelpPoint(
                    title = tr(lang, "Freie Namenswahl", "სახელის არჩევა", "自由自定义命名", "Choose Any Name", "Choix du nom"),
                    desc = tr(
                        lang,
                        "Du kannst dir den Ordnernamen völlig frei aussuchen (z. B. 'Habits', 'FrequentHabits' oder 'Backups/Habits'). Standardmäßig ist 'Habits' voreingestellt.",
                        "საქაღალდის სახელი შეგიძლიათ თავისუფლად აირჩიოთ (მაგ. 'Habits'). ნაგულისხმევია 'Habits'.",
                        "您可以自由指定文件夹名称（如 Habits、DailyBackup 或 Backups/Habits），默认预设为“Habits”。",
                        "You can freely choose any folder name (e.g. 'Habits', 'FrequentHabits', or 'Backups/Habits'). Default is 'Habits'.",
                        "Vous pouvez choisir librement le nom du dossier (ex. 'Habits', 'Sauvegardes/Habits')."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Automatische Erstellung", "ავტო-შექმნა", "自动在云端创建", "Automatic Creation", "Création automatique"),
                    desc = tr(
                        lang,
                        "Falls der Ordner auf deinem Cloud-Speicher noch nicht existiert, legt die App ihn beim ersten Synchronisieren vollautomatisch für dich an.",
                        "თუ საქაღალდე სერვერზე ჯერ არ არსებობს, აპლიკაცია მას პირველივე სინქრონიზაციისას ავტომატურად შექმნის.",
                        "若该文件夹在云盘中尚不存在，首次同步时应用会自动在云端创建，无需您手动新建。",
                        "If the folder does not exist on your cloud storage yet, the app creates it automatically during the first sync.",
                        "Si le dossier n'existe pas encore, l'application le créera automatiquement lors de la première synchronisation."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Saubere Trennung", "მონაცემთა იზოლაცია", "隔离与安全", "Clean Separation", "Séparation propre"),
                    desc = tr(
                        lang,
                        "Durch den separaten Ordner bleiben deine Gewohnheits-Sicherungen isoliert und vermischen sich nicht mit deinen anderen Cloud-Dateien.",
                        "ცალკე საქაღალდე უზრუნველყოფს თქვენი მონაცემების სუფთა დაცვას სხვა ფაილებისგან.",
                        "独立的文件夹可确保习惯备份与您的其他照片、文档安全隔离，条理清晰。",
                        "A dedicated folder keeps your habit backups organized and cleanly separated from other cloud documents.",
                        "Un dossier dédié garde vos données d'habitudes isolées de vos autres documents."
                    ),
                    accentColor = accentColor
                )
            }
        }
        WebDavHelpField.PASSWORD -> {
            FieldHelpDialog(
                title = tr(lang, "Passwort & App-Token", "პაროლი და აპის ტოკენი", "密码与应用令牌", "Password & App Token", "Mot de passe et Token"),
                icon = Icons.Default.Lock,
                onDismiss = { activeHelpField = null },
                confirmText = tr(lang, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                accentColor = accentColor
            ) {
                HelpPoint(
                    title = tr(lang, "Nextcloud: Eigenes App-Passwort (Empfohlen)", "Nextcloud: აპის პაროლი", "Nextcloud：专属应用密码 (推荐)", "Nextcloud: Dedicated App Password (Recommended)", "Nextcloud : Mot de passe d'app (Recommandé)"),
                    desc = tr(
                        lang,
                        "Besonders wenn 2-Faktor-Authentifizierung (2FA) aktiv ist oder um dein Hauptpasswort zu schützen:\n1. Öffne Nextcloud im Browser\n2. Gehe auf 'Einstellungen → Sicherheit'\n3. Scrolle zu 'Geräte & Sitzungen'\n4. Vergib einen Namen (z. B. 'Habits') und klicke auf 'Neues App-Passwort erstellen'\n5. Trage das generierte Passwort hier ein.",
                        "განსაკუთრებით 2FA-ს დროს:\n1. გახსენით Nextcloud ბრაუზერში\n2. გადადით 'პარამეტრები → უსაფრთხოება'\n3. მოძებნეთ 'მოწყობილობები და სესიები'\n4. შექმენით ახალი აპის პაროლი და ჩაწერეთ აქ.",
                        "特别当开启了双重验证 (2FA) 或为了保护主密码安全：\n1. 浏览器登录 Nextcloud\n2. 打开“个人设置 → 安全”\n3. 找到“设备与会话”\n4. 输入名称（如 Habits）并点击“创建新应用密码”\n5. 将生成的专用密码粘贴至此处。",
                        "Especially if 2-Factor Authentication (2FA) is enabled or to safeguard your master password:\n1. Open Nextcloud in your browser\n2. Go to 'Settings → Security'\n3. Scroll down to 'Devices & Sessions'\n4. Enter a name (e.g. 'Habits') and create a new app password\n5. Paste the generated token here.",
                        "Particulièrement si la 2FA est activée ou pour protéger votre mot de passe principal :\n1. Ouvrez Nextcloud dans votre navigateur\n2. Allez dans 'Paramètres → Sécurité'\n3. Déroulez jusqu'à 'Appareils & sessions'\n4. Créez un mot de passe d'appli (ex. 'Habits')\n5. Copiez-le ici."
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Schneller per QR-Code", "QR კოდით შევსება", "扫描二维码快速填入", "Quick Scan via QR Code", "Scan rapide par QR Code"),
                    desc = tr(
                        lang,
                        "Nextcloud zeigt beim Erstellen des App-Passworts direkt einen QR-Code an. Du kannst ihn ganz einfach oben mit 'Nextcloud QR-Code scannen' einlesen – Domain, Benutzer und Passwort werden automatisch ausgefüllt!",
                        "Nextcloud აჩვენებს QR კოდს. შეგიძლიათ პირდაპირ დაასკანიროთ ზემოთ არსებული ღილაკით!",
                        "Nextcloud 生成应用密码时会同时显示二维码，点击顶部的“扫描 Nextcloud 二维码”即可一键自动填入域名、用户和密码！",
                        "Nextcloud displays a QR code when creating the app password. Simply tap 'Scan Nextcloud QR Code' above to auto-fill everything!",
                        "Nextcloud affiche un code QR lors de la création. Cliquez en haut sur 'Scanner le QR Code' pour tout remplir en un clic !"
                    ),
                    accentColor = accentColor
                )
                HelpPoint(
                    title = tr(lang, "Andere Server & NAS", "სხვა სერვერები", "其他 NAS / WebDAV 服务器", "Other Servers & NAS", "Autres serveurs & NAS"),
                    desc = tr(
                        lang,
                        "Bei Synology, QNAP oder Linux/Apache trägst du dein reguläres Benutzerpasswort bzw. das für WebDAV freigegebene Kennwort ein.",
                        "სხვა სერვერებზე შეიყვანეთ თქვენი ჩვეულებრივი მომხმარებლის ან WebDAV პაროლი.",
                        "对于群晖、威联通或自建服务器，直接输入您的普通用户密码或分配给 WebDAV 权限的密码。",
                        "For Synology, QNAP, or Linux/Apache, simply enter your standard user password or WebDAV password.",
                        "Pour Synology, QNAP ou Linux/Apache, entrez votre mot de passe utilisateur standard."
                    ),
                    accentColor = accentColor
                )
            }
        }
        null -> { /* Dialog geschlossen */ }
    }
}

@Composable
private fun FieldLabelWithInfo(
    label: String,
    onInfoClick: () -> Unit,
    testTag: String,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedMeta,
            fontWeight = FontWeight.SemiBold
        )
        InfoIconButton(
            title = label,
            explanation = "",
            onClick = { _, _ -> onInfoClick() },
            accentColor = accentColor,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun FieldHelpDialog(
    title: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    confirmText: String,
    accentColor: Color = PrimaryViolet,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) { palette ->
            val iconTint = palette.accentLuminous
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = title,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )

                FrequencyPrimaryButton(
                    text = confirmText,
                    onClick = onDismiss,
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dismiss_field_help_dialog"
                )
            }
        }
    }
}

@Composable
private fun HelpPoint(
    title: String,
    desc: String,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val titleTint = palette.accentLuminous
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = "• $title",
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = titleTint
        )
        Text(
            text = desc,
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = palette.mutedMeta,
            lineHeight = 17.sp
        )
    }
}
