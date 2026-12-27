package app.sluice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinksTest {

    @Test
    fun addsHttpsWhenMissing() {
        assertEquals("https://example.com/a.pdf", Links.clean("example.com/a.pdf"))
    }

    @Test
    fun keepsWhatIsAlreadyValid() {
        assertEquals("http://example.com/x", Links.clean("  http://example.com/x  "))
    }

    @Test
    fun stripsTrailingPunctuation() {
        assertEquals("https://example.com", Links.clean("https://example.com)."))
    }

    @Test
    fun rejectsNonWebSchemes() {
        assertNull(Links.clean("ftp://example.com/file"))
        assertNull(Links.clean("file:///etc/passwd"))
        assertNull(Links.clean(""))
        assertNull(Links.clean(null))
    }

    @Test
    fun rejectsHostsWithoutADot() {
        assertNull(Links.clean("notahost"))
        // a bare host with a port has no dot in the host part, so it is refused like any other non-address
        assertNull(Links.clean("localhost:8080/x"))
        assertEquals("https://localhost/x", Links.clean("localhost/x"))
    }

    @Test
    fun fileNameComesFromThePath() {
        assertEquals("report.pdf", Links.fileName("https://example.com/files/report.pdf?token=1"))
        assertEquals("my photo", Links.fileName("https://example.com/my%20photo"))
        assertEquals("download", Links.fileName("https://example.com/"))
    }

    @Test
    fun longNamesKeepTheirExtension() {
        val name = Links.fileName("https://example.com/" + "a".repeat(200) + ".pdf")
        assertEquals(120, name.length)
        assertEquals(true, name.endsWith(".pdf"))
    }

    @Test
    fun humanBytesReadsNaturally() {
        assertEquals("512 B", Links.humanBytes(512))
        assertEquals("2.0 KB", Links.humanBytes(2048))
        assertEquals("unknown", Links.humanBytes(-1))
    }
}
