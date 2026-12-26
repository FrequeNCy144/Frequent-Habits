package com.example.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.tr
import com.example.ui.theme.*
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun WebDavQrScannerDialog(
    lang: String,
    accentColor: Color = PrimaryViolet,
    onQrScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (hasCameraPermission) {
                    CameraPreviewWithScanner(
                        onQrScanned = onQrScanned,
                        lang = lang,
                        accentColor = accentColor
                    )
                } else {
                    CameraPermissionRationale(
                        lang = lang,
                        accentColor = accentColor,
                        onRequestPermission = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onDismiss = onDismiss
                    )
                }

                // Close Button Top-End
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .testTag("close_qr_scanner_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close scanner",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewWithScanner(
    onQrScanned: (String) -> Unit,
    lang: String,
    accentColor: Color = PrimaryViolet
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasDetected by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                val executor = Executors.newSingleThreadExecutor()

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    val reader = MultiFormatReader().apply {
                        setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
                    }

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        if (hasDetected) {
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        val buffer = imageProxy.planes[0].buffer
                        val data = ByteArray(buffer.remaining())
                        buffer.get(data)
                        val width = imageProxy.width
                        val height = imageProxy.height

                        val source = PlanarYUVLuminanceSource(
                            data, width, height, 0, 0, width, height, false
                        )
                        val bitmap = BinaryBitmap(HybridBinarizer(source))

                        try {
                            val result = reader.decodeWithState(bitmap)
                            val text = result.text
                            if (!text.isNullOrBlank() && !hasDetected) {
                                hasDetected = true
                                previewView.post {
                                    onQrScanned(text)
                                }
                            }
                        } catch (_: Exception) {
                            // Frame doesn't contain a decoded QR code, continue scanning
                        } finally {
                            reader.reset()
                            imageProxy.close()
                        }
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay with cutout reticle
        ScannerOverlay(accentColor = accentColor)

        // Instructions banner at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp, start = 24.dp, end = 24.dp)
                .background(Color.Black.copy(alpha = 0.74f), RoundedCornerShape(FrequencyShapes.CardRadius))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(FrequencyShapes.CardRadius))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tr(
                    lang,
                    "Nextcloud QR-Code im Rahmen zentrieren",
                    "მოათავსეთ QR-კოდი ჩარჩოში",
                    "请将 Nextcloud 二维码对准框内",
                    "Align Nextcloud QR code inside frame",
                    "Centrez le QR code Nextcloud dans le cadre"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    lang,
                    "Tipp: In Nextcloud unter Einstellungen → Sicherheit → 'Neues App-Passwort'",
                    "Nextcloud: პარამეტრები → უსაფრთხოება → აპის პაროლი",
                    "提示：Nextcloud 在 设置 → 安全 → 新建应用密码",
                    "Hint: In Nextcloud go to Settings → Security → 'New app password'",
                    "Astuce : Dans Nextcloud, Paramètres → Sécurité → 'Nouveau mot de passe d\\'application'"
                ),
                fontFamily = FrequencyBodyFontFamily,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScannerOverlay(accentColor: Color = PrimaryViolet) {
    val cornerColor = if (LocalEInkMode.current) lerp(accentColor, Color.White, 0.2f) else accentColor
    Canvas(modifier = Modifier.fillMaxSize()) {
        val boxSize = size.minDimension * 0.7f
        val left = (size.width - boxSize) / 2f
        val top = (size.height - boxSize) / 2f
        val reticleRect = Rect(Offset(left, top), Size(boxSize, boxSize))

        val path = Path().apply {
            addRoundRect(RoundRect(reticleRect, CornerRadius(20.dp.toPx(), 20.dp.toPx())))
        }

        // Dark dimming around cutout
        clipPath(path, clipOp = ClipOp.Difference) {
            drawRect(color = Color(0x99000000))
        }

        // Reticle Corners
        val strokeWidth = 4.dp.toPx()
        val cornerLength = 32.dp.toPx()

        // Top-left
        drawLine(cornerColor, Offset(left, top), Offset(left + cornerLength, top), strokeWidth)
        drawLine(cornerColor, Offset(left, top), Offset(left, top + cornerLength), strokeWidth)

        // Top-right
        drawLine(cornerColor, Offset(left + boxSize, top), Offset(left + boxSize - cornerLength, top), strokeWidth)
        drawLine(cornerColor, Offset(left + boxSize, top), Offset(left + boxSize, top + cornerLength), strokeWidth)

        // Bottom-left
        drawLine(cornerColor, Offset(left, top + boxSize), Offset(left + cornerLength, top + boxSize), strokeWidth)
        drawLine(cornerColor, Offset(left, top + boxSize), Offset(left, top + boxSize - cornerLength), strokeWidth)

        // Bottom-right
        drawLine(cornerColor, Offset(left + boxSize, top + boxSize), Offset(left + boxSize - cornerLength, top + boxSize), strokeWidth)
        drawLine(cornerColor, Offset(left + boxSize, top + boxSize), Offset(left + boxSize, top + boxSize - cornerLength), strokeWidth)
    }
}

@Composable
private fun CameraPermissionRationale(
    lang: String,
    accentColor: Color = PrimaryViolet,
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val luminousTint = lerp(accentColor, Color.White, 0.26f)
    val badgeBg = accentColor.copy(alpha = 0.2f)
    val badgeBorder = accentColor.copy(alpha = 0.45f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(badgeBg, CircleShape)
                .border(1.dp, badgeBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                tint = luminousTint,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = tr(
                lang,
                "Kamera-Berechtigung erforderlich",
                "საჭიროა კამერის ნებართვა",
                "需要相机权限以扫描二维码",
                "Camera permission required",
                "Permission caméra requise"
            ),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = tr(
                lang,
                "Um den Nextcloud QR-Code mit den Zugangsdaten einzulesen, wird kurz Zugriff auf die Kamera benötigt. Die Erkennung läuft 100% lokal auf dem Gerät (FOSS).",
                "QR-კოდის დასასკანერებლად საჭიროა კამერა. დამუშავება ხდება 100% ლოკალურად.",
                "用于扫描 Nextcloud 生成的登录二维码。扫描完全在本地完成，保护隐私 (100% FOSS)。",
                "To scan the Nextcloud credentials QR code, camera access is needed. Processing is 100% local on device (FOSS).",
                "Pour scanner le QR code Nextcloud, l\\'accès à la caméra est nécessaire. Traitement 100% local (FOSS)."
            ),
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        FrequencyPrimaryButton(
            text = tr(lang, "Kamera erlauben", "ნებართვის მიცემა", "开启相机权限", "Allow Camera", "Autoriser la caméra"),
            onClick = onRequestPermission,
            accentColor = accentColor,
            containerColor = effectiveAccent,
            contentColor = onAccentColor,
            modifier = Modifier.fillMaxWidth(),
            testTag = "grant_camera_permission_button"
        )

        Spacer(modifier = Modifier.height(10.dp))

        FrequencySecondaryButton(
            text = tr(lang, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
            onClick = onDismiss,
            accentColor = accentColor,
            containerColor = Color.Transparent,
            borderColor = Color.White.copy(alpha = 0.35f),
            textColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
