package com.brener.mecontratabh.data

import com.brener.mecontratabh.BuildConfig
import com.brener.mecontratabh.domain.Job
import com.brener.mecontratabh.domain.UserProfile
import com.brener.mecontratabh.domain.WorkMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Fonte de vagas. A UI e o ranking dependem só desta interface:
 * trocar a demonstração por um backend real não exige mudar telas.
 *
 * Fontes publicáveis apenas: APIs oficiais/licenciadas acessadas pelo
 * backend e dados públicos/abertos com atribuição. Sem scraping,
 * sem bots com login e sem candidatura automática.
 */
interface JobSource {
    val displayName: String
    val isDemo: Boolean
    suspend fun fetchJobs(profile: UserProfile): List<Job>
}

/** Escolhe backend configurado ou demonstração. */
object JobSourceFactory {
    fun create(): JobSource =
        if (BuildConfig.BACKEND_URL.isBlank()) DemoJobSource()
        else BackendJobSource(BuildConfig.BACKEND_URL.trimEnd('/'))
}

/**
 * Vagas fictícias, claramente identificadas, para validar o app
 * enquanto não há backend com fontes licenciadas configurado.
 */
class DemoJobSource : JobSource {
    override val displayName = "Demonstração"
    override val isDemo = true

    override suspend fun fetchJobs(profile: UserProfile): List<Job> {
        val now = System.currentTimeMillis()
        fun daysAgo(days: Int) = now - days * 86_400_000L
        fun demo(
            id: String, title: String, company: String, area: String, description: String,
            neighborhood: String, city: String, lat: Double, lng: Double,
            mode: WorkMode, salaryMin: Int?, salaryMax: Int?, days: Int
        ) = Job(
            id = id, title = title, company = company, area = area,
            description = description, neighborhood = neighborhood, city = city,
            lat = lat, lng = lng, mode = mode, salaryMin = salaryMin,
            salaryMax = salaryMax, publishedAtMillis = daysAgo(days),
            source = "Demonstração", sourceUrl = "", isDemo = true
        )
        return listOf(
            demo("demo-01", "Analista de Suporte Técnico", "Empresa Demonstração Alfa", "Tecnologia",
                "Suporte a usuários, Windows, redes e atendimento remoto. Experiência com help desk.",
                "Savassi", "Belo Horizonte", -19.9360, -43.9340, WorkMode.HIBRIDO, 3200, 4200, 1),
            demo("demo-02", "Desenvolvedor Android Júnior", "Empresa Demonstração Beta", "Tecnologia",
                "Kotlin, Jetpack Compose e APIs REST. Trabalho remoto com encontros mensais em BH.",
                "Centro", "Belo Horizonte", -19.9191, -43.9386, WorkMode.REMOTO, 4500, 6000, 2),
            demo("demo-03", "Assistente Administrativo", "Empresa Demonstração Gama", "Administrativo",
                "Planilhas Excel, controle de documentos, atendimento telefônico e arquivo.",
                "Centro", "Belo Horizonte", -19.9200, -43.9400, WorkMode.PRESENCIAL, 2100, 2600, 0),
            demo("demo-04", "Vendedor de Loja", "Empresa Demonstração Delta", "Vendas",
                "Atendimento ao cliente, metas de vendas e organização da loja.",
                "Barreiro", "Belo Horizonte", -19.9760, -44.0240, WorkMode.PRESENCIAL, 1900, 2800, 3),
            demo("demo-05", "Operador de Telemarketing", "Empresa Demonstração Épsilon", "Atendimento ao Cliente",
                "Atendimento receptivo, registro em sistema e escala 6x1.",
                "Centro", "Belo Horizonte", -19.9180, -43.9370, WorkMode.PRESENCIAL, 1750, 2100, 1),
            demo("demo-06", "Técnico de Enfermagem", "Empresa Demonstração Zeta", "Saúde",
                "Cuidados a pacientes, sinais vitais e apoio à equipe de enfermagem.",
                "Santa Efigênia", "Belo Horizonte", -19.9230, -43.9180, WorkMode.PRESENCIAL, 2800, 3400, 4),
            demo("demo-07", "Professor de Matemática", "Empresa Demonstração Eta", "Educação",
                "Aulas para ensino fundamental e médio, planejamento e avaliações.",
                "Pampulha", "Belo Horizonte", -19.8510, -43.9670, WorkMode.PRESENCIAL, 3500, 4800, 5),
            demo("demo-08", "Auxiliar de Logística", "Empresa Demonstração Teta", "Logística",
                "Separação de pedidos, conferência e expedição em centro de distribuição.",
                "Eldorado", "Contagem", -19.9320, -44.0530, WorkMode.PRESENCIAL, 2000, 2400, 2),
            demo("demo-09", "Analista Financeiro", "Empresa Demonstração Iota", "Financeiro",
                "Contas a pagar e receber, conciliação bancária e relatórios em Excel.",
                "Buritis", "Belo Horizonte", -19.9710, -43.9630, WorkMode.HIBRIDO, 4200, 5500, 6),
            demo("demo-10", "Engenheiro Civil de Obras", "Empresa Demonstração Capa", "Engenharia",
                "Acompanhamento de obra, medições, cronograma e segurança do trabalho.",
                "Centro", "Nova Lima", -19.9850, -43.8500, WorkMode.PRESENCIAL, 8000, 11000, 7),
            demo("demo-11", "Pedreiro", "Empresa Demonstração Lambda", "Construção Civil",
                "Alvenaria, reboco e acabamento em obra residencial.",
                "Venda Nova", "Belo Horizonte", -19.8150, -43.9530, WorkMode.PRESENCIAL, 2600, 3200, 3),
            demo("demo-12", "Cozinheiro", "Empresa Demonstração Mi", "Alimentação",
                "Preparo de pratos, organização da cozinha e controle de estoque.",
                "Savassi", "Belo Horizonte", -19.9350, -43.9330, WorkMode.PRESENCIAL, 2300, 3000, 1),
            demo("demo-13", "Auxiliar de Limpeza", "Empresa Demonstração Ni", "Serviços Gerais",
                "Limpeza e conservação de escritórios, escala 5x2.",
                "Cidade Nova", "Belo Horizonte", -19.8860, -43.9270, WorkMode.PRESENCIAL, 1700, 1950, 0),
            demo("demo-14", "Operador de Produção", "Empresa Demonstração Csi", "Indústria",
                "Linha de produção, inspeção de qualidade e turnos rotativos.",
                "Centro", "Betim", -19.9670, -44.1980, WorkMode.PRESENCIAL, 2200, 2700, 8),
            demo("demo-15", "Motorista Entregador", "Empresa Demonstração Ômicron", "Transporte",
                "Entregas na região metropolitana, CNH categoria B e conhecimento de rotas.",
                "Centro", "Santa Luzia", -19.7690, -43.8510, WorkMode.PRESENCIAL, 2500, 3300, 2),
            demo("demo-16", "Analista de Marketing Digital", "Empresa Demonstração Pi", "Marketing",
                "Redes sociais, campanhas pagas, conteúdo e análise de métricas.",
                "Savassi", "Belo Horizonte", -19.9365, -43.9345, WorkMode.HIBRIDO, 3800, 5200, 4),
            demo("demo-17", "Assistente de Recursos Humanos", "Empresa Demonstração Rô", "Recursos Humanos",
                "Recrutamento, admissões, benefícios e atendimento a colaboradores.",
                "Centro", "Belo Horizonte", -19.9195, -43.9390, WorkMode.PRESENCIAL, 2600, 3400, 9),
            demo("demo-18", "Recepcionista", "Empresa Demonstração Sigma", "Atendimento ao Cliente",
                "Recepção, agendamentos, atendimento presencial e telefônico.",
                "Centro", "Sabará", -19.8890, -43.8060, WorkMode.PRESENCIAL, 1850, 2200, 5)
        )
    }
}

