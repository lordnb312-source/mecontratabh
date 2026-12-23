package com.brener.mecontratabh.domain

import java.text.Normalizer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Catálogo de áreas de atuação (o usuário escolhe no máximo 5). */
object Areas {
    /** Teto absoluto de áreas (Premium). O gratuito permite até 3. */
    const val MAX_SELECTED = 5
    val catalog = listOf(
        "Tecnologia", "Administrativo", "Vendas", "Atendimento ao Cliente",
        "Saúde", "Educação", "Logística", "Financeiro", "Engenharia",
        "Construção Civil", "Alimentação", "Serviços Gerais", "Indústria",
        "Transporte", "Marketing", "Recursos Humanos", "Jurídico",
        "Beleza e Estética", "Segurança", "Comércio Varejista"
    )
}

enum class WorkMode(val label: String) {
    PRESENCIAL("Presencial"),
    HIBRIDO("Híbrido"),
    REMOTO("Remoto");

    companion object {
        fun fromName(name: String?): WorkMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PRESENCIAL
    }
}

/** Bairro/cidade de referência com coordenadas aproximadas (sem endereço exato). */
data class ReferencePlace(
    val id: String,
    val label: String,
    val city: String,
    val lat: Double,
    val lng: Double
)

object Places {
    val catalog = listOf(
        ReferencePlace("centro-bh", "Centro — Belo Horizonte", "Belo Horizonte", -19.9191, -43.9386),
        ReferencePlace("savassi", "Savassi — Belo Horizonte", "Belo Horizonte", -19.9360, -43.9340),
        ReferencePlace("santa-efigenia", "Santa Efigênia — Belo Horizonte", "Belo Horizonte", -19.9230, -43.9180),
        ReferencePlace("cidade-nova", "Cidade Nova — Belo Horizonte", "Belo Horizonte", -19.8860, -43.9270),
        ReferencePlace("pampulha", "Pampulha — Belo Horizonte", "Belo Horizonte", -19.8510, -43.9670),
        ReferencePlace("venda-nova", "Venda Nova — Belo Horizonte", "Belo Horizonte", -19.8150, -43.9530),
        ReferencePlace("buritis", "Buritis — Belo Horizonte", "Belo Horizonte", -19.9710, -43.9630),
        ReferencePlace("barreiro", "Barreiro — Belo Horizonte", "Belo Horizonte", -19.9760, -44.0240),
        ReferencePlace("eldorado", "Eldorado — Contagem", "Contagem", -19.9320, -44.0530),
        ReferencePlace("betim", "Centro — Betim", "Betim", -19.9670, -44.1980),
        ReferencePlace("nova-lima", "Centro — Nova Lima", "Nova Lima", -19.9850, -43.8500),
        ReferencePlace("santa-luzia", "Centro — Santa Luzia", "Santa Luzia", -19.7690, -43.8510),
        ReferencePlace("ribeirao-das-neves", "Centro — Ribeirão das Neves", "Ribeirão das Neves", -19.7670, -44.0860),
        ReferencePlace("ibirite", "Centro — Ibirité", "Ibirité", -20.0220, -44.0570),
        ReferencePlace("sabara", "Centro — Sabará", "Sabará", -19.8890, -43.8060),
        ReferencePlace("lagoa-santa", "Centro — Lagoa Santa", "Lagoa Santa", -19.6270, -43.8880),
        ReferencePlace("vespasiano", "Centro — Vespasiano", "Vespasiano", -19.6910, -43.9200)
    )

    /** Municípios aceitos no feed (BH + região metropolitana). */
    val metroCities = setOf(
        "Belo Horizonte", "Contagem", "Betim", "Nova Lima", "Santa Luzia",
        "Ribeirão das Neves", "Ibirité", "Sabará", "Lagoa Santa", "Vespasiano",
        "Esmeraldas", "Caeté", "Brumadinho", "Mateus Leme", "Sarzedo",
        "Mário Campos", "São Joaquim de Bicas", "Confins", "Pedro Leopoldo",
        "Juatuba", "Igarapé", "Raposos", "Rio Acima", "Florestal"
    )

