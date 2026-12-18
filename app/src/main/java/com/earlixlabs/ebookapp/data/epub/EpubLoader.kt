package com.earlixlabs.ebookapp.data.epub

import android.net.Uri
import android.util.Xml
import com.earlixlabs.ebookapp.data.remote.BooksApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream

/** Ordered, readable chapter files of an unpacked EPUB. */
data class EpubBook(val chapters: List<File>)

/**
 * Downloads an EPUB once, unpacks it into app-private storage and reads its reading order.
 * Unpacked books are kept, so a book opens offline the second time.
 */
class EpubLoader(
    private val client: OkHttpClient,
    private val api: BooksApi,
    filesDir: File,
) {
    private val root = File(filesDir, "epubs")

    suspend fun load(bookId: Long): EpubBook = withContext(Dispatchers.IO) {
        val dir = File(root, bookId.toString())
        val ready = File(dir, ".ready")
        if (!ready.exists()) {
            dir.deleteRecursively()
            dir.mkdirs()
            val tmp = File(root, "$bookId.epub.tmp")
            try {
                val url = api.getDownload(bookId).url
                download(url, tmp)
                unzip(tmp, dir)
                ready.writeText("ok")
            } catch (e: Exception) {
                dir.deleteRecursively()
                throw e
            } finally {
                tmp.delete()
            }
        }
        parse(dir)
    }

    private fun download(url: String, target: File) {
        target.parentFile?.mkdirs()
        val request = Request.Builder().url(url).header("User-Agent", "EbooksApp/1.0").build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("Download failed (HTTP ${resp.code})")
            val body = resp.body ?: throw IOException("Empty download")
            body.byteStream().use { input -> target.outputStream().use { input.copyTo(it) } }
        }
    }

    private fun unzip(zip: File, dir: File) {
        val base = dir.canonicalPath + File.separator
        var total = 0L
        ZipInputStream(zip.inputStream().buffered()).use { zin ->
            var entry = zin.nextEntry
            while (entry != null) {
                val out = File(dir, entry.name)
                // Block "../" paths inside the archive (zip-slip).
                if (!out.canonicalPath.startsWith(base)) throw IOException("Invalid EPUB")
                if (entry.isDirectory) {
                    out.mkdirs()
                } else {
                    out.parentFile?.mkdirs()
                    out.outputStream().use { o ->
                        val buf = ByteArray(8192)
                        while (true) {
                            val n = zin.read(buf)
                            if (n < 0) break
                            total += n
                            if (total > MAX_UNPACKED_BYTES) throw IOException("EPUB too large")
                            o.write(buf, 0, n)
                        }
                    }
                }
                entry = zin.nextEntry
            }
        }
    }

    private fun parse(dir: File): EpubBook {
        val base = dir.canonicalPath + File.separator

        // 1. META-INF/container.xml -> path of the .opf package file
        var opfPath: String? = null
        walk(File(dir, "META-INF/container.xml")) { p ->
            if (p.eventType == XmlPullParser.START_TAG && local(p) == "rootfile" && opfPath == null) {
                opfPath = p.getAttributeValue(null, "full-path")
            }
        }
        val opf = File(dir, Uri.decode(opfPath ?: throw IOException("Invalid EPUB: no package file")))
            .canonicalFile
        if (!opf.path.startsWith(base) || !opf.exists()) throw IOException("Invalid EPUB: package missing")

        // 2. .opf -> manifest (id -> href) and spine (reading order of ids)
        val manifest = HashMap<String, String>()
        val spine = ArrayList<String>()
        walk(opf) { p ->
            if (p.eventType == XmlPullParser.START_TAG) {
                when (local(p)) {
                    "item" -> {
                        val id = p.getAttributeValue(null, "id")
                        val href = p.getAttributeValue(null, "href")
                        if (id != null && href != null) manifest[id] = href
                    }
                    "itemref" -> p.getAttributeValue(null, "idref")?.let { spine.add(it) }
                }
            }
        }

        val chapters = spine.mapNotNull { manifest[it] }
            .map { File(opf.parentFile, Uri.decode(it.substringBefore('#'))).canonicalFile }
            .filter { it.path.startsWith(base) && it.isFile }
        if (chapters.isEmpty()) throw IOException("This book has no readable chapters")
        return EpubBook(chapters)
    }

    private fun walk(file: File, onEvent: (XmlPullParser) -> Unit) {
        file.inputStream().use { input ->
            val p = Xml.newPullParser()
            p.setInput(input, null)
            while (p.eventType != XmlPullParser.END_DOCUMENT) {
                onEvent(p)
                p.next()
            }
        }
    }

    private fun local(p: XmlPullParser) = (p.name ?: "").substringAfter(':')

    private companion object {
        const val MAX_UNPACKED_BYTES = 200L * 1024 * 1024
    }
}
