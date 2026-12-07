package com.eeema.android.savings

import android.app.Application
import com.eeema.android.add.di.addModule
import com.eeema.android.data.di.dataModule
import com.eeema.android.domain.di.domainModule
import com.eeema.android.home.di.homeModule
import com.eeema.android.login.di.loginModule
import com.eeema.android.savings.di.appModule
import com.eeema.android.settings.di.settingsModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.logger.Level

class SavingsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        GlobalContext.startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@SavingsApplication)
            modules(
                appModule +
                        addModule +
                    homeModule +
                    loginModule +
                    settingsModule +
                    domainModule +
                    dataModule,
            )
        }
    }
}
