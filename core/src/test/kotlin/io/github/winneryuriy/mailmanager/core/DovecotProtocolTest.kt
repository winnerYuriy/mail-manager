package io.github.winneryuriy.mailmanager.core

import io.github.winneryuriy.mailmanager.core.testing.TlsLineClient
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.io.File
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import kotlin.test.assertTrue

/**
 * Протокольні тести-зразки проти справжнього Dovecot у контейнері (test-servers/dovecot/start.sh).
 * Запуск: ./gradlew :core:dovecotTest; параметри — у змінних оточення DOVECOT_*.
 */
@Tag("dovecot")
class DovecotProtocolTest {
    private val user = System.getenv("DOVECOT_USER") ?: "test"
    private val password = System.getenv("DOVECOT_PASSWORD") ?: error("DOVECOT_PASSWORD не задано")
    private val certificate: X509Certificate =
        File(System.getenv("DOVECOT_CERT") ?: error("DOVECOT_CERT не задано")).inputStream().use {
            CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
        }

    @Test
    fun imapsGreetingAndLogin() {
        TlsLineClient("localhost", IMAPS_PORT, certificate).use { client ->
            assertTrue(client.readLine().startsWith("* OK"), "очікувалось вітання IMAP")
            client.send("a1 LOGIN \"$user\" \"$password\"")
            assertTrue(client.readTagged("a1").startsWith("a1 OK"), "вхід IMAP має бути успішним")
            client.send("a2 SELECT INBOX")
            assertTrue(client.readTagged("a2").startsWith("a2 OK"), "INBOX має відкриватися")
            client.send("a3 LOGOUT")
            assertTrue(client.readTagged("a3").startsWith("a3 OK"))
        }
    }

    @Test
    fun pop3sGreetingAndLogin() {
        TlsLineClient("localhost", POP3S_PORT, certificate).use { client ->
            assertTrue(client.readLine().startsWith("+OK"), "очікувалось вітання POP3")
            client.send("USER $user")
            assertTrue(client.readLine().startsWith("+OK"))
            client.send("PASS $password")
            assertTrue(client.readLine().startsWith("+OK"), "вхід POP3 має бути успішним")
            client.send("QUIT")
            assertTrue(client.readLine().startsWith("+OK"))
        }
    }

    private companion object {
        const val IMAPS_PORT = 31993
        const val POP3S_PORT = 31995
    }
}
