@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.linkedinnewyearhelper.view

import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.FileConnectionDataSource
import com.example.linkedinnewyearhelper.data.FileTemplateDataSource
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.exportFile
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.viewmodel.COUNTDOWN_MILLIS
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.HelperViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.Notice
import com.example.linkedinnewyearhelper.view.viewmodel.ResetDialog
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

/** ViewModels on real file repositories in a temp folder; a new repository on the same folder is a reload. */
class ViewModelsTest {
    private val dir: File = Files.createTempDirectory("lnyh").toFile()
    private val now = Instant.parse("2027-01-01T10:00:00Z")

    private fun TestScope.unconfined() = UnconfinedTestDispatcher(testScheduler)
    private fun TestScope.vmScope() = CoroutineScope(backgroundScope.coroutineContext + unconfined())
    private fun TestScope.connections() = ConnectionRepository(FileConnectionDataSource(dir, unconfined()))
    private fun TestScope.templates() = TemplateRepository(FileTemplateDataSource(dir, unconfined()))
    private fun TestScope.marks() = connections().connections.value.map { it.messagedAt }

    private class Ready(val connections: ConnectionRepository, val vm: ConnectionsViewModel, val copied: List<String>) {
        fun person(i: Int) = connections.connections.value[i]
        fun copyEn(i: Int) = vm.copyMessage(person(i), "Clients", Language.EN)
        /** Running countdowns of the shown lines: Connection id to when it started. */
        fun countdowns() = vm.uiState.value.shown.mapNotNull { r -> r.countdownStarted?.let { r.connection.id to it } }.toMap()
    }

    /** Imported, with a "Clients" template whose EN version works for everyone. */
    private suspend fun TestScope.ready(text: String = "Happy New Year {firstName}"): Ready {
        val connections = connections().apply { import(exportFile(dir)) }
        val templates = templates().apply { create("Clients"); setText("Clients", Language.EN, text) }
        val vm = ConnectionsViewModel(connections, templates, vmScope(), clock = { now })
        val copied = mutableListOf<String>()
        backgroundScope.launch(unconfined()) { vm.copiedMessage.toList(copied) }
        return Ready(connections, vm, copied)
    }

    @Test
    fun `copying fills the Language Version for that Connection and puts it on the clipboard`() = runTest {
        val r = ready("Happy New Year {firstName} {lastName} at {company}!")

        r.copyEn(0)

        assertEquals(listOf("Happy New Year Hélène Martin at Acme, Inc!"), r.copied)
    }

    @Test
    fun `a blocked copy copies nothing and starts no countdown`() = runTest {
        val r = ready("Hi {firstName} from {company}")

        assertEquals(mapOf(("Clients" to Language.EN) to "Missing company", ("Clients" to Language.FR) to "No FR version"),
            r.vm.uiState.value.shown.single { it.connection.id == r.person(1).id }.copyBlockedReasons)
        r.copyEn(1)

        assertTrue(r.copied.isEmpty())
        assertTrue(r.countdowns().isEmpty())
    }

    @Test
    fun `a copied Pending Connection becomes Messaged when the countdown ends, and stays so after a reload`() = runTest {
        val r = ready()
        r.copyEn(0)

        advanceTimeBy((COUNTDOWN_MILLIS - 1).milliseconds)
        assertEquals(setOf(0), r.countdowns().keys)
        assertNull(r.person(0).messagedAt)

        advanceTimeBy(2.milliseconds)
        assertTrue(r.countdowns().isEmpty())
        assertEquals(listOf(now, null), marks())
    }

    @Test
    fun `cancel stops the countdown, validate now marks at once, and each Connection counts down on its own`() = runTest {
        val r = ready()
        r.copyEn(0)
        r.copyEn(1)

        r.vm.cancelCountdown(r.person(0))
        r.vm.markMessaged(r.person(1))
        advanceTimeBy((COUNTDOWN_MILLIS + 1).milliseconds)

        assertEquals(listOf(null, now), marks())
        assertEquals("Happy New Year Bob", r.copied.last())
    }

    @Test
    fun `quitting during the countdown does not mark the Connection`() = runTest {
        ready().copyEn(0)
        // no time passes: the app closes, a new repository loads the folder
        assertEquals(listOf(null, null), marks())
    }

