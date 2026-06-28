package com.example.acopiados

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.acopiados.ui.AppNavHost
import com.example.acopiados.ui.theme.AcopiadosTheme
import android.util.Log
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dagger.hilt.android.AndroidEntryPoint
import org.osmdroid.config.Configuration

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize osmdroid configuration
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", 0))
        Configuration.getInstance().userAgentValue = packageName

        enableEdgeToEdge()
        setContent {
            AcopiadosTheme {
                HideSystemBars()
                SafeAppNavHost()
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AcopiadosTheme {
        Greeting("Android")
    }
}

@Composable
fun SafeAppNavHost() {
    // Avoid wrapping composable calls in try/catch (not supported).
    // For now simply delegate to the AppNavHost. Runtime crashes should be diagnosed via logcat.
    AppNavHost(modifier = Modifier.fillMaxSize())
}

@Composable
fun HideSystemBars() {
    val view = LocalView.current
    val window = (view.context as? android.app.Activity)?.window

    if (window != null) {
        LaunchedEffect(Unit) {
            val windowInsetsController = WindowCompat.getInsetsController(window, view)

            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
        }
    }
}

