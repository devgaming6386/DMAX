package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.i18n.AppLanguage
import com.example.i18n.stringsForLanguage
import com.example.util.formatDurationMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DevaMax", appName)
  }

  @Test
  fun `all 24 languages provide non-empty localized labels`() {
    assertEquals(24, AppLanguage.entries.size)
    AppLanguage.entries.forEach { lang ->
      val s = stringsForLanguage(lang)
      assertTrue(s.resolvedNavVideos.isNotBlank())
      assertTrue(s.resolvedNavSongs.isNotBlank())
      assertTrue(s.navPlaylists.isNotBlank())
      assertTrue(s.navEqualizer.isNotBlank())
      assertTrue(s.navSettings.isNotBlank())
    }
  }

  @Test
  fun `duration formatting renders mm_ss and hh_mm_ss`() {
    assertEquals("00:00", formatDurationMs(0L))
    assertEquals("01:05", formatDurationMs(65_000L))
    assertEquals("1:02:03", formatDurationMs(3_723_000L))
  }

  @Test
  fun `media type strictly separates video and song flags`() {
    assertTrue(com.example.data.model.MediaType.VIDEO.isVideo)
    assertTrue(com.example.data.model.MediaType.STREAM_VIDEO.isVideo)
    assertTrue(!com.example.data.model.MediaType.AUDIO.isVideo)
    assertTrue(!com.example.data.model.MediaType.STREAM_AUDIO.isVideo)
  }
}
