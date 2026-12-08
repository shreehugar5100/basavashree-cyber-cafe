package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.PaperSizeOption
import com.example.model.PrintQueueJob
import com.example.model.PrintSides
import com.example.model.PrintType
import com.example.model.SelfPrintDraft
import com.example.model.UploadedPrintFile
import com.example.ui.theme.LocalBrandColors
import com.example.util.SelfPrintEngine
import com.example.util.ShopActions

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelfPrintUploadContent(
    language: AppLanguage,
    draft: SelfPrintDraft,
    latestSubmittedJob: PrintQueueJob?,
    onUpdateDraft: ((SelfPrintDraft) -> SelfPrintDraft) -> Unit,
    onPickFiles: () -> Unit,
    onRemoveFile: (String) -> Unit,
    onAdjustFilePages: (String, Int) -> Unit,
    onSubmitJob: () -> Unit,
    onOpenQueueTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val copyPresets = listOf(1, 2, 3, 5, 10)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Generated 4-Digit Token Confirmation Banner (animated reveal when submitted)
        AnimatedVisibility(
            visible = latestSubmittedJob != null,
            enter = fadeIn(tween(260)) + expandVertically(),
            exit = fadeOut(tween(180))
        ) {
            if (latestSubmittedJob != null) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = brand.successBg),
                border = BorderStroke(1.5.dp, brand.successContent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("self_print_token_banner")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = brand.successContent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಪ್ರಿಂಟ್ ಟೋಕನ್ ಸಿದ್ಧವಾಗಿದೆ!"
                            } else {
                                "Print Job Submitted to Shop Queue!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = brand.successContent
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = brand.heroStart,
                        border = BorderStroke(1.dp, brand.heroAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = brand.heroAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.KN) "ನಿಮ್ಮ ಪ್ರಿಂಟ್ ಟೋಕನ್ ಸಂಖ್ಯೆ" else "Print Token ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = brand.heroOnSurfaceMuted
                                    )
                                    Text(
                                        text = latestSubmittedJob.tokenId,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = brand.heroAccent
                                    )
                                }
                            }

                            Text(
                                text = "₹${latestSubmittedJob.estimatedTotalInr}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = brand.heroOnSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                ShopActions.sendPrintJobWhatsApp(context, latestSubmittedJob, language)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brand.whatsappBg,
                                contentColor = brand.whatsappContent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("token_send_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್ ಕಳುಹಿಸಿ" else "WhatsApp (8884896371)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenQueueTab,
                            border = BorderStroke(1.dp, brand.successContent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = brand.successContent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.8f)
                                .heightIn(min = 48.dp)
                                .testTag("token_open_queue_button")
                        ) {
                            Text(
                                text = if (language == AppLanguage.KN) "ಕ್ಯೂ ನೋಡಿ" else "View Queue",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            }
        }

        // 1. Customer Info Card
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
                    text = if (language == AppLanguage.KN) "1. ಗ್ರಾಹಕರ ವಿವರಗಳು" else "1. Customer Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = draft.customerName,
                    onValueChange = { v -> onUpdateDraft { it.copy(customerName = v) } },
                    label = { Text(if (language == AppLanguage.KN) "ನಿಮ್ಮ ಹೆಸರು" else "Your Name") },
                    placeholder = { Text("e.g., Basavaraj Patil") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = brand.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_print_name_input")
                )

                OutlinedTextField(
                    value = draft.mobileNumber,
                    onValueChange = { v -> onUpdateDraft { it.copy(mobileNumber = v) } },
                    label = { Text(if (language == AppLanguage.KN) "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ" else "Mobile Number") },
                    placeholder = { Text("+91 98XXXXXXXX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = brand.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_print_mobile_input")
                )
            }
        }

        // 2. Upload Files Card (PDF, JPG, PNG, DOCX)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.KN) "2. ಫೈಲ್ ಆಯ್ಕೆಮಾಡಿ (PDF, JPG, PNG, DOCX)" else "2. Select Files (PDF, JPG, PNG, DOCX)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FilledTonalButton(
                    onClick = onPickFiles,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("self_print_pick_files_button")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "PDF / ಫೋಟೋ / DOCX ಅಪ್‌ಲೋಡ್ ಮಾಡಿ"
                        } else {
                            "Select PDF, JPG, PNG or DOCX Files"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                if (draft.files.isEmpty()) {
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ಯಾವುದೇ ಫೈಲ್ ಆಯ್ಕೆಯಾಗಿಲ್ಲ. ಒಂದಕ್ಕಿಂತ ಹೆಚ್ಚು ಫೈಲ್‌ಗಳನ್ನು ಸೇರಿಸಬಹುದು."
                        } else {
                            "No files selected yet. You can attach multiple documents or photos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        draft.files.forEach { file ->
                            UploadedFileRow(
                                file = file,
                                language = language,
                                onDecreasePages = { onAdjustFilePages(file.id, -1) },
                                onIncreasePages = { onAdjustFilePages(file.id, 1) },
                                onRemove = { onRemoveFile(file.id) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Print Preferences Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.KN) "3. ಪ್ರಿಂಟ್ ಆಯ್ಕೆಗಳು" else "3. Print Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Print Type
                Text(
                    text = if (language == AppLanguage.KN) "ಪ್ರಿಂಟ್ ವಿಧ" else "Print Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrintType.entries.forEach { type ->
                        FilterChip(
                            selected = draft.printType == type,
                            onClick = { onUpdateDraft { it.copy(printType = type) } },
                            label = { Text(type.label.get(language), fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("print_type_${type.name.lowercase()}")
                        )
                    }
                }

                // Paper Size
                Text(
                    text = if (language == AppLanguage.KN) "ಪೇಪರ್ ಅಳತೆ" else "Paper Size",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaperSizeOption.entries.forEach { size ->
                        FilterChip(
                            selected = draft.paperSize == size,
                            onClick = { onUpdateDraft { it.copy(paperSize = size) } },
                            label = { Text(size.label.get(language), fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("paper_size_${size.name.lowercase()}")
                        )
                    }
                }

                // Sides
                Text(
                    text = if (language == AppLanguage.KN) "ಮುದ್ರಣ ಬದಿ (Sides)" else "Print Sides",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrintSides.entries.forEach { side ->
                        FilterChip(
                            selected = draft.sides == side,
                            onClick = { onUpdateDraft { it.copy(sides = side) } },
                            label = { Text(side.label.get(language), fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("print_sides_${side.name.lowercase()}")
                        )
                    }
                }

                // Copies
                Text(
                    text = if (language == AppLanguage.KN) "ಪ್ರತಿಗಳ ಸಂಖ್ಯೆ (Copies)" else "Number of Copies",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        copyPresets.forEach { count ->
                            FilterChip(
                                selected = draft.copies == count,
                                onClick = { onUpdateDraft { it.copy(copies = count) } },
                                label = { Text("$count", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onUpdateDraft { it.copy(copies = (it.copies - 1).coerceAtLeast(1)) }
                            },
                            modifier = Modifier.testTag("copies_minus_button")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease copies")
                        }
                        Text(
                            text = "${draft.copies}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = {
                                onUpdateDraft { it.copy(copies = (it.copies + 1).coerceAtMost(200)) }
                            },
                            modifier = Modifier.testTag("copies_plus_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase copies")
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.notes,
                    onValueChange = { v -> onUpdateDraft { it.copy(notes = v) } },
                    label = { Text(if (language == AppLanguage.KN) "ವಿಶೇಷ ಸೂಚನೆ (ಐಚ್ಛಿಕ)" else "Special Instructions (Optional)") },
                    placeholder = { Text("e.g., Spiral binding, Lamination, Print pages 1-4 only") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = brand.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Live Estimated Price & Submit Token Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (language == AppLanguage.KN) "ಅಂದಾಜು ಒಟ್ಟು ಮೊತ್ತ" else "Estimated Total Price",
                            style = MaterialTheme.typography.labelLarge,
                            color = brand.heroOnSurfaceMuted
                        )
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "${draft.totalPagesPerCopy} ಪುಟ × ${draft.copies} ಪ್ರತಿ × ₹${draft.ratePerPageInr}"
                            } else {
                                "${draft.totalPagesPerCopy} pg × ${draft.copies} copies × ₹${draft.ratePerPageInr}/pg"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = brand.heroAccent
                        )
                    }

                    val animatedTotal by animateIntAsState(
                        targetValue = draft.estimatedTotalInr,
                        animationSpec = tween(durationMillis = 260),
                        label = "animatedPrintPrice"
                    )
                    Text(
                        text = "₹$animatedTotal",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = brand.heroOnSurface,
                        modifier = Modifier.testTag("self_print_estimated_price")
                    )
                }

                HorizontalDivider(color = brand.accentCardBorder)

                Button(
                    onClick = onSubmitJob,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("self_print_submit_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ಪ್ರಿಂಟ್ ಟೋಕನ್ ಪಡೆಯಿರಿ & ಸಲ್ಲಿಸಿ"
                        } else {
                            "Submit & Generate Print Token"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadedFileRow(
    file: UploadedPrintFile,
    language: AppLanguage,
    onDecreasePages: () -> Unit,
    onIncreasePages: () -> Unit,
    onRemove: () -> Unit
) {
    val brand = LocalBrandColors.current
    val icon = when {
        file.mimeType == "application/pdf" || file.displayName.endsWith(".pdf", ignoreCase = true) -> Icons.Rounded.PictureAsPdf
        file.mimeType.startsWith("image/") -> Icons.Rounded.Image
        file.displayName.endsWith(".doc", ignoreCase = true) || file.displayName.endsWith(".docx", ignoreCase = true) -> Icons.Rounded.Description
        else -> Icons.Rounded.AttachFile
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = brand.subtleSurface,
        border = BorderStroke(1.dp, brand.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${SelfPrintEngine.formatFileSize(file.sizeBytes)} • ${file.pageCount} ${if (language == AppLanguage.KN) "ಪುಟ" else "pg"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecreasePages, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease pages", modifier = Modifier.size(16.dp))
                }
                Text(
                    text = "${file.pageCount}p",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onIncreasePages, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase pages", modifier = Modifier.size(16.dp))
                }
            }

            IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_remove_file),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
