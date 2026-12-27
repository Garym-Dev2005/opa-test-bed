package estate.myers.access.policy.management.bundle

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.io.output.ByteArrayOutputStream
import java.util.Date
import java.util.zip.GZIPOutputStream

/** An OPA bundle: a gzipped tarball of `.manifest`, `data.json` and the Rego module. */
class OpaBundle(
    private val revision: String,
    private val rego: String,
    private val dataJson: String,
) {
    fun toTarGz(): ByteArray {
        val bytes = ByteArrayOutputStream()

        TarArchiveOutputStream(GZIPOutputStream(bytes)).use { tar ->
            tar.add(".manifest", """{"revision":"$revision"}""")
            tar.add("data.json", dataJson)
            tar.add("policy.rego", rego)
        }

        return bytes.toByteArray()
    }

    private fun TarArchiveOutputStream.add(name: String, content: String) {
        val data = content.toByteArray()
        val entry = TarArchiveEntry(name).apply {
            size = data.size.toLong()
            // Fixed so identical content yields identical bytes.
            modTime = Date(0)
        }
        putArchiveEntry(entry)
        write(data)
        closeArchiveEntry()
    }
}
