package com.thealgothrim.dwellplay.core

import com.thealgothrim.dwellplay.core.youtube.CinemaZoom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CinemaZoomTest {
  @Test
  fun `the Curvv's wide panel takes a cinema film to full height`() {
    assertEquals(2.39f * 9f / 16f, CinemaZoom.limit(1920f, 720f), 0.001f)
  }

  @Test
  fun `a cinema film never grows past the sides`() {
    for ((w, h) in listOf(1920f to 720f, 1800f to 720f, 2340f to 1080f, 1600f to 720f)) {
      val filmWidth = h * 16f / 9f * CinemaZoom.limit(w, h)
      assertTrue("$w x $h", filmWidth <= w + 0.5f)
    }
  }

  @Test
  fun `a 16 by 9, portrait or empty screen has nothing to zoom`() {
    for ((w, h) in listOf(1280f to 720f, 800f to 480f, 1080f to 2340f, 0f to 0f)) assertEquals("$w x $h", 1f, CinemaZoom.limit(w, h), 0f)
  }
}
