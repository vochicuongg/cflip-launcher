package com.cuong.cflip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cuong.cflip.ui.CoverTab
import com.cuong.cflip.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // AssistiveTouch Menu (double-tap on the cover) launches this activity
        // on the cover display, straight into the cover UI at the requested tab.
        val showCover = intent?.getBooleanExtra("cflip_show_cover", false) == true
        val tab = when (intent?.getStringExtra("cflip_cover_tab")) {
            "APPS" -> CoverTab.APPS
            "NOTIFS" -> CoverTab.NOTIFS
            "MEDIA" -> CoverTab.MEDIA
            "QUICK" -> CoverTab.QUICK
            "STYLE" -> CoverTab.STYLE
            else -> CoverTab.HOME
        }
        setContent {
            // MainScreen provides LocalCFlipScheme (from settings.themeMode) and wraps
            // its content in CFlipTheme so Material3 components follow Dark/Light live.
            MainScreen(initialTab = tab, showCoverInitially = showCover)
        }
    }
}
