package ru.offer.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ru.offer.app.legacy.LegacyDataReader
import ru.offer.app.legacy.toCareerState

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LegacyDataTest {
    private lateinit var dir: File

    @Before
    fun setUp() {
        val cache = ApplicationProvider.getApplicationContext<Application>().cacheDir
        dir =
            File(cache, "legacy").apply {
                deleteRecursively()
                mkdirs()
            }
    }

    private fun writeLegacyFile(json: String) =
        File(dir, LegacyDataReader.FILE_NAME).apply { writeText(json) }

    @Test
    fun ownDataFromVersion01IsConvertedForTheServer() {
        // Shape of offer-state.json written by version 0.1, including fields the transfer ignores.
        writeLegacyFile(
            """
            {"schemaVersion":1,"plan":"INTENSIVE","demo":false,
             "profile":{"name":"Ирина","role":"Аналитик","city":"Казань","desiredSalary":"от 90 000",
               "summary":"Считаю продажи","skills":["SQL","Excel"],"workFormat":"Гибрид",
               "resumeText":"Отчёты для отдела продаж"},
             "facts":[{"id":"f1","title":"Отчёт","detail":"Еженедельный"}],
             "jobs":[
               {"id":"j1","title":"Аналитик данных","company":"«Лента»","requirements":["SQL"],
                "sourceUrl":"https://hh.ru/vacancy/1","stage":"APPLIED","demo":false},
               {"id":"j2","title":"Демо","company":"Демо","demo":true}]}
            """
        )

        val state = LegacyDataReader(dir).read()!!.toCareerState()

        assertEquals("Ирина", state.profile.name)
        assertEquals("Аналитик", state.profile.direction)
        assertEquals("SQL, Excel", state.profile.skills)
        assertEquals("Гибрид", state.profile.schedule)
        assertEquals("Отчёты для отдела продаж", state.resumes.single().experience)
        assertEquals("Аналитик", state.resumes.single().title)
        assertEquals(listOf("Аналитик данных"), state.jobs.map { it.title })
        assertEquals("https://hh.ru/vacancy/1", state.jobs.single().url)
    }

    @Test
    fun demoDataAndMissingFileAreNotOffered() {
        assertNull(LegacyDataReader(dir).read())
        writeLegacyFile("""{"schemaVersion":1,"demo":true,"profile":{"name":"Демо"}}""")
        assertNull(LegacyDataReader(dir).read())
    }

    @Test
    fun corruptFileFailsAndStaysUntouched() {
        val file = writeLegacyFile("broken user data")
        assertThrows(Exception::class.java) { LegacyDataReader(dir).read() }
        assertEquals("broken user data", file.readText())
    }
}