/**
 * Backend normalizado próprio. É o servidor — nunca o APK — que guarda
 * chaves e integra Adzuna/Jooble/dados abertos conforme termos e licenças.
 *
 * Contrato: GET {BACKEND_URL}/jobs?areas=Tecnologia,Vendas&city=Belo%20Horizonte
 * Resposta JSON: {"jobs":[{id,title,company,area,description,neighborhood,
 * city,lat,lng,mode,salaryMin,salaryMax,publishedAtMillis,source,sourceUrl}]}
 * Detalhes completos no README.md.
 */
class BackendJobSource(private val baseUrl: String) : JobSource {
    override val displayName = "Backend configurado"
    override val isDemo = false

    override suspend fun fetchJobs(profile: UserProfile): List<Job> = withContext(Dispatchers.IO) {
        val areas = profile.areas.joinToString(",")
        val query = "areas=${URLEncoder.encode(areas, "UTF-8")}" +
            "&city=${URLEncoder.encode("Belo Horizonte", "UTF-8")}" +
            "&radiusKm=${profile.radiusKm}"
        val connection = (URL("$baseUrl/jobs?$query").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Backend respondeu HTTP $code")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseJobs(body)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        fun parseJobs(json: String): List<Job> {
            val array = JSONObject(json).optJSONArray("jobs") ?: return emptyList()
            return (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val id = obj.optString("id")
                val title = obj.optString("title")
                if (id.isBlank() || title.isBlank()) return@mapNotNull null
                Job(
                    id = id,
                    title = title,
                    company = obj.optString("company", "Empresa não informada"),
                    area = obj.optString("area", "Administrativo"),
                    description = obj.optString("description"),
                    neighborhood = obj.optString("neighborhood"),
                    city = obj.optString("city", "Belo Horizonte"),
                    lat = if (obj.has("lat") && !obj.isNull("lat")) obj.optDouble("lat") else null,
                    lng = if (obj.has("lng") && !obj.isNull("lng")) obj.optDouble("lng") else null,
                    mode = WorkMode.fromName(obj.optString("mode")),
                    salaryMin = if (obj.has("salaryMin") && !obj.isNull("salaryMin")) obj.optInt("salaryMin") else null,
                    salaryMax = if (obj.has("salaryMax") && !obj.isNull("salaryMax")) obj.optInt("salaryMax") else null,
                    publishedAtMillis = obj.optLong("publishedAtMillis", System.currentTimeMillis()),
                    source = obj.optString("source", "Backend"),
                    sourceUrl = obj.optString("sourceUrl"),
                    isDemo = false
                )
            }
        }
    }
}
