package com.brener.mecontratabh.presentation

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brener.mecontratabh.data.local.ResumeData
import com.brener.mecontratabh.domain.Entitlements

/**
 * Currículo guiado local. A melhoria com IA é recurso Premium via
 * backend e ainda não está configurada neste MVP: o botão apenas
 * informa isso, sem simular IA nem compra.
 */
@Composable
fun ResumeScreen(state: UiState, viewModel: AppViewModel, onOpenPremium: () -> Unit) {
    val context = LocalContext.current
    val initial = state.resume
    var name by remember(initial) { mutableStateOf(initial.name) }
    var contact by remember(initial) { mutableStateOf(initial.contact) }
    var objective by remember(initial) { mutableStateOf(initial.objective) }
    var experience by remember(initial) { mutableStateOf(initial.experience) }
    var education by remember(initial) { mutableStateOf(initial.education) }
    var skills by remember(initial) { mutableStateOf(initial.skills) }
    var consent by remember(initial) { mutableStateOf(initial.aiConsent) }
    var saved by remember { mutableStateOf(false) }

    fun current() = ResumeData(
        name = name.trim(), contact = contact.trim(), objective = objective.trim(),
        experience = experience.trim(), education = education.trim(),
        skills = skills.trim(), aiConsent = consent
    )

    val plan = Entitlements.planOf(state.profile)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Meu currículo", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        Text(
            "Vaga perto. Currículo pronto. Monte seu currículo aqui, salvo " +
                "somente neste aparelho. No Premium, a IA poderá melhorar o " +
                "texto pelo backend — sempre com seu consentimento e " +
                "mostrando antes × depois para você aceitar cada alteração."
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Regra da IA: ela não inventa emprego, curso, certificado ou " +
                    "habilidade. Só melhora e organiza dados que você confirmou.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedTextField(name, { name = it }, label = { Text("Nome completo") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(contact, { contact = it },
            label = { Text("Contato (e-mail/telefone, opcional)") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(objective, { objective = it },
            label = { Text("Objetivo (cargo/área que você busca)") },
            modifier = Modifier.fillMaxWidth(), minLines = 2)
        OutlinedTextField(experience, { experience = it },
            label = { Text("Experiências (empresa, cargo, período, o que fazia)") },
            modifier = Modifier.fillMaxWidth(), minLines = 4)
        OutlinedTextField(education, { education = it },
            label = { Text("Formação (cursos, escola, ano)") },
            modifier = Modifier.fillMaxWidth(), minLines = 3)
        OutlinedTextField(skills, { skills = it },
            label = { Text("Habilidades (separadas por vírgula)") },
            modifier = Modifier.fillMaxWidth(), minLines = 2)

        Button(
            onClick = { viewModel.saveResume(current()); saved = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Salvar currículo neste aparelho") }
        if (saved) {
            Text("Currículo salvo localmente.", color = MaterialTheme.colorScheme.primary)
        }

        OutlinedButton(
            onClick = {
                val text = current().toPlainText()
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Currículo — ${name.ifBlank { "MeContrata BH" }}")
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "Compartilhar currículo"))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Compartilhar/exportar em texto") }
        Text(
            "Exportação em PDF e importação de PDF/DOCX fazem parte do " +
                "contrato do backend Premium e ainda não estão ativas neste MVP.",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Currículo com IA (Premium)", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Autorizo o processamento com IA",
                            fontWeight = FontWeight.SemiBold)
                        Text(
                            "Sem este consentimento, nada é enviado para " +
                                "melhoria. Você poderá revisar antes × depois " +
                                "e aceitar ou recusar cada alteração.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(checked = consent, onCheckedChange = { consent = it })
                }
                if (!Entitlements.resumeAi(plan)) {
                    Text(
                        "Você está no plano Gratuito. A criação guiada e a " +
                            "exportação em texto já funcionam; a melhoria com " +
                            "IA é Premium.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(onClick = onOpenPremium,
                        modifier = Modifier.fillMaxWidth()) {
                        Text("Conhecer o Premium")
                    }
                } else {
                    Button(
                        onClick = { viewModel.requestResumeImprovement(current()) },
                        enabled = consent && !state.resumeAiLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Melhorar com IA (Premium)") }
                    if (!consent) {
                        Text("Ative o consentimento acima para continuar.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (state.resumeAiLoading) CircularProgressIndicator()
                state.resumeAiMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
