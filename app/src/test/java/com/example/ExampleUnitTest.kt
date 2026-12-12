package com.example

import com.example.i18n.AppLanguage
import com.example.i18n.stringsForLanguage
import com.example.util.formatDurationMs
import com.example.util.formatFreqHz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun all_24_languages_have_translations() {
    assertEquals(24, AppLanguage.entries.size)
    AppLanguage.entries.forEach { lang ->
      val s = stringsForLanguage(lang)
      assertTrue(s.resolvedNavVideos.isNotBlank())
      assertTrue(s.resolvedNavSongs.isNotBlank())
      assertTrue(s.navPlaylists.isNotBlank())
      assertTrue(s.navEqualizer.isNotBlank())
      assertTrue(s.navSettings.isNotBlank())
      assertTrue(s.nowPlaying.isNotBlank())
    }
  }

  @Test
  fun formatting_helpers_are_accurate() {
    assertEquals("00:00", formatDurationMs(0L))
    assertEquals("01:05", formatDurationMs(65_000L))
    assertEquals("1:02:03", formatDurationMs(3_723_000L))
    assertEquals("60Hz", formatFreqHz(60))
    assertEquals("1k", formatFreqHz(1000))
    assertEquals("3.6k", formatFreqHz(3600))
  }
}
