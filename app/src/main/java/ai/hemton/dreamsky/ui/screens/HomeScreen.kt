package ai.hemton.dreamsky.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ai.hemton.dreamsky.data.AppInfo
import ai.hemton.dreamsky.ui.theme.*
import ai.hemton.dreamsky.viewmodel.ClockUiState
import kotlin.math.ceil

@Composable
fun HomeScreen(
    clockState: ClockUiState,
    allApps: List<AppInfo>,
    dockApps: List<AppInfo>,
    onPageOffsetChanged: (Float) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenAppLibrary: () -> Unit,
    onOpenEntertainment: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenWeatherAppOrSettings: () -> Unit
) {
    val gridApps = remember(allApps, dockApps) { allApps.filter { it !in dockApps }.take(24) }
    val totalPages = 1 + ceil(gridApps.size / 12f).toInt().coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage + pagerState.currentPageOffsetFraction }
            .collect { onPageOffsetChanged(it) }
    }

    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val bottomZoneStart = screenHeightPx * 0.72f
    val swipeThreshold = with(density) { 54.dp.toPx() }
    var dragSum by remember { mutableFloatStateOf(0f) }
    var startY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(screenHeightPx) {
                detectVerticalDragGestures(
                    onDragStart = { startY = it.y; dragSum = 0f },
                    onVerticalDrag = { c, d -> c.consume(); dragSum += d },
                    onDragEnd = {
                        if (dragSum > swipeThreshold) onOpenEntertainment()
                        else if (dragSum < -swipeThreshold && startY >= bottomZoneStart) onOpenControlCenter()
                        dragSum = 0f
                    }
                )
            }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        TopSkyStatusBar(clockState, onOpenEntertainment, onOpenControlCenter)

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().weight(1f), beyondViewportPageCount = 1) { page ->
            if (page == 0) {
                PrimaryHeroPage(clockState, gridApps.take(8), onLaunchApp, onOpenWeatherAppOrSettings, onOpenAppLibrary)
            } else {
                WorkspaceAppGridPage(page, gridApps.drop((page - 1) * 12).take(12), onLaunchApp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
            repeat(totalPages) { i ->
                val sel = pagerState.currentPage == i
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp).height(6.dp).width(if (sel) 20.dp else 6.dp)
                        .clip(CircleShape).background(if (sel) Color.White else Color.White.copy(alpha = 0.48f))
                )
            }
        }

        DreamSkyDock(dockApps, onLaunchApp, onOpenAppLibrary)
    }
}

@Composable
private fun TopSkyStatusBar(clockState: ClockUiState, onOpenEntertainment: () -> Unit, onOpenControlCenter: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(22.dp), 0.42f, 4.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("HEMTON OS • ${clockState.greeting}", style = MaterialTheme.typography.labelMedium, color = SkyInkPrimary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Rounded.MovieFilter, "Entertainment", tint = SkyInkPrimary, modifier = Modifier.size(18.dp).clickable(onClick = onOpenEntertainment))
            Icon(Icons.Rounded.Tune, "Control Center", tint = SkyInkPrimary, modifier = Modifier.size(18.dp).clickable(onClick = onOpenControlCenter))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (clockState.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd, "Battery", tint = OrbDeepBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("${clockState.batteryPercent}%", style = MaterialTheme.typography.labelSmall, color = SkyInkPrimary)
            }
        }
    }
}
@Composable
private fun PrimaryHeroPage(
    clockState: ClockUiState,
    featuredApps: List<AppInfo>,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenWeather: () -> Unit,
    onOpenAppLibrary: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 10.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(32.dp), 0.44f, 8.dp).padding(horizontal = 22.dp, vertical = 20.dp)) {
            Text(clockState.timeText, style = MaterialTheme.typography.displayLarge, color = SkyInkPrimary)
            Spacer(Modifier.height(2.dp))
            Text(clockState.dateText, style = MaterialTheme.typography.titleMedium, color = SkyInkSecondary)
        }

        Row(
            modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(26.dp), 0.46f, 6.dp).clickable(onClick = onOpenWeather).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(42.dp).liquidGlass(CircleShape, 0.65f, 2.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Dream Sky Atmosphere", style = MaterialTheme.typography.titleMedium, color = SkyInkPrimary)
                    Text("Tap to open weather & forecast", style = MaterialTheme.typography.labelSmall, color = SkyInkSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onOpenAppLibrary)) {
                Icon(Icons.Rounded.Cloud, null, tint = OrbDeepBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Apps", style = MaterialTheme.typography.labelMedium, color = OrbDeepBlue)
            }
        }

        Column(modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(30.dp), 0.40f, 6.dp).padding(horizontal = 12.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (rowApps in featuredApps.chunked(4)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (app in rowApps) HomeAppTile(app, { onLaunchApp(app) }, Modifier.weight(1f))
                    repeat(4 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceAppGridPage(pageNumber: Int, apps: List<AppInfo>, onLaunchApp: (AppInfo) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp).liquidGlass(RoundedCornerShape(32.dp), 0.42f, 6.dp).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Text("Sky Workspace • Page $pageNumber", style = MaterialTheme.typography.labelMedium, color = SkyInkSecondary, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.SpaceEvenly) {
            for (rowApps in apps.chunked(4)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (app in rowApps) HomeAppTile(app, { onLaunchApp(app) }, Modifier.weight(1f))
                    repeat(4 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun HomeAppTile(app: AppInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(54.dp).liquidGlass(RoundedCornerShape(18.dp), 0.56f, 4.dp), contentAlignment = Alignment.Center) {
            if (app.icon != null) Image(app.icon, app.label, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
            else Icon(Icons.Rounded.Apps, app.label, tint = OrbDeepBlue, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(app.label, style = MaterialTheme.typography.labelSmall, color = SkyInkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DreamSkyDock(dockApps: List<AppInfo>, onLaunchApp: (AppInfo) -> Unit, onOpenAppLibrary: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(30.dp), 0.54f, 10.dp).padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (app in dockApps) {
            Box(modifier = Modifier.size(52.dp).liquidGlass(RoundedCornerShape(17.dp), 0.62f, 3.dp).clickable { onLaunchApp(app) }, contentAlignment = Alignment.Center) {
                if (app.icon != null) Image(app.icon, app.label, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)))
                else Icon(Icons.Rounded.Apps, app.label, tint = OrbDeepBlue, modifier = Modifier.size(28.dp))
            }
        }
        Box(modifier = Modifier.size(52.dp).liquidGlass(RoundedCornerShape(17.dp), 0.74f, 4.dp).clickable(onClick = onOpenAppLibrary), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Apps, "Open Application Library", tint = OrbDeepBlue, modifier = Modifier.size(28.dp))
        }
    }
}
