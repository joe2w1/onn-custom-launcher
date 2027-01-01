package com.joe2w1.onnlauncher

import android.app.Application

class LauncherApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
