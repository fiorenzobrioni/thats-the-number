package com.callbackdev.thatsthenumber.core.domain.backup

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

/**
 * The backup file's frame (PLANNING.md §4.15, §4.12): a copy read back as it was written, and every
 * file that is no copy of this app, a newer one or a damaged one told apart. Whether a copy's games
 * can be a phone's is the data's (`BackupRepository.fits`, Phase 2's step 2).
 */
class BackupCodecTest {
    private val backup = Backup(
        exportedAtMillis = 1_800_000_000_000,
        zone = "Europe/Rome",
        app = "0.20.0",
        settings = BackupSettings(
            theme = "dark",
            palette = "vivid",
            font = "google_sans",
            levels = mapOf("target" to "advanced", "riddle" to "base"),
        ),
        games = listOf(
            BackupGame(
                kind = "target",
                mode = "daily",
                level = 1,
                dailyDate = "2026-12-18",
                numbers = listOf(3, 6, 7, 7),
                number = 55,
                helps = 1,
                status = "won",
                startedAtMillis = 1_797_000_000_000,
                startedOn = "2026-12-18",
                finishedAtMillis = 1_797_000_090_000,
                steps = listOf(BackupStep(2, "*", 3), BackupStep(1, "+", 2)),
            ),
            BackupGame(
                kind = "riddle",
                mode = "free",
                level = 1,
                number = 84,
                clues = listOf("above:60", "not_multiple:5"),
                status = "lost",
                startedAtMillis = 1_797_100_000_000,
                startedOn = "2026-12-19",
                finishedAtMillis = 1_797_100_050_000,
                left = true,
                attempts = listOf(50),
            ),
            BackupGame(
                kind = "riddle",
                mode = "daily",
                level = 1,
                dailyDate = "2026-12-18",
                number = 50,
                clues = listOf("even", "above:40"),
                status = "playing",
                startedAtMillis = 1_797_200_000_000,
                startedOn = "2026-12-20",
                practice = 1,
                attempts = listOf(20, 70),
            ),
        ),
        milestones = listOf(BackupMilestone("both_in_a_day", 1_797_000_100_000)),
    )

    @Test
    fun `a copy reads back as it was written`() {
        val text = BackupCodec.encode(backup)
        assertThat(BackupCodec.decode(text)).isEqualTo(BackupRead.Ok(backup))
        assertThat(text).contains("\"format\": \"thatsthenumber-backup\"")
        assertThat(text).contains("\"version\": 1")
        // An empty phone's copy too.
        val empty = Backup(exportedAtMillis = 0, zone = "UTC", app = "0.20.0")
        assertThat(BackupCodec.decode(BackupCodec.encode(empty))).isEqualTo(BackupRead.Ok(empty))
    }

    @Test
    fun `a byte-order mark and a field this version does not know are passed over`() {
        val text = BackupCodec.encode(backup).replaceFirst("{", "{\n  \"later\": [1, 2],")
        assertThat(BackupCodec.decode("\uFEFF" + text)).isEqualTo(BackupRead.Ok(backup))
    }

    @Test
    fun `a copy with fields missing reads them as their defaults`() {
        val text = """{"format": "thatsthenumber-backup", "version": 1,""" +
            """ "exportedAtMillis": 5, "zone": "UTC", "app": "a"}"""
        assertThat(
            BackupCodec.decode(text),
        ).isEqualTo(BackupRead.Ok(Backup(exportedAtMillis = 5, zone = "UTC", app = "a")))
    }

    @Test
    fun `the feel travels in a copy, and a copy of 0_20_0 without it reads as nothing chosen`() {
        val felt = backup.copy(settings = backup.settings.copy(sound = false, haptics = true, motion = "less"))
        val text = BackupCodec.encode(felt)
        assertThat(text).contains("\"motion\": \"less\"")
        assertThat(BackupCodec.decode(text)).isEqualTo(BackupRead.Ok(felt))
        val older = """{"format": "thatsthenumber-backup", "version": 1, "exportedAtMillis": 5, "zone": "UTC",""" +
            """ "app": "0.20.0", "settings": {"theme": "dark", "levels": {}}}"""
        val read = (BackupCodec.decode(older) as BackupRead.Ok).backup.settings
        assertThat(read.theme).isEqualTo("dark")
        assertThat(read.sound).isNull()
        assertThat(read.haptics).isNull()
        assertThat(read.motion).isNull()
    }

    @Test
    fun `a guided game travels as any game, by its mode's name`() {
        val guided = BackupGame(
            kind = "target",
            mode = "guided",
            level = 1,
            numbers = listOf(2, 3, 7, 8),
            number = 13,
            status = "playing",
            startedAtMillis = 1_797_300_000_000,
            startedOn = "2026-12-20",
            steps = listOf(BackupStep(0, "+", 1)),
        )
        val copy = backup.copy(games = backup.games + guided)
        assertThat(BackupCodec.decode(BackupCodec.encode(copy))).isEqualTo(BackupRead.Ok(copy))
    }

