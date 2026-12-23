package com.brener.mecontratabh.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.brener.mecontratabh.data.local.JobStateEntity
import com.brener.mecontratabh.domain.Areas
import com.brener.mecontratabh.domain.Entitlements
import com.brener.mecontratabh.domain.Plan
import com.brener.mecontratabh.domain.Job
import com.brener.mecontratabh.domain.MatchEngine
import com.brener.mecontratabh.domain.Places
import com.brener.mecontratabh.domain.ProfileRules
import com.brener.mecontratabh.domain.ScoredJob
import com.brener.mecontratabh.domain.UserProfile
import com.brener.mecontratabh.domain.WorkMode
import com.brener.mecontratabh.work.Notifications
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

fun openUrl(context: Context, url: String) {
    if (url.isBlank()) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

fun openInMaps(context: Context, job: Job) {
    val lat = job.lat ?: return
    val lng = job.lng ?: return
    val label = Uri.encode("${job.neighborhood}, ${job.city}")
    openUrl(context, "geo:$lat,$lng?q=$lat,$lng($label)")
}

fun formatSalary(job: Job): String? {
    val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    format.maximumFractionDigits = 0
    return when {
        job.salaryMin != null && job.salaryMax != null ->
            "${format.format(job.salaryMin)} – ${format.format(job.salaryMax)}"
        job.salaryMax != null -> "Até ${format.format(job.salaryMax)}"
        job.salaryMin != null -> "A partir de ${format.format(job.salaryMin)}"
        else -> null
    }
}

fun publishedLabel(publishedAtMillis: Long): String {
    val days = ((System.currentTimeMillis() - publishedAtMillis) / 86_400_000L).coerceAtLeast(0)
    return when (days) {
        0L -> "hoje"
        1L -> "ontem"
        else -> "há $days dias"
    }
}

@Composable
fun DemoBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "Modo demonstração: as vagas abaixo são fictícias, só para você " +
                "testar áreas, ranking, mapa e alertas. Vagas reais entram " +
                "quando o backend com fontes licenciadas for configurado.",
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobCard(
    scored: ScoredJob,
    state: JobStateEntity?,
    detailedReasons: Boolean = true,
    onFavorite: () -> Unit,
    onSeen: () -> Unit,
    onApplied: () -> Unit
) {
    val context = LocalContext.current
    val job = scored.job
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text(job.company, style = MaterialTheme.typography.bodyMedium)
                }
                AssistChip(onClick = {}, label = { Text("${scored.score}%") })
            }
            val location = listOf(job.neighborhood, job.city)
                .filter { it.isNotBlank() }.joinToString(", ")
            val distance = scored.distanceKm?.let { " • aprox. ${MatchEngine.formatKm(it)}" } ?: ""
            Text(
                "$location$distance • ${job.mode.label}",
                style = MaterialTheme.typography.bodySmall
            )
            formatSalary(job)?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold)
            }
            Text(job.description, style = MaterialTheme.typography.bodySmall)
            if (detailedReasons && scored.reasons.isNotEmpty()) {
                Text(
                    "Por que combina: ${scored.reasons.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (!detailedReasons) {
                Text(
                    "Compatibilidade básica. Os motivos detalhados são Premium.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                "Fonte: ${job.source} • publicada ${publishedLabel(job.publishedAtMillis)}" +
                    if (job.isDemo) " • VAGA DE DEMONSTRAÇÃO" else "",
                style = MaterialTheme.typography.labelSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state?.favorite == true,
                    onClick = onFavorite,
                    label = { Text(if (state?.favorite == true) "★ Favorita" else "☆ Favoritar") }
                )
                FilterChip(
                    selected = state?.seen == true,
                    onClick = onSeen,
                    label = { Text("Vista") }
                )
                FilterChip(
                    selected = state?.applied == true,
                    onClick = onApplied,
                    label = { Text("Candidatei-me") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (job.sourceUrl.isNotBlank()) {
                    Button(onClick = { openUrl(context, job.sourceUrl) }) {
                        Text("Ver na fonte e candidatar")
                    }
                } else {
                    OutlinedButton(onClick = {}, enabled = false) {
                        Text("Sem link (demonstração)")
                    }
                }
                if (job.lat != null && job.lng != null) {
                    OutlinedButton(onClick = { openInMaps(context, job) }) {
                        Text("Abrir no mapa")
                    }
                }
            }
        }
    }
}

