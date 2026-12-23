package com.brener.mecontratabh.data

import com.brener.mecontratabh.BuildConfig
import com.brener.mecontratabh.data.local.ResumeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Sugestão de melhoria devolvida pelo backend de IA, sempre em
 * antes × depois para o usuário aceitar ou recusar cada alteração.
 * A IA nunca deve inventar emprego, curso, certificado ou habilidade:
 * só melhora/organiza dados confirmados pelo usuário.
 */
data class ResumeSuggestion(
    val field: String,
    val before: String,
    val after: String,
    val reason: String
)

sealed interface ResumeAiResult {
    data class Success(val suggestions: List<ResumeSuggestion>) : ResumeAiResult
    data class NotConfigured(val message: String) : ResumeAiResult
    data class Error(val message: String) : ResumeAiResult
}

/**
 * Serviço de currículo com IA (Premium), sempre via backend — nenhuma
 * chave de IA fica no APK. Contrato previsto (documentado no README):
 *
 * POST {BACKEND_URL}/resume/improve        {resume, consent:true}
 * POST {BACKEND_URL}/resume/create         {answers, consent:true}
 * POST {BACKEND_URL}/resume/import         (PDF/DOCX/texto, consent:true)
 * POST {BACKEND_URL}/resume/adapt          {resume, jobArea, consent:true}
 * POST {BACKEND_URL}/resume/cover-letter   {resume, job, consent:true}
 * POST {BACKEND_URL}/resume/export-pdf     {resume}
 *
 * Respostas de melhoria trazem sugestões antes × depois; nada é
 * aplicado sem aceite individual do usuário.
 */
interface ResumeAiService {
    suspend fun improve(resume: ResumeData): ResumeAiResult
}

object ResumeAiFactory {
    fun create(): ResumeAiService =
        if (BuildConfig.BACKEND_URL.isBlank()) UnconfiguredResumeAiService()
        else BackendResumeAiService(BuildConfig.BACKEND_URL.trimEnd('/'))
}

class UnconfiguredResumeAiService : ResumeAiService {
    override suspend fun improve(resume: ResumeData): ResumeAiResult =
        ResumeAiResult.NotConfigured(
            "O serviço de IA ainda não está configurado neste MVP. " +
                "Seu currículo local continua salvo e pode ser compartilhado em texto."
        )
}

class BackendResumeAiService(private val baseUrl: String) : ResumeAiService {
    override suspend fun improve(resume: ResumeData): ResumeAiResult {
        if (!resume.aiConsent) {
            return ResumeAiResult.Error(
                "Consentimento necessário antes de qualquer processamento com IA."
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject()
                    .put("consent", true)
                    .put(
                        "resume", JSONObject()
                            .put("name", resume.name)
                            .put("contact", resume.contact)
                            .put("objective", resume.objective)
                            .put("experience", resume.experience)
                            .put("education", resume.education)
                            .put("skills", resume.skills)
                    )
                val connection =
                    (URL("$baseUrl/resume/improve").openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 10_000
                        readTimeout = 30_000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Accept", "application/json")
                    }
                try {
                    connection.outputStream.use { it.write(payload.toString().toByteArray()) }
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        return@withContext ResumeAiResult.Error("Backend respondeu HTTP $code")
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val array = JSONObject(body).optJSONArray("suggestions")
                    val suggestions = if (array == null) emptyList() else
                        (0 until array.length()).mapNotNull { i ->
                            val obj = array.optJSONObject(i) ?: return@mapNotNull null
                            ResumeSuggestion(
                                field = obj.optString("field"),
                                before = obj.optString("before"),
                                after = obj.optString("after"),
                                reason = obj.optString("reason")
                            )
                        }
                    ResumeAiResult.Success(suggestions)
                } finally {
                    connection.disconnect()
                }
            } catch (e: Exception) {
                ResumeAiResult.Error(e.message ?: "Falha ao falar com o backend de IA")
            }
        }
    }
}
