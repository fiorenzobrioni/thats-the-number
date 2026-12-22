package com.callbackdev.thatsthenumber.core.domain.backup

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId

/** What a file read as a copy turned out to be (PLANNING.md §4.15). */
sealed interface BackupRead {
    data class Ok(val backup: Backup) : BackupRead

    /** Not a copy of this app: not JSON, or JSON of something else. */
    data object NotABackup : BackupRead

    /** A copy from a newer version of the app, which this one cannot read. */
    data class TooNew(val version: Int) : BackupRead

    /** A copy of this app that cannot be read whole: cut, changed by hand, or with a version below 1. */
    data object Damaged : BackupRead
}

/**
 * The backup file's frame (PLANNING.md §4.15), the twin's: JSON, `format` `thatsthenumber-backup`,
 * `version` 1, read whole before anything is replaced. A version is raised only for a change an
 * older reader would misread, never for a field added: an older copy reads its missing fields as
 * their defaults, and a field this version does not know is passed over.
 */
object BackupCodec {
    const val FORMAT: String = "thatsthenumber-backup"
    const val VERSION: Int = 1

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        prettyPrint = true
        prettyPrintIndent = "  "
    }

    /** The file's name, by the date it is saved on: `thatsthenumber-backup-2027-01-14.json`. */
    fun fileName(date: LocalDate): String = "$FORMAT-$date.json"

    fun encode(backup: Backup): String = json.encodeToString(Backup.serializer(), backup)

    /**
     * What [text] is: a copy whose frame and dates read, or why not. A text that is no JSON is
     * damaged when it names the format (a copy cut in the middle), and no copy otherwise.
     */
    fun decode(text: String): BackupRead {
        val body = text.removePrefix("\uFEFF")
        val element = try {
            json.parseToJsonElement(body)
        } catch (_: SerializationException) {
            return if (FORMAT in body) BackupRead.Damaged else BackupRead.NotABackup
        }
        val frame = element as? JsonObject ?: return BackupRead.NotABackup
        if ((frame["format"] as? JsonPrimitive)?.takeIf { it.isString }?.content != FORMAT) {
            return BackupRead.NotABackup
        }
        val version = (frame["version"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
            ?: return BackupRead.Damaged
        if (version > VERSION) return BackupRead.TooNew(version)
        if (version < 1) return BackupRead.Damaged
        val backup = try {
            json.decodeFromJsonElement<Backup>(frame)
        } catch (_: SerializationException) {
            return BackupRead.Damaged
        } catch (_: IllegalArgumentException) {
            return BackupRead.Damaged
        }
        return if (datesRead(backup)) BackupRead.Ok(backup) else BackupRead.Damaged
    }

    /** Whether every date and the zone of [backup] read as what they say. */
    private fun datesRead(backup: Backup): Boolean = try {
        ZoneId.of(backup.zone)
        backup.games.forEach { game ->
            LocalDate.parse(game.startedOn)
            game.dailyDate?.let(LocalDate::parse)
        }
        backup.slide.forEach { game ->
            LocalDate.parse(game.startedOn)
            game.dailyDate?.let(LocalDate::parse)
        }
        backup.lattice.forEach { game -> LocalDate.parse(game.startedOn) }
        true
    } catch (_: DateTimeException) {
        false
    }
}
