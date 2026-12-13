
package com.patunganku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.patunganku.app.ui.theme.PatunganKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PatunganKuTheme {
                PatunganKuApp()
            }
        }
    }
}
