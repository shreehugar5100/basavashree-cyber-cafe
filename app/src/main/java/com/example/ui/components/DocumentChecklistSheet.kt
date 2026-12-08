package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasavashreeCatalog
import com.example.model.AppLanguage
import com.example.model.DocumentRequirement
import com.example.model.ServiceItem
import com.example.ui.theme.LocalBrandColors
import com.example.util.ShopActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentChecklistSheet(
    service: ServiceItem,
    language: AppLanguage,
    checkedDocumentIds: Set<String>,
    onToggleDocument: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val brand = LocalBrandColors.current

    val totalCount = service.documents.size
    val checkedCount = service.documents.count { it.id in checkedDocumentIds }
    val progress by animateFloatAsState(
        targetValue = if (totalCount == 0) 0f else checkedCount.toFloat() / totalCount.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checklistProgress"
    )
    val allReady = totalCount > 0 && checkedCount == totalCount
    val progressColor by animateColorAsState(
        targetValue = if (allReady) brand.successContent else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 300),
        label = "checklistProgressColor"
    )

    var sheetAppeared by remember(service.id) { mutableStateOf(false) }
    LaunchedEffect(service.id) { sheetAppeared = true }
    val popScale by animateFloatAsState(
        targetValue = if (sheetAppeared) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "sheetPopScale"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (sheetAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "sheetPopAlpha"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .graphicsLayer {
                    scaleX = popScale
                    scaleY = popScale
                    alpha = popAlpha
                }
                .testTag("document_checklist_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(service.category),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = service.category.title.get(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = service.name.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_checklist_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Checklist Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = service.shortDescription.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Header + Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (allReady) {
                            if (language == AppLanguage.KN) "ಎಲ್ಲಾ ದಾಖಲೆಗಳು ಸಿದ್ಧವಾಗಿವೆ!" else "All documents ready to visit!"
                        } else {
                            if (language == AppLanguage.KN) {
                                "ತರುವ ದಾಖಲೆಗಳು ($checkedCount/$totalCount ಸಿದ್ಧ)"
                            } else {
                                "Required Documents ($checkedCount of $totalCount ready)"
                            }
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (allReady) brand.successContent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    if (checkedCount > 0) {
                        TextButton(
                            onClick = onResetChecklist,
                            modifier = Modifier.testTag("reset_checklist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == AppLanguage.KN) "ಮರುಹೊಂದಿಸಿ" else "Reset")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive Document Checklist Items
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    service.documents.forEach { doc ->
                        ChecklistItemRow(
                            document = doc,
                            language = language,
                            checked = doc.id in checkedDocumentIds,
                            onToggle = { onToggleDocument(doc.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Visit Tip Callout
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = brand.amberSoftBg,
                    border = BorderStroke(1.dp, brand.amberAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = brand.amberOnSoft,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (language == AppLanguage.KN) "ಕೇಂದ್ರಕ್ಕೆ ಬರುವ ಮುನ್ನ ಸಲಹೆ" else "Centre Pro Tip",
                                style = MaterialTheme.typography.labelMedium,
                                color = brand.amberOnSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = service.visitTip.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = brand.amberOnSoft
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            HorizontalDivider(color = brand.cardBorder)

            // Sticky Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val msg = ShopActions.serviceWhatsAppMessage(
                            serviceName = service.name.get(language),
                            readyCount = checkedCount,
                            totalCount = totalCount,
                            language = language
                        )
                        ShopActions.openWhatsApp(context, msg)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.whatsappBg,
                        contentColor = brand.whatsappContent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("checklist_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್ ವಿಚಾರಣೆ" else "Inquire on WhatsApp",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        ShopActions.dialPhone(context, BasavashreeCatalog.businessInfo.primaryPhoneRaw)
                    },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("checklist_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.cd_call_action)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistItemRow(
    document: DocumentRequirement,
    language: AppLanguage,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val brand = LocalBrandColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (checked) brand.successBg.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        animationSpec = tween(220),
        label = "checkBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) brand.successContent.copy(alpha = 0.55f) else brand.cardBorder,
        animationSpec = tween(220),
        label = "checkBorder"
    )
    val checkboxBg by animateColorAsState(
        targetValue = if (checked) brand.successContent else Color.Transparent,
        animationSpec = tween(200),
        label = "checkboxFill"
    )
    val checkboxScale by animateFloatAsState(
        targetValue = if (checked) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = 0.48f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkboxPopScale"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .pressBounceScale(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onToggle
            )
            .testTag("checklist_doc_${document.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = checkboxScale
                        scaleY = checkboxScale
                    }
                    .clip(CircleShape)
                    .background(checkboxBg)
                    .border(
                        width = if (checked) 0.dp else 2.dp,
                        color = if (checked) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = checked,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.35f,
                            animationSpec = spring(
                                dampingRatio = 0.45f,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(tween(150))) togetherWith (scaleOut(
                            targetScale = 0.4f,
                            animationSpec = tween(120)
                        ) + fadeOut(tween(120)))
                    },
                    label = "checkmarkPop"
                ) { isChecked ->
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(16.dp))
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.label.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (checked) FontWeight.Medium else FontWeight.SemiBold,
                    color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                )
                if (!document.isMandatory) {
                    Text(
                        text = if (language == AppLanguage.KN) "ಅನ್ವಯಿಸಿದರೆ ಮಾತ್ರ (ಐಚ್ಛಿಕ)" else "Optional / If applicable",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
