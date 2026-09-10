package ru.offer.app

import androidx.test.core.app.ApplicationProvider
import android.app.Application
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ru.offer.core.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OfferStoreTest {
    @Test fun changesSurviveNewStoreInstance() {
        val root = File(ApplicationProvider.getApplicationContext<Application>().cacheDir, "store-round-trip").apply { deleteRecursively(); mkdirs() }
        val original = DemoData.create().copy(plan = Plan.INTENSIVE, profile = Profile(name = "Ирина", role = "Аналитик"))
        OfferStore(root).write(original)
        assertEquals(original, OfferStore(root).read())
        OfferStore(root).write(OfferState())
        assertTrue(OfferStore(root).read().jobs.isEmpty())
        assertFalse(OfferStore(root).read().demo)
    }

    @Test fun corruptDataIsNotReplacedByDemo() {
        val root = File(ApplicationProvider.getApplicationContext<Application>().cacheDir, "store-corrupt").apply { deleteRecursively(); mkdirs() }
        val file = File(root, "offer-state.json").apply { writeText("broken user data") }
        assertThrows(Exception::class.java) { OfferStore(root).read() }
        assertEquals("broken user data", file.readText())
    }
}
