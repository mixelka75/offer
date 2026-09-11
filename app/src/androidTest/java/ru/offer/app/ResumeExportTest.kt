package ru.offer.app
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import ru.offer.app.simulator.Resume
import ru.offer.app.simulator.exportResumePdf

@RunWith(AndroidJUnit4::class)
class ResumeExportTest {
 @Test fun longRussianResumeExportsAsReadableMultipagePdf(){
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val resume=Resume(title="Продавец-консультант",name="Ирина",skills="Общение с покупателями",experience=(1..120).joinToString("\n"){"Рабочий пример $it: помогала покупателям выбирать товар."})
  val file=exportResumePdf(context,resume)
  assertTrue(file.length()>1000)
  assertEquals("%PDF",file.inputStream().use{val head=ByteArray(4);it.read(head);String(head)})
  val renderer=PdfRenderer(ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY))
  try{assertTrue("Resume should paginate",renderer.pageCount>=3)}finally{renderer.close()}
 }
}
