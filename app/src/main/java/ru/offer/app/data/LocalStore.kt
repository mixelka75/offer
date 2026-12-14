package ru.offer.app.data

import android.content.Context
import android.content.SharedPreferences
import android.util.AtomicFile
import java.io.File
import kotlinx.serialization.encodeToString

/**
 * Data that stays on the device: the server address, the bundled catalog, the last loaded state of
 * each user (shown while offline) and unsent drafts.
 */
class LocalStore(private val context: Context) {
    private val settings = context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE)

    /** Base URL of the API without a trailing slash. Can be changed in test builds. */
    var serverUrl: String
        get() = settings.getString(PREF_SERVER, ru.offer.app.BuildConfig.API_BASE_URL)!!
        set(value) {
            settings.edit().putString(PREF_SERVER, value.trimEnd('/')).apply()
        }

    fun bundledCatalog(): Catalog =
        context.assets.open("catalog.json").bufferedReader().use {
            WireJson.decodeFromString(it.readText())
        }

    fun cachedState(userId: String): CareerState? =
        runCatching {
                stateFile(userId).openRead().bufferedReader().use {
                    WireJson.decodeFromString<CareerState>(it.readText())
                }
            }
            .getOrNull()

    fun cacheState(userId: String, state: CareerState) {
        val file = stateFile(userId)
        val out = file.startWrite()
        try {
            out.write(WireJson.encodeToString(state).toByteArray())
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }

    /** Drafts of [owner]: a user id, or [GUEST] before sign-in. */
    fun drafts(owner: String) =
        DraftStore(context.getSharedPreferences("drafts-$owner", Context.MODE_PRIVATE))

    /** Removes everything stored for the user. Used when the account is deleted. */
    fun clearUser(userId: String) {
        stateFile(userId).delete()
        drafts(userId).clear()
    }

    private fun stateFile(userId: String) =
        AtomicFile(File(context.filesDir, "career-$userId.json"))

    companion object {
        const val GUEST = "guest"
        internal const val SETTINGS = "simulator"
        private const val PREF_SERVER = "server"
    }
}

/**
 * Unsent input of one user: form fields, chat answers, resume wizard progress. A draft lives until
 * the server accepts what it describes, so nothing typed is lost to a bad connection.
 */
class DraftStore(private val prefs: SharedPreferences) {
    fun read(key: String): String? = prefs.getString(key, null)

    /** Saves [value], or deletes the draft when it is null. */
    fun write(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    /** Unfinished resumes, keyed by their draft key. */
    fun resumeDrafts(): List<Pair<String, Resume>> =
        prefs.all.entries
            .filter { it.key.startsWith(RESUME_PREFIX) }
            .mapNotNull { (key, value) ->
                runCatching { key to WireJson.decodeFromString<Resume>(value as String) }
                    .getOrNull()
            }

    companion object {
        const val RESUME_PREFIX = "resume-"
    }
}
