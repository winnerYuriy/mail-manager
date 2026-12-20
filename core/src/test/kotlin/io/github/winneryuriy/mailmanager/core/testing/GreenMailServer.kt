package io.github.winneryuriy.mailmanager.core.testing

import com.icegreen.greenmail.util.GreenMail
import com.icegreen.greenmail.util.ServerSetup
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Base64

/**
 * Локальний IMAPS/POP3S-сервер GreenMail із власним самопідписаним сертифікатом (CN і SAN = localhost).
 * Перенесено з прототипу (protocol-probe, TestServer), скорочено до потреб тестів-зразків.
 *
 * GreenMail читає сховище ключів TLS один раз на JVM, тому сервер спільний для всього запуску тестів.
 */
class GreenMailServer private constructor() : AutoCloseable {
    private val dir: File = Files.createTempDirectory("greenmail-tls").toFile()
    private val storePass = randomSecret()
    private val keystore = File(dir, "server.p12")

    /** Вигаданий пароль, лише для цього запуску. */
    val password: String = randomSecret()
    val user = "test@localhost"

    init {
        val keytool = File(System.getProperty("java.home"), "bin/keytool").absolutePath
        val process = ProcessBuilder(
            keytool, "-genkeypair", "-alias", ALIAS, "-keyalg", "RSA", "-keysize", "2048",
            "-validity", "2", "-dname", "CN=localhost", "-ext", "SAN=dns:localhost",
            "-storetype", "PKCS12", "-keystore", keystore.absolutePath,
            "-storepass", storePass, "-keypass", storePass,
        ).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        check(process.waitFor() == 0) { "keytool: $output" }
        System.setProperty("greenmail.tls.keystore.file", keystore.absolutePath)
        System.setProperty("greenmail.tls.keystore.password", storePass)
        System.setProperty("greenmail.tls.key.password", storePass)
    }

    private val greenMail = GreenMail(
        arrayOf(
            ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_IMAPS),
            ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_POP3S),
        ),
    ).also {
        it.start()
        it.setUser(user, user, password)
    }

    val imapsPort: Int get() = greenMail.imaps.port
    val pop3sPort: Int get() = greenMail.pop3s.port

    val certificate: X509Certificate = KeyStore.getInstance("PKCS12")
        .apply { keystore.inputStream().use { load(it, storePass.toCharArray()) } }
        .getCertificate(ALIAS) as X509Certificate

    override fun close() {
        greenMail.stop()
        dir.deleteRecursively()
    }

    companion object {
        private const val ALIAS = "greenmail"
        private const val SECRET_BYTES = 18

        val shared: GreenMailServer by lazy {
            GreenMailServer().also { server -> Runtime.getRuntime().addShutdownHook(Thread { server.close() }) }
        }

        fun randomSecret(): String {
            val bytes = ByteArray(SECRET_BYTES).also { SecureRandom().nextBytes(it) }
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        }
    }
}
