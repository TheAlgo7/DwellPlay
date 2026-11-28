package com.thealgothrim.dwellplay

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.thealgothrim.dwellplay.car.CarScreens
import com.thealgothrim.dwellplay.car.Device
import com.thealgothrim.dwellplay.sources.VideoFrameFetcher
import com.thealgothrim.dwellplay.sources.VideoFrameKeyer
import com.thealgothrim.dwellplay.ui.theme.Themes

class DwellPlayApp : Application(), SingletonImageLoader.Factory {
  override fun onCreate() {
    super.onCreate()
    AppGraph.init(this)
    Themes.load(AppGraph.settings)
    Device.init(this)
    CarScreens.watch(this)
    AppGraph.library.refreshAll()
    // The home screen icon follows the theme once no DwellPlay window shows (phone or car).
    ProcessLifecycleOwner.get().lifecycle.addObserver(
        object : DefaultLifecycleObserver {
          override fun onStop(owner: LifecycleOwner) = Themes.syncLauncherIcon(this@DwellPlayApp, playing = AppGraph.hub.ui.value.playing)
        }
    )
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_UI_HIDDEN) AppGraph.store.flush()
  }

  /** Coil with the app's HTTP client (web artwork) plus stills drawn from local videos. */
  override fun newImageLoader(context: PlatformContext): ImageLoader =
      ImageLoader.Builder(context)
          .components {
            add(OkHttpNetworkFetcherFactory(callFactory = { AppGraph.http }))
            add(VideoFrameFetcher.Factory(this@DwellPlayApp))
            add(VideoFrameKeyer())
          }
          .crossfade(true)
          .build()
}
