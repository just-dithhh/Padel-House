package com.example.padelapp

import android.app.Application
import com.example.padelapp.api.RetrofitClient
import com.midtrans.sdk.uikit.api.model.CustomColorTheme
import com.midtrans.sdk.uikit.external.UiKitApi

class MidtransConfig : Application() {

    override fun onCreate() {
        super.onCreate()

        UiKitApi.Builder()
            .withContext(this)
            .withMerchantClientKey("Mid-client-U-bQ9ksu5Tth3b2p") // Client Key Sandbox Anda
            .withMerchantUrl(RetrofitClient.BASE_URL)
            .withColorTheme(
                CustomColorTheme(
                    "#062B22",
                    "#062B22",
                    "#062B22"
                )
            )
            .enableLog(true)
            .build()
    }
}
