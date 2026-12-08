package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ServiceCategory
import com.example.model.ServiceItem
import com.example.ui.components.ServiceCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalBrandColors

@Composable
fun ServicesScreen(
    language: AppLanguage,
    selectedCategory: ServiceCategory?,
    searchQuery: String,
    services: List<ServiceItem>,
    checkedDocumentIds: Set<String>,
    onSelectCategory: (ServiceCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onServiceClick: (ServiceItem) -> Unit,
    onOpenSelfPrint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "services_header") {
                StaggeredEntrance(index = 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.KN) "ಸೇವೆಗಳ ಕೈಪಿಡಿ" else "Services Directory",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.KN) {
                            "ಬೇಕಾದ ದಾಖಲೆಗಳ ಪಟ್ಟಿಯನ್ನು ನೋಡಲು ಯಾವುದೇ ಸೇವೆಯನ್ನು ಟ್ಯಾಪ್ ಮಾಡಿ."
                        } else {
                            "Tap any service to view the exact document checklist before visiting."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = {
                            Text(
                                text = if (language == AppLanguage.KN) {
                                    "ಹುಡುಕಿ (ಉದಾ: ಪಹಣಿ, ಪ್ಯಾನ್, SSP, ಟ್ಯಾಲಿ, ಫ್ಲೆಕ್ಸ್)"
                                } else {
                                    "Search PAN, SSP, RTC, KPSC, Tally, Flex..."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = brand.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("services_search_input")
                    )
                }
                }
            }

            item(key = "category_pills") {
                StaggeredEntrance(index = 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "cat_all") {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = {
                                Text(
                                    text = if (language == AppLanguage.KN) "ಎಲ್ಲಾ" else "All Services",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("filter_pill_all")
                        )
                    }

                    items(ServiceCategory.entries, key = { it.id }) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.shortTitle.get(language),
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("filter_pill_${category.id}")
                        )
                    }
                }
                }
            }

            if (services.isEmpty()) {
                item(key = "empty_services") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಯಾವುದೇ ಸೇವೆ ಕಂಡುಬಂದಿಲ್ಲ"
                            } else {
                                "No matching services found"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "ಬೇರೆ ಪದದಿಂದ ಹುಡುಕಿ ಅಥವಾ ಎಲ್ಲಾ ಸೇವೆಗಳನ್ನು ನೋಡಿ."
                            } else {
                                "Try a different keyword or browse all 6 categories."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onSearchQueryChange("")
                                onSelectCategory(null)
                            },
                            modifier = Modifier.testTag("reset_filters_button")
                        ) {
                            Text(if (language == AppLanguage.KN) "ಎಲ್ಲಾ ಸೇವೆಗಳನ್ನು ತೋರಿಸಿ" else "Show All Services")
                        }
                    }
                }
            } else {
                // Result count header
                item(key = "results_count") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedCategory?.title?.get(language)
                                ?: if (language == AppLanguage.KN) "ಎಲ್ಲಾ 6 ವಿಭಾಗಗಳು" else "All 6 Categories",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.KN) {
                                "${services.size} ಸೇವೆಗಳು"
                            } else {
                                "${services.size} services"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(services, key = { it.id }) { service ->
                    ServiceCard(
                        service = service,
                        language = language,
                        checkedDocumentIds = checkedDocumentIds,
                        onClick = { onServiceClick(service) },
                        onOpenSelfPrint = onOpenSelfPrint,
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
