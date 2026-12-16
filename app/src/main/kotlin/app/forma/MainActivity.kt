package app.forma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.forma.ui.FormaApp
import app.forma.ui.FormaViewModel
import app.forma.ui.theme.FormaTheme
import app.forma.ui.theme.rememberSystemMotionEnabled

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = application as FormaApplication
            val viewModel: FormaViewModel = viewModel {
                FormaViewModel(app.profileStore)
            }
            FormaTheme(motionEnabled = rememberSystemMotionEnabled()) {
                FormaApp(viewModel)
            }
        }
    }
}
