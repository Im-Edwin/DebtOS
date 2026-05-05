package com.debtos.family

import android.app.Application
import com.debtos.family.data.DebtRepository
import com.debtos.family.data.TokenStore

class DebtOsApplication : Application() {

    lateinit var tokenStore: TokenStore
        private set

    lateinit var repository: DebtRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(applicationContext)
        repository = DebtRepository(
            apiBaseUrl = BuildConfig.API_BASE_URL,
            enableHttpLogs = BuildConfig.DEBUG
        )
    }
}

fun Application.asDebtOsApp(): DebtOsApplication = this as DebtOsApplication
