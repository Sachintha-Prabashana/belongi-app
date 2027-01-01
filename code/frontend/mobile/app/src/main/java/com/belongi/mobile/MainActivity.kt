package com.belongi.mobile

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.belongi.mobile.navigation.AppNavHost
import com.belongi.mobile.ui.layout.ProvideAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestDebugLocalNetworkAccessIfNeeded()
        enableEdgeToEdge()
        setContent {
            BelongiTheme {
                ProvideAppWindowSize {
                    AppNavHost()
                }
            }
        }
    }

    private fun requestDebugLocalNetworkAccessIfNeeded() {
        if (BuildConfig.DEBUG && Build.VERSION.SDK_INT >= 37) {
            if (checkSelfPermission(PERMISSION_ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(PERMISSION_ACCESS_LOCAL_NETWORK), REQUEST_CODE_LOCAL_NETWORK)
            }
        }
    }

    private companion object {
        const val PERMISSION_ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"
        const val REQUEST_CODE_LOCAL_NETWORK = 1001
    }
}
