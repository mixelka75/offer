package ru.offer.app

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import ru.offer.app.data.Resume
import ru.offer.app.ui.exportResumePdf

@RunWith(AndroidJUnit4::class)
class ResumeExportTest {
    @Test
    fun sharedVersionsUseSeparateFilesAndStandardPageSize() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resume = Resume(title = "Инженер", name = "Алексей Орлов", contacts = "a@example.org")
        val first = exportResumePdf(context, resume)
        val second = exportResumePdf(context, resume.copy(skills = "Kotlin, Git, SQL"))
        assertNotEquals(first, second)
        for (file in listOf(first, second)) {
            PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use {
                pdf ->
                assertEquals(1, pdf.pageCount)
                pdf.openPage(0).use { page ->
                    assertEquals(595, page.width)
                    assertEquals(842, page.height)
                }
            }
        }
    }

    @Test
    fun longRussianResumeExportsAsReadableMultipagePdf() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resume =
            Resume(
                title = "Продавец-консультант",
                name = "Ирина",
                skills = "Общение с покупателями",
                experience =
                    (1..120).joinToString("\n") {
                        "Рабочий пример $it: помогала покупателям выбирать товар."
                    },
            )

        val file = exportResumePdf(context, resume)

        assertTrue(file.length() > 1000)
        val header = ByteArray(4).also { bytes -> file.inputStream().use { it.read(bytes) } }
        assertEquals("%PDF", String(header))
        val pages =
            PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use {
                it.pageCount
            }
        assertTrue("Resume should paginate", pages >= 3)
    }
}
