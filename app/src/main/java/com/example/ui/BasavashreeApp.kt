package com.example.ui

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AlertUrgency
import com.example.model.AppDestination
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.ui.components.BasavashreeTopBar
import com.example.ui.components.DocumentChecklistSheet
import com.example.ui.components.pulseBadgeScale
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResumeBuilderScreen
import com.example.ui.screens.SelfPrintScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.theme.BasavashreeTheme

private data class NavItemSpec(
    val destination: AppDestination,
    val labelEn: String,
    val labelKn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navItems = listOf(
    NavItemSpec(
        destination = AppDestination.HOME,
        labelEn = "Home",
        labelKn = "ಮುಖಪುಟ",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        tag = "nav_home"
    ),
    NavItemSpec(
        destination = AppDestination.SERVICES,
        labelEn = "Services",
        labelKn = "ಸೇವೆಗಳು",
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        tag = "nav_services"
    ),
    NavItemSpec(
        destination = AppDestination.RESUME,
        labelEn = "Resume",
        labelKn = "ರೆಸ್ಯೂಮ್",
        selectedIcon = Icons.Rounded.Description,
        unselectedIcon = Icons.Outlined.Description,
        tag = "nav_resume"
    ),
    NavItemSpec(
        destination = AppDestination.ALERTS,
        labelEn = "Alerts",
        labelKn = "ಅಧಿಸೂಚನೆ",
        selectedIcon = Icons.Rounded.Campaign,
        unselectedIcon = Icons.Outlined.Campaign,
        tag = "nav_alerts"
    ),
    NavItemSpec(
        destination = AppDestination.CONTACT,
        labelEn = "Visit",
        labelKn = "ಸಂಪರ್ಕ",
        selectedIcon = Icons.Rounded.LocationOn,
        unselectedIcon = Icons.Outlined.LocationOn,
        tag = "nav_contact"
    )
)

@Composable
fun BasavashreeApp(
    viewModel: BasavashreeViewModel = viewModel(),
    aiViewModel: AiAssistantViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiChatState by aiViewModel.chatUiState.collectAsStateWithLifecycle()
    val resumeAiState by aiViewModel.resumeAiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val urgentAlertCount = state.alerts.count { it.urgency == AlertUrgency.CLOSING_SOON }

    // Return to Home screen on back press from secondary destinations
    BackHandler(enabled = state.currentDestination != AppDestination.HOME && state.activeChecklistService == null) {
        viewModel.navigateTo(AppDestination.HOME)
    }

    BasavashreeTheme(
        language = state.language,
        themeMode = state.themeMode
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 640.dp
            val modalBlurRadius by animateDpAsState(
                targetValue = if (state.activeChecklistService != null) 7.dp else 0.dp,
                animationSpec = tween(durationMillis = 240),
                label = "modalBackdropBlur"
            )
            val scaffoldBlurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && modalBlurRadius > 0.dp) {
                Modifier.blur(modalBlurRadius)
            } else {
                Modifier
            }

            Scaffold(
                modifier = scaffoldBlurModifier,
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    BasavashreeTopBar(
                        language = state.language,
                        themeMode = state.themeMode,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onToggleThemeMode = {
                            val next = state.themeMode.toggle()
                            viewModel.toggleThemeMode()
                            val label = when (next) {
                                AppThemeMode.PRO_LIGHT ->
                                    if (state.language == AppLanguage.KN) "ಥೀಮ್: ಪ್ರೊ ಲೈಟ್" else "Theme: Pro Light"
                                AppThemeMode.PRO_DARK ->
                                    if (state.language == AppLanguage.KN) "ಥೀಮ್: ಪ್ರೊ ಡಾರ್ಕ್" else "Theme: Pro Dark"
                            }
                            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                floatingActionButton = {
                    val showAiFab = state.currentDestination in setOf(
                        AppDestination.HOME,
                        AppDestination.SERVICES,
                        AppDestination.ALERTS,
                        AppDestination.CONTACT
                    )
                    if (showAiFab) {
                        FloatingActionButton(
                            onClick = { viewModel.navigateTo(AppDestination.AI_ASSISTANT) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_ai_assistant")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_open_ai_assistant)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = state.currentDestination == item.destination
                                val label = if (state.language == AppLanguage.KN) item.labelKn else item.labelEn
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    icon = {
                                        NavIconWithOptionalBadge(
                                            icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label,
                                            selected = selected,
                                            badgeCount = if (item.destination == AppDestination.ALERTS) urgentAlertCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = state.currentDestination == item.destination
                                val label = if (state.language == AppLanguage.KN) item.labelKn else item.labelEn
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    icon = {
                                        NavIconWithOptionalBadge(
                                            icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label,
                                            selected = selected,
                                            badgeCount = if (item.destination == AppDestination.ALERTS) urgentAlertCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = state.currentDestination,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(240)) +
                                slideInVertically(
                                    initialOffsetY = { it / 18 },
                                    animationSpec = spring(
                                        dampingRatio = 0.84f,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "destinationTransition",
                        modifier = Modifier.weight(1f)
                    ) { destination ->
                        when (destination) {
                            AppDestination.HOME -> HomeScreen(
                                language = state.language,
                                popularServices = state.popularServices,
                                featuredAlerts = state.alerts,
                                checkedDocumentIds = state.checkedDocumentIds,
                                onExploreServices = viewModel::exploreCategory,
                                onOpenAiAssistant = { viewModel.navigateTo(AppDestination.AI_ASSISTANT) },
                                onOpenResumeBuilder = { viewModel.navigateTo(AppDestination.RESUME) },
                                onOpenSelfPrint = { viewModel.navigateTo(AppDestination.SELF_PRINT) },
                                onServiceClick = viewModel::openChecklist,
                                onViewAllAlerts = { viewModel.navigateTo(AppDestination.ALERTS) },
                                onOpenContact = { viewModel.navigateTo(AppDestination.CONTACT) }
                            )

                            AppDestination.SERVICES -> ServicesScreen(
                                language = state.language,
                                selectedCategory = state.selectedCategory,
                                searchQuery = state.searchQuery,
                                services = state.filteredServices,
                                checkedDocumentIds = state.checkedDocumentIds,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onServiceClick = viewModel::openChecklist,
                                onOpenSelfPrint = { viewModel.navigateTo(AppDestination.SELF_PRINT) }
                            )

                            AppDestination.RESUME -> ResumeBuilderScreen(
                                language = state.language,
                                resumeData = state.resumeData,
                                resumeAiState = resumeAiState,
                                onPolishWithAi = {
                                    aiViewModel.polishResumeWithAi(
                                        resumeData = state.resumeData,
                                        language = state.language,
                                        onApplyResult = { polished ->
                                            viewModel.updateResume { current ->
                                                val existingLower = current.allSkillsList().map { it.lowercase() }.toSet()
                                                val newExtras = polished.suggestedSkills.filter {
                                                    it.lowercase() !in existingLower
                                                }
                                                val mergedCustomSkills = listOf(
                                                    current.customSkillsText.trim(),
                                                    newExtras.joinToString(", ")
                                                ).filter { it.isNotBlank() }.joinToString(", ")

                                                current.copy(
                                                    careerObjective = polished.careerObjective,
                                                    workExperience = polished.polishedExperience,
                                                    achievements = polished.achievements,
                                                    customSkillsText = mergedCustomSkills
                                                )
                                            }
                                        }
                                    )
                                },
                                onDismissAiBanner = aiViewModel::dismissResumeAiStatus,
                                onUpdateResume = viewModel::updateResume,
                                onSelectTemplate = viewModel::selectResumeTemplate,
                                onFillSample = viewModel::fillSampleResume,
                                onClearForm = viewModel::clearResumeForm
                            )

                            AppDestination.SELF_PRINT -> SelfPrintScreen(
                                language = state.language,
                                draft = state.selfPrintDraft,
                                printQueue = state.printQueue,
                                latestSubmittedJob = state.latestSubmittedJob,
                                onBack = { viewModel.navigateTo(AppDestination.HOME) },
                                onUpdateDraft = viewModel::updateSelfPrintDraft,
                                onAddFiles = viewModel::addSelfPrintFiles,
                                onRemoveFile = viewModel::removeSelfPrintFile,
                                onAdjustFilePages = viewModel::updateSelfPrintFilePages,
                                onSubmitJob = viewModel::submitSelfPrintJob,
                                onMarkPrinted = viewModel::markPrintJobPrinted,
                                onRemoveQueueJob = viewModel::removePrintQueueJob
                            )

                            AppDestination.AI_ASSISTANT -> AiAssistantScreen(
                                language = state.language,
                                messages = aiMessages,
                                chatUiState = aiChatState,
                                onSendMessage = { prompt, image ->
                                    aiViewModel.sendMessage(
                                        prompt = prompt,
                                        language = state.language,
                                        attachedImage = image
                                    )
                                },
                                onRetry = { aiViewModel.retryLastMessage(state.language) },
                                onClearChat = aiViewModel::clearConversation,
                                onBack = { viewModel.navigateTo(AppDestination.HOME) }
                            )

                            AppDestination.ALERTS -> AlertsScreen(
                                language = state.language,
                                alerts = state.alerts,
                                onOpenServiceChecklist = viewModel::openChecklistById
                            )

                            AppDestination.CONTACT -> ContactScreen(
                                language = state.language
                            )
                        }
                    }
                }
            }

            // Interactive Document Checklist Modal Sheet
            state.activeChecklistService?.let { selectedService ->
                DocumentChecklistSheet(
                    service = selectedService,
                    language = state.language,
                    checkedDocumentIds = state.checkedDocumentIds,
                    onToggleDocument = viewModel::toggleDocument,
                    onResetChecklist = { viewModel.resetChecklist(selectedService) },
                    onDismiss = viewModel::dismissChecklist
                )
            }
        }
    }
}

@Composable
private fun NavIconWithOptionalBadge(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    badgeCount: Int
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navIconScale"
    )
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(modifier = Modifier.pulseBadgeScale()) {
                    Text(text = badgeCount.toString())
                }
            },
            modifier = Modifier.scale(iconScale)
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.scale(iconScale)
        )
    }
}
