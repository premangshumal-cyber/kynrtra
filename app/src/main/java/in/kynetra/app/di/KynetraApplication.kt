package `in`.kynetra.app.di

import android.app.Application
import `in`.kynetra.app.data.local.prefs.SecurePrefs
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KynetraApplication : Application() {

    lateinit var securePrefs: SecurePrefs

    override fun onCreate() {
        super.onCreate()
        securePrefs = SecurePrefs(this)
    }
}
