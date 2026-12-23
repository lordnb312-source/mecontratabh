package com.brener.mecontratabh

import com.brener.mecontratabh.domain.Entitlements
import com.brener.mecontratabh.domain.Job
import com.brener.mecontratabh.domain.Plan
import com.brener.mecontratabh.domain.MatchEngine
import com.brener.mecontratabh.domain.ProfileRules
import com.brener.mecontratabh.domain.UserProfile
import com.brener.mecontratabh.domain.WorkMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchEngineTest {

    private val now = 1_800_000_000_000L

    private fun job(
        id: String = "1",
        area: String = "Tecnologia",
        city: String = "Belo Horizonte",
        lat: Double? = -19.9360,
        lng: Double? = -43.9340,
        mode: WorkMode = WorkMode.PRESENCIAL,
        source: String = "Demonstração",
        title: String = "Analista de Suporte",
        description: String = "Windows, redes e help desk",
        salaryMax: Int? = 4000,
        publishedDaysAgo: Int = 1
    ) = Job(
        id = id, title = title, company = "Empresa Teste", area = area,
        description = description, neighborhood = "Savassi", city = city,
        lat = lat, lng = lng, mode = mode, salaryMin = null, salaryMax = salaryMax,
        publishedAtMillis = now - publishedDaysAgo * 86_400_000L,
        source = source, sourceUrl = "", isDemo = true
    )

    @Test
    fun `limite de cinco areas e respeitado`() {
        var areas = emptySet<String>()
        listOf("Tecnologia", "Vendas", "Saúde", "Educação", "Logística").forEach { area ->
            val result = ProfileRules.toggleArea(areas, area)
            assertTrue(result is ProfileRules.ToggleResult.Ok)
            areas = (result as ProfileRules.ToggleResult.Ok).areas
        }
        assertEquals(5, areas.size)
        val sixth = ProfileRules.toggleArea(areas, "Financeiro")
        assertTrue(sixth is ProfileRules.ToggleResult.LimitReached)
        assertEquals(5, (sixth as ProfileRules.ToggleResult.LimitReached).areas.size)
        // Desmarcar continua permitido mesmo no limite.
        val removed = ProfileRules.toggleArea(areas, "Vendas")
        assertTrue(removed is ProfileRules.ToggleResult.Ok)
        assertEquals(4, (removed as ProfileRules.ToggleResult.Ok).areas.size)
    }

    @Test
    fun `distancia entre centro e savassi e plausivel`() {
        val km = MatchEngine.distanceKm(-19.9191, -43.9386, -19.9360, -43.9340)
        assertTrue("esperado ~1,9 km, foi $km", km in 1.5..2.5)
        assertEquals(0.0, MatchEngine.distanceKm(-19.9, -43.9, -19.9, -43.9), 0.001)
    }

    @Test
    fun `filtro de raio corta vaga presencial distante mas nao remota`() {
        val profile = UserProfile(
            areas = setOf("Tecnologia"), referencePlaceId = "centro-bh", radiusKm = 5
        )
        val farPresencial = job(id = "far", lat = -19.9670, lng = -44.1980, city = "Betim")
        val farRemote = farPresencial.copy(id = "remote", mode = WorkMode.REMOTO)
        val near = job(id = "near")
        assertFalse(MatchEngine.passesFilters(profile, farPresencial))
        assertTrue(MatchEngine.passesFilters(profile, farRemote))
        assertTrue(MatchEngine.passesFilters(profile, near))
    }

    @Test
    fun `filtro de regiao e de area`() {
        val profile = UserProfile(areas = setOf("Tecnologia"), radiusKm = 50)
        assertFalse(MatchEngine.passesFilters(profile, job(city = "São Paulo")))
        assertFalse(MatchEngine.passesFilters(profile, job(area = "Vendas")))
        assertTrue(MatchEngine.passesFilters(profile, job(city = "Contagem")))
    }

    @Test
    fun `score maior para area e habilidades compativeis`() {
        val profile = UserProfile(
            areas = setOf("Tecnologia"),
            keywords = "suporte",
            skills = "Windows, redes",
            minSalary = 3000
        )
        val good = MatchEngine.score(profile, job(), now)
        val weak = MatchEngine.score(
            profile,
            job(
                title = "Auxiliar de Produção", description = "Linha de montagem",
                salaryMax = 1800, publishedDaysAgo = 40
            ),
            now
        )
        assertTrue(good.score > weak.score)
        assertTrue(good.score in 0..100)
        assertTrue(good.reasons.any { it.contains("Tecnologia") })
        assertTrue(good.reasons.any { it.contains("Combina com") })
    }

    @Test
    fun `ranking ordena por score e deduplica`() {
        val profile = UserProfile(areas = setOf("Tecnologia"), radiusKm = 50)
        val duplicated = job(id = "dup")
        val ranked = MatchEngine.rank(
            profile,
            listOf(
                job(id = "old", publishedDaysAgo = 60, salaryMax = 1500),
                duplicated,
                duplicated.copy(title = "Cópia da mesma vaga")
            ),
            now
        )
        assertEquals(2, ranked.size)
        assertEquals("dup", ranked.first().job.id)
    }

    @Test
    fun `deduplicacao usa fonte e id`() {
        val a = job(id = "10", source = "Fonte A")
        val b = job(id = "10", source = "Fonte B")
        val c = job(id = "10", source = "Fonte A")
        assertEquals(2, MatchEngine.dedupe(listOf(a, b, c)).size)
    }

    @Test
    fun `limites freemium gratuito e premium`() {
        assertEquals(3, Entitlements.maxAreas(Plan.FREE))
        assertEquals(5, Entitlements.maxAreas(Plan.PREMIUM))
        assertEquals(10, Entitlements.maxSaved(Plan.FREE))
        assertEquals(Int.MAX_VALUE, Entitlements.maxSaved(Plan.PREMIUM))
        assertFalse(Entitlements.detailedMatch(Plan.FREE))
        assertTrue(Entitlements.detailedMatch(Plan.PREMIUM))
        assertEquals(24, Entitlements.minAlertIntervalHours(Plan.FREE))
        assertEquals(1, Entitlements.minAlertIntervalHours(Plan.PREMIUM))
        // Quarta área é bloqueada no gratuito.
        val three = setOf("Tecnologia", "Vendas", "Saúde")
        val result = ProfileRules.toggleArea(three, "Educação", Entitlements.maxAreas(Plan.FREE))
        assertTrue(result is ProfileRules.ToggleResult.LimitReached)
    }
}
