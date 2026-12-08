package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ServiceCategory
import com.example.model.ServiceItem
import com.example.ui.theme.LocalBrandColors
import com.example.util.ShopActions

fun categoryIcon(category: ServiceCategory): ImageVector = when (category) {
    ServiceCategory.GOVERNMENT_E_SERVICES -> Icons.Rounded.AccountBalance
    ServiceCategory.JOB_EXAM_APPLICATIONS -> Icons.Rounded.Work
    ServiceCategory.STUDENT_SCHOLARSHIPS -> Icons.Rounded.School
    ServiceCategory.BOOK_STALL_STATIONERY -> Icons.AutoMirrored.Rounded.MenuBook
    ServiceCategory.COMPUTER_TRAINING -> Icons.Rounded.Computer
    ServiceCategory.PRINTING_DESIGN -> Icons.Rounded.Print
}

@Composable
fun BasavashreeTopBar(
    language: AppLanguage,
    themeMode: com.example.model.AppThemeMode,
    onToggleLanguage: () -> Unit,
    onToggleThemeMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    val isOpen = ShopActions.isShopCurrentlyOpen()
    val toggleContentDesc = stringResource(R.string.cd_language_toggle)
    val themeToggleDesc = stringResource(R.string.cd_theme_toggle)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_app_logo_1796625928621),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .floatingLogoGlow(glowColor = MaterialTheme.colorScheme.primary, floatAmplitudePx = 3f)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.KN) "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ" else "Basavashree Cyber Cafe",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val pulse = rememberPulseProgress(durationMillis = 1600)
                            val dotColor = if (isOpen) brand.successContent else brand.amberAccent
                            Box(
                                modifier = Modifier.size(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .scale(0.65f + 0.45f * pulse)
                                        .clip(CircleShape)
                                        .background(dotColor.copy(alpha = 0.38f * (1f - pulse * 0.55f)))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    if (isOpen) "8 AM – 10 PM ತೆರೆದಿದೆ" else "8 AM – 10 PM"
                                } else {
                                    if (isOpen) "8 AM – 10 PM Open" else "8 AM – 10 PM"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Clean Professional Light / Dark Mode Switcher
                val themeInteraction = remember { MutableInteractionSource() }
                val isDark = themeMode == com.example.model.AppThemeMode.PRO_DARK
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, brand.cardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .pressBounceScale(themeInteraction)
                        .clip(RoundedCornerShape(22.dp))
                        .semantics { contentDescription = themeToggleDesc }
                        .clickable(
                            interactionSource = themeInteraction,
                            indication = androidx.compose.material3.ripple(),
                            role = Role.Button,
                            onClick = onToggleThemeMode
                        )
                        .testTag("theme_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isDark) {
                                if (language == AppLanguage.KN) "ಡಾರ್ಕ್" else "Dark"
                            } else {
                                if (language == AppLanguage.KN) "ಲೈಟ್" else "Light"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Tactile High-Contrast English / Kannada Toggle
                val langInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .pressBounceScale(langInteraction)
                        .clip(RoundedCornerShape(22.dp))
                        .semantics { contentDescription = toggleContentDesc }
                        .clickable(
                            interactionSource = langInteraction,
                            indication = androidx.compose.material3.ripple(),
                            role = Role.Button,
                            onClick = onToggleLanguage
                        )
                        .testTag("language_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        LanguageSegmentLabel(
                            label = "EN",
                            active = language == AppLanguage.EN
                        )
                        LanguageSegmentLabel(
                            label = "ಕನ್ನಡ",
                            active = language == AppLanguage.KN
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(brand.cardBorder)
            )
        }
    }
}

@Composable
private fun LanguageSegmentLabel(
    label: String,
    active: Boolean
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "langBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
        label = "langText"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun ServiceCard(
    service: ServiceItem,
    language: AppLanguage,
    checkedDocumentIds: Set<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSelfPrint: (() -> Unit)? = null
) {
    val brand = LocalBrandColors.current
    val totalDocs = service.documents.size
    val checkedCount = service.documents.count { it.id in checkedDocumentIds }
    val allReady = totalDocs > 0 && checkedCount == totalDocs

    val interactionSource = remember { MutableInteractionSource() }

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, brand.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .interactiveLiftCard(interactionSource)
            .testTag("service_card_${service.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = service.category.shortTitle.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        service.badge?.let { badge ->
                            Box(
                                modifier = Modifier
                                    .pulseBadgeScale()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(brand.amberSoftBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badge.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.amberOnSoft,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = service.name.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = service.shortDescription.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (allReady) brand.successBg else brand.subtleSurface)
                    .border(
                        width = 1.dp,
                        color = if (allReady) brand.successContent.copy(alpha = 0.3f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (allReady) Icons.Rounded.CheckCircle else Icons.Rounded.Checklist,
                        contentDescription = null,
                        tint = if (allReady) brand.successContent else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            allReady -> if (language == AppLanguage.KN) {
                                "ಎಲ್ಲಾ $totalDocs ದಾಖಲೆಗಳು ಸಿದ್ಧವಾಗಿವೆ"
                            } else {
                                "All $totalDocs docs ready!"
                            }
                            checkedCount > 0 -> if (language == AppLanguage.KN) {
                                "$checkedCount/$totalDocs ದಾಖಲೆಗಳು ಸಿದ್ಧ • ಪಟ್ಟಿ ನೋಡಿ"
                            } else {
                                "$checkedCount/$totalDocs ready • View Checklist"
                            }
                            else -> if (language == AppLanguage.KN) {
                                "$totalDocs ದಾಖಲೆಗಳ ಪಟ್ಟಿ ನೋಡಿ"
                            } else {
                                "Checklist: $totalDocs docs needed"
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (allReady) brand.successContent else MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = if (allReady) brand.successContent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (service.category == ServiceCategory.PRINTING_DESIGN && onOpenSelfPrint != null) {
                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.material3.Button(
                    onClick = onOpenSelfPrint,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("service_qr_self_print_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ & ಫೈಲ್ ಅಪ್‌ಲೋಡ್"
                        } else {
                            "QR Self-Print & Upload File"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
