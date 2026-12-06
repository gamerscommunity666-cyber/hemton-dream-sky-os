package ai.hemton.dreamsky.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import ai.hemton.dreamsky.ui.theme.OrbDeepBlue
import ai.hemton.dreamsky.ui.theme.SkyInkPrimary
import ai.hemton.dreamsky.ui.theme.SkyInkSecondary
import ai.hemton.dreamsky.ui.theme.liquidGlass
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
    val gridApps = remember(allApps, dockApps) {
        allApps.filter { it !in dockApps }.take(24)
    }
    val extraPages = ceil(gridApps.size / 12f).toInt().coerceAtLeast(1)
    val totalPages = 1 + extraPages

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    LaunchedEffect(pagerState) {
        snapshotFlow {
            pagerState.currentPage + pagerState.currentPageOffsetFraction
        }.collect { offset ->
            onPageOffsetChanged(offset)
        }
    }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    val bottomGestureZoneStartPx = screenHeightPx * 0.72f
    val swipeThresholdPx = with(density) { 54.dp.toPx() }

    var verticalDragAccumulator by remember { mutableFloatStateOf(0f) }
    var dragStartY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(screenHeightPx) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        dragStartY = offset.y
                        verticalDragAccumulator = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        verticalDragAccumulator += dragAmount
                    },
                    onDragEnd = {
                        if (verticalDragAccumulator > swipeThresholdPx) {
                            onOpenEntertainment()
                        } else if (
                            verticalDragAccumulator < -swipeThresholdPx &&
                            dragStartY >= bottomGestureZoneStartPx
                        ) {
                            onOpenControlCenter()
                        }
                        verticalDragAccumulator = 0f
                    }
                )
            }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        TopSkyStatusBar(
            clockState = clockState,
            onOpenEntertainment = onOpenEntertainment,
            onOpenControlCenter = onOpenControlCenter
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 1
        ) { pageIndex ->
            if (pageIndex == 0) {
                PrimaryHeroPage(
                    clockState = clockState,
                    featuredApps = gridApps.take(8),
                    onLaunchApp = onLaunchApp,
                    onOpenWeather = onOpenWeatherAppOrSettings,
                    onOpenAppLibrary = onOpenAppLibrary
                )
            } else {
                val startIdx = (pageIndex - 1) * 12
                val pageApps = gridApps.drop(startIdx).take(12)
                WorkspaceAppGridPage(
                    pageNumber = pageIndex,
                    apps = pageApps,
                    onLaunchApp = onLaunchApp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalPages) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(6.dp)
                        .width(if (selected) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) Color.White else Color.White.copy(alpha = 0.48f)
                        )
                )
            }
        }

        DreamSkyDock(
            dockApps = dockApps,
            onLaunchApp = onLaunchApp,
            onOpenAppLibrary = onOpenAppLibrary
        )
    }
}

@Composable
private fun TopSkyStatusBar(
    clockState: ClockUiState,
    onOpenEntertainment: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(22.dp), tintAlpha = 0.42f, elevation = 4.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "HEMTON OS • ${clockState.greeting}",
            style = MaterialTheme.typography.labelMedium,
            color = SkyInkPrimary
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MovieFilter,
                contentDescription = "Entertainment Panel",
                tint = SkyInkPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onOpenEntertainment)
            )
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Control Center",
                tint = SkyInkPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onOpenControlCenter)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (clockState.isCharging) {
                        Icons.Rounded.BatteryChargingFull
                    } else {
                        Icons.Rounded.BatteryStd
                    },
                    contentDescription = "Battery",
                    tint = OrbDeepBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "${clockState.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyInkPrimary
                )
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
private fun DreamSkyDock(
dockApps: List,
onLaunchApp: (AppInfo) -> Unit,
onOpenAppLibrary: () -> Unit
) {
Row(
modifier = Modifier
.fillMaxWidth()
.liquidGlass(shape = RoundedCornerShape(30.dp), tintAlpha = 0.54f, elevation = 10.dp)
.padding(horizontal = 12.dp, vertical = 10.dp),
horizontalArrangement = Arrangement.SpaceEvenly,
verticalAlignment = Alignment.CenterVertically
) {
for (app in dockApps) {
Box(
modifier = Modifier
.size(52.dp)
.liquidGlass(shape = RoundedCornerShape(17.dp), tintAlpha = 0.62f, elevation = 3.dp)
.clickable { onLaunchApp(app) },
contentAlignment = Alignment.Center
) {
if (app.icon != null) {
Image(
bitmap = app.icon,
contentDescription = app.label,
modifier = Modifier
.size(40.dp)
.clip(RoundedCornerShape(12.dp))
)
} else {
Icon(
imageVector = Icons.Rounded.Apps,
contentDescription = app.label,
tint = OrbDeepBlue,
modifier = Modifier.size(28.dp)
)
}
}
}
Box(
modifier = Modifier
.size(52.dp)
.liquidGlass(shape = RoundedCornerShape(17.dp), tintAlpha = 0.74f, elevation = 4.dp)
.clickable(onClick = onOpenAppLibrary),
contentAlignment = Alignment.Center
) {
Icon(
imageVector = Icons.Rounded.Apps,
contentDescription = "Open Application Library",
tint = OrbDeepBlue,
modifier = Modifier.size(28.dp)
)
}
}
}

<FollowUp>
Reply **"Next"** if you also want the single unbroken copy of **`HemtonOrb.kt`**, or let me know once you run **Actions > Build Dream Sky APK**!
</FollowUp>
