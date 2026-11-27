package com.shido.weeboplayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.shido.weeboplayer.ui.navigation.NavigationManager
import com.shido.weeboplayer.ui.theme.WeeboPlayerTheme
import com.shido.weeboplayer.ui.viewmodel.WeeboPlayerViewModelFactory
import com.shido.weeboplayer.ui.viewmodel.WeeboViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: WeeboViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        viewModel = ViewModelProvider(
            this,
            WeeboPlayerViewModelFactory(this.applicationContext)
        )[WeeboViewModel::class.java]

        val videoPermissionString = Manifest.permission.READ_MEDIA_VIDEO

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navHostController = rememberNavController()
            var showBrandSplash by remember { mutableStateOf(true) }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                viewModel.isVideoPermGranted.value = isGranted
                if (isGranted) {
                    viewModel.refetchFiles(this.applicationContext)
                }
            }

            LaunchedEffect(Unit) {
                val granted = checkSelfPermission(videoPermissionString) == PackageManager.PERMISSION_GRANTED
                viewModel.isVideoPermGranted.value = granted
                if (granted) {
                    viewModel.refetchFiles(this@MainActivity.applicationContext)
                } else {
                    permissionLauncher.launch(videoPermissionString)
                }
                delay(1000L)
                showBrandSplash = false
            }

            @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
            WeeboPlayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NavigationManager(navHostController, viewModel)

                        AnimatedVisibility(
                            visible = showBrandSplash,
                            exit = fadeOut(animationSpec = tween(320))
                        ) {
                            WeeboSplashOverlay()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeboSplashOverlay() {
    var startProgress by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (startProgress) 1f else 0.15f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "splashProgress"
    )

    LaunchedEffect(Unit) {
        startProgress = true
    }

    val titleBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = "Weebo Player Logo",
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Weebo Player",
                fontFamily = FontFamily(Font(R.font.poppins_extrabold)),
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(brush = titleBrush)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "LOCAL MEDIA LIBRARY",
                fontFamily = FontFamily(Font(R.font.plus_jakarta_sans)),
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Material 3 Tonal Progress Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .width(160.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}