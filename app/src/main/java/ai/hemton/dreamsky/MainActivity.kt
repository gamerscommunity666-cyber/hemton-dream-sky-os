package ai.hemton.dreamsky

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ai.hemton.dreamsky.data.AppInfo
import ai.hemton.dreamsky.ui.components.DreamSkyCanvas
import ai.hemton.dreamsky.ui.components.FloatingHemtonOrb
import ai.hemton.dreamsky.ui.components.HemtonVoiceSheet
import ai.hemton.dreamsky.ui.panels.ControlCenterPanel
import ai.hemton.dreamsky.ui.screens.HomeScreen
import ai.hemton.dreamsky.ui.theme.HemtonDreamSkyTheme
import ai.hemton.dreamsky.ui.theme.SkyHorizon
import ai.hemton.dreamsky.ui.theme.SkyInkPrimary
import ai.hemton.dreamsky.ui.theme.SkyInkSecondary
import ai.hemton.dreamsky.viewmodel.ActiveOverlay
import ai.hemton.dreamsky.viewmodel.LauncherViewModel
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Installed first so ANY startup crash is saved and shown on the next launch.
        CrashStore.install(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HemtonDreamSkyTheme {
                var crashReport by remember { mutableStateOf(CrashStore.read(this@MainActivity)) }
                val report = crashReport
                if (report != null) {
                    CrashReportScreen(
                        report = report,
                        onCopy = { copyToClipboard(report) },
                        onContinue = {
                            CrashStore.clear(this@MainActivity)
                            crashReport = null
                        }
                    )
                } else {
                    LauncherContent()
                }
            }
        }
    }

    @Composable
    private fun LauncherContent() {
        val clock by viewModel.clockState.collectAsStateWithLifecycle()
        val allApps by viewModel.allApps.collectAsStateWithLifecycle()
        val dockApps by viewModel.dockApps.collectAsStateWithLifecycle()
        val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
        val entertainmentApps by viewModel.entertainmentApps.collectAsStateWithLifecycle()
        val overlay by viewModel.activeOverlay.collectAsStateWithLifecycle()
        val controlState by viewModel.controlState.collectAsStateWithLifecycle()
        val query by viewModel.searchQuery.collectAsStateWithLifecycle()
        var pageOffset by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(Unit) {
            viewModel.toastEvents.collect { message ->
                Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
            }
        }

        // A launcher should never close on Back: it only closes open panels.
        BackHandler {
            if (overlay != ActiveOverlay.NONE) viewModel.dismissOverlay()
        }

        Box(modifier = Modifier.fillMaxSize()) {
            DreamSkyCanvas(pageOffsetFraction = pageOffset)

            HomeScreen(
                clockState = clock,
                allApps = allApps,
                dockApps = dockApps,
                onPageOffsetChanged = { pageOffset = it },
                onLaunchApp = { app -> viewModel.launchApp(app) },
                onOpenAppLibrary = { viewModel.setOverlay(ActiveOverlay.APP_LIBRARY) },
                onOpenEntertainment = { viewModel.setOverlay(ActiveOverlay.ENTERTAINMENT) },
                onOpenControlCenter = { viewModel.setOverlay(ActiveOverlay.CONTROL_CENTER) },
                onOpenWeatherAppOrSettings = { openWeatherOrSettings(allApps) }
            )

            FloatingHemtonOrb(
                onSingleTap = { viewModel.onOrbSingleTap() },
                onDoubleTap = { viewModel.onOrbDoubleTap() }
            )

            when (overlay) {
                ActiveOverlay.NONE -> Unit

                ActiveOverlay.APP_LIBRARY -> AppGridOverlay(
                    title = "App Library",
                    apps = filteredApps,
                    emptyText = "No apps found",
                    searchQuery = query,
                    onSearchChange = { viewModel.updateSearchQuery(it) },
                    onLaunchApp = { app -> viewModel.launchApp(app) },
                    onDismiss = { viewModel.dismissOverlay() }
                )

                ActiveOverlay.ENTERTAINMENT -> AppGridOverlay(
                    title = "Entertainment",
                    apps = entertainmentApps,
                    emptyText = "No games, video or music apps found",
                    searchQuery = null,
                    onSearchChange = {},
                    onLaunchApp = { app -> viewModel.launchApp(app) },
                    onDismiss = { viewModel.dismissOverlay() }
                )

                ActiveOverlay.CONTROL_CENTER -> ControlCenterPanel(
                    state = controlState,
                    onOpenWifi = { viewModel.systemController.openWifiPanel() },
                    onOpenBluetooth = { viewModel.systemController.openBluetoothSettings() },
                    onOpenLocation = { viewModel.systemController.openLocationSettings() },
                    onOpenNetworkSettings = { viewModel.systemController.openNetworkSettings() },
                    onOpenDeviceSettings = { viewModel.systemController.openDeviceSettings() },
                    onVolumeChange = { viewModel.updateVolume(it) },
                    onBrightnessChange = { viewModel.updateBrightness(it) },
                    onDismiss = { viewModel.dismissOverlay() }
                )

                ActiveOverlay.HEMTON_VOICE_SHEET -> HemtonVoiceSheet(
                    onTriggerSystemVoice = { viewModel.triggerSystemVoiceFallback() },
                    onOpenHemtonApp = { viewModel.onOrbDoubleTap() },
                    onOpenAppSearch = { viewModel.setOverlay(ActiveOverlay.APP_LIBRARY) },
                    onDismiss = { viewModel.dismissOverlay() }
                )
            }
        }
    }

    private fun openWeatherOrSettings(apps: List<AppInfo>) {
        val weatherApp = apps.firstOrNull {
            it.packageName.contains("weather", true) || it.label.contains("weather", true)
        }
        if (weatherApp != null) {
            viewModel.launchApp(weatherApp)
        } else {
            viewModel.systemController.openDeviceSettings()
        }
    }

    private fun copyToClipboard(text: String) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Dream Sky crash report", text))
            Toast.makeText(applicationContext, "Copied", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
        }
    }
}

