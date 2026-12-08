package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlertUrgency
import com.example.model.AppLanguage
import com.example.model.JobScholarshipAlert
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.interactiveLiftCard
import com.example.ui.components.pressBounceScale
import com.example.ui.components.pulseBadgeScale
import com.example.ui.theme.LocalBrandColors
import com.example.util.ShopActions

@Composable
fun AlertsScreen(
    language: AppLanguage,
    alerts: List<JobScholarshipAlert>,
    onOpenServiceChecklist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    var selectedUrgency by rememberSaveable { mutableStateOf<AlertUrgency?>(null) }

    val displayedAlerts = if (selectedUrgency == null) {
        alerts
    } else {
        alerts.filter { it.urgency == selectedUrgency }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "alerts_header") {
                StaggeredEntrance(index = 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = brand.amberAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.KN) "ಉದ್ಯೋಗ ಮತ್ತು ವಿದ್ಯಾರ್ಥಿವೇತನ ಬೋರ್ಡ್" else "Job & Scholarship Notice Board",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ಸಕ್ರಿಯ ಕೊನೆಯ ದಿನಾಂಕಗಳನ್ನು ಪರಿಶೀಲಿಸಿ ಮತ್ತು ತಾಳಿಕೋಟಿ ಕೇಂದ್ರದಲ್ಲಿ ಅರ್ಜಿ ಸಲ್ಲಿಸಲು ವಾಟ್ಸಾಪ್ ಮಾಡಿ."
                        } else {
                            "Track active Karnataka exam & scholarship deadlines and inquire directly on WhatsApp to apply at our shop."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                }
            }

            item(key = "urgency_filters") {
                StaggeredEntrance(index = 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "all_alerts") {
                        FilterChip(
                            selected = selectedUrgency == null,
                            onClick = { selectedUrgency = null },
                            label = {
                                Text(if (language == AppLanguage.KN) "ಎಲ್ಲಾ (${alerts.size})" else "All (${alerts.size})")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("alert_filter_all")
                        )
                    }
                    items(AlertUrgency.entries, key = { it.name }) { urgency ->
                        FilterChip(
                            selected = selectedUrgency == urgency,
                            onClick = { selectedUrgency = urgency },
                            label = {
                                Text(urgencyLabel(urgency, language))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("alert_filter_${urgency.name.lowercase()}")
                        )
                    }
                }
                }
            }

            items(displayedAlerts, key = { it.id }) { alert ->
                AlertNoticeCard(
                    alert = alert,
                    language = language,
                    onCheckDocuments = { onOpenServiceChecklist(alert.linkedServiceId) },
                    onApplyAtShop = {
                        ShopActions.openWhatsApp(
                            context = context,
                            message = ShopActions.alertWhatsAppMessage(
                                alertTitle = alert.title.get(language),
                                language = language
                            )
                        )
                    },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = 16.dp)
                )
            }

            item(key = "alerts_whatsapp_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = brand.whatsappSoftBg,
                    border = BorderStroke(1.dp, brand.whatsappBg.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಬೇರೆ ಯಾವುದೇ ಪರೀಕ್ಷೆ ಅಥವಾ ಅರ್ಜಿ ಇದೆಯೇ?"
                            } else {
                                "Need another exam or scholarship form?"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ನಿಮ್ಮ ಅಧಿಸೂಚನೆ PDF ಅಥವಾ ವಿವರವನ್ನು ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ಕಳುಹಿಸಿ — ನಾವು ದಾಖಲೆಗಳನ್ನು ಪರಿಶೀಲಿಸಿ ತಿಳಿಸುತ್ತೇವೆ."
                            } else {
                                "Send us the notification PDF or exam name on WhatsApp — we will confirm required documents and fees."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.generalWhatsAppGreeting(language)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brand.whatsappBg,
                                contentColor = brand.whatsappContent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("alerts_custom_inquiry_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ಕೇಳಿ" else "Ask on WhatsApp"
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun urgencyLabel(urgency: AlertUrgency, language: AppLanguage): String = when (urgency) {
    AlertUrgency.CLOSING_SOON -> if (language == AppLanguage.KN) "ಶೀಘ್ರ ಮುಕ್ತಾಯ" else "Closing Soon"
    AlertUrgency.OPEN_NOW -> if (language == AppLanguage.KN) "ತೆರೆದಿದೆ" else "Open Now"
    AlertUrgency.UPCOMING -> if (language == AppLanguage.KN) "ಮುಂಬರುವ" else "Upcoming"
}

@Composable
private fun AlertNoticeCard(
    alert: JobScholarshipAlert,
    language: AppLanguage,
    onCheckDocuments: () -> Unit,
    onApplyAtShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    val (statusBg, statusColor) = when (alert.urgency) {
        AlertUrgency.CLOSING_SOON -> brand.urgentBg to brand.urgentContent
        AlertUrgency.OPEN_NOW -> brand.successBg to brand.successContent
        AlertUrgency.UPCOMING -> brand.amberSoftBg to brand.amberOnSoft
    }

    val cardInteraction = remember { MutableInteractionSource() }
    val isUrgentPulse = alert.urgency == AlertUrgency.CLOSING_SOON || alert.urgency == AlertUrgency.OPEN_NOW

    Card(
        onClick = onCheckDocuments,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, brand.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .interactiveLiftCard(cardInteraction)
            .testTag("alert_card_${alert.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = alert.categoryTag.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .pulseBadgeScale(enabled = isUrgentPulse)
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = urgencyLabel(alert.urgency, language),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = alert.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = alert.department.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(brand.subtleSurface)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = alert.deadlineLabel.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = alert.eligibility.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val docsInteraction = remember { MutableInteractionSource() }
            val applyInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckDocuments,
                    interactionSource = docsInteraction,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressBounceScale(docsInteraction)
                        .testTag("alert_docs_${alert.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Checklist,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ದಾಖಲೆಗಳು" else "Checklist",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Button(
                    onClick = onApplyAtShop,
                    interactionSource = applyInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.whatsappBg,
                        contentColor = brand.whatsappContent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .pressBounceScale(applyInteraction)
                        .testTag("alert_apply_${alert.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ಅಂಗಡಿಯಲ್ಲಿ ಅರ್ಜಿ" else "Apply at Shop",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