    fun byId(id: String): ReferencePlace = catalog.firstOrNull { it.id == id } ?: catalog.first()
}

data class UserProfile(
    val areas: Set<String> = emptySet(),
    val keywords: String = "",
    val skills: String = "",
    val referencePlaceId: String = "centro-bh",
    val radiusKm: Int = 20,
    val modes: Set<WorkMode> = WorkMode.entries.toSet(),
    val minSalary: Int? = null,
    val alertsEnabled: Boolean = true,
    val alertThreshold: Int = 60,
    val alertIntervalHours: Int = 6,
    val onboardingDone: Boolean = false,
    /** Alternância local de demonstração do Premium (não é assinatura). */
    val premiumDemo: Boolean = false
) {
    val referencePlace: ReferencePlace get() = Places.byId(referencePlaceId)
}

object ProfileRules {
    sealed interface ToggleResult {
        data class Ok(val areas: Set<String>) : ToggleResult
        data class LimitReached(val areas: Set<String>) : ToggleResult
    }

    /** Alterna uma área respeitando o limite do plano (3 grátis, 5 Premium). */
    fun toggleArea(
        current: Set<String>,
        area: String,
        maxAreas: Int = Areas.MAX_SELECTED
    ): ToggleResult = when {
        area in current -> ToggleResult.Ok(current - area)
        current.size >= maxAreas -> ToggleResult.LimitReached(current)
        else -> ToggleResult.Ok(current + area)
    }
}

data class Job(
    val id: String,
    val title: String,
    val company: String,
    val area: String,
    val description: String,
    val neighborhood: String,
    val city: String,
    val lat: Double?,
    val lng: Double?,
    val mode: WorkMode,
    val salaryMin: Int?,
    val salaryMax: Int?,
    val publishedAtMillis: Long,
    val source: String,
    val sourceUrl: String,
    val isDemo: Boolean
) {
    /** Chave estável para deduplicação entre fontes/verificações. */
    val dedupeKey: String get() = "${source.lowercase()}|$id"
}

data class ScoredJob(
    val job: Job,
    val score: Int,
    val distanceKm: Double?,
    val reasons: List<String>
)

