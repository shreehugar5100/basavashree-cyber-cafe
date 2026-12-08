package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ResumeAiUiState
import com.example.model.ResumeData
import com.example.model.ResumeTemplateType
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.LocalBrandColors
import com.example.util.ResumePdfEngine
import com.example.util.ShopActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ResumeTabMode {
    EDIT_FORM,
    PREVIEW_TEMPLATES
}

@Composable
fun ResumeBuilderScreen(
    language: AppLanguage,
    resumeData: ResumeData,
    resumeAiState: ResumeAiUiState,
    onPolishWithAi: () -> Unit,
    onDismissAiBanner: () -> Unit,
    onUpdateResume: ((ResumeData) -> ResumeData) -> Unit,
    onSelectTemplate: (ResumeTemplateType) -> Unit,
    onFillSample: () -> Unit,
    onClearForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val scope = rememberCoroutineScope()

    var activeTab by rememberSaveable { mutableStateOf(ResumeTabMode.EDIT_FORM) }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isExportingPdf by remember { mutableStateOf(false) }

    // Load scaled profile photo whenever URI changes
    LaunchedEffect(resumeData.photoUriString) {
        val uriStr = resumeData.photoUriString
        photoBitmap = if (uriStr.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ResumePdfEngine.loadScaledPhotoBitmap(context, Uri.parse(uriStr))
            }
        }
    }

    // Re-render live A4 preview whenever ResumeData or photo changes
    LaunchedEffect(resumeData, photoBitmap, activeTab) {
        if (activeTab == ResumeTabMode.PREVIEW_TEMPLATES) {
            previewBitmap = withContext(Dispatchers.Default) {
                ResumePdfEngine.renderPreviewBitmap(resumeData, photoBitmap, scale = 1.8f)
            }
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateResume { it.copy(photoUriString = uri.toString()) }
        }
    }

    // Zero-permission Storage Access Framework PDF Saver (CustomerName_Resume.pdf)
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { targetUri ->
        if (targetUri != null) {
            scope.launch {
                isExportingPdf = true
                val success = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(targetUri)?.use { out ->
                            ResumePdfEngine.writePdfToStream(resumeData, photoBitmap, out)
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                isExportingPdf = false
                val msg = if (success) {
                    if (language == AppLanguage.KN) {
                        "PDF ಯಶಸ್ವಿಯಾಗಿ ಸೇವ್ ಆಗಿದೆ: ${resumeData.sanitizedPdfFileName()}"
                    } else {
                        "A4 PDF saved: ${resumeData.sanitizedPdfFileName()}"
                    }
                } else {
                    if (language == AppLanguage.KN) {
                        "PDF ಸೇವ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
                    } else {
                        "Could not save PDF. Please try again."
                    }
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Top Header & Mode Switcher
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.KN) "ತಕ್ಷಣದ ರೆಸ್ಯೂಮ್ ಮೇಕರ್ (PDF)" else "Instant Resume Builder & PDF",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ • 10 ವಿನ್ಯಾಸಗಳು • A4 PDF"
                            } else {
                                "Basavashree Cyber Cafe • 10 A4 Templates & PDF"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Segmented 2-Tab Bar (Edit Form | 10 Templates & Live A4 Preview)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, brand.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ResumeModeTabButton(
                            selected = activeTab == ResumeTabMode.EDIT_FORM,
                            icon = Icons.Rounded.Edit,
                            label = if (language == AppLanguage.KN) "ವಿವರ ಭರ್ತಿ" else "Edit Details",
                            onClick = { activeTab = ResumeTabMode.EDIT_FORM },
                            tag = "resume_tab_edit",
                            modifier = Modifier.weight(1f)
                        )
                        ResumeModeTabButton(
                            selected = activeTab == ResumeTabMode.PREVIEW_TEMPLATES,
                            icon = Icons.Rounded.Preview,
                            label = if (language == AppLanguage.KN) "10 ವಿನ್ಯಾಸ & A4" else "10 Templates & A4",
                            onClick = { activeTab = ResumeTabMode.PREVIEW_TEMPLATES },
                            tag = "resume_tab_preview",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Main Scrollable Body with smooth fade + slide-up tab switching
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(
                        initialOffsetY = { it / 22 },
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
                    )) togetherWith fadeOut(tween(140))
                },
                label = "resumeTabTransition",
                modifier = Modifier.weight(1f)
            ) { currentTab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (currentTab == ResumeTabMode.EDIT_FORM) {
                    item(key = "resume_form_content") {
                        ResumeFormContent(
                            language = language,
                            resumeData = resumeData,
                            photoBitmap = photoBitmap,
                            resumeAiState = resumeAiState,
                            onPolishWithAi = onPolishWithAi,
                            onDismissAiBanner = onDismissAiBanner,
                            onUpdateResume = onUpdateResume,
                            onPickPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemovePhoto = {
                                onUpdateResume { it.copy(photoUriString = null) }
                            },
                            onFillSample = onFillSample,
                            onClearForm = onClearForm
                        )
                    }
                } else {
                    // 10 Templates Horizontal Selector
                    item(key = "template_selector_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "10 ವಿಧದ ರೆಸ್ಯೂಮ್ ವಿನ್ಯಾಸಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ:"
                                } else {
                                    "Choose from 10 Professional A4 Templates:"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    item(key = "template_carousel") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(ResumeTemplateType.entries, key = { it.name }) { template ->
                                TemplateChoiceCard(
                                    template = template,
                                    selected = resumeData.selectedTemplate == template,
                                    language = language,
                                    onClick = { onSelectTemplate(template) }
                                )
                            }
                        }
                    }

                    // Live A4 Preview Sheet
                    item(key = "live_a4_preview") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (language == AppLanguage.KN) "ಲೈವ್ A4 ಪೂರ್ವವೀಕ್ಷಣೆ" else "Live A4 Print Preview",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = resumeData.sanitizedPdfFileName(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(595f / 842f)
                                    .testTag("resume_a4_preview_card")
                            ) {
                                Crossfade(
                                    targetState = previewBitmap,
                                    animationSpec = tween(durationMillis = 240),
                                    label = "resumePreviewCrossfade",
                                    modifier = Modifier.fillMaxSize()
                                ) { bmp ->
                                    if (bmp != null) {
                                        val img = remember(bmp) { bmp.asImageBitmap() }
                                        Image(
                                            bitmap = img,
                                            contentDescription = stringResource(R.string.cd_resume_preview),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Send Details to Shop on WhatsApp Banner
                    item(key = "resume_whatsapp_print_card") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = brand.whatsappSoftBg,
                            border = BorderStroke(1.dp, brand.whatsappBg.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.KN) {
                                        "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆಯಲ್ಲಿ ಪ್ರಿಂಟ್ ಬೇಕೇ?"
                                    } else {
                                        "Want Us to Print It at Basavashree Cyber Cafe?"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (language == AppLanguage.KN) {
                                        "ನಿಮ್ಮ ರೆಸ್ಯೂಮ್ ವಿವರಗಳನ್ನು ನೇರವಾಗಿ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ ವಾಟ್ಸಾಪ್‌ಗೆ ಕಳುಹಿಸಿ — ತಾಳಿಕೋಟಿಯಲ್ಲಿ ಪ್ರಿಂಟ್ ಸಿದ್ಧವಿರುತ್ತದೆ!"
                                    } else {
                                        "Send your selected template & details directly to Basavashree Cyber Cafe on WhatsApp so your print is ready when you arrive."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        ShopActions.openWhatsApp(
                                            context = context,
                                            message = ShopActions.resumeWhatsAppMessage(resumeData, language)
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = brand.whatsappBg,
                                        contentColor = brand.whatsappContent
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("resume_send_whatsapp_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (language == AppLanguage.KN) {
                                            "ವಿವರಗಳನ್ನು ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ಕಳುಹಿಸಿ"
                                        } else {
                                            "Send Details to Shop on WhatsApp"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Sticky Bottom Action Bar (Always reachable from Edit or Preview)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, brand.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activeTab == ResumeTabMode.EDIT_FORM) {
                        Button(
                            onClick = { activeTab = ResumeTabMode.PREVIEW_TEMPLATES },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("resume_open_preview_cta")
                        ) {
                            Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "10 ವಿನ್ಯಾಸ ನೋಡಿ" else "Preview 10 Styles",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.resumeWhatsAppMessage(resumeData, language)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brand.whatsappBg,
                                contentColor = brand.whatsappContent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 50.dp)
                                .testTag("resume_bar_whatsapp_cta")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್" else "WhatsApp Shop",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val downloadInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (!isExportingPdf) {
                                createPdfLauncher.launch(resumeData.sanitizedPdfFileName())
                            }
                        },
                        enabled = !isExportingPdf,
                        interactionSource = downloadInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 50.dp)
                            .pressBounceScale(downloadInteraction)
                            .testTag("resume_download_pdf_button")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "PDF ಡೌನ್‌ಲೋಡ್" else "Download PDF",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumeModeTabButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "tabBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tabFg"
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TemplateChoiceCard(
    template: ResumeTemplateType,
    selected: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val brand = LocalBrandColors.current
    val cardScale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "templateCardScale"
    )
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else brand.cardBorder
        ),
        modifier = Modifier
            .width(188.dp)
            .scale(cardScale)
            .testTag("resume_template_${template.number}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(template.accentHex))
                    )
                    Text(
                        text = "#${template.number}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = template.title.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = template.description.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
