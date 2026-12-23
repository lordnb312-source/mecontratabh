package com.brener.mecontratabh.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brener.mecontratabh.data.JobSourceFactory
import com.brener.mecontratabh.data.ResumeAiFactory
import com.brener.mecontratabh.data.ResumeAiResult
import com.brener.mecontratabh.data.local.ResumeData
import com.brener.mecontratabh.data.local.ResumeStore
import com.brener.mecontratabh.data.local.AppDatabase
import com.brener.mecontratabh.data.local.JobStateEntity
import com.brener.mecontratabh.data.local.ProfileStore
import com.brener.mecontratabh.domain.Entitlements
import com.brener.mecontratabh.domain.Job
import com.brener.mecontratabh.domain.MatchEngine
import com.brener.mecontratabh.domain.ScoredJob
import com.brener.mecontratabh.domain.UserProfile
import com.brener.mecontratabh.work.AlertScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class UiState(
    val profile: UserProfile = UserProfile(),
    val profileLoaded: Boolean = false,
    val ranked: List<ScoredJob> = emptyList(),
    val states: Map<String, JobStateEntity> = emptyMap(),
    val loading: Boolean = false,
    val error: String? = null,
    val sourceName: String = "",
    val isDemo: Boolean = true,
    val resume: ResumeData = ResumeData(),
    val resumeAiMessage: String? = null,
    val resumeAiLoading: Boolean = false
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val profileStore = ProfileStore(application)
    private val resumeStore = ResumeStore(application)
    private val resumeAi = ResumeAiFactory.create()
    private val dao = AppDatabase.get(application).jobStateDao()
    private val source = JobSourceFactory.create()

    private val _state = MutableStateFlow(
        UiState(sourceName = source.displayName, isDemo = source.isDemo)
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var rawJobs: List<Job> = emptyList()

    init {
        viewModelScope.launch {
            val profile = profileStore.profile.first()
            _state.value = _state.value.copy(profile = profile, profileLoaded = true)
            if (profile.onboardingDone) {
                AlertScheduler.schedule(
                    getApplication(), profile.alertsEnabled, profile.alertIntervalHours
                )
            }
            refresh()
        }
        viewModelScope.launch {
            resumeStore.resume.collect { resume ->
                _state.value = _state.value.copy(resume = resume)
            }
        }
        viewModelScope.launch {
            dao.observeAll().collect { list ->
                _state.value = _state.value.copy(states = list.associateBy { it.dedupeKey })
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                rawJobs = source.fetchJobs(_state.value.profile)
                rerank()
                _state.value = _state.value.copy(loading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = "Não foi possível carregar as vagas agora. " +
                        "Verifique a conexão e tente de novo. (${e.message ?: "erro desconhecido"})"
                )
            }
        }
    }

    private fun rerank() {
        val profile = _state.value.profile
        _state.value = _state.value.copy(
            ranked = MatchEngine.rank(profile, rawJobs, System.currentTimeMillis())
        )
    }

    fun saveProfile(rawProfile: UserProfile) {
        // Normaliza limites do plano (áreas e intervalo de alertas).
        val plan = Entitlements.planOf(rawProfile)
        val profile = rawProfile.copy(
            areas = rawProfile.areas.take(Entitlements.maxAreas(plan)).toSet(),
            alertIntervalHours = rawProfile.alertIntervalHours
                .coerceAtLeast(Entitlements.minAlertIntervalHours(plan))
        )
        viewModelScope.launch {
            profileStore.save(profile)
            _state.value = _state.value.copy(profile = profile)
            rerank()
            AlertScheduler.schedule(
                getApplication(), profile.alertsEnabled, profile.alertIntervalHours
            )
        }
    }

    fun toggleFavorite(job: Job) = updateState(job) { it.copy(favorite = !it.favorite) }
    fun toggleSeen(job: Job) = updateState(job) { it.copy(seen = !it.seen) }
    fun toggleApplied(job: Job) = updateState(job) { it.copy(applied = !it.applied) }

    private fun updateState(job: Job, change: (JobStateEntity) -> JobStateEntity) {
        viewModelScope.launch {
            val current = _state.value.states[job.dedupeKey]
                ?: JobStateEntity(job.dedupeKey)
            dao.upsert(change(current))
        }
    }

    fun saveResume(resume: ResumeData) {
        viewModelScope.launch {
            resumeStore.save(resume)
            _state.value = _state.value.copy(resume = resume)
        }
    }

    /** Pede melhoria com IA ao backend (Premium). Sem backend, apenas
     *  informa que não está configurado — nunca simula IA. */
    fun requestResumeImprovement(resume: ResumeData) {
        viewModelScope.launch {
            saveResume(resume)
            _state.value = _state.value.copy(resumeAiLoading = true, resumeAiMessage = null)
            val message = when (val result = resumeAi.improve(resume)) {
                is ResumeAiResult.Success ->
                    if (result.suggestions.isEmpty())
                        "A IA não sugeriu alterações. Seu texto já está claro."
                    else
                        "Sugestões recebidas (antes × depois):\n" +
                            result.suggestions.joinToString("\n") {
                                "• ${it.field}: \"${it.before}\" → \"${it.after}\" (${it.reason})"
                            } +
                            "\nNada foi aplicado: aceite individual chega com o backend."
                is ResumeAiResult.NotConfigured -> result.message
                is ResumeAiResult.Error -> result.message
            }
            _state.value = _state.value.copy(
                resumeAiLoading = false, resumeAiMessage = message
            )
        }
    }
}