@Composable
fun FeedScreen(state: UiState, viewModel: AppViewModel, onOpenPremium: () -> Unit = {}) {
    var onlyFavorites by remember { mutableStateOf(false) }
    var limitMessage by remember { mutableStateOf<String?>(null) }
    val plan = Entitlements.planOf(state.profile)
    val visible = if (onlyFavorites) {
        state.ranked.filter { state.states[it.job.dedupeKey]?.favorite == true }
    } else state.ranked

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vagas em BH e região", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                if (state.isDemo) DemoBanner()
                if (plan == Plan.FREE) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Plano Gratuito: até 3 áreas, distância aproximada " +
                                "e resumo diário. Premium libera 5 áreas, motivos " +
                                "detalhados, alertas rápidos e currículo com IA.",
                                style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = onOpenPremium) {
                                Text("Conhecer o Premium")
                            }
                        }
                    }
                }
                limitMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
                if (state.profile.areas.isEmpty()) {
                    Text(
                        "Dica: escolha até 5 áreas na aba Perfil para o ranking " +
                            "ficar personalizado.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("Só favoritas") }
                    )
                    OutlinedButton(onClick = { viewModel.refresh() }) { Text("Atualizar") }
                }
            }
        }
        when {
            state.loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.error != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.error, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.refresh() }) { Text("Tentar de novo") }
                }
            }
            visible.isEmpty() -> item {
                Text(
                    "Nenhuma vaga dentro dos seus filtros agora. Tente aumentar o " +
                        "raio, revisar as áreas/modalidades no Perfil ou atualizar.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            else -> items(visible, key = { it.job.dedupeKey }) { scored ->
                JobCard(
                    scored = scored,
                    state = state.states[scored.job.dedupeKey],
                    detailedReasons = Entitlements.detailedMatch(plan),
                    onFavorite = {
                        val isFavorite = state.states[scored.job.dedupeKey]?.favorite == true
                        val favoriteCount = state.states.values.count { it.favorite }
                        if (!isFavorite && favoriteCount >= Entitlements.maxSaved(plan)) {
                            limitMessage = "Limite de ${Entitlements.maxSaved(plan)} vagas " +
                                "salvas do plano Gratuito atingido. No Premium, " +
                                "salvas e acompanhamento são sem limite."
                        } else {
                            limitMessage = null
                            viewModel.toggleFavorite(scored.job)
                        }
                    },
                    onSeen = { viewModel.toggleSeen(scored.job) },
                    onApplied = { viewModel.toggleApplied(scored.job) }
                )
            }
        }
    }
}

