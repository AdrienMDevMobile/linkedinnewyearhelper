@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RepositoriesTest {
    private val dir: File = Files.createTempDirectory("lnyh").toFile()
    private val now = Instant.parse("2027-01-01T10:00:00Z")

    private fun TestScope.connections() = ConnectionRepository(FileConnectionDataSource(dir, UnconfinedTestDispatcher(testScheduler)))
    private fun TestScope.templates() = TemplateRepository(FileTemplateDataSource(dir, UnconfinedTestDispatcher(testScheduler)))

    @Test
    fun `imported Connections and their Messaged marks survive a reload`() = runTest {
        val repo = connections()
        assertNull(repo.import(exportFile(dir)))
        repo.setMessaged(repo.connections.value[1], now)

        assertEquals(listOf("Hélène" to null, "Bob" to now), connections().connections.value.map { it.firstName to it.messagedAt })
    }

    @Test
    fun `a bad file returns the error and keeps current Connections`() = runTest {
        val repo = connections()
        repo.import(exportFile(dir))

        assertEquals("missing First Name, Last Name, URL", repo.import(exportFile(dir, "Name,Email\nAlice,a@x.com\n"))?.substringAfter("Export: "))
        assertEquals(2, connections().connections.value.size)
    }

    @Test
    fun `an unreadable saved connections file does not block startup and is kept aside`() = runTest {
        File(dir, "connections.csv").writeText("firstName,lastName,url,company,messagedAt\nA,B,u,c,not-a-date\n")

        val repo = connections()

        assertEquals(emptyList(), repo.connections.value)
        assertTrue(repo.loadError!!.startsWith("Could not read connections.csv"))
        assertTrue(dir.listFiles()!!.any { it.name.startsWith("connections.csv.unreadable") })
    }

    @Test
    fun `clearing marks keeps the Connections, and a mark for someone from an older import is ignored`() = runTest {
        val repo = connections()
        repo.import(exportFile(dir))
        val oldBob = repo.connections.value[1]
        repo.setMessaged(repo.connections.value[0], now)

        repo.clearMarkedFlags()
        assertEquals(listOf(null, null), connections().connections.value.map { it.messagedAt })

        repo.import(exportFile(dir, "First Name,Last Name,URL\nAnn,A,u0\nCarla,Diaz,u1\n"))
        repo.setMessaged(oldBob, now) // same id 1, but now Carla
        assertNull(repo.connections.value[1].messagedAt)
    }

    @Test
    fun `Message Templates are listed by name and survive a reload, renamed and edited`() = runTest {
        val repo = templates()
        repo.create("Friends")
        repo.create("clients")
        repo.setText("Friends", Language.FR, "Bonne année {firstName} !")
        repo.setText("clients", Language.EN, "Happy New Year {firstName}")
        repo.rename("clients", "Clients")

        assertEquals(
            listOf(
                MessageTemplate("Clients", mapOf(Language.EN to "Happy New Year {firstName}")),
                MessageTemplate("Friends", mapOf(Language.FR to "Bonne année {firstName} !")),
            ),
            templates().templates.value,
        )
    }

    @Test
    fun `creating and renaming check the name, an empty or deleted Message Template is not saved`() = runTest {
        val repo = templates()
        assertEquals("Name is required", repo.create(""))
        (1..10).forEach { assertNull(repo.create("T$it")) }
        assertEquals("You can have at most 10 Message Templates", repo.create("Eleventh"))
        assertEquals("A Message Template named T3 already exists", repo.rename("T2", "T3"))
        assertNull(repo.rename("T2", "Renamed"))

        repo.setText("T1", Language.EN, "Hi")
        repo.setText("T3", Language.EN, "Hey")
        repo.delete("T3")
        assertEquals(listOf("T1"), templates().templates.value.map { it.name })
    }
}
