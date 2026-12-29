package com.muqime.app.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class OfflineAudioStorageTest {

    @Test
    fun manifestParsesAllAppAudioWithoutDuplicates() {
        val lessonsFile = listOf(
            File("src/main/assets/content/salah/lessons.json"),
            File("app/src/main/assets/content/salah/lessons.json"),
        ).first { it.exists() }

        val items = UnifiedAudioManifest.parseFromJson(lessonsFile.readText())
        assertEquals(86, items.size)

        val bundled = items.filter { it.storageKind == AudioStorageKind.BUNDLED_ASSET }
        val remote = items.filter { it.storageKind == AudioStorageKind.REMOTE_CACHEABLE }
        assertEquals(30, bundled.size)
        assertEquals(56, remote.size)

        assertTrue(remote.all { it.expectedSizeBytes > 1024L && OfflineAudioStorage.isAllowedRemoteUrl(it.remoteUrl) })
        assertEquals(86, items.map { it.id }.toSet().size)
    }

    @Test
    fun offlineDirectoryCreatesNomediaMigratesLegacyAndReclaimsOnDelete() {
        val tempRoot = Files.createTempDirectory("muqime_offline_audio_test").toFile()
        try {
            // Create a valid legacy cached MP3 before OfflineAudioStorage touches filesDir.
            val legacyDir = File(tempRoot, OfflineAudioStorage.LEGACY_QURAN_DIR).apply { mkdirs() }
            val legacyFile = File(legacyDir, "husary_1.mp3")
            legacyFile.writeBytes(ByteArray(2048) { 0x42 })
            val staleTemp = File(legacyDir, "husary_2.mp3.tmp")
            staleTemp.writeBytes(ByteArray(512) { 0x01 })

            val resolved = OfflineAudioStorage.resolveLocalSurahFile(tempRoot, 1)
            assertNotNull("Legacy valid MP3 should migrate automatically", resolved)
            assertEquals(2048L, resolved!!.length())
            assertFalse("Legacy file should be moved cleanly", legacyFile.exists())
            assertFalse("Stale legacy .tmp should be cleaned", staleTemp.exists())

            // Verify .nomedia exists in both root and surah dirs
            assertTrue(File(File(tempRoot, OfflineAudioStorage.ROOT_DIR_NAME), OfflineAudioStorage.NOMEDIA_FILE).exists())
            assertTrue(
                File(
                    File(File(tempRoot, OfflineAudioStorage.ROOT_DIR_NAME), OfflineAudioStorage.SURAH_SUBDIR),
                    OfflineAudioStorage.NOMEDIA_FILE,
                ).exists(),
            )

            // Add a partial .part file and verify used bytes + cleanup
            val partFile = File(resolved.parentFile, "husary_2.mp3.part")
            partFile.writeBytes(ByteArray(1500) { 0x33 })
            assertEquals(3548L, OfflineAudioStorage.downloadedBytesUsed(tempRoot))

            val freed = OfflineAudioStorage.clearDownloadedAudio(tempRoot)
            assertEquals(3548L, freed)
            assertNull(OfflineAudioStorage.resolveLocalSurahFile(tempRoot, 1))
            assertFalse(partFile.exists())
            assertTrue(
                ".nomedia must remain after deleting downloaded audio",
                File(File(tempRoot, OfflineAudioStorage.ROOT_DIR_NAME), OfflineAudioStorage.NOMEDIA_FILE).exists(),
            )
            assertTrue(
                ".nomedia in surah/ must remain after deleting downloaded audio",
                File(
                    File(File(tempRoot, OfflineAudioStorage.ROOT_DIR_NAME), OfflineAudioStorage.SURAH_SUBDIR),
                    OfflineAudioStorage.NOMEDIA_FILE,
                ).exists(),
            )
        } finally {
            tempRoot.deleteRecursively()
        }
    }
}
