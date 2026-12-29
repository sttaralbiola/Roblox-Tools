package com.example

import android.app.Application
import com.example.data.local.RbxForgeDatabase
import com.example.data.network.RobloxApiClient
import com.example.data.security.SecureCookieVault

class RbxForgeApp : Application() {
  lateinit var database: RbxForgeDatabase
    private set
  lateinit var cookieVault: SecureCookieVault
    private set
  lateinit var apiClient: RobloxApiClient
    private set

  override fun onCreate() {
    super.onCreate()
    database = RbxForgeDatabase.getInstance(this)
    cookieVault = SecureCookieVault(this)
    apiClient = RobloxApiClient()
  }
}
