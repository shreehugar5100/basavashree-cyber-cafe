package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BasavashreeCatalog
import com.example.data.PreferencesRepository
import com.example.model.AppDestination
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.JobScholarshipAlert
import com.example.model.PrintJobStatus
import com.example.model.PrintQueueJob
import com.example.model.ResumeData
import com.example.model.ResumePresets
import com.example.model.ResumeTemplateType
import com.example.model.SelfPrintDraft
import com.example.model.ServiceCategory
import com.example.model.ServiceItem
import com.example.model.UploadedPrintFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BasavashreeUiState(
    val language: AppLanguage = AppLanguage.EN,
    val themeMode: AppThemeMode = AppThemeMode.PRO_LIGHT,
    val currentDestination: AppDestination = AppDestination.HOME,
    val selectedCategory: ServiceCategory? = null,
    val searchQuery: String = "",
    val activeChecklistService: ServiceItem? = null,
    val checkedDocumentIds: Set<String> = emptySet(),
    val filteredServices: List<ServiceItem> = BasavashreeCatalog.services,
    val popularServices: List<ServiceItem> = BasavashreeCatalog.services.filter { it.isPopular },
    val alerts: List<JobScholarshipAlert> = BasavashreeCatalog.alerts,
    val resumeData: ResumeData = ResumeData(),
    val selfPrintDraft: SelfPrintDraft = SelfPrintDraft(),
    val printQueue: List<PrintQueueJob> = emptyList(),
    val latestSubmittedJob: PrintQueueJob? = null
)

private data class LocalNavState(
    val currentDestination: AppDestination = AppDestination.HOME,
    val selectedCategory: ServiceCategory? = null,
    val searchQuery: String = "",
    val activeChecklistService: ServiceItem? = null
)

private data class SelfPrintStateHolder(
    val draft: SelfPrintDraft = SelfPrintDraft(),
    val queue: List<PrintQueueJob> = emptyList(),
    val latestSubmittedJob: PrintQueueJob? = null
)

class BasavashreeViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)
    private val localNavState = MutableStateFlow(LocalNavState())
    private val resumeState = MutableStateFlow(
        ResumeData(signatureDate = formattedToday())
    )
    private val selfPrintState = MutableStateFlow(SelfPrintStateHolder())

    private val prefsFlow = combine(
        preferencesRepository.languageFlow,
        preferencesRepository.themeModeFlow,
        preferencesRepository.checkedDocumentIdsFlow
    ) { language, themeMode, checkedDocs ->
        Triple(language, themeMode, checkedDocs)
    }

    val uiState: StateFlow<BasavashreeUiState> = combine(
        prefsFlow,
        localNavState,
        resumeState,
        selfPrintState
    ) { (language, themeMode, checkedDocs), nav, resume, selfPrint ->
        val query = nav.searchQuery.trim().lowercase()
        val filtered = BasavashreeCatalog.services.filter { service ->
            val categoryMatch = nav.selectedCategory == null || service.category == nav.selectedCategory
            val queryMatch = query.isEmpty() ||
                service.name.en.lowercase().contains(query) ||
                service.name.kn.lowercase().contains(query) ||
                service.shortDescription.en.lowercase().contains(query) ||
                service.shortDescription.kn.lowercase().contains(query) ||
                service.category.title.en.lowercase().contains(query) ||
                service.category.title.kn.lowercase().contains(query)
            categoryMatch && queryMatch
        }

        BasavashreeUiState(
            language = language,
            themeMode = themeMode,
            currentDestination = nav.currentDestination,
            selectedCategory = nav.selectedCategory,
            searchQuery = nav.searchQuery,
            activeChecklistService = nav.activeChecklistService,
            checkedDocumentIds = checkedDocs,
            filteredServices = filtered,
            popularServices = BasavashreeCatalog.services.filter { it.isPopular },
            alerts = BasavashreeCatalog.alerts,
            resumeData = resume,
            selfPrintDraft = selfPrint.draft,
            printQueue = selfPrint.queue,
            latestSubmittedJob = selfPrint.latestSubmittedJob
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BasavashreeUiState(resumeData = ResumeData(signatureDate = formattedToday()))
    )

    fun toggleLanguage() {
        val next = uiState.value.language.toggle()
        viewModelScope.launch {
            preferencesRepository.setLanguage(next)
        }
    }

    fun toggleThemeMode() {
        val next = uiState.value.themeMode.toggle()
        viewModelScope.launch {
            preferencesRepository.setThemeMode(next)
        }
    }

    fun navigateTo(destination: AppDestination) {
        localNavState.update { it.copy(currentDestination = destination) }
    }

    fun exploreCategory(category: ServiceCategory?) {
        localNavState.update {
            it.copy(
                currentDestination = AppDestination.SERVICES,
                selectedCategory = category,
                searchQuery = ""
            )
        }
    }

    fun selectCategory(category: ServiceCategory?) {
        localNavState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        localNavState.update { it.copy(searchQuery = query) }
    }

    fun openChecklist(service: ServiceItem) {
        localNavState.update { it.copy(activeChecklistService = service) }
    }

    fun openChecklistById(serviceId: String) {
        val service = BasavashreeCatalog.serviceById(serviceId) ?: return
        openChecklist(service)
    }

    fun dismissChecklist() {
        localNavState.update { it.copy(activeChecklistService = null) }
    }

    fun toggleDocument(documentId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleDocumentChecked(documentId)
        }
    }

    fun resetChecklist(service: ServiceItem) {
        viewModelScope.launch {
            preferencesRepository.resetServiceDocuments(service.documents.map { it.id })
        }
    }

    // Resume Builder actions
    fun updateResume(transform: (ResumeData) -> ResumeData) {
        resumeState.update(transform)
    }

    fun selectResumeTemplate(template: ResumeTemplateType) {
        resumeState.update { it.copy(selectedTemplate = template) }
    }

    fun fillSampleResume() {
        val currentTemplate = resumeState.value.selectedTemplate
        val currentPhoto = resumeState.value.photoUriString
        resumeState.value = ResumePresets.sampleProfile(formattedToday()).copy(
            selectedTemplate = currentTemplate,
            photoUriString = currentPhoto
        )
    }

    fun clearResumeForm() {
        val currentTemplate = resumeState.value.selectedTemplate
        resumeState.value = ResumeData(
            signatureDate = formattedToday(),
            selectedTemplate = currentTemplate
        )
    }

    // QR Self-Print & Shop Queue actions
    fun updateSelfPrintDraft(transform: (SelfPrintDraft) -> SelfPrintDraft) {
        selfPrintState.update { it.copy(draft = transform(it.draft)) }
    }

    fun addSelfPrintFiles(newFiles: List<UploadedPrintFile>) {
        if (newFiles.isEmpty()) return
        selfPrintState.update { state ->
            state.copy(draft = state.draft.copy(files = state.draft.files + newFiles))
        }
    }

    fun removeSelfPrintFile(fileId: String) {
        selfPrintState.update { state ->
            state.copy(
                draft = state.draft.copy(files = state.draft.files.filterNot { it.id == fileId })
            )
        }
    }

    fun updateSelfPrintFilePages(fileId: String, delta: Int) {
        selfPrintState.update { state ->
            val updated = state.draft.files.map { file ->
                if (file.id == fileId) {
                    file.copy(pageCount = (file.pageCount + delta).coerceIn(1, 500))
                } else file
            }
            state.copy(draft = state.draft.copy(files = updated))
        }
    }

    fun submitSelfPrintJob(): PrintQueueJob {
        val draft = selfPrintState.value.draft
        val existingTokens = selfPrintState.value.queue.map { it.tokenId }.toSet()
        var token: String
        do {
            val number = Random.nextInt(1000, 9999)
            token = "#BS-$number"
        } while (token in existingTokens)

        val job = PrintQueueJob(
            tokenId = token,
            customerName = draft.customerName.trim().ifBlank { "Walk-in Customer" },
            mobileNumber = draft.mobileNumber.trim().ifBlank { "Not provided" },
            files = draft.files,
            printType = draft.printType,
            paperSize = draft.paperSize,
            sides = draft.sides,
            copies = draft.copies.coerceAtLeast(1),
            totalPagesPerCopy = draft.totalPagesPerCopy,
            estimatedTotalInr = draft.estimatedTotalInr,
            notes = draft.notes.trim(),
            submittedAtFormatted = SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()).format(Date()),
            status = PrintJobStatus.PENDING
        )

        selfPrintState.update { state ->
            state.copy(
                queue = listOf(job) + state.queue,
                latestSubmittedJob = job,
                draft = SelfPrintDraft(
                    customerName = draft.customerName,
                    mobileNumber = draft.mobileNumber
                )
            )
        }
        return job
    }

    fun markPrintJobPrinted(tokenId: String) {
        selfPrintState.update { state ->
            state.copy(
                queue = state.queue.map { job ->
                    if (job.tokenId == tokenId) job.copy(status = PrintJobStatus.PRINTED) else job
                }
            )
        }
    }

    fun removePrintQueueJob(tokenId: String) {
        selfPrintState.update { state ->
            state.copy(queue = state.queue.filterNot { it.tokenId == tokenId })
        }
    }

    fun dismissLatestSubmittedJob() {
        selfPrintState.update { it.copy(latestSubmittedJob = null) }
    }

    private fun formattedToday(): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
}
