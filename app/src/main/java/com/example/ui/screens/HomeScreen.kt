package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasavashreeCatalog
import com.example.data.DailyThoughtsCatalog
import com.example.data.MotivationalThought
import com.example.model.AppLanguage
import com.example.model.JobScholarshipAlert
import com.example.model.ServiceCategory
import com.example.model.ServiceItem
import com.example.ui.components.ServiceCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ambientShimmerOverlay
import com.example.ui.components.animatedGlowingBorder
import com.example.ui.components.categoryIcon
import com.example.ui.components.interactiveLiftCard
import com.example.ui.components.pressBounceScale
import com.example.ui.components.pulseBadgeScale
import com.example.ui.components.rememberPulseProgress
import com.example.ui.theme.LocalBrandColors
import com.example.util.ShopActions

@Composable
fun HomeScreen(
    language: AppLanguage,
    popularServices: List<ServiceItem>,
    featuredAlerts: List<JobScholarshipAlert>,
    checkedDocumentIds: Set<String>,
    onExploreServices: (ServiceCategory?) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenResumeBuilder: () -> Unit,
    onOpenSelfPrint: () -> Unit,
    onServiceClick: (ServiceItem) -> Unit,
    onViewAllAlerts: () -> Unit,
    onOpenContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val info = BasavashreeCatalog.businessInfo
    val dailyStartIndex = remember { DailyThoughtsCatalog.todayIndex() }
    var quoteOffset by rememberSaveable { mutableIntStateOf(0) }
    val activeQuoteIndex = (dailyStartIndex + quoteOffset) % DailyThoughtsCatalog.thoughts.size
    val activeThought = DailyThoughtsCatalog.thoughts[activeQuoteIndex]

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 0. Daily Motivational Thoughts Section (Top of Home Screen)
            item(key = "daily_motivation_section") {
                StaggeredEntrance(index = 0) {
                    DailyMotivationCard(
                        thought = activeThought,
                        thoughtNumber = activeQuoteIndex + 1,
                        totalThoughts = DailyThoughtsCatalog.thoughts.size,
                        language = language,
                        onNextThought = { quoteOffset += 1 },
                        onShareWhatsApp = {
                            ShopActions.shareQuoteOnWhatsApp(
                                context = context,
                                thought = activeThought,
                                language = language
                            )
                        }
                    )
                }
            }

            // 1. Hero Section
            item(key = "hero_section") {
                StaggeredEntrance(index = 1) {
                    HeroBannerCard(
                        language = language,
                        onExploreServices = { onExploreServices(null) },
                        onWhatsAppClick = {
                            ShopActions.openWhatsApp(
                                context = context,
                                message = ShopActions.generalWhatsAppGreeting(language)
                            )
                        }
                    )
                }
            }

            // 1A. Bilingual AI Citizen & Exam Helpdesk Spotlight Card
            item(key = "ai_assistant_spotlight") {
                StaggeredEntrance(index = 2) {
                    val aiInteraction = remember { MutableInteractionSource() }
                    Card(
                        onClick = onOpenAiAssistant,
                        interactionSource = aiInteraction,
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .interactiveLiftCard(aiInteraction)
                            .animatedGlowingBorder(
                                primaryColor = MaterialTheme.colorScheme.primary,
                                accentColor = brand.heroAccent,
                                cornerRadius = 20.dp,
                                borderWidth = 1.8.dp
                            )
                            .testTag("home_ai_assistant_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                brand.heroEnd
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .pulseBadgeScale()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(brand.successBg)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.KN) "AI ಸಹಾಯಕ • ಕನ್ನಡ & English" else "AI HELPDESK • PHOTO & CHAT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = brand.successContent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (language == AppLanguage.KN) "AI ಸೇವಾ & ಪರೀಕ್ಷಾ ಮಾರ್ಗದರ್ಶಕ" else "AI Seva & Exam Assistant",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.KN) {
                                        "ದಾಖಲೆಗಳು, SSP, KPSC ಪ್ರಶ್ನೆ ಕೇಳಿ ಅಥವಾ ಸುತ್ತೋಲೆ ಫೋಟೋ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ"
                                    } else {
                                        "Ask about docs, SSP, KPSC or scan any circular photo instantly"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // 1B. QR Self-Print & Instant Resume Quick Actions
            item(key = "qr_self_print_spotlight") {
                StaggeredEntrance(index = 2) {
                val qrInteraction = remember { MutableInteractionSource() }
                Card(
                    onClick = onOpenSelfPrint,
                    interactionSource = qrInteraction,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .interactiveLiftCard(qrInteraction)
                        .testTag("home_qr_self_print_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .pulseBadgeScale()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(brand.successBg)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.KN) "LIVE • B&W ₹2 / ಕಲರ್ ₹10" else "LIVE • B&W ₹2 / COLOR ₹10",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.successContent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.KN) "QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ & ಫೈಲ್ ಅಪ್‌ಲೋಡ್" else "QR Self-Print & Direct Upload",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "QR ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಅಥವಾ PDF/ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ ಟೋಕನ್ ಪಡೆಯಿರಿ"
                                } else {
                                    "Scan shop QR, upload PDF/JPG/DOCX & get instant Print Token"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                }
            }

            // 1C. Instant Resume Builder Spotlight Card (Glowing animated border shimmer + 3D lift)
            item(key = "resume_spotlight_card") {
                StaggeredEntrance(index = 3) {
                val resumeInteraction = remember { MutableInteractionSource() }
                Card(
                    onClick = onOpenResumeBuilder,
                    interactionSource = resumeInteraction,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .interactiveLiftCard(resumeInteraction)
                        .animatedGlowingBorder(
                            primaryColor = MaterialTheme.colorScheme.primary,
                            accentColor = brand.heroAccent,
                            cornerRadius = 20.dp,
                            borderWidth = 2.dp
                        )
                        .testTag("home_resume_builder_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .pulseBadgeScale()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.KN) "ಹೊಸದು • 10 A4 ವಿನ್ಯಾಸಗಳು" else "NEW • 10 A4 TEMPLATES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.heroAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.KN) "ತಕ್ಷಣದ ರೆಸ್ಯೂಮ್ ಮೇಕರ್ & PDF" else "Instant Resume Builder & PDF",
                                style = MaterialTheme.typography.titleMedium,
                                color = brand.heroOnSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "ವಿವರ ಭರ್ತಿ ಮಾಡಿ, ಲೈವ್ A4 ನೋಡಿ ಮತ್ತು PDF ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ"
                                } else {
                                    "Fill details, preview 10 pro layouts & download A4 PDF"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = brand.heroOnSurfaceMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = brand.heroAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                }
            }

            // 2. Service Categories Grid (6 Categories)
            item(key = "categories_grid") {
                StaggeredEntrance(index = 4) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        title = if (language == AppLanguage.KN) "ಸೇವಾ ವಿಭಾಗಗಳು" else "Explore 6 Service Hubs",
                        actionLabel = if (language == AppLanguage.KN) "ಎಲ್ಲಾ ನೋಡಿ" else "View All",
                        onAction = { onExploreServices(null) }
                    )

                    val categories = ServiceCategory.entries
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        categories.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { category ->
                                    CategoryTile(
                                        category = category,
                                        language = language,
                                        count = BasavashreeCatalog.services.count { it.category == category },
                                        onClick = { onExploreServices(category) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }

            // 3. Active Job & Scholarship Alerts Preview
            item(key = "alerts_preview") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = if (language == AppLanguage.KN) "ತಾಜಾ ಉದ್ಯೋಗ ಮತ್ತು ವಿದ್ಯಾರ್ಥಿವೇತನ" else "Latest Deadlines & Alerts",
                        actionLabel = if (language == AppLanguage.KN) "ಎಲ್ಲಾ ಅಧಿಸೂಚನೆ" else "All Alerts",
                        onAction = onViewAllAlerts
                    )

                    featuredAlerts.take(2).forEach { alert ->
                        AlertPreviewCard(
                            alert = alert,
                            language = language,
                            onApplyWhatsApp = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.alertWhatsAppMessage(
                                        alertTitle = alert.title.get(language),
                                        language = language
                                    )
                                )
                            },
                            onOpenChecklist = {
                                BasavashreeCatalog.serviceById(alert.linkedServiceId)?.let(onServiceClick)
                            }
                        )
                    }
                }
            }

            // 4. Popular Services (Direct Checklist Launch)
            item(key = "popular_header") {
                SectionHeaderRow(
                    title = if (language == AppLanguage.KN) "ಹೆಚ್ಚು ಬಳಕೆಯಾಗುವ ಸೇವೆಗಳು" else "Popular Services & Checklists",
                    actionLabel = if (language == AppLanguage.KN) "ಎಲ್ಲಾ ಸೇವೆಗಳು" else "Browse All",
                    onAction = { onExploreServices(null) }
                )
            }

            items(popularServices, key = { "pop_${it.id}" }) { service ->
                ServiceCard(
                    service = service,
                    language = language,
                    checkedDocumentIds = checkedDocumentIds,
                    onClick = { onServiceClick(service) }
                )
            }

            // 5. Compact Contact & Location Footer Strip
            item(key = "home_footer_card") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
                    border = BorderStroke(1.dp, brand.accentCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = brand.heroAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = info.shopName.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                color = brand.heroOnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = brand.heroAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = info.address.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = brand.heroOnSurfaceMuted
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = brand.heroAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = info.timings.get(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = brand.heroOnSurface
                            )
                        }

                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಸ್ಥಾಪಕರು: ${info.founder.kn} • ನಿರ್ವಹಣೆ: ${info.managedBy.kn}"
                            } else {
                                "Founder: ${info.founder.en} • Managed by: ${info.managedBy.en}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = brand.heroOnSurfaceMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { ShopActions.dialPhone(context, info.primaryPhoneRaw) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_footer_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == AppLanguage.KN) "ಕರೆ ಮಾಡಿ" else "Call Now",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { ShopActions.openGoogleMaps(context) },
                                border = BorderStroke(1.dp, brand.heroOnSurfaceMuted.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = brand.heroOnSurface
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_footer_maps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Map,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == AppLanguage.KN) "ನಕ್ಷೆ ತೆರೆಯಿರಿ" else "Directions",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        TextButton(
                            onClick = onOpenContact,
                            colors = ButtonDefaults.textButtonColors(contentColor = brand.heroAccent),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("home_full_contact_link")
                        ) {
                            Text(
                                text = if (language == AppLanguage.KN) "ಪೂರ್ಣ ಸಂಪರ್ಕ ಮತ್ತು ಇಮೇಲ್ ನೋಡಿ" else "All Phones, Emails & Directions"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyMotivationCard(
    thought: MotivationalThought,
    thoughtNumber: Int,
    totalThoughts: Int,
    language: AppLanguage,
    onNextThought: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val brand = LocalBrandColors.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animatedGlowingBorder(
                primaryColor = MaterialTheme.colorScheme.primary,
                accentColor = brand.heroAccent,
                cornerRadius = 24.dp,
                borderWidth = 2.dp
            )
            .testTag("daily_motivation_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            brand.heroStart,
                            brand.heroEnd,
                            brand.heroStart
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row: Glowing Quote Icon + "Today's Inspiration / ಇಂದಿನ ಸ್ಫೂರ್ತಿ" Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Glowing Executive Sky/Blue Quote Emblem with breathing aura
                        val quotePulse = rememberPulseProgress(durationMillis = 2100)
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .scale(0.92f + 0.14f * quotePulse)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                brand.heroAccent.copy(alpha = 0.36f * (0.6f + 0.4f * quotePulse)),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                brand.heroAccent.copy(alpha = 0.34f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                            )
                                        )
                                    )
                                    .border(1.5.dp, brand.heroAccent.copy(alpha = 0.8f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatQuote,
                                    contentDescription = null,
                                    tint = brand.heroAccent,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, brand.heroAccent.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = brand.heroAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (language == AppLanguage.KN) {
                                            "ಇಂದಿನ ಸ್ಫೂರ್ತಿ"
                                        } else {
                                            "Today's Inspiration"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = brand.heroAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "ದಿನದ ಸ್ಫೂರ್ತಿದಾಯಕ ಚಿಂತನೆ"
                                } else {
                                    "Daily Motivational Thought"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = brand.heroOnSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                    ) {
                        Text(
                            text = "$thoughtNumber/$totalThoughts",
                            style = MaterialTheme.typography.labelSmall,
                            color = brand.heroAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Animated Quote Body with smooth directional slide + fade
                AnimatedContent(
                    targetState = thought,
                    transitionSpec = {
                        (slideInHorizontally(
                            initialOffsetX = { it / 6 },
                            animationSpec = tween(260)
                        ) + fadeIn(tween(240))) togetherWith (slideOutHorizontally(
                            targetOffsetX = { -it / 6 },
                            animationSpec = tween(200)
                        ) + fadeOut(tween(180)))
                    },
                    label = "dailyThoughtTransition"
                ) { current ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "\"${current.quote.get(language)}\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = brand.heroOnSurface,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "— ${current.author.get(language)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = brand.heroAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = brand.heroStart.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, brand.accentCardBorder)
                            ) {
                                Text(
                                    text = current.category.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.heroOnSurfaceMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Action Row: Next Thought & Share on WhatsApp with tactile spring press bounce
                val nextBtnInteraction = remember { MutableInteractionSource() }
                val shareBtnInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onNextThought,
                        interactionSource = nextBtnInteraction,
                        border = BorderStroke(1.2.dp, brand.heroAccent.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = brand.heroAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .pressBounceScale(nextBtnInteraction)
                            .testTag("daily_quote_next_button")
                    ) {
                        Text(
                            text = if (language == AppLanguage.KN) "ಮುಂದಿನ ನುಡಿಮುತ್ತು" else "Next Thought",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Button(
                        onClick = onShareWhatsApp,
                        interactionSource = shareBtnInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brand.whatsappBg,
                            contentColor = brand.whatsappContent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .pressBounceScale(shareBtnInteraction)
                            .testTag("daily_quote_share_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್ ಹಂಚಿಕೆ" else "Share WhatsApp",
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
}

@Composable
private fun HeroBannerCard(
    language: AppLanguage,
    onExploreServices: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val brand = LocalBrandColors.current
    val info = BasavashreeCatalog.businessInfo

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = brand.heroStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1796625929464),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // High-contrast gradient overlay + subtle animated golden-orange shimmer sweep
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                brand.heroStart.copy(alpha = 0.96f),
                                brand.heroStart.copy(alpha = 0.86f),
                                brand.heroEnd.copy(alpha = 0.62f)
                            )
                        )
                    )
                    .ambientShimmerOverlay(shimmerColor = brand.heroAccent)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StaggeredEntrance(index = 0, stepDelayMillis = 60L) {
                    val statusPulse = rememberPulseProgress(durationMillis = 1600)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = brand.heroAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, brand.heroAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .scale(0.65f + 0.45f * statusPulse)
                                        .clip(CircleShape)
                                        .background(brand.whatsappBg.copy(alpha = 0.55f * (1f - statusPulse * 0.4f)))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(brand.whatsappBg)
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "ತಾಳಿಕೋಟಿ, ವಿಜಯಪುರ • 8 AM – 10 PM ತೆರೆದಿದೆ"
                                } else {
                                    "Talikoti, Vijayapura • 8 AM – 10 PM Open"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = brand.heroAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                StaggeredEntrance(index = 1, stepDelayMillis = 65L) {
                    Text(
                        text = info.shopName.get(language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = brand.heroOnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                StaggeredEntrance(index = 2, stepDelayMillis = 65L) {
                    Text(
                        text = info.tagline.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.heroOnSurface.copy(alpha = 0.90f)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                StaggeredEntrance(index = 3, stepDelayMillis = 65L) {
                    val exploreInteraction = remember { MutableInteractionSource() }
                    val whatsappInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExploreServices,
                            interactionSource = exploreInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .pressBounceScale(exploreInteraction)
                                .testTag("hero_explore_services_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ಸೇವೆಗಳು" else "Explore Services",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = onWhatsAppClick,
                            interactionSource = whatsappInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brand.whatsappBg,
                                contentColor = brand.whatsappContent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .pressBounceScale(whatsappInteraction)
                                .testTag("hero_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್" else "WhatsApp",
                                style = MaterialTheme.typography.labelLarge,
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
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CategoryTile(
    category: ServiceCategory,
    language: AppLanguage,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, brand.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .interactiveLiftCard(interactionSource)
            .testTag("home_category_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(brand.amberSoftBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = brand.amberOnSoft,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = category.shortTitle.get(language),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = category.subtitle.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AlertPreviewCard(
    alert: JobScholarshipAlert,
    language: AppLanguage,
    onApplyWhatsApp: () -> Unit,
    onOpenChecklist: () -> Unit
) {
    val brand = LocalBrandColors.current
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        onClick = onOpenChecklist,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, brand.amberAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .interactiveLiftCard(cardInteraction)
            .testTag("home_alert_${alert.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = brand.urgentContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = alert.categoryTag.get(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .pulseBadgeScale()
                        .clip(RoundedCornerShape(8.dp))
                        .background(brand.urgentBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = alert.deadlineLabel.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = brand.urgentContent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = alert.title.get(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenChecklist,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.KN) "ದಾಖಲೆಗಳು" else "Doc Checklist",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onApplyWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.whatsappBg,
                        contentColor = brand.whatsappContent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KN) "ಅರ್ಜಿ ಸಲ್ಲಿಸಿ" else "Apply at Shop",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
