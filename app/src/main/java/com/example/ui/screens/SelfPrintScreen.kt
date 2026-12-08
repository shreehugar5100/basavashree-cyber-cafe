package com.example.ui.screens

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Queue
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppLanguage
import com.example.model.PrintJobStatus
import com.example.model.PrintQueueJob
import com.example.model.SelfPrintConfig
import com.example.model.SelfPrintDraft
import com.example.model.UploadedPrintFile
import com.example.ui.components.animatedGlowingBorder
import com.example.ui.components.pressBounceScale
import com.example.ui.components.pulseBadgeScale
import com.example.ui.theme.LocalBrandColors
import com.example.util.QrCodeGenerator
import com.example.util.SelfPrintEngine
import com.example.util.ShopActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SelfPrintTab {
    SHOP_QR,
    UPLOAD_FORM,
    PRINT_QUEUE
}

@Composable
fun SelfPrintScreen(
    language: AppLanguage,
    draft: SelfPrintDraft,
    printQueue: List<PrintQueueJob>,
    latestSubmittedJob: PrintQueueJob?,
    onBack: () -> Unit,
    onUpdateDraft: ((SelfPrintDraft) -> SelfPrintDraft) -> Unit,
    onAddFiles: (List<UploadedPrintFile>) -> Unit,
    onRemoveFile: (String) -> Unit,
    onAdjustFilePages: (String, Int) -> Unit,
    onSubmitJob: () -> PrintQueueJob,
    onMarkPrinted: (String) -> Unit,
    onRemoveQueueJob: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val scope = rememberCoroutineScope()

    var activeTab by rememberSaveable { mutableStateOf(SelfPrintTab.SHOP_QR) }
    var showPosterModal by rememberSaveable { mutableStateOf(false) }

    // Generate crisp offline-scannable QR Bitmap for https://qrseprint.in/print/SHOP_2B081C6F
    val qrBitmap = remember {
        QrCodeGenerator.generateBitmap(
            text = SelfPrintConfig.PORTAL_URL,
            sizePx = 640
        )
    }
    val qrImageBitmap = remember(qrBitmap) { qrBitmap.asImageBitmap() }

    // Zero-permission SAF multi-file picker for PDF, JPG, PNG, DOCX
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val inspected = withContext(Dispatchers.IO) {
                    uris.map { uri -> SelfPrintEngine.inspectDocumentUri(context, uri) }
                }
                onAddFiles(inspected)
            }
        }
    }

    // Zero-permission SAF PDF exporter for Shop Counter QR Poster
    val savePosterPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { targetUri ->
        if (targetUri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(targetUri)?.use { out ->
                            SelfPrintEngine.writeShopQrPosterPdf(qrBitmap, out)
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                Toast.makeText(
                    context,
                    if (ok) {
                        if (language == AppLanguage.KN) "QR ಪೋಸ್ಟರ್ PDF ಸೇವ್ ಆಗಿದೆ!" else "Shop QR Poster PDF saved!"
                    } else {
                        "Failed to save poster PDF"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val pendingCount = printQueue.count { it.status == PrintJobStatus.PENDING }

    val backdropModifier = if (showPosterModal && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(8.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(backdropModifier),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Header Row with Back Button + Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("self_print_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.KN) "QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ & ಅಪ್‌ಲೋಡ್" else "QR Self-Print & Upload",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "QR ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಅಥವಾ ಫೈಲ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ ತಕ್ಷಣ ಪ್ರಿಂಟ್ ಪಡೆಯಿರಿ"
                        } else {
                            "Scan shop QR or upload files directly for instant counter print"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3-Tab Segmented Switcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, brand.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SelfPrintTabButton(
                        selected = activeTab == SelfPrintTab.SHOP_QR,
                        icon = Icons.Rounded.QrCode2,
                        label = if (language == AppLanguage.KN) "QR ಪೋಸ್ಟರ್" else "Shop QR",
                        onClick = { activeTab = SelfPrintTab.SHOP_QR },
                        tag = "self_print_tab_qr",
                        modifier = Modifier.weight(1f)
                    )
                    SelfPrintTabButton(
                        selected = activeTab == SelfPrintTab.UPLOAD_FORM,
                        icon = Icons.Rounded.UploadFile,
                        label = if (language == AppLanguage.KN) "ಅಪ್‌ಲೋಡ್" else "Upload",
                        onClick = { activeTab = SelfPrintTab.UPLOAD_FORM },
                        tag = "self_print_tab_upload",
                        modifier = Modifier.weight(1f)
                    )
                    SelfPrintTabButton(
                        selected = activeTab == SelfPrintTab.PRINT_QUEUE,
                        icon = Icons.Rounded.Queue,
                        label = if (language == AppLanguage.KN) {
                            if (pendingCount > 0) "ಕ್ಯೂ ($pendingCount)" else "ಪ್ರಿಂಟ್ ಕ್ಯೂ"
                        } else {
                            if (pendingCount > 0) "Queue ($pendingCount)" else "Queue"
                        },
                        onClick = { activeTab = SelfPrintTab.PRINT_QUEUE },
                        tag = "self_print_tab_queue",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Animated Tab Body (Smooth fade-in + slide-up between Shop QR, Upload, and Queue)
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(
                        initialOffsetY = { it / 20 },
                        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMedium)
                    )) togetherWith fadeOut(tween(140))
                },
                label = "selfPrintTabTransition",
                modifier = Modifier.weight(1f)
            ) { currentTab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (currentTab) {
                        SelfPrintTab.SHOP_QR -> {
                            item(key = "shop_qr_poster_card") {
                                ShopQrPortalCard(
                                    language = language,
                                    qrImageBitmap = qrImageBitmap,
                                    onCopyLink = {
                                        ShopActions.copyToClipboard(
                                            context = context,
                                            label = "Basavashree Cyber Cafe Self-Print Link",
                                            text = SelfPrintConfig.PORTAL_URL,
                                            toastMessage = if (language == AppLanguage.KN) {
                                                "ಪ್ರಿಂಟ್ ಲಿಂಕ್ ಕಾಪಿ ಆಗಿದೆ!"
                                            } else {
                                                "Self-Print link copied!"
                                            }
                                        )
                                    },
                                    onOpenPortal = {
                                        ShopActions.openWebUrl(context, SelfPrintConfig.PORTAL_URL)
                                    },
                                    onPreviewPosterModal = { showPosterModal = true },
                                    onPrintPoster = {
                                        SelfPrintEngine.printShopQrPoster(context, qrBitmap)
                                    },
                                    onSavePosterPdf = {
                                        savePosterPdfLauncher.launch("Basavashree_Cyber_Cafe_QR_Poster.pdf")
                                    },
                                    onStartDirectUpload = { activeTab = SelfPrintTab.UPLOAD_FORM }
                                )
                            }
                        }

                    SelfPrintTab.UPLOAD_FORM -> {
                        item(key = "upload_form") {
                            SelfPrintUploadContent(
                                language = language,
                                draft = draft,
                                latestSubmittedJob = latestSubmittedJob,
                                onUpdateDraft = onUpdateDraft,
                                onPickFiles = {
                                    filePickerLauncher.launch(
                                        arrayOf(
                                            "application/pdf",
                                            "image/jpeg",
                                            "image/png",
                                            "application/msword",
                                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                        )
                                    )
                                },
                                onRemoveFile = onRemoveFile,
                                onAdjustFilePages = onAdjustFilePages,
                                onSubmitJob = {
                                    if (draft.customerName.isBlank() && draft.files.isEmpty()) {
                                        Toast.makeText(
                                            context,
                                            if (language == AppLanguage.KN) {
                                                "ದಯವಿಟ್ಟು ಹೆಸರು ನಮೂದಿಸಿ ಅಥವಾ ಫೈಲ್ ಆಯ್ಕೆಮಾಡಿ"
                                            } else {
                                                "Please enter your name or select at least one file"
                                            },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        val job = onSubmitJob()
                                        Toast.makeText(
                                            context,
                                            if (language == AppLanguage.KN) {
                                                "ಟೋಕನ್ ಸಿದ್ಧವಾಗಿದೆ: ${job.tokenId}"
                                            } else {
                                                "Print Token Generated: ${job.tokenId}"
                                            },
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                onOpenQueueTab = { activeTab = SelfPrintTab.PRINT_QUEUE }
                            )
                        }
                    }

                    SelfPrintTab.PRINT_QUEUE -> {
                        if (printQueue.isEmpty()) {
                            item(key = "empty_print_queue") {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, brand.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Print,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Text(
                                            text = if (language == AppLanguage.KN) {
                                                "ಪ್ರಿಂಟ್ ಕ್ಯೂ ಖಾಲಿಯಾಗಿದೆ"
                                            } else {
                                                "Shop Print Queue is Empty"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (language == AppLanguage.KN) {
                                                "ಗ್ರಾಹಕರು ಫೈಲ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ ಸಲ್ಲಿಸಿದ ತಕ್ಷಣ ಟೋಕನ್ ಸಂಖ್ಯೆ ಮತ್ತು ಪ್ರಿಂಟ್ ವಿವರ ಇಲ್ಲಿ ಕಾಣಿಸುತ್ತದೆ."
                                            } else {
                                                "Submitted customer print jobs with 4-digit Token IDs, file previews, and one-click Print Now buttons will appear here."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Button(
                                            onClick = { activeTab = SelfPrintTab.UPLOAD_FORM },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("queue_go_to_upload_button")
                                        ) {
                                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (language == AppLanguage.KN) "ಹೊಸ ಪ್ರಿಂಟ್ ಸೇರಿಸಿ" else "Upload a Print Job",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            items(printQueue, key = { it.tokenId }) { job ->
                                PrintQueueJobCard(
                                    job = job,
                                    language = language,
                                    onPrintNow = {
                                        SelfPrintEngine.printQueueJob(context, job)
                                        onMarkPrinted(job.tokenId)
                                    },
                                    onSendWhatsApp = {
                                        ShopActions.sendPrintJobWhatsApp(context, job, language)
                                    },
                                    onOpenFile = { file ->
                                        ShopActions.openUploadedFile(context, file.uriString, file.mimeType)
                                    },
                                    onDialCustomer = {
                                        val digits = job.mobileNumber.filter { it.isDigit() }
                                        if (digits.length >= 10) {
                                            ShopActions.dialPhone(context, if (digits.length == 10) "91$digits" else digits)
                                        }
                                    },
                                    onDelete = { onRemoveQueueJob(job.tokenId) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    // Spring-Scale Animated QR Self-Print Poster Modal Dialog
    if (showPosterModal) {
        QrPosterPreviewDialog(
            language = language,
            qrImageBitmap = qrImageBitmap,
            onDismiss = { showPosterModal = false },
            onPrintPoster = {
                showPosterModal = false
                SelfPrintEngine.printShopQrPoster(context, qrBitmap)
            },
            onSavePosterPdf = {
                showPosterModal = false
                savePosterPdfLauncher.launch("Basavashree_Cyber_Cafe_QR_Poster.pdf")
            }
        )
    }
}

@Composable
private fun QrPosterPreviewDialog(
    language: AppLanguage,
    qrImageBitmap: androidx.compose.ui.graphics.ImageBitmap,
    onDismiss: () -> Unit,
    onPrintPoster: () -> Unit,
    onSavePosterPdf: () -> Unit
) {
    val brand = LocalBrandColors.current
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.84f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "qrModalScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(220),
        label = "qrModalAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .animatedGlowingBorder(
                    primaryColor = MaterialTheme.colorScheme.primary,
                    accentColor = brand.heroAccent,
                    cornerRadius = 26.dp,
                    borderWidth = 2.dp
                )
                .testTag("qr_poster_preview_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.KN) "ಅಂಗಡಿ QR ಪೋಸ್ಟರ್" else "Shop Counter QR Poster",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = brand.heroAccent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_sheet),
                            tint = brand.heroOnSurface
                        )
                    }
                }

                Text(
                    text = if (language == AppLanguage.KN) "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ" else "Basavashree Cyber Cafe",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = brand.heroOnSurface,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Image(
                        bitmap = qrImageBitmap,
                        contentDescription = stringResource(R.string.cd_shop_qr_code),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(240.dp)
                            .padding(12.dp)
                    )
                }

                Text(
                    text = if (language == AppLanguage.KN) {
                        "ಸ್ಕ್ಯಾನ್ ಮಾಡಿ • B&W ₹2/ಪುಟ • ಕಲರ್ ₹10/ಪುಟ • ತಾಳಿಕೋಟಿ"
                    } else {
                        "Scan & Upload • B&W ₹2/pg • Color ₹10/pg • Talikoti"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = brand.heroOnSurfaceMuted,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPrintPoster,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "ಪ್ರಿಂಟ್" else "Print A4",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onSavePosterPdf,
                        border = BorderStroke(1.dp, brand.heroAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = brand.heroAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "PDF ಸೇವ್" else "Save PDF",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopQrPortalCard(
    language: AppLanguage,
    qrImageBitmap: androidx.compose.ui.graphics.ImageBitmap,
    onCopyLink: () -> Unit,
    onOpenPortal: () -> Unit,
    onPreviewPosterModal: () -> Unit,
    onPrintPoster: () -> Unit,
    onSavePosterPdf: () -> Unit,
    onStartDirectUpload: () -> Unit
) {
    val brand = LocalBrandColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
            modifier = Modifier
                .fillMaxWidth()
                .animatedGlowingBorder(
                    primaryColor = MaterialTheme.colorScheme.primary,
                    accentColor = brand.heroAccent,
                    cornerRadius = 24.dp,
                    borderWidth = 2.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = brand.whatsappBg,
                    modifier = Modifier.pulseBadgeScale()
                ) {
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "LIVE • ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ತಕ್ಷಣ ಪ್ರಿಂಟ್ ಪಡೆಯಿರಿ"
                        } else {
                            "LIVE • SCAN TO INSTANT SELF-PRINT"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = brand.whatsappContent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = if (language == AppLanguage.KN) {
                        "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ — QR ಪೋಸ್ಟರ್"
                    } else {
                        "Basavashree Cyber Cafe — QR Portal"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = brand.heroOnSurface,
                    textAlign = TextAlign.Center
                )

                // Pure white scannable quiet-zone QR container with subtle animated scanner beam
                val scanTransition = rememberInfiniteTransition(label = "qrScanSweep")
                val scanProgress by scanTransition.animateFloat(
                    initialValue = 0.08f,
                    targetValue = 0.92f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "qrScanY"
                )
                val scanLineColor = MaterialTheme.colorScheme.primary
                val scanGlowColor = brand.heroAccent
                val qrTapInteraction = remember { MutableInteractionSource() }

                Surface(
                    onClick = onPreviewPosterModal,
                    interactionSource = qrTapInteraction,
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                    shadowElevation = 6.dp,
                    modifier = Modifier.pressBounceScale(qrTapInteraction)
                ) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrImageBitmap,
                            contentDescription = stringResource(R.string.cd_shop_qr_code),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("shop_qr_code_image")
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val y = size.height * scanProgress
                            val glowHeight = size.height * 0.14f
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        scanGlowColor.copy(alpha = 0.25f),
                                        Color.Transparent
                                    ),
                                    startY = (y - glowHeight / 2f).coerceAtLeast(0f),
                                    endY = (y + glowHeight / 2f).coerceAtMost(size.height)
                                ),
                                topLeft = Offset(0f, (y - glowHeight / 2f).coerceAtLeast(0f)),
                                size = Size(size.width, glowHeight)
                            )
                            drawLine(
                                color = scanLineColor.copy(alpha = 0.78f),
                                start = Offset(4f, y),
                                end = Offset(size.width - 4f, y),
                                strokeWidth = 4f
                            )
                        }
                    }
                }

                // Direct Portal URL Display
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = brand.heroStart,
                    border = BorderStroke(1.dp, brand.accentCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SelfPrintConfig.PORTAL_URL,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        color = brand.heroAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                // Copy Link + Open Portal Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyLink,
                        border = BorderStroke(1.2.dp, brand.heroAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = brand.heroAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_print_link_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "ಲಿಂಕ್ ಕಾಪಿ" else "Copy Print Link",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenPortal,
                        border = BorderStroke(1.2.dp, brand.heroOnSurfaceMuted.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = brand.heroOnSurface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("open_print_portal_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "ಪೋರ್ಟಲ್ ತೆರೆಯಿರಿ" else "Open Portal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Print Shop QR Poster + Save Poster PDF (for Counter Glass)
                Button(
                    onClick = onPrintPoster,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("print_shop_qr_poster_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ಅಂಗಡಿ ಕೌಂಟರ್ QR ಪೋಸ್ಟರ್ ಪ್ರಿಂಟ್ ಮಾಡಿ"
                        } else {
                            "Print Shop QR Poster (A4 Counter Sheet)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onSavePosterPdf,
                    border = BorderStroke(1.dp, brand.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = brand.heroOnSurface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_qr_poster_pdf_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "QR ಪೋಸ್ಟರ್ PDF ಸೇವ್ ಮಾಡಿ" else "Download QR Poster as A4 PDF",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Direct In-App Upload Shortcut Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.KN) {
                        "ಇಲ್ಲೇ ನೇರವಾಗಿ ಫೈಲ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ"
                    } else {
                        "Or Upload Files Directly Right Here"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (language == AppLanguage.KN) {
                        "B&W (₹2/ಪುಟ) ಅಥವಾ ಕಲರ್ (₹10/ಪುಟ) ಆಯ್ಕೆಮಾಡಿ, ಅಂದಾಜು ಬೆಲೆ ನೋಡಿ ಮತ್ತು 4-ಅಂಕಿಯ ಪ್ರಿಂಟ್ ಟೋಕನ್ ಪಡೆಯಿರಿ."
                    } else {
                        "Upload PDF, JPG, PNG or DOCX, choose B&W (₹2/pg) or Color (₹10/pg), see instant ₹ total, and get your 4-digit Token ID."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onStartDirectUpload,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("qr_go_to_direct_upload_button")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ಗ್ರಾಹಕರ ಪ್ರಿಂಟ್ ಅಪ್‌ಲೋಡ್ ತೆರೆಯಿರಿ" else "Open Customer Upload Form",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrintQueueJobCard(
    job: PrintQueueJob,
    language: AppLanguage,
    onPrintNow: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onOpenFile: (UploadedPrintFile) -> Unit,
    onDialCustomer: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    val isPrinted = job.status == PrintJobStatus.PRINTED

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isPrinted) brand.successContent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("print_queue_job_${job.tokenId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Header: Token ID + Status + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = job.tokenId,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isPrinted) brand.successBg else brand.amberSoftBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isPrinted) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = brand.successContent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = job.status.label.get(language),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPrinted) brand.successContent else brand.amberOnSoft
                            )
                        }
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_file),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Customer Info & Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable(onClick = onDialCustomer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${job.mobileNumber} • ${job.submittedAtFormatted}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "₹${job.estimatedTotalInr}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Print Specs Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpecTag(job.printType.label.get(language))
                SpecTag(job.paperSize.shortLabel)
                SpecTag(job.sides.label.get(language))
                SpecTag(
                    if (language == AppLanguage.KN) "${job.copies} ಪ್ರತಿ • ${job.totalPagesPerCopy} ಪುಟ"
                    else "${job.copies} copies • ${job.totalPagesPerCopy} pg"
                )
            }

            // Attached Files with Preview Button
            if (job.files.isNotEmpty()) {
                HorizontalDivider(color = brand.cardBorder)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    job.files.forEach { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(brand.subtleSurface)
                                .clickable { onOpenFile(file) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${file.displayName} (${file.pageCount} pg)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (language == AppLanguage.KN) "ತೆರೆಯಿರಿ" else "Open",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons: Print Now + Send on Shop WhatsApp (8884896371)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPrintNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("queue_print_now_${job.tokenId}")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ಈಗ ಪ್ರಿಂಟ್ ಮಾಡಿ" else "Print Now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onSendWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.whatsappBg,
                        contentColor = brand.whatsappContent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("queue_whatsapp_${job.tokenId}")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್ ಕಳುಹಿಸಿ" else "Shop WhatsApp",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecTag(text: String) {
    val brand = LocalBrandColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = brand.subtleSurface,
        border = BorderStroke(1.dp, brand.cardBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SelfPrintTabButton(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "selfPrintTabBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "selfPrintTabFg"
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
