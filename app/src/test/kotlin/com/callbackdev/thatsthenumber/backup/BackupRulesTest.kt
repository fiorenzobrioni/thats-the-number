package com.callbackdev.thatsthenumber.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.R
import com.callbackdev.thatsthenumber.core.data.SETTINGS_FILE
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.widget.WidgetLookStore
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

/**
 * The backup is an allowlist: what Android carries to the cloud and to a new phone is the database
 * and the settings file by the names the code gives them, and nothing else. A file renamed in the
 * code, or a third one, fails here before it is left behind or carried by accident.
 */
@RunWith(AndroidJUnit4::class)
class BackupRulesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** Each section of the rules with its lines, each as `include domain:path`; an exclusion would show as one. */
    private fun rules(): Map<String, List<String>> {
        val sections = mutableMapOf<String, MutableList<String>>()
        val parser = context.resources.getXml(R.xml.data_extraction_rules)
        var section: String? = null
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            when (val tag = parser.name) {
                "data-extraction-rules" -> Unit

                "cloud-backup", "device-transfer" -> section = tag.also { sections[it] = mutableListOf() }

                else -> sections.getValue(checkNotNull(section)) +=
                    "$tag ${parser.getAttributeValue(null, "domain")}:${parser.getAttributeValue(null, "path")}"
            }
        }
        return sections
    }

    @Test
    fun `the cloud and a new phone are given the database and the settings, and nothing else`() {
        val carried = listOf(
            "include database:${ThatsTheNumberDatabase.NAME}",
            // The write-ahead log: rows not yet moved into the database's own file.
            "include database:${ThatsTheNumberDatabase.NAME}-wal",
            "include file:datastore/$SETTINGS_FILE.preferences_pb",
        )
        assertThat(rules().keys).containsExactly("cloud-backup", "device-transfer")
        assertThat(rules().getValue("cloud-backup")).containsExactlyElementsIn(carried)
        assertThat(rules().getValue("device-transfer")).containsExactlyElementsIn(carried)
    }

    @Test
    fun `the home-screen cards' looks are never carried`() {
        // A restore renews the cards' ids: a look kept under an old id would dress nothing, or the
        // wrong card (PLANNING.md §5, the `widgets` file).
        val named = rules().values.flatten()
        assertThat(named.filter { WidgetLookStore.FILE_NAME in it }).isEmpty()
        assertThat(WidgetLookStore.FILE_NAME).isNotEqualTo(SETTINGS_FILE)
    }

    @Test
    fun `the names are the ones the first release wrote`() {
        assertThat(ThatsTheNumberDatabase.NAME).isEqualTo("thatsthenumber.db")
        assertThat(SETTINGS_FILE).isEqualTo("settings")
    }
}