    @Test
    fun `Slide's games travel beside the others, a seed whole, and a copy without them has none`() {
        val slide = listOf(
            BackupSlide(
                mode = "classic",
                seed = Long.MIN_VALUE + 1,
                pushes = "ldru",
                status = "ended",
                score = 12,
                top = 8,
                startedAtMillis = 1_797_400_000_000,
                startedOn = "2026-12-21",
                finishedAtMillis = 1_797_400_050_000,
            ),
            BackupSlide(
                mode = "quotients",
                level = 1,
                dailyDate = "2026-12-21",
                puzzle = 7,
                board = List(14) { 0 } + listOf(6, 6),
                fewest = 1,
                way = "l",
                status = "playing",
                score = 0,
                top = 6,
                startedAtMillis = 1_797_400_000_000,
                startedOn = "2026-12-21",
            ),
        )
        val copy = backup.copy(slide = slide)
        val text = BackupCodec.encode(copy)
        assertThat(BackupCodec.decode(text)).isEqualTo(BackupRead.Ok(copy))
        assertThat(text).contains("\"version\": 1")
        val older = text.replace("\"slide\"", "\"later\"")
        assertThat(BackupCodec.decode(older)).isEqualTo(BackupRead.Ok(backup))
        // A date that is none is a copy damaged, in Slide's games as in the others.
        for (broken in listOf(slide[0].copy(startedOn = "yesterday"), slide[1].copy(dailyDate = "2026-02-30"))) {
            assertThat(BackupCodec.decode(BackupCodec.encode(copy.copy(slide = listOf(broken)))))
                .isEqualTo(BackupRead.Damaged)
        }
    }

    @Test
    fun `the Lattice's games and its notes travel beside the others, and a copy without them has none`() {
        val lattice = listOf(
            BackupLattice(
                number = 8,
                level = 2,
                place = 9,
                grid = "3021021321301302",
                given = listOf(10, 11, 13, 14),
                moves = "p003n012c010",
                helps = 1,
                status = "playing",
                startedAtMillis = 1_797_500_000_000,
                startedOn = "2026-12-22",
                playedAtMillis = 1_797_500_050_000,
            ),
            BackupLattice(
                number = 12,
                level = 1,
                place = 0,
                grid = "035241301524452310214053543102120435",
                status = "playing",
                startedAtMillis = 1_797_500_000_000,
                startedOn = "2026-12-22",
            ),
        )
        val copy = backup.copy(settings = backup.settings.copy(latticeNotes = "app"), lattice = lattice)
        val text = BackupCodec.encode(copy)
        assertThat(BackupCodec.decode(text)).isEqualTo(BackupRead.Ok(copy))
        assertThat(text).contains("\"version\": 1")
        assertThat(text).contains("\"latticeNotes\": \"app\"")
        val older = text.replace("\"lattice\"", "\"later\"").replace("\"latticeNotes\"", "\"laterNotes\"")
        assertThat(BackupCodec.decode(older)).isEqualTo(BackupRead.Ok(backup))
        val broken = copy.copy(lattice = listOf(lattice[0].copy(startedOn = "2026-02-30")))
        assertThat(BackupCodec.decode(BackupCodec.encode(broken))).isEqualTo(BackupRead.Damaged)
    }

    @Test
    fun `a file that is not JSON, or JSON of another app, is no copy`() {
        assertThat(BackupCodec.decode("")).isEqualTo(BackupRead.NotABackup)
        assertThat(BackupCodec.decode("A shopping list: milk, bread.")).isEqualTo(BackupRead.NotABackup)
        assertThat(
            BackupCodec.decode("""{"format": "thatstheword-backup", "version": 2}"""),
        ).isEqualTo(BackupRead.NotABackup)
        assertThat(BackupCodec.decode("""[1, 2, 3]""")).isEqualTo(BackupRead.NotABackup)
        assertThat(BackupCodec.decode("""{"version": 1}""")).isEqualTo(BackupRead.NotABackup)
    }

    @Test
    fun `a copy of a newer version is too new`() {
        val text = BackupCodec.encode(backup).replace("\"version\": 1", "\"version\": 4")
        assertThat(BackupCodec.decode(text)).isEqualTo(BackupRead.TooNew(4))
    }

    @Test
    fun `a version 0 or missing, a file cut, a field of the wrong shape, a date that is none - damaged`() {
        val text = BackupCodec.encode(backup)
        assertThat(BackupCodec.decode(text.replace("\"version\": 1", "\"version\": 0"))).isEqualTo(BackupRead.Damaged)
        assertThat(BackupCodec.decode(text.replace("\"version\": 1,", ""))).isEqualTo(BackupRead.Damaged)
        assertThat(
            BackupCodec.decode(text.replace("\"version\": 1", "\"version\": \"1\"")),
        ).isEqualTo(BackupRead.Damaged)
        assertThat(BackupCodec.decode(text.take(text.length / 2))).isEqualTo(BackupRead.Damaged)
        assertThat(
            BackupCodec.decode(text.replace("\"number\": 55", "\"number\": \"fifty-five\"")),
        ).isEqualTo(BackupRead.Damaged)
        assertThat(BackupCodec.decode(text.replace("\"kind\": \"target\",", ""))).isEqualTo(BackupRead.Damaged)
        assertThat(BackupCodec.decode(text.replace("\"2026-12-19\"", "\"2026-13-19\""))).isEqualTo(BackupRead.Damaged)
        assertThat(
            BackupCodec.decode(text.replace("\"Europe/Rome\"", "\"Mars/Olympus\"")),
        ).isEqualTo(BackupRead.Damaged)
    }

    @Test
    fun `the file's name is the day it is saved on`() {
        assertThat(BackupCodec.fileName(LocalDate.of(2027, 1, 14))).isEqualTo("thatsthenumber-backup-2027-01-14.json")
    }
}
