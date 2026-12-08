package ua.edu.battleship

import android.app.Application
import timber.log.Timber
import ua.edu.battleship.logging.LineNumberDebugTree
import ua.edu.battleship.logging.ReleaseTree

class BattleshipApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(if (BuildConfig.DEBUG) LineNumberDebugTree() else ReleaseTree())
        Timber.i("Application started, version %s", BuildConfig.VERSION_NAME)
    }
}