// ---------------------------------------------------------------------------
// App Library + Entertainment (shared grid overlay)
// ---------------------------------------------------------------------------

@Composable
private fun AppGridOverlay(
    title: String,
    apps: List<AppInfo>,
    emptyText: String,
    searchQuery: String?,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyHorizon.copy(alpha = 0.95f))
            .pointerInput(Unit) { detectTapGestures(onTap = { }) }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = SkyInkPrimary)
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = SkyInkPrimary,
                modifier = Modifier.size(28.dp).clickable(onClick = onDismiss)
            )
        }

        if (searchQuery != null) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.7f))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (searchQuery.isEmpty()) {
                    Text("Search apps", color = SkyInkSecondary, fontSize = 16.sp)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = TextStyle(color = SkyInkPrimary, fontSize = 16.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (apps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = SkyInkSecondary)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(apps, key = { "${it.packageName}/${it.className}" }) { app ->
                    Column(
                        modifier = Modifier.clickable { onLaunchApp(app) }.padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val icon = app.icon
                        if (icon != null) {
                            Image(
                                bitmap = icon,
                                contentDescription = app.label,
                                modifier = Modifier.size(52.dp)
                            )
                        } else {
                            Spacer(Modifier.size(52.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.label,
                            color = SkyInkPrimary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Crash catcher: if the app crashes, the next launch shows the error on screen
// ---------------------------------------------------------------------------

@Composable
private fun CrashReportScreen(report: String, onCopy: () -> Unit, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C2742))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            "Dream Sky crashed last time",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Tap Copy, then paste it into your chat with Claude.",
            color = Color(0xFFCDEEFF),
            fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onCopy) { Text("Copy") }
            Button(onClick = onContinue) { Text("Clear & continue") }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x33FFFFFF))
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = report,
                color = Color.White,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

private object CrashStore {
    private const val FILE_NAME = "last_crash.txt"

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val writer = StringWriter()
                throwable.printStackTrace(PrintWriter(writer))
                File(appContext.filesDir, FILE_NAME).writeText(
                    "Dream Sky crash on thread ${thread.name}\n" +
                        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), " +
                        "${Build.MANUFACTURER} ${Build.MODEL}\n\n" +
                        writer.toString()
                )
            } catch (_: Throwable) {
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun read(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.readText() else null
        } catch (_: Throwable) {
            null
        }
    }

    fun clear(context: Context) {
        try {
            File(context.filesDir, FILE_NAME).delete()
        } catch (_: Throwable) {
        }
    }
}
