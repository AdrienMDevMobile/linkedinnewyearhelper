package com.example.linkedinnewyearhelper

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val EXPORT = """
Notes:
"When exporting your connection data, you may notice that some of the email addresses are missing."

First Name,Last Name,URL,Email Address,Company,Position,Connected On
Hélène,Martin,https://www.linkedin.com/in/helene,,"Acme, Inc","CTO, Founder",01 Jan 2024
Bob,Zoë,https://www.linkedin.com/in/bob,bob@x.com,,Dev,02 Jan 2024
""".trimStart()

class FakeClipboard : Clipboard {
    var text: String? = null
    override fun put(text: String) { this.text = text }
}

class AppModelTest {
    private val dir: File = Files.createTempDirectory("lnyh").toFile()
    private val clipboard = FakeClipboard()

    private var now = Instant.parse("2027-01-01T10:00:00Z")

    private fun model(scope: CoroutineScope) = AppModel(dir, clipboard, scope, clock = { now })

    /** Imported, with a "Clients" template whose EN version works for everyone. */
    private fun TestScope.ready() = imported().apply {
        createTemplate("Clients")
        setText("Clients", Language.EN, "Happy New Year {firstName}")
    }

    private fun AppModel.copyEn(i: Int) = copy(connections[i], "Clients", Language.EN)

    private fun export(text: String = EXPORT) = File(dir.parentFile, "Connections-${System.nanoTime()}.csv").apply { writeText(text) }

    private fun TestScope.imported() = model(backgroundScope).apply { importConnections(export()) }

    @Test
    fun `importing an export skips note lines, keeps quoted commas and accents, and survives a reload`() = runTest {
        imported()

        val reloaded = model(backgroundScope)
        assertEquals(
            listOf(
                Connection(0, "Hélène", "Martin", "https://www.linkedin.com/in/helene", "Acme, Inc", null),
                Connection(1, "Bob", "Zoë", "https://www.linkedin.com/in/bob", "", null),
            ),
            reloaded.connections,
        )
    }

    @Test
    fun `importing drops Connections with no first and no last name`() = runTest {
        val model = model(backgroundScope)

        model.importConnections(export("First Name,Last Name,URL\n,,u0\n  ,  ,u1\nAnn,,u2\n,Lee,u3\n"))

        assertEquals(listOf(0 to "u2", 1 to "u3"), model.connections.map { it.id to it.url })
    }

    @Test
    fun `a file that is not a Connections Export shows an error and keeps current Connections`() = runTest {
        val model = imported()

        assertFalse(model.importConnections(export("Name,Email\nAlice,a@x.com\n")))

        assertEquals("missing First Name, Last Name, URL", model.error?.substringAfter("Export: "))
        assertEquals(2, model(backgroundScope).connections.size)
    }

    @Test
    fun `an unreadable saved connections file does not block startup and is kept aside`() = runTest {
        File(dir, "connections.csv").writeText("firstName,lastName,url,company,messagedAt\nA,B,u,c,not-a-date\n")

        val model = model(backgroundScope)

        assertEquals(emptyList(), model.connections)
        assertTrue(model.error!!.startsWith("Could not read connections.csv"))
        assertTrue(dir.listFiles()!!.any { it.name.startsWith("connections.csv.unreadable") })
    }

    @Test
    fun `Message Templates are listed by name and survive a reload, renamed and edited`() = runTest {
        val model = model(backgroundScope)
        model.createTemplate("Friends")
        model.createTemplate("clients")
        model.setText("Friends", Language.FR, "Bonne année {firstName} !")
        model.setText("clients", Language.EN, "Happy New Year {firstName}")
        model.renameTemplate("clients", "Clients")

        assertEquals(
            listOf(
                MessageTemplate("Clients", mapOf(Language.EN to "Happy New Year {firstName}")),
                MessageTemplate("Friends", mapOf(Language.FR to "Bonne année {firstName} !")),
            ),
            model(backgroundScope).templates,
        )
    }

    @Test
    fun `Message Template names must be valid, unique ignoring case, and at most ten`() = runTest {
        val model = model(backgroundScope)
        assertEquals("Name is required", model.createTemplate(""))
        assertEquals("Use only letters, digits, spaces, - and _", model.createTemplate("Clients/2027"))
        assertEquals("Name is longer than 30 characters", model.createTemplate("x".repeat(31)))
        assertNull(model.createTemplate("My clients_2027-x"))
        assertEquals("A Message Template named MY CLIENTS_2027-X already exists", model.createTemplate("MY CLIENTS_2027-X"))
        (2..10).forEach { assertNull(model.createTemplate("T$it")) }

        assertEquals("You can have at most 10 Message Templates", model.createTemplate("Eleventh"))
        assertNull(model.renameTemplate("T2", "Renamed"))
    }

    @Test
    fun `copying fills the Language Version for that Connection and puts it on the clipboard`() = runTest {
        val model = imported()
        model.createTemplate("Clients")
        model.setText("Clients", Language.EN, "Happy New Year {firstName} {lastName} at {company}! {fristName}")
        val helene = model.connections[0]

        assertNull(model.copyBlockedReason(helene, "Clients", Language.EN))
        model.copy(helene, "Clients", Language.EN)

        assertEquals("Happy New Year Hélène Martin at Acme, Inc! {fristName}", clipboard.text)
    }

