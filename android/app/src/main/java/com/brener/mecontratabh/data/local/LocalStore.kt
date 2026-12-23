package com.brener.mecontratabh.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.brener.mecontratabh.domain.UserProfile
import com.brener.mecontratabh.domain.WorkMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Estado local de cada vaga: favorita, vista, candidatada, já notificada. */
@Entity(tableName = "job_state")
data class JobStateEntity(
    @PrimaryKey val dedupeKey: String,
    val favorite: Boolean = false,
    val seen: Boolean = false,
    val applied: Boolean = false,
    val notified: Boolean = false
)

@Dao
interface JobStateDao {
    @Query("SELECT * FROM job_state")
    fun observeAll(): Flow<List<JobStateEntity>>

    @Query("SELECT * FROM job_state")
    suspend fun getAll(): List<JobStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: JobStateEntity)
}

@Database(entities = [JobStateEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jobStateDao(): JobStateDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "mecontrata-bh.db"
            ).build().also { instance = it }
        }
    }
}

private val Context.profileDataStore by preferencesDataStore(name = "profile")

/** Perfil do usuário salvo somente no aparelho (DataStore). */
class ProfileStore(private val context: Context) {

    private object Keys {
        val areas = stringSetPreferencesKey("areas")
        val keywords = stringPreferencesKey("keywords")
        val skills = stringPreferencesKey("skills")
        val referencePlaceId = stringPreferencesKey("reference_place_id")
        val radiusKm = intPreferencesKey("radius_km")
        val modes = stringSetPreferencesKey("modes")
        val minSalary = intPreferencesKey("min_salary")
        val alertsEnabled = booleanPreferencesKey("alerts_enabled")
        val alertThreshold = intPreferencesKey("alert_threshold")
        val alertIntervalHours = intPreferencesKey("alert_interval_hours")
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val premiumDemo = booleanPreferencesKey("premium_demo")
    }

    val profile: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            areas = prefs[Keys.areas] ?: emptySet(),
            keywords = prefs[Keys.keywords] ?: "",
            skills = prefs[Keys.skills] ?: "",
            referencePlaceId = prefs[Keys.referencePlaceId] ?: "centro-bh",
            radiusKm = prefs[Keys.radiusKm] ?: 20,
            modes = (prefs[Keys.modes] ?: WorkMode.entries.map { it.name }.toSet())
                .map { WorkMode.fromName(it) }.toSet()
                .ifEmpty { WorkMode.entries.toSet() },
            minSalary = prefs[Keys.minSalary],
            alertsEnabled = prefs[Keys.alertsEnabled] ?: true,
            alertThreshold = prefs[Keys.alertThreshold] ?: 60,
            alertIntervalHours = prefs[Keys.alertIntervalHours] ?: 6,
            onboardingDone = prefs[Keys.onboardingDone] ?: false,
            premiumDemo = prefs[Keys.premiumDemo] ?: false
        )
    }

    suspend fun save(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.areas] = profile.areas
            prefs[Keys.keywords] = profile.keywords
            prefs[Keys.skills] = profile.skills
            prefs[Keys.referencePlaceId] = profile.referencePlaceId
            prefs[Keys.radiusKm] = profile.radiusKm
            prefs[Keys.modes] = profile.modes.map { it.name }.toSet()
            if (profile.minSalary != null) prefs[Keys.minSalary] = profile.minSalary
            else prefs.remove(Keys.minSalary)
            prefs[Keys.alertsEnabled] = profile.alertsEnabled
            prefs[Keys.alertThreshold] = profile.alertThreshold
            prefs[Keys.alertIntervalHours] = profile.alertIntervalHours
            prefs[Keys.onboardingDone] = profile.onboardingDone
            prefs[Keys.premiumDemo] = profile.premiumDemo
        }
    }
}

/** Currículo criado/editado localmente pelo usuário. */
data class ResumeData(
    val name: String = "",
    val contact: String = "",
    val objective: String = "",
    val experience: String = "",
    val education: String = "",
    val skills: String = "",
    /** Consentimento explícito para futuro processamento com IA. */
    val aiConsent: Boolean = false
) {
    /** Texto organizado localmente a partir dos dados confirmados.
     *  Isto NÃO é IA: é apenas formatação do que o usuário escreveu. */
    fun toPlainText(): String = buildString {
        appendLine(name.ifBlank { "Seu nome" })
        if (contact.isNotBlank()) appendLine(contact)
        if (objective.isNotBlank()) {
            appendLine(); appendLine("OBJETIVO"); appendLine(objective)
        }
        if (experience.isNotBlank()) {
            appendLine(); appendLine("EXPERIÊNCIA"); appendLine(experience)
        }
        if (education.isNotBlank()) {
            appendLine(); appendLine("FORMAÇÃO"); appendLine(education)
        }
        if (skills.isNotBlank()) {
            appendLine(); appendLine("HABILIDADES"); appendLine(skills)
        }
    }.trim()
}

private val Context.resumeDataStore by preferencesDataStore(name = "resume")

class ResumeStore(private val context: Context) {
    private object Keys {
        val name = stringPreferencesKey("name")
        val contact = stringPreferencesKey("contact")
        val objective = stringPreferencesKey("objective")
        val experience = stringPreferencesKey("experience")
        val education = stringPreferencesKey("education")
        val skills = stringPreferencesKey("skills")
        val aiConsent = booleanPreferencesKey("ai_consent")
    }

    val resume: Flow<ResumeData> = context.resumeDataStore.data.map { prefs ->
        ResumeData(
            name = prefs[Keys.name] ?: "",
            contact = prefs[Keys.contact] ?: "",
            objective = prefs[Keys.objective] ?: "",
            experience = prefs[Keys.experience] ?: "",
            education = prefs[Keys.education] ?: "",
            skills = prefs[Keys.skills] ?: "",
            aiConsent = prefs[Keys.aiConsent] ?: false
        )
    }

    suspend fun save(resume: ResumeData) {
        context.resumeDataStore.edit { prefs ->
            prefs[Keys.name] = resume.name
            prefs[Keys.contact] = resume.contact
            prefs[Keys.objective] = resume.objective
            prefs[Keys.experience] = resume.experience
            prefs[Keys.education] = resume.education
            prefs[Keys.skills] = resume.skills
            prefs[Keys.aiConsent] = resume.aiConsent
        }
    }
}
