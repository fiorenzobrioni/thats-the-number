package com.callbackdev.thatsthenumber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.shell.ThatsTheNumberRoot
import dagger.hilt.android.AndroidEntryPoint

/**
 * The one activity, edge to edge, in the default dress and the phone's light or dark. The
 * player's own appearance (theme, dress, typeface) arrives with the settings.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThatsTheNumberTheme {
                ThatsTheNumberRoot()
            }
        }
    }
}
