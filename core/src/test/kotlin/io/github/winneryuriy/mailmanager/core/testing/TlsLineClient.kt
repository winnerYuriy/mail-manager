package io.github.winneryuriy.mailmanager.core.testing

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.Writer
import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory

/**
 * Найпростіший рядковий клієнт IMAPS/POP3S для тестів-зразків. Довіряє лише переданому сертифікату,
 * а стандартні перевірки PKIX та імені хоста лишаються увімкненими.
 */
class TlsLineClient(host: String, port: Int, trusted: X509Certificate) : AutoCloseable {
    private val socket: SSLSocket
    private val reader: BufferedReader
    private val writer: Writer

    init {
        val trust = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null, null)
            setCertificateEntry("test-server", trusted)
        }
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(trust) }
        val ctx = SSLContext.getInstance("TLS").apply { init(null, tmf.trustManagers, null) }
        socket = (ctx.socketFactory.createSocket(host, port) as SSLSocket).apply {
            soTimeout = TIMEOUT_MS
            sslParameters = SSLParameters().apply { endpointIdentificationAlgorithm = "HTTPS" }
            startHandshake()
        }
        reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
        writer = OutputStreamWriter(socket.outputStream, Charsets.UTF_8)
    }

    val protocol: String get() = socket.session.protocol

    fun readLine(): String = reader.readLine() ?: error("сервер закрив з'єднання")

    fun send(line: String) {
        writer.write(line + "\r\n")
        writer.flush()
    }

    /** Читає рядки до відповіді з тегом [tag] (IMAP) і повертає її. */
    fun readTagged(tag: String): String {
        while (true) {
            val line = readLine()
            if (line.startsWith("$tag ")) return line
        }
    }

    override fun close() = socket.close()

    private companion object {
        const val TIMEOUT_MS = 10_000
    }
}