@Composable
fun MapScreen(state: UiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    var selectedKey by remember { mutableStateOf<String?>(null) }
    val withCoords = state.ranked.filter { it.job.lat != null && it.job.lng != null }
    val ref = state.profile.referencePlace

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mapa das vagas", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text(
                    "Mapa esquemático e offline, com pinos pela coordenada do " +
                        "bairro/cidade da vaga. A distância é uma estimativa em " +
                        "linha reta, não a rota exata. Toque em um pino ou na " +
                        "lista para destacar; use \"Abrir no mapa\" para a rota real.",
                    style = MaterialTheme.typography.bodySmall
                )
                if (state.isDemo) DemoBanner()
            }
        }
        item {
            if (withCoords.isEmpty()) {
                Text("Nenhuma vaga com localização para mostrar no mapa com os filtros atuais.")
            } else {
                val lats = withCoords.map { it.job.lat!! } + ref.lat
                val lngs = withCoords.map { it.job.lng!! } + ref.lng
                val minLat = lats.min(); val maxLat = lats.max()
                val minLng = lngs.min(); val maxLng = lngs.max()
                val latSpan = (maxLat - minLat).takeIf { it > 0.001 } ?: 0.001
                val lngSpan = (maxLng - minLng).takeIf { it > 0.001 } ?: 0.001

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    val widthDp = maxWidth
                    val heightDp = maxHeight
                    fun xFor(lng: Double) = ((lng - minLng) / lngSpan).toFloat()
                    fun yFor(lat: Double) = (1 - (lat - minLat) / latSpan).toFloat()

                    // Referência do usuário
                    Box(
                        modifier = Modifier
                            .offset(
                                x = widthDp * xFor(ref.lng) - 14.dp,
                                y = heightDp * yFor(ref.lat) - 14.dp
                            )
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⌂", color = MaterialTheme.colorScheme.onSecondary)
                    }
                    withCoords.forEachIndexed { index, scored ->
                        val selected = scored.job.dedupeKey == selectedKey
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = widthDp * xFor(scored.job.lng!!) - 14.dp,
                                    y = heightDp * yFor(scored.job.lat!!) - 14.dp
                                )
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary
                                )
                                .clickable { selectedKey = scored.job.dedupeKey },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${index + 1}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    "⌂ = sua referência (${ref.label}). Números = vagas da lista abaixo.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        itemsIndexed(withCoords, key = { _, it -> it.job.dedupeKey }) { index, scored ->
            val selected = scored.job.dedupeKey == selectedKey
            Card(
                modifier = Modifier.fillMaxWidth()
                    .clickable { selectedKey = scored.job.dedupeKey },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${index + 1}. ${scored.job.title} — ${scored.score}%",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${scored.job.neighborhood}, ${scored.job.city}" +
                            (scored.distanceKm?.let { " • aprox. ${MatchEngine.formatKm(it)}" } ?: ""),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(onClick = { openInMaps(context, scored.job) }) {
                        Text("Abrir rota no app de mapas")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    initial: UserProfile,
    isOnboarding: Boolean,
    onSave: (UserProfile) -> Unit
) {
    var areas by remember(initial) { mutableStateOf(initial.areas) }
    var keywords by remember(initial) { mutableStateOf(initial.keywords) }
    var skills by remember(initial) { mutableStateOf(initial.skills) }
    var placeId by remember(initial) { mutableStateOf(initial.referencePlaceId) }
    var radius by remember(initial) { mutableStateOf(initial.radiusKm) }
    var modes by remember(initial) { mutableStateOf(initial.modes) }
    var minSalaryText by remember(initial) {
        mutableStateOf(initial.minSalary?.toString() ?: "")
    }
    var alerts by remember(initial) { mutableStateOf(initial.alertsEnabled) }
    var limitMessage by remember { mutableStateOf(false) }
    var placeDialog by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            if (isOnboarding) "Bem-vindo ao MeContrata BH" else "Seu perfil",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
        )
        if (isOnboarding) {
            Text(
                "Vaga perto. Currículo pronto.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Escolha suas áreas de atuação em Belo Horizonte e região " +
                    "(até 3 no Gratuito, até 5 no Premium). " +
                    "O app ordena as vagas pela compatibilidade com você, mostra " +
                    "distâncias estimadas e avisa quando surgir vaga nova. " +
                    "Sem conta e sem endereço exato: tudo fica no seu aparelho."
            )
        }

        val plan = Entitlements.planOf(initial)
        val maxAreas = Entitlements.maxAreas(plan)
        Text("Áreas de atuação (${areas.size}/$maxAreas — plano ${plan.label})",
            fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Areas.catalog.forEach { area ->
                FilterChip(
                    selected = area in areas,
                    onClick = {
                        when (val result = ProfileRules.toggleArea(areas, area, maxAreas)) {
                            is ProfileRules.ToggleResult.Ok -> areas = result.areas
                            is ProfileRules.ToggleResult.LimitReached -> limitMessage = true
                        }
                    },
                    label = { Text(area) }
                )
            }
        }
        if (limitMessage) {
            Text(
                "Você já escolheu $maxAreas áreas, o limite do plano ${plan.label}. " +
                    if (plan == Plan.FREE)
                        "Desmarque uma para trocar ou conheça o Premium para usar até 5."
                    else "Desmarque uma para trocar.",
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = keywords, onValueChange = { keywords = it },
            label = { Text("Cargos/palavras-chave (separados por vírgula)") },
            placeholder = { Text("Ex.: auxiliar administrativo, recepcionista") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = skills, onValueChange = { skills = it },
            label = { Text("Suas habilidades (separadas por vírgula)") },
            placeholder = { Text("Ex.: Excel, atendimento, CNH B") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Bairro/cidade de referência", fontWeight = FontWeight.Bold)
        OutlinedButton(onClick = { placeDialog = true }) {
            Text(Places.byId(placeId).label)
        }
        Text(
            "Usamos só o bairro/cidade para estimar distâncias. " +
                "Não pedimos endereço exato nem localização precisa.",
            style = MaterialTheme.typography.bodySmall
        )

        Text("Raio máximo: $radius km", fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 20, 30, 50).forEach { option ->
                FilterChip(
                    selected = radius == option,
                    onClick = { radius = option },
                    label = { Text("$option km") }
                )
            }
        }

        Text("Modalidades aceitas", fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WorkMode.entries.forEach { mode ->
                FilterChip(
                    selected = mode in modes,
                    onClick = {
                        modes = if (mode in modes) {
                            if (modes.size > 1) modes - mode else modes
                        } else modes + mode
                    },
                    label = { Text(mode.label) }
                )
            }
        }

        OutlinedTextField(
            value = minSalaryText,
            onValueChange = { minSalaryText = it.filter { c -> c.isDigit() } },
            enabled = Entitlements.advancedFilters(plan),
            label = {
                Text(
                    if (Entitlements.advancedFilters(plan))
                        "Salário mínimo desejado (opcional, R$)"
                    else "Salário mínimo — filtro avançado Premium"
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Alertas de novas vagas", fontWeight = FontWeight.Bold)
                Text("Avisar quando surgir vaga compatível nas suas áreas.",
                    style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = alerts, onCheckedChange = { alerts = it })
        }

        Button(
            onClick = {
                onSave(
                    initial.copy(
                        areas = areas,
                        keywords = keywords.trim(),
                        skills = skills.trim(),
                        referencePlaceId = placeId,
                        radiusKm = radius,
                        modes = modes,
                        minSalary = minSalaryText.toIntOrNull(),
                        alertsEnabled = alerts,
                        onboardingDone = true
                    )
                )
                savedMessage = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isOnboarding) "Salvar e ver vagas" else "Salvar perfil")
        }
        if (savedMessage && !isOnboarding) {
            Text("Perfil salvo. O ranking já foi atualizado.",
                color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
    }

    if (placeDialog) {
        AlertDialog(
            onDismissRequest = { placeDialog = false },
            title = { Text("Bairro/cidade de referência") },
            text = {
                LazyColumn {
                    items(Places.catalog, key = { it.id }) { place ->
                        TextButton(onClick = {
                            placeId = place.id
                            placeDialog = false
                        }) { Text(place.label) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { placeDialog = false }) { Text("Fechar") }
            }
        )
    }
}

@Composable
fun AlertsScreen(state: UiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    var threshold by remember(state.profile.alertThreshold) {
        mutableStateOf(state.profile.alertThreshold.toFloat())
    }
    var interval by remember(state.profile.alertIntervalHours) {
        mutableStateOf(state.profile.alertIntervalHours)
    }
    var permissionGranted by remember { mutableStateOf(Notifications.canNotify(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> permissionGranted = granted }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Alertas", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        Text(
            "O app verifica periodicamente a fonte configurada e notifica " +
                "apenas vagas novas, sem repetir as já avisadas, acima do " +
                "limiar de compatibilidade."
        )
        if (state.isDemo) {
            Text(
                "No modo demonstração, os alertas usam as vagas fictícias e " +
                    "são identificados como demonstração.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Alertas ligados", fontWeight = FontWeight.Bold)
            }
            Switch(
                checked = state.profile.alertsEnabled,
                onCheckedChange = { enabled ->
                    viewModel.saveProfile(state.profile.copy(alertsEnabled = enabled))
                }
            )
        }

        if (Build.VERSION.SDK_INT >= 33 && !permissionGranted) {
            Button(onClick = {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) { Text("Permitir notificações") }
        } else {
            Text("Permissão de notificação: concedida.",
                color = MaterialTheme.colorScheme.primary)
        }

        Text("Compatibilidade mínima para alertar: ${threshold.toInt()}%",
            fontWeight = FontWeight.Bold)
        Slider(
            value = threshold,
            onValueChange = { threshold = it },
            valueRange = 30f..95f,
            steps = 12
        )

        val plan = Entitlements.planOf(state.profile)
        Text("Verificar a cada", fontWeight = FontWeight.Bold)
        if (plan == Plan.FREE) {
            Text(
                "No Gratuito, os alertas são um resumo diário (24h). " +
                    "Alertas quase imediatos são Premium.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 6, 12, 24)
                .filter { it >= Entitlements.minAlertIntervalHours(plan) }
                .forEach { hours ->
                FilterChip(
                    selected = interval == hours,
                    onClick = { interval = hours },
                    label = { Text("${hours}h") }
                )
            }
        }
        Text(
            "O Android pode espaçar verificações para economizar bateria; " +
                "o intervalo é uma referência, não um relógio exato.",
            style = MaterialTheme.typography.bodySmall
        )

        Button(
            onClick = {
                viewModel.saveProfile(
                    state.profile.copy(
                        alertThreshold = threshold.toInt(),
                        alertIntervalHours = interval
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Salvar configurações de alerta") }

        HorizontalDivider()
        OutlinedButton(
            onClick = {
                Notifications.notify(
                    context,
                    "Teste de notificação do MeContrata BH",
                    "Se você viu isto, os alertas estão funcionando" +
                        if (state.isDemo) " (modo demonstração)." else ".",
                    id = 2002
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Enviar notificação de teste") }
    }
}

@Composable
fun SourcesScreen(state: UiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    val profile = state.profile
    val searchTerms = (profile.areas + MatchEngine.termsOf(profile.keywords))
        .joinToString(" ").ifBlank { "emprego" }
    val encodedTerms = URLEncoder.encode(searchTerms, "UTF-8")
    val encodedCity = URLEncoder.encode("Belo Horizonte, Minas Gerais, Brasil", "UTF-8")
    val encodedCityShort = URLEncoder.encode("Belo Horizonte, MG", "UTF-8")

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Premium, fontes e sobre", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        PremiumCard(state, viewModel)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Como este app funciona", fontWeight = FontWeight.Bold)
                Text(
                    "O MeContrata BH é um aplicativo independente, sem vínculo com " +
                        "Prefeitura de Belo Horizonte, SINE, LinkedIn ou Indeed. " +
                        "Ele organiza vagas de Belo Horizonte e região, calcula " +
                        "compatibilidade e distância estimada e sempre direciona " +
                        "a candidatura para a fonte original."
                )
                Text(
                    if (state.isDemo)
                        "Fonte atual: demonstração, com vagas fictícias identificadas. " +
                            "Vagas reais dependem de um backend com fontes " +
                            "oficiais/licenciadas (por exemplo, agregadores via API " +
                            "e dados públicos), configurado fora do aplicativo."
                    else
                        "Fonte atual: ${state.sourceName}. As chaves das fontes " +
                            "ficam no servidor, nunca dentro do aplicativo."
                )
            }
        }

        Text("Buscas externas (abrem no site/app da plataforma)",
            fontWeight = FontWeight.Bold)
        Text(
            "LinkedIn e Indeed não oferecem API pública de busca de vagas " +
                "para este uso, então o app não coleta dados deles: os botões " +
                "abaixo apenas abrem uma busca já filtrada pelas suas áreas " +
                "em Belo Horizonte, para você usar os alertas nativos de lá.",
            style = MaterialTheme.typography.bodySmall
        )
        Button(
            onClick = {
                openUrl(
                    context,
                    "https://www.linkedin.com/jobs/search/?keywords=$encodedTerms&location=$encodedCity"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Buscar no LinkedIn (externo)") }
        Button(
            onClick = {
                openUrl(context, "https://br.indeed.com/jobs?q=$encodedTerms&l=$encodedCityShort")
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Buscar no Indeed (externo)") }

        Text("Canais oficiais locais", fontWeight = FontWeight.Bold)
        OutlinedButton(
            onClick = {
                openUrl(context, "https://prefeitura.pbh.gov.br/desenvolvimento/go-bh")
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("GO BH — Prefeitura de Belo Horizonte") }
        OutlinedButton(
            onClick = {
                openUrl(
                    context,
                    "https://prefeitura.pbh.gov.br/desenvolvimento/vagas-de-emprego-nos-postos-municipais-do-sine"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Vagas do SINE municipal (PBH)") }
        OutlinedButton(
            onClick = { openUrl(context, "https://empregabrasil.mte.gov.br/") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Emprega Brasil / SINE (governo federal)") }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Privacidade", fontWeight = FontWeight.Bold)
                Text(
                    "Sem conta obrigatória e sem senha de terceiros. Seu perfil, " +
                        "favoritas e marcações ficam somente neste aparelho nesta " +
                        "versão. Não pedimos endereço exato nem localização " +
                        "precisa: a distância usa o bairro/cidade de referência " +
                        "que você escolheu e a localização informada na vaga."
                )
                Text(
                    "MeContrata BH: Vagas e Currículo — versão 0.1.0 " +
                        "(MVP publicável em desenvolvimento). Antes da " +
                        "publicação na loja ainda faltam: backend com fontes " +
                        "licenciadas, política de privacidade hospedada, assinatura " +
                        "de release e revisão dos termos de cada fonte."
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun PremiumCard(state: UiState, viewModel: AppViewModel) {
    val plan = Entitlements.planOf(state.profile)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("MeContrata BH Premium", fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium)
            Text("Vaga perto. Currículo pronto.",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold)
            Text(
                "Gratuito: até 3 áreas, filtros básicos, distância aproximada " +
                    "em km/mapa, compatibilidade básica, resumo diário de " +
                    "alertas e até 10 vagas salvas."
            )
            Text(
                "Premium: até 5 áreas, filtros avançados, distância " +
                    "inteligente (tempo/custo quando houver dados), alertas " +
                    "quase imediatos, compatibilidade detalhada, salvas e " +
                    "acompanhamento sem limite e currículo com IA."
            )
            Text(
                "Neste MVP ainda não há cobrança nem assinatura real. A " +
                    "estrutura de plano está pronta para o Play Billing " +
                    "futuro; abaixo você pode alternar uma demonstração " +
                    "local do Premium para testar os limites.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Premium de demonstração (local)",
                        fontWeight = FontWeight.SemiBold)
                    Text(
                        if (plan == Plan.PREMIUM)
                            "Ligado só neste aparelho. Não é uma assinatura paga."
                        else "Desligado. Ligue para testar os limites Premium.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = state.profile.premiumDemo,
                    onCheckedChange = { enabled ->
                        viewModel.saveProfile(
                            state.profile.copy(
                                premiumDemo = enabled,
                                alertIntervalHours = if (enabled)
                                    state.profile.alertIntervalHours else 24
                            )
                        )
                    }
                )
            }
        }
    }
}
