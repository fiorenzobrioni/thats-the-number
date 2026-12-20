package com.callbackdev.thatsthenumber.core.designsystem.words

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.w3c.dom.Comment
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The notes (PLANNING.md §6.4; Open 8) held together: the map of [Notes], the English, Italian and
 * Spanish files, the same numbers in each, and a source above every English note. A note without its
 * source, or in one language alone, does not ship.
 */
class NotesTest {
    /** A file's notes, by name, each with the comment just above it (null when it has none). */
    private fun notes(folder: String): Map<String, Pair<String, String?>> {
        val file = File("src/main/res/$folder/notes.xml")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val out = LinkedHashMap<String, Pair<String, String?>>()
        var comment: String? = null
        val children = document.documentElement.childNodes
        for (i in 0 until children.length) {
            when (val node = children.item(i)) {
                is Comment -> comment = node.data.trim()

                is Element -> {
                    out[node.getAttribute("name")] = node.textContent to comment
                    comment = null
                }

                else -> if (node.nodeType == Node.TEXT_NODE && node.textContent.isNotBlank()) comment = null
            }
        }
        return out
    }

    private val english = notes("values")

    @Test
    fun `fifty numbers up to 999, each with its note in the map and in the English file`() {
        assertThat(Notes.ALL).hasSize(50)
        assertThat(Notes.ALL.keys.all { it in 1..999 }).isTrue()
        assertThat(english.keys).containsExactlyElementsIn(Notes.ALL.keys.map { "note_$it" })
        assertThat(Notes.noteOf(144)).isEqualTo(Notes.ALL[144])
        assertThat(Notes.noteOf(1729)).isNull()
    }

    @Test
    fun `every note is in the three languages`() {
        for (folder in listOf("values-it", "values-es")) {
            val translated = notes(folder)
            assertWithMessage(folder).that(translated.keys).containsExactlyElementsIn(english.keys).inOrder()
            for ((name, note) in translated) {
                assertWithMessage("$folder $name").that(note.first.trim()).isNotEmpty()
                assertWithMessage(
                    "$folder $name is its own language",
                ).that(note.first).isNotEqualTo(english[name]?.first)
            }
        }
    }

    @Test
    fun `every English note is under its source`() {
        for ((name, note) in english) {
            val source = requireNotNull(note.second) { "$name has no source above it" }
            assertWithMessage("$name's source").that(source).startsWith("Source: ")
            assertWithMessage("$name's source names where to check it")
                .that(source.contains("https://") || source.contains("Checked by computation")).isTrue()
        }
    }
}