    @Test
    fun `copying an already Messaged Connection copies without a countdown, and unticking makes it Pending`() = runTest {
        val r = ready()
        r.vm.markMessaged(r.person(0))

        r.copyEn(0)
        assertEquals(listOf("Happy New Year Hélène"), r.copied)
        assertTrue(r.countdowns().isEmpty())

        r.vm.markPending(r.person(0))
        assertEquals(listOf(null, null), marks())
    }

    @Test
    fun `the Connections tab shows Pending or Messaged with their counts`() = runTest {
        val r = ready()
        r.vm.markMessaged(r.person(0))

        assertEquals(listOf("Bob"), r.vm.uiState.value.shown.map { it.connection.firstName })
        r.vm.show(ConnectionsView.Messaged)
        val state = r.vm.uiState.value
        assertEquals(listOf("Hélène"), state.shown.map { it.connection.firstName })
        assertEquals(1 to 1, state.pendingCount to state.messagedCount)
        assertEquals(1 to 1, state.sentLastDay to state.sentLastWeek)
    }

    @Test
    fun `Reset clears every Messaged mark, keeps Message Templates and stops running countdowns`() = runTest {
        val r = ready()
        val helper = HelperViewModel(r.connections, vmScope())
        r.vm.markMessaged(r.person(1))
        r.copyEn(0)

        helper.clearMarks()
        advanceTimeBy((COUNTDOWN_MILLIS + 1).milliseconds)

        assertEquals(listOf(null, null), marks())
        assertTrue(r.countdowns().isEmpty())
        assertEquals(listOf("Clients"), templates().templates.value.map { it.name })
        assertEquals(Notice("All Connections are Pending again", isError = false), helper.uiState.value.notice)
    }

    @Test
    fun `Reset with a new export replaces all Connections, and an invalid one changes nothing and shows why`() = runTest {
        val r = ready()
        val helper = HelperViewModel(r.connections, vmScope())
        r.vm.markMessaged(r.person(0))

        helper.import(exportFile(dir, "not,an,export\n"))
        assertTrue(helper.uiState.value.notice!!.isError)
        assertEquals(listOf(now, null), marks())

        helper.import(exportFile(dir, "First Name,Last Name,URL\nCarla,Diaz,https://www.linkedin.com/in/carla\n"))
        assertEquals(listOf("Carla" to null), connections().connections.value.map { it.firstName to it.messagedAt })
        assertTrue(helper.uiState.value.notice!!.text.startsWith("Imported 1 Connections from"))
    }

    @Test
    fun `a dropped file is imported the first time, later it asks before replacing`() = runTest {
        val helper = HelperViewModel(connections(), vmScope())

        helper.receive(exportFile(dir))
        assertEquals(2, helper.uiState.value.connectionCount)
        assertNull(helper.uiState.value.resetDialog)

        val second = exportFile(dir)
        helper.receive(second)
        assertEquals(ResetDialog.DroppedFile(second), helper.uiState.value.resetDialog)
    }

    @Test
    fun `an unreadable saved connections file shows as an error notice`() = runTest {
        File(dir, "connections.csv").writeText("firstName,lastName,url,company,messagedAt\nA,B,u,c,not-a-date\n")

        val notice = HelperViewModel(connections(), vmScope()).uiState.value.notice

        assertIs<Notice>(notice)
        assertTrue(notice.isError && notice.text.startsWith("Could not read connections.csv"))
    }

    @Test
    fun `the Templates tab adds, renames on commit, previews, and selects the first one left after a delete`() = runTest {
        val connections = connections().apply { import(exportFile(dir)) }
        val templates = templates()
        val vm = TemplatesViewModel(templates, connections, vmScope())

        vm.add()
        vm.add()
        assertEquals("New template 2", vm.uiState.value.selected?.name)

        vm.editName("new template") // clashes with "New template", ignoring case
        assertEquals("A Message Template named new template already exists", vm.uiState.value.nameError)
        vm.editName("Clients")
        vm.commitName()
        vm.setText("Hi {firstName} {fristName}")
        val state = vm.uiState.value
        assertEquals("Clients", state.selected?.name)
        assertEquals("Hi Hélène {fristName}", state.preview?.second)
        assertEquals(setOf("{fristName}"), state.unknownPlaceholders)

        vm.askDelete()
        vm.delete()
        assertEquals("New template", vm.uiState.value.selected?.name)
        assertEquals(listOf("New template"), templates.templates.value.map { it.name })
    }
}
