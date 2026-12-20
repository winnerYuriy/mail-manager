package io.github.winneryuriy.mailmanager.core

import io.github.winneryuriy.mailmanager.core.testing.GreenMailServer
import io.github.winneryuriy.mailmanager.core.testing.TlsLineClient
import org.junit.jupiter.api.Test
import javax.net.ssl.SSLHandshakeException
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Протокольні тести-зразки: IMAPS і POP3S проти локального GreenMail. */
class GreenMailProtocolTest {
    private val server = GreenMailServer.shared

    @Test
    fun imapsGreetingAndLogin() {
        TlsLineClient("localhost", server.imapsPort, server.certificate).use { client ->
            assertTrue(client.readLine().startsWith("* OK"), "очікувалось вітання IMAP")
            client.send("a1 LOGIN \"${server.user}\" \"${server.password}\"")
            assertTrue(client.readTagged("a1").startsWith("a1 OK"), "вхід IMAP має бути успішним")
            client.send("a2 LOGOUT")
            assertTrue(client.readTagged("a2").startsWith("a2 OK"))
        }
    }

    @Test
    fun pop3sGreetingAndLogin() {
        TlsLineClient("localhost", server.pop3sPort, server.certificate).use { client ->
            assertTrue(client.readLine().startsWith("+OK"), "очікувалось вітання POP3")
            client.send("USER ${server.user}")
            assertTrue(client.readLine().startsWith("+OK"))
            client.send("PASS ${server.password}")
            assertTrue(client.readLine().startsWith("+OK"), "вхід POP3 має бути успішним")
            client.send("QUIT")
            assertTrue(client.readLine().startsWith("+OK"))
        }
    }

    @Test
    fun wrongHostnameIsRejected() {
        // Сертифікат видано на localhost: за адресою 127.0.0.1 перевірка імені хоста має не пройти.
        assertFailsWith<SSLHandshakeException> {
            TlsLineClient("127.0.0.1", server.imapsPort, server.certificate).close()
        }
    }
}