object MatchEngine {

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    fun termsOf(text: String): List<String> =
        normalize(text).split(Regex("[,;\\n]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }

    /** Distância em linha reta (haversine), em km. */
    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        return 2 * earthRadius * atan2(sqrt(a), sqrt(1 - a))
    }

    fun distanceTo(profile: UserProfile, job: Job): Double? {
        val lat = job.lat ?: return null
        val lng = job.lng ?: return null
        val ref = profile.referencePlace
        return distanceKm(ref.lat, ref.lng, lat, lng)
    }

    /**
     * Filtros duros do feed: região metropolitana, áreas escolhidas
     * (quando houver), modalidades aceitas e raio (vagas remotas
     * não são cortadas pelo raio).
     */
    fun passesFilters(profile: UserProfile, job: Job): Boolean {
        if (normalize(job.city) !in Places.metroCities.map { normalize(it) }) return false
        if (profile.areas.isNotEmpty() && job.area !in profile.areas) return false
        if (job.mode !in profile.modes) return false
        if (job.mode != WorkMode.REMOTO) {
            val distance = distanceTo(profile, job)
            if (distance != null && distance > profile.radiusKm) return false
        }
        return true
    }

    /**
     * Score explicável de 0 a 100:
     * área 35 + palavras-chave/habilidades 25 + distância 15 +
     * modalidade 10 + salário 10 + recência 5.
     */
    fun score(profile: UserProfile, job: Job, nowMillis: Long): ScoredJob {
        var total = 0.0
        val reasons = mutableListOf<String>()

        if (job.area in profile.areas) {
            total += 35
            reasons += "Área escolhida: ${job.area}"
        } else if (profile.areas.isEmpty()) {
            total += 15
        }

        val haystack = normalize("${job.title} ${job.description} ${job.area}")
        val wanted = (termsOf(profile.keywords) + termsOf(profile.skills)).distinct()
        if (wanted.isNotEmpty()) {
            val matched = wanted.filter { normalize(it) in haystack }
            total += 25.0 * matched.size / wanted.size
            if (matched.isNotEmpty()) {
                reasons += "Combina com: ${matched.take(3).joinToString(", ")}"
            }
        } else {
            total += 10
        }

        val distance = distanceTo(profile, job)
        when {
            job.mode == WorkMode.REMOTO -> {
                total += 15
                reasons += "Remoto, sem deslocamento"
            }
            distance != null -> {
                val ratio = (1 - distance / profile.radiusKm.coerceAtLeast(1)).coerceIn(0.0, 1.0)
                total += 15 * ratio
                reasons += "Aprox. ${formatKm(distance)} de ${profile.referencePlace.label.substringBefore(" —")}"
            }
            else -> total += 5
        }

        if (job.mode in profile.modes) {
            total += 10
            reasons += "Modalidade ${job.mode.label.lowercase()}"
        }

        val minSalary = profile.minSalary
        val jobSalary = job.salaryMax ?: job.salaryMin
        when {
            minSalary == null -> total += 6
            jobSalary == null -> total += 4
            jobSalary >= minSalary -> {
                total += 10
                reasons += "Salário dentro do mínimo desejado"
            }
            else -> reasons += "Salário abaixo do mínimo desejado"
        }

        val ageDays = ((nowMillis - job.publishedAtMillis) / 86_400_000L).coerceAtLeast(0)
        total += when {
            ageDays <= 1 -> 5.0
            ageDays <= 3 -> 4.0
            ageDays <= 7 -> 3.0
            ageDays <= 14 -> 2.0
            ageDays <= 30 -> 1.0
            else -> 0.0
        }
        if (ageDays <= 3) reasons += "Publicada recentemente"

        return ScoredJob(
            job = job,
            score = total.roundToInt().coerceIn(0, 100),
            distanceKm = distance,
            reasons = reasons
        )
    }

    /** Filtra, pontua, deduplica e ordena o feed. */
    fun rank(profile: UserProfile, jobs: List<Job>, nowMillis: Long): List<ScoredJob> =
        dedupe(jobs)
            .filter { passesFilters(profile, it) }
            .map { score(profile, it, nowMillis) }
            .sortedWith(
                compareByDescending<ScoredJob> { it.score }
                    .thenBy { it.distanceKm ?: Double.MAX_VALUE }
                    .thenByDescending { it.job.publishedAtMillis }
            )

    /** Remove duplicatas pela chave fonte+id, mantendo a primeira ocorrência. */
    fun dedupe(jobs: List<Job>): List<Job> = jobs.distinctBy { it.dedupeKey }

    fun formatKm(km: Double): String =
        if (km < 1) "${(km * 1000).roundToInt()} m"
        else String.format("%.1f km", km).replace('.', ',')
}

/** Plano do usuário. Neste MVP não há cobrança: o Premium é uma
 *  alternância local de demonstração para testar limites. A cobrança
 *  real futura deve usar Play Billing e validar o entitlement no
 *  backend antes de liberar recursos pagos. */
enum class Plan(val label: String) { FREE("Gratuito"), PREMIUM("Premium") }

object Entitlements {
    fun planOf(profile: UserProfile): Plan =
        if (profile.premiumDemo) Plan.PREMIUM else Plan.FREE

    fun maxAreas(plan: Plan): Int = if (plan == Plan.PREMIUM) 5 else 3

    /** Vagas salvas (favoritas): limite razoável no gratuito. */
    fun maxSaved(plan: Plan): Int = if (plan == Plan.PREMIUM) Int.MAX_VALUE else 10

    /** Motivos detalhados da compatibilidade são recurso Premium. */
    fun detailedMatch(plan: Plan): Boolean = plan == Plan.PREMIUM

    /** Filtros avançados (ex.: salário mínimo) são recurso Premium. */
    fun advancedFilters(plan: Plan): Boolean = plan == Plan.PREMIUM

    /** Alertas: resumo diário no gratuito; quase imediatos no Premium. */
    fun minAlertIntervalHours(plan: Plan): Int = if (plan == Plan.PREMIUM) 1 else 24

    fun resumeAi(plan: Plan): Boolean = plan == Plan.PREMIUM
}
