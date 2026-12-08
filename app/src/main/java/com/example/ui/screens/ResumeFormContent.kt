package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkHistory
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
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import com.example.R
import com.example.model.AppLanguage
import com.example.model.EducationEntry
import com.example.model.ResumeAiUiState
import com.example.model.ResumeData
import com.example.model.ResumePresets
import com.example.ui.theme.LocalBrandColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeFormContent(
    language: AppLanguage,
    resumeData: ResumeData,
    photoBitmap: Bitmap?,
    resumeAiState: ResumeAiUiState,
    onPolishWithAi: () -> Unit,
    onDismissAiBanner: () -> Unit,
    onUpdateResume: ((ResumeData) -> ResumeData) -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onFillSample: () -> Unit,
    onClearForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Operator Utility Row (Fill Sample / Clear)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onFillSample,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = brand.accentCardBg,
                    contentColor = brand.amberAccent
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("resume_fill_sample_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.KN) "ಮಾದರಿ ಭರ್ತಿ" else "Fill Sample",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onClearForm,
                border = BorderStroke(1.dp, brand.cardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("resume_clear_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (language == AppLanguage.KN) "ತೆರವುಗೊಳಿಸಿ" else "Clear Form")
            }
        }

        // Gemini AI Resume Polish Copilot Card (Structured JSON output)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.KN) "AI ರೆಸ್ಯೂಮ್ ಬರಹಗಾರ" else "AI Resume Polish",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ನಿಮ್ಮ ವಿದ್ಯಾರ್ಹತೆಗೆ ತಕ್ಕ ವೃತ್ತಿ ಗುರಿ, ಅನುಭವ & ಕೌಶಲ್ಯಗಳನ್ನು AI ನಿಂದ ವೃತ್ತಿಪರವಾಗಿ ಬರೆಯಿರಿ"
                            } else {
                                "Auto-polish your Objective, Experience, Achievements & Skills into crisp ATS English"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val isAiLoading = resumeAiState is ResumeAiUiState.Loading
                Button(
                    onClick = onPolishWithAi,
                    enabled = !isAiLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("resume_ai_polish_button")
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "AI ರೆಸ್ಯೂಮ್ ಸುಧಾರಿಸುತ್ತಿದೆ..." else "Polishing with AI...",
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.KN) "AI ನಿಂದ ರೆಸ್ಯೂಮ್ ಸುಧಾರಿಸಿ" else "Polish Resume with AI",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                when (resumeAiState) {
                    is ResumeAiUiState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = brand.successBg
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = brand.successContent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = resumeAiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = brand.successContent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissAiBanner,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_close_sheet),
                                        tint = brand.successContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    is ResumeAiUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = resumeAiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissAiBanner,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_close_sheet),
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }

        // 1. Profile Photo Upload (Optional)
        FormSectionCard(
            icon = Icons.Rounded.AddAPhoto,
            title = if (language == AppLanguage.KN) "ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ (ಐಚ್ಛಿಕ)" else "Profile Photo (Optional)"
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(brand.subtleSurface)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        val imgBitmap = remember(photoBitmap) { photoBitmap.asImageBitmap() }
                        Image(
                            bitmap = imgBitmap,
                            contentDescription = stringResource(R.string.cd_resume_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = brand.amberAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ರೆಸ್ಯೂಮ್‌ಗೆ ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ ಸೇರಿಸಿ (ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ)"
                        } else {
                            "Add a passport photo for your resume (zero-permission photo picker)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = onPickPhoto,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("resume_upload_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (photoBitmap == null) {
                                    if (language == AppLanguage.KN) "ಫೋಟೋ ಆಯ್ಕೆ" else "Upload Photo"
                                } else {
                                    if (language == AppLanguage.KN) "ಬದಲಿಸಿ" else "Change"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        if (photoBitmap != null) {
                            TextButton(
                                onClick = onRemovePhoto,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("resume_remove_photo_button")
                            ) {
                                Text(if (language == AppLanguage.KN) "ತೆಗೆಯಿರಿ" else "Remove")
                            }
                        }
                    }
                }
            }
        }

        // 2. Personal Details
        FormSectionCard(
            icon = Icons.Rounded.Person,
            title = if (language == AppLanguage.KN) "ವೈಯಕ್ತಿಕ ವಿವರಗಳು" else "Personal Details"
        ) {
            ResumeTextField(
                value = resumeData.fullName,
                onValueChange = { v -> onUpdateResume { it.copy(fullName = v) } },
                label = if (language == AppLanguage.KN) "ಪೂರ್ಣ ಹೆಸರು (Full Name)" else "Full Name",
                placeholder = "e.g., Ramesh A. Hugar",
                tag = "resume_full_name"
            )
            ResumeTextField(
                value = resumeData.fatherName,
                onValueChange = { v -> onUpdateResume { it.copy(fatherName = v) } },
                label = if (language == AppLanguage.KN) "ತಂದೆಯ ಹೆಸರು (Father's Name)" else "Father's Name",
                placeholder = "e.g., Basavaraj Hugar",
                tag = "resume_father_name"
            )
            ResumeTextField(
                value = resumeData.dateOfBirth,
                onValueChange = { v -> onUpdateResume { it.copy(dateOfBirth = v) } },
                label = if (language == AppLanguage.KN) "ಜನ್ಮ ದಿನಾಂಕ (Date of Birth)" else "Date of Birth",
                placeholder = "DD/MM/YYYY",
                tag = "resume_dob"
            )

            Text(
                text = if (language == AppLanguage.KN) "ಲಿಂಗ (Gender)" else "Gender",
                style = MaterialTheme.typography.labelMedium,
                color = brand.amberAccent,
                fontWeight = FontWeight.Bold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResumePresets.genderOptions.forEach { option ->
                    FilterChip(
                        selected = resumeData.gender == option.en,
                        onClick = { onUpdateResume { it.copy(gender = option.en) } },
                        label = { Text(option.get(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Text(
                text = if (language == AppLanguage.KN) "ವೈವಾಹಿಕ ಸ್ಥಿತಿ (Marital Status)" else "Marital Status",
                style = MaterialTheme.typography.labelMedium,
                color = brand.amberAccent,
                fontWeight = FontWeight.Bold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResumePresets.maritalStatusOptions.forEach { option ->
                    FilterChip(
                        selected = resumeData.maritalStatus == option.en,
                        onClick = { onUpdateResume { it.copy(maritalStatus = option.en) } },
                        label = { Text(option.get(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            ResumeTextField(
                value = resumeData.languagesKnown,
                onValueChange = { v -> onUpdateResume { it.copy(languagesKnown = v) } },
                label = if (language == AppLanguage.KN) "ತಿಳಿದಿರುವ ಭಾಷೆಗಳು (Languages Known)" else "Languages Known",
                placeholder = "Kannada, English, Hindi",
                tag = "resume_languages"
            )
        }

        // 3. Contact & Address
        FormSectionCard(
            icon = Icons.Rounded.ContactPhone,
            title = if (language == AppLanguage.KN) "ಸಂಪರ್ಕ ಮತ್ತು ವಿಳಾಸ" else "Contact & Address"
        ) {
            ResumeTextField(
                value = resumeData.mobileNumber,
                onValueChange = { v -> onUpdateResume { it.copy(mobileNumber = v) } },
                label = if (language == AppLanguage.KN) "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ (Mobile Number)" else "Mobile Number",
                placeholder = "+91 88848 96371",
                keyboardType = KeyboardType.Phone,
                tag = "resume_mobile"
            )
            ResumeTextField(
                value = resumeData.emailId,
                onValueChange = { v -> onUpdateResume { it.copy(emailId = v) } },
                label = if (language == AppLanguage.KN) "ಇಮೇಲ್ ಐಡಿ (Email ID)" else "Email ID",
                placeholder = "yourname@gmail.com",
                keyboardType = KeyboardType.Email,
                tag = "resume_email"
            )
            ResumeTextField(
                value = resumeData.fullAddress,
                onValueChange = { v -> onUpdateResume { it.copy(fullAddress = v) } },
                label = if (language == AppLanguage.KN) "ಪೂರ್ಣ ವಿಳಾಸ (Full Address)" else "Full Address",
                placeholder = "Talikoti, Vijayapura, Karnataka - 586214",
                singleLine = false,
                minLines = 2,
                tag = "resume_address"
            )
        }

        // 4. Career Objective + 4 Ready-to-Pick Templates
        FormSectionCard(
            icon = Icons.Rounded.Flag,
            title = if (language == AppLanguage.KN) "ವೃತ್ತಿ ಗುರಿ (Career Objective)" else "Career Objective"
        ) {
            Text(
                text = if (language == AppLanguage.KN) "ಸಿದ್ಧ ಮಾದರಿ ಆಯ್ಕೆಮಾಡಿ:" else "Tap a ready-to-pick template:",
                style = MaterialTheme.typography.labelMedium,
                color = brand.amberAccent,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ResumePresets.objectivePresets.forEach { preset ->
                    val selected = resumeData.careerObjective == preset.text
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateResume { it.copy(careerObjective = preset.text) } },
                        label = { Text(preset.label.get(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("objective_preset_${preset.id}")
                    )
                }
            }
            ResumeTextField(
                value = resumeData.careerObjective,
                onValueChange = { v -> onUpdateResume { it.copy(careerObjective = v) } },
                label = if (language == AppLanguage.KN) "ವೃತ್ತಿ ಗುರಿ ವಿವರ (English Output)" else "Objective Statement",
                placeholder = "Write or choose a career objective...",
                singleLine = false,
                minLines = 3,
                tag = "resume_objective"
            )
        }

        // 5. Educational Qualifications
        FormSectionCard(
            icon = Icons.Rounded.School,
            title = if (language == AppLanguage.KN) "ಶೈಕ್ಷಣಿಕ ವಿದ್ಯಾರ್ಹತೆಗಳು" else "Educational Qualifications"
        ) {
            resumeData.educations.forEachIndexed { index, entry ->
                EducationEntryEditor(
                    index = index,
                    entry = entry,
                    language = language,
                    canRemove = resumeData.educations.size > 1,
                    onChange = { updated ->
                        onUpdateResume { state ->
                            state.copy(
                                educations = state.educations.map {
                                    if (it.id == entry.id) updated else it
                                }
                            )
                        }
                    },
                    onRemove = {
                        onUpdateResume { state ->
                            state.copy(educations = state.educations.filterNot { it.id == entry.id })
                        }
                    }
                )
                if (index < resumeData.educations.lastIndex) {
                    HorizontalDivider(color = brand.cardBorder)
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = if (language == AppLanguage.KN) "ತ್ವರಿತವಾಗಿ ಕೋರ್ಸ್ ಸೇರಿಸಿ:" else "Quick add qualification:",
                style = MaterialTheme.typography.labelMedium,
                color = brand.amberAccent,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ResumePresets.quickQualificationNames.forEach { courseName ->
                    SuggestionChip(
                        onClick = {
                            val newId = "edu_${System.currentTimeMillis()}_${courseName.hashCode()}"
                            onUpdateResume { state ->
                                state.copy(
                                    educations = state.educations + EducationEntry(
                                        id = newId,
                                        qualification = courseName,
                                        boardOrUniversity = "",
                                        year = "",
                                        percentage = ""
                                    )
                                )
                            }
                        },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(courseName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // 6. Computer Skills & Technical Knowledge
        FormSectionCard(
            icon = Icons.Rounded.Computer,
            title = if (language == AppLanguage.KN) "ಕಂಪ್ಯೂಟರ್ ಮತ್ತು ತಾಂತ್ರಿಕ ಕೌಶಲ್ಯಗಳು" else "Computer & Technical Skills"
        ) {
            Text(
                text = if (language == AppLanguage.KN) "ನಿಮ್ಮ ಕೌಶಲ್ಯಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ:" else "Tap to toggle skills:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ResumePresets.quickComputerSkills.forEach { skill ->
                    val selected = skill in resumeData.computerSkills
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onUpdateResume { state ->
                                val next = if (selected) state.computerSkills - skill else state.computerSkills + skill
                                state.copy(computerSkills = next)
                            }
                        },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(skill, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            ResumeTextField(
                value = resumeData.customSkillsText,
                onValueChange = { v -> onUpdateResume { it.copy(customSkillsText = v) } },
                label = if (language == AppLanguage.KN) "ಇತರೆ ಕೌಶಲ್ಯಗಳು (ಕಾಮಾದಿಂದ ಬೇರ್ಪಡಿಸಿ)" else "Additional Skills (comma separated)",
                placeholder = "e.g., AutoCAD, GST Filing, Spoken English",
                tag = "resume_custom_skills"
            )
        }

        // 7. Work Experience & Achievements
        FormSectionCard(
            icon = Icons.Rounded.WorkHistory,
            title = if (language == AppLanguage.KN) "ಅನುಭವ ಮತ್ತು ಸಾಧನೆಗಳು" else "Work Experience & Achievements"
        ) {
            ResumeTextField(
                value = resumeData.workExperience,
                onValueChange = { v -> onUpdateResume { it.copy(workExperience = v) } },
                label = if (language == AppLanguage.KN) "ಕೆಲಸದ ಅನುಭವ (Work Experience)" else "Work Experience",
                placeholder = "Fresher or describe roles & duration",
                singleLine = false,
                minLines = 2,
                tag = "resume_experience"
            )
            ResumeTextField(
                value = resumeData.achievements,
                onValueChange = { v -> onUpdateResume { it.copy(achievements = v) } },
                label = if (language == AppLanguage.KN) "ಸಾಧನೆಗಳು / ಪ್ರಮಾಣಪತ್ರಗಳು (Achievements)" else "Achievements & Certifications",
                placeholder = "e.g., Certified in Tally Prime GST, NSS Volunteer",
                singleLine = false,
                minLines = 2,
                tag = "resume_achievements"
            )
        }

        // 8. Declaration & Signature
        FormSectionCard(
            icon = Icons.Rounded.EditNote,
            title = if (language == AppLanguage.KN) "ಘೋಷಣೆ ಮತ್ತು ಸಹಿ ವಿವರ" else "Declaration & Signature"
        ) {
            ResumeTextField(
                value = resumeData.declaration,
                onValueChange = { v -> onUpdateResume { it.copy(declaration = v) } },
                label = if (language == AppLanguage.KN) "ಘೋಷಣೆ (Declaration)" else "Declaration",
                placeholder = "I hereby declare that...",
                singleLine = false,
                minLines = 2,
                tag = "resume_declaration"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResumeTextField(
                    value = resumeData.signaturePlace,
                    onValueChange = { v -> onUpdateResume { it.copy(signaturePlace = v) } },
                    label = if (language == AppLanguage.KN) "ಸ್ಥಳ (Place)" else "Place",
                    placeholder = "Talikoti",
                    tag = "resume_place",
                    modifier = Modifier.weight(1f)
                )
                ResumeTextField(
                    value = resumeData.signatureDate,
                    onValueChange = { v -> onUpdateResume { it.copy(signatureDate = v) } },
                    label = if (language == AppLanguage.KN) "ದಿನಾಂಕ (Date)" else "Date",
                    placeholder = "DD/MM/YYYY",
                    tag = "resume_date",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    val brand = LocalBrandColors.current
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun EducationEntryEditor(
    index: Int,
    entry: EducationEntry,
    language: AppLanguage,
    canRemove: Boolean,
    onChange: (EducationEntry) -> Unit,
    onRemove: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (language == AppLanguage.KN) "ವಿದ್ಯಾರ್ಹತೆ #${index + 1}" else "Qualification #${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            if (canRemove) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_education),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        ResumeTextField(
            value = entry.qualification,
            onValueChange = { onChange(entry.copy(qualification = it)) },
            label = if (language == AppLanguage.KN) "ಪರೀಕ್ಷೆ / ಪದವಿ (Course)" else "Qualification / Degree",
            placeholder = "SSLC / PUC / B.A. / B.Com / B.Ed",
            tag = "edu_qual_$index"
        )
        ResumeTextField(
            value = entry.boardOrUniversity,
            onValueChange = { onChange(entry.copy(boardOrUniversity = it)) },
            label = if (language == AppLanguage.KN) "ಬೋರ್ಡ್ / ವಿಶ್ವವಿದ್ಯಾಲಯ" else "Board / University",
            placeholder = "KSEAB / RCU Belagavi",
            tag = "edu_board_$index"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ResumeTextField(
                value = entry.year,
                onValueChange = { onChange(entry.copy(year = it)) },
                label = if (language == AppLanguage.KN) "ವರ್ಷ (Year)" else "Passing Year",
                placeholder = "2024",
                keyboardType = KeyboardType.Number,
                tag = "edu_year_$index",
                modifier = Modifier.weight(1f)
            )
            ResumeTextField(
                value = entry.percentage,
                onValueChange = { onChange(entry.copy(percentage = it)) },
                label = if (language == AppLanguage.KN) "ಶೇಕಡಾವಾರು (%)" else "Percentage / CGPA",
                placeholder = "78.5%",
                tag = "edu_pct_$index",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ResumeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    tag: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val brand = LocalBrandColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = brand.cardBorder,
            focusedContainerColor = brand.subtleSurface.copy(alpha = 0.55f),
            unfocusedContainerColor = brand.subtleSurface.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}