    @Test
    fun `copy is blocked when the Language Version is missing or uses an empty field`() = runTest {
        val model = imported()
        model.createTemplate("Clients")
        model.setText("Clients", Language.EN, "Hi {firstName} from {company}")
        model.setText("Clients", Language.FR, "Salut {firstName}")
        val bob = model.connections[1] // no company

        assertEquals("Missing company", model.copyBlockedReason(bob, "Clients", Language.EN))
        assertNull(model.copyBlockedReason(bob, "Clients", Language.FR))
        model.deleteTemplate("Clients")
        model.createTemplate("Clients")
        model.setText("Clients", Language.FR, "Salut")
        assertEquals("No EN version", model.copyBlockedReason(bob, "Clients", Language.EN))
    }

    @Test
    fun `copying anyway with a missing field warns, copies nothing and starts no countdown`() = runTest {
        val model = imported()
        model.createTemplate("Clients")
        model.setText("Clients", Language.EN, "Hi {firstName} from {company}")
        val bob = model.connections[1]

        model.copy(bob, "Clients", Language.EN)

        assertEquals("Missing company", model.error)
        assertNull(clipboard.text)
        assertTrue(model.countdowns.isEmpty())
    }

    @Test
    fun `a copied Pending Connection becomes Messaged when the countdown ends, and stays so after a reload`() = runTest {
        val model = ready()
        model.copyEn(0)

        advanceTimeBy(COUNTDOWN_MILLIS - 1)
        assertEquals(setOf(0), model.countdowns.keys)
        assertNull(model.connections[0].messagedAt)

        advanceTimeBy(2)
        assertTrue(model.countdowns.isEmpty())
        assertEquals(now, model(backgroundScope).connections[0].messagedAt)
    }

    @Test
    fun `cancel stops the countdown, validate now marks at once, and each Connection counts down on its own`() = runTest {
        val model = ready()
        model.copyEn(0)
        model.copyEn(1)

        model.cancelCountdown(model.connections[0])
        model.validateNow(model.connections[1])
        advanceTimeBy(COUNTDOWN_MILLIS + 1)

        assertEquals(listOf(null, now), model(backgroundScope).connections.map { it.messagedAt })
        assertEquals("Happy New Year Bob", clipboard.text)
    }

    @Test
    fun `quitting during the countdown does not mark the Connection`() = runTest {
        ready().copyEn(0)
        // no time passes: the app closes, a new model loads the folder
        assertNull(model(backgroundScope).connections[0].messagedAt)
    }

    @Test
    fun `copying an already Messaged Connection copies without a countdown, and unticking makes it Pending`() = runTest {
        val model = ready()
        model.setMessaged(model.connections[0], true)
        clipboard.text = null

        model.copyEn(0)
        assertEquals("Happy New Year Hélène", clipboard.text)
        assertTrue(model.countdowns.isEmpty())

        model.setMessaged(model.connections[0], false)
        assertNull(model(backgroundScope).connections[0].messagedAt)
    }

    @Test
    fun `Pending is alphabetical by first then last name with accents, or in Export order, and Messaged is newest first`() = runTest {
        val model = model(backgroundScope)
        model.importConnections(export("""
            First Name,Last Name,URL
            Zoé,A,u1
            Émile,B,u2
            emma,C,u3
            Eric,D,u4
            Anna,E,u5
        """.trimIndent()))
        fun names(list: List<Connection>) = list.map { it.firstName }

        assertEquals(listOf("Anna", "Émile", "emma", "Eric", "Zoé"), names(model.pending(alphabetical = true)))
        assertEquals(listOf("Zoé", "Émile", "emma", "Eric", "Anna"), names(model.pending(alphabetical = false)))

        model.setMessaged(model.connections[2], true)
        now = now.plusSeconds(60)
        model.setMessaged(model.connections[0], true)
        assertEquals(listOf("Zoé", "emma"), names(model.messaged()))
        assertEquals(listOf("Émile", "Eric", "Anna"), names(model.pending(alphabetical = false)))
    }

    @Test
    fun `the send counter counts Messaged marks in the last 24 hours and 7 days`() = runTest {
        val model = model(backgroundScope)
        model.importConnections(export("First Name,Last Name,URL\n" + (1..4).joinToString("") { "P$it,X,u$it\n" }))
        val start = now
        listOf(8 * 24L, 6 * 24L, 25L, 23L).forEachIndexed { i, hoursAgo ->
            now = start.minus(Duration.ofHours(hoursAgo))
            model.setMessaged(model.connections[i], true)
        }
        now = start

        assertEquals(1, model.messagedWithin(Duration.ofHours(24)))
        assertEquals(3, model.messagedWithin(Duration.ofDays(7)))

        now = start.plus(Duration.ofHours(2)) // the 23h-old mark slides out of the day
        assertEquals(0, model.messagedWithin(Duration.ofHours(24)))
    }

    @Test
    fun `Reset without a new export clears every Messaged mark and keeps Message Templates`() = runTest {
        val model = ready()
        model.setMessaged(model.connections[0], true)

        model.reset()

        val reloaded = model(backgroundScope)
        assertEquals(listOf(null, null), reloaded.connections.map { it.messagedAt })
        assertEquals(listOf("Clients"), reloaded.templates.map { it.name })
    }

    @Test
    fun `Reset with a new export replaces all Connections, all Pending, and an invalid one changes nothing`() = runTest {
        val model = ready()
        model.setMessaged(model.connections[0], true)

        assertFalse(model.reset(export("not,an,export\n")))
        assertEquals(now, model(backgroundScope).connections[0].messagedAt)

        assertTrue(model.reset(export("First Name,Last Name,URL\nCarla,Diaz,https://www.linkedin.com/in/carla\n")))
        assertEquals(
            listOf(Connection(0, "Carla", "Diaz", "https://www.linkedin.com/in/carla", "", null)),
            model(backgroundScope).connections,
        )
    }
}
