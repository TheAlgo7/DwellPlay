package com.thealgothrim.dwellplay.core.youtube

/**
 * How far a YouTube video can grow when its black bars go off the top and bottom of the screen.
 *
 * YouTube's player is always 16:9, so a cinema-wide film comes with bars inside its own picture. On a
 * screen wider than 16:9 those bars, plus the empty sides, leave the film in a box in the middle.
 */
object CinemaZoom {
  private const val PLAYER = 16f / 9f
  private const val CINEMA = 2.39f
  private const val WORTH_IT = 1.05f

  /** 1 when there is nothing to gain. A 2.39:1 film never loses any of its own picture at this size. */
  fun limit(width: Float, height: Float): Float {
    if (width <= 0f || height <= 0f) return 1f
    val zoom = minOf(width / height, CINEMA) / PLAYER
    return if (zoom >= WORTH_IT) zoom else 1f
  }
}
