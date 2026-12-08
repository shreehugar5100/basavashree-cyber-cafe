package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BasavashreeCatalog
import com.example.model.AppLanguage
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.floatingLogoGlow
import com.example.ui.components.pressBounceScale
import com.example.ui.components.pulseBadgeScale
import com.example.ui.theme.LocalBrandColors
import com.example.util.ShopActions

@Composable
fun ContactScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val info = BasavashreeCatalog.businessInfo
    val isOpen = ShopActions.isShopCurrentlyOpen()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Brand & Leadership Identity Card
            item(key = "brand_identity_card") {
                StaggeredEntrance(index = 0) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.accentCardBg),
                    border = BorderStroke(1.dp, brand.accentCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_app_logo_1796625928621),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .floatingLogoGlow(glowColor = brand.heroAccent, floatAmplitudePx = 4f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = info.shopName.get(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = brand.heroOnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (language == AppLanguage.KN) {
                                        "ತಾಳಿಕೋಟಿ, ವಿಜಯಪುರ ಜಿಲ್ಲೆ, ಕರ್ನಾಟಕ"
                                    } else {
                                        "Talikoti, Vijayapura District, Karnataka"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = brand.heroAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        HorizontalDivider(color = brand.heroOnSurface.copy(alpha = 0.14f))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = brand.heroAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = if (language == AppLanguage.KN) "ಸ್ಥಾಪಕರು (Founder)" else "Founder",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.heroOnSurfaceMuted
                                )
                                Text(
                                    text = info.founder.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = brand.heroOnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupervisorAccount,
                                contentDescription = null,
                                tint = brand.heroAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = if (language == AppLanguage.KN) "ನಿರ್ವಹಣೆ (Managed By)" else "Managed By",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.heroOnSurfaceMuted
                                )
                                Text(
                                    text = info.managedBy.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = brand.heroOnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                }
            }

            // 2. Shop Timings Card
            item(key = "timings_card") {
                StaggeredEntrance(index = 1) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, brand.cardBorder),
                    modifier = Modifier.fillMaxWidth()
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
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isOpen) brand.successBg else brand.amberSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = if (isOpen) brand.successContent else brand.amberOnSoft,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.KN) "ಅಂಗಡಿ ಸಮಯ" else "Shop Timings",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .pulseBadgeScale(enabled = isOpen)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isOpen) brand.successBg else brand.amberSoftBg)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isOpen) {
                                            if (language == AppLanguage.KN) "ಈಗ ತೆರೆದಿದೆ" else "OPEN NOW"
                                        } else {
                                            if (language == AppLanguage.KN) "ಮುಚ್ಚಿದೆ" else "CLOSED"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOpen) brand.successContent else brand.amberOnSoft,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = info.timings.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                }
            }

            // 3. Direct Phone & WhatsApp Contacts
            item(key = "phone_whatsapp_card") {
                StaggeredEntrance(index = 2) {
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
                            text = if (language == AppLanguage.KN) "ನೇರ ಕರೆ ಮತ್ತು ವಾಟ್ಸಾಪ್" else "Call & Direct WhatsApp",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        PhoneContactRow(
                            label = if (language == AppLanguage.KN) "ಪ್ರಾಥಮಿಕ ಸಂಖ್ಯೆ (ವಾಟ್ಸಾಪ್)" else "Primary Desk & WhatsApp",
                            phoneDisplay = info.primaryPhoneDisplay,
                            onCall = { ShopActions.dialPhone(context, info.primaryPhoneRaw) },
                            onWhatsApp = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.generalWhatsAppGreeting(language),
                                    phoneRaw = info.primaryPhoneRaw
                                )
                            },
                            testTagPrefix = "primary_phone"
                        )

                        HorizontalDivider(color = brand.cardBorder)

                        PhoneContactRow(
                            label = if (language == AppLanguage.KN) "ಪರ್ಯಾಯ ಸಂಖ್ಯೆ (ವಾಟ್ಸಾಪ್)" else "Secondary Desk & WhatsApp",
                            phoneDisplay = info.secondaryPhoneDisplay,
                            onCall = { ShopActions.dialPhone(context, info.secondaryPhoneRaw) },
                            onWhatsApp = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.generalWhatsAppGreeting(language),
                                    phoneRaw = info.secondaryPhoneRaw
                                )
                            },
                            testTagPrefix = "secondary_phone"
                        )

                        val chatInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                ShopActions.openWhatsApp(
                                    context = context,
                                    message = ShopActions.generalWhatsAppGreeting(language),
                                    phoneRaw = info.primaryPhoneRaw
                                )
                            },
                            interactionSource = chatInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = brand.whatsappBg,
                                contentColor = brand.whatsappContent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .pressBounceScale(chatInteraction)
                                .testTag("contact_direct_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ವಾಟ್ಸಾಪ್ ನೇರ ಚಾಟ್ ಪ್ರಾರಂಭಿಸಿ" else "Start Direct WhatsApp Chat",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                }
            }

            // 4. Location & Google Maps Card
            item(key = "location_maps_card") {
                StaggeredEntrance(index = 3) {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.KN) "ಕೇಂದ್ರದ ವಿಳಾಸ (ತಾಳಿಕೋಟಿ)" else "Visit Our Talikoti Centre",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = info.address.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = brand.amberSoftBg
                        ) {
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "ಗುರುತು: ${info.landmark.kn}"
                                } else {
                                    "Landmark: ${info.landmark.en}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = brand.amberOnSoft,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }

                        val mapsInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { ShopActions.openGoogleMaps(context) },
                            interactionSource = mapsInteraction,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .pressBounceScale(mapsInteraction)
                                .testTag("contact_google_maps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = stringResource(R.string.cd_maps_action),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.KN) "ಗೂಗಲ್ ಮ್ಯಾಪ್ಸ್‌ನಲ್ಲಿ ತೆರೆಯಿರಿ" else "Open Talikoti Location in Google Maps",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                }
            }

            // 5. Email Support Card
            item(key = "email_support_card") {
                StaggeredEntrance(index = 4) {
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
                            text = if (language == AppLanguage.KN) "ದಾಖಲೆ / ಪ್ರಿಂಟ್‌ಗಾಗಿ ಇಮೇಲ್" else "Email for Documents & Print Files",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        EmailRow(
                            email = info.primaryEmail,
                            tag = "primary_email",
                            onClick = {
                                ShopActions.sendEmail(
                                    context = context,
                                    email = info.primaryEmail,
                                    subject = "Service / Print Inquiry - Basavashree Cyber Cafe"
                                )
                            }
                        )

                        EmailRow(
                            email = info.secondaryEmail,
                            tag = "secondary_email",
                            onClick = {
                                ShopActions.sendEmail(
                                    context = context,
                                    email = info.secondaryEmail,
                                    subject = "Service / Print Inquiry - Basavashree Cyber Cafe"
                                )
                            }
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PhoneContactRow(
    label: String,
    phoneDisplay: String,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    testTagPrefix: String
) {
    val brand = LocalBrandColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCall)
                .padding(vertical = 4.dp)
                .testTag("${testTagPrefix}_tap_call")
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = phoneDisplay,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = onCall,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_call_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = stringResource(R.string.cd_call_action)
                )
            }

            FilledTonalIconButton(
                onClick = onWhatsApp,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = brand.whatsappSoftBg,
                    contentColor = brand.whatsappBg
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_whatsapp_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                    contentDescription = stringResource(R.string.cd_whatsapp_action)
                )
            }
        }
    }
}

@Composable
private fun EmailRow(
    email: String,
    tag: String,
    onClick: () -> Unit
) {
    val brand = LocalBrandColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = brand.subtleSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("contact_$tag")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = email,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
