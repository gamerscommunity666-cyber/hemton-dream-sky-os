package ai.hemton.dreamsky.ui.panels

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import ai.hemton.dreamsky.system.SystemControlState
import ai.hemton.dreamsky.ui.theme.OrbDeepBlue
import ai.hemton.dreamsky.ui.theme.SkyInkPrimary
import ai.hemton.dreamsky.ui.theme.SkyInkSecondary
import ai.hemton.dreamsky.ui.theme.liquidGlass
import kotlin.math.roundToInt

@Composable
fun ControlCenterPanel(
    state: SystemControlState,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenDeviceSettings: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onDismiss() })
            }
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { } }
                .liquidGlass(shape = RoundedCornerShape(32.dp), tintAlpha = 0.64f, elevation = 14.dp)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SkyInkPrimary
                    )
                    Text(
                        text = "Dream Sky System & Hardware",
                        style = MaterialTheme.typography.labelSmall,
                        color = SkyInkSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Control Center",
                        tint = SkyInkPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ControlTile(
                    title = "Wi-Fi",
                    status = if (state.isWifiEnabled) "Active" else "Tap to manage",
                    icon = Icons.Rounded.Wifi,
                    isActive = state.isWifiEnabled,
                    onClick = onOpenWifi,
                    modifier = Modifier.weight(1f)
                )
                ControlTile(
                    title = "Bluetooth",
                    status = if (state.isBluetoothEnabled) "On" else "Tap to manage",
                    icon = Icons.Rounded.Bluetooth,
                    isActive = state.isBluetoothEnabled,
                    onClick = onOpenBluetooth,
                    modifier = Modifier.weight(1f)
                )
                ControlTile(
                    title = "Location",
                    status = if (state.isLocationEnabled) "On" else "Off",
                    icon = Icons.Rounded.LocationOn,
                    isActive = state.isLocationEnabled,
                    onClick = onOpenLocation,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            GlassSliderCard(
                label = if (state.canWriteBrightness) {
                    "Display Brightness • ${(state.brightnessFraction * 100).roundToInt()}%"
                } else {
                    "Display Brightness • Tap slider to grant access"
                },
                icon = Icons.Rounded.BrightnessMedium,
                value = state.brightnessFraction,
                valueRange = 0.05f..1f,
                onValueChange = onBrightnessChange
            )

            Spacer(modifier = Modifier.height(10.dp))

            GlassSliderCard(
                label = "Media Volume • ${(state.volumeFraction * 100).roundToInt()}%",
                icon = Icons.Rounded.VolumeUp,
                value = state.volumeFraction,
                valueRange = 0f..1f,
                onValueChange = onVolumeChange
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsActionPill(
                    title = "Network Settings",
                    icon = Icons.Rounded.SettingsEthernet,
                    onClick = onOpenNetworkSettings,
                    modifier = Modifier.weight(1f)
                )
                SettingsActionPill(
                    title = "Device Settings",
                    icon = Icons.Rounded.Settings,
                    onClick = onOpenDeviceSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ControlTile(
    title: String,
    status: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (isActive) 0.72f else 0.36f
    Column(
        modifier = modifier
            .liquidGlass(shape = RoundedCornerShape(22.dp), tintAlpha = tint, elevation = 4.dp)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isActive) OrbDeepBlue else SkyInkSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = SkyInkPrimary,
            maxLines = 1
        )
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) OrbDeepBlue else SkyInkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun GlassSliderCard(
    label: String,
    icon: ImageVector,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(22.dp), tintAlpha = 0.45f, elevation = 3.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OrbDeepBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SkyInkPrimary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = OrbDeepBlue,
                inactiveTrackColor = Color(0x551E78D6)
            )
        )
    }
}

@Composable
private fun SettingsActionPill(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .liquidGlass(shape = RoundedCornerShape(20.dp), tintAlpha = 0.48f, elevation = 3.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
          imageVector = icon,
contentDescription = title,
tint = OrbDeepBlue,
modifier = Modifier.size(18.dp)
)
Spacer(modifier = Modifier.size(6.dp))
Text(
text = title,
style = MaterialTheme.typography.labelMedium,
color = SkyInkPrimary,
maxLines = 1
)
}
}

<FeedbackBlock>
  <FeedbackQuestion
    question="Did this file copy cleanly without formatting breaks?"
    options="Yes, copied cleanly|Still had formatting issues|Need another file resent"
  />
  <FeedbackQuestion
    question="Which file do you want next?"
    options="HomeScreen.kt|HemtonOrb.kt|All files uploaded"
  />
</FeedbackBlock>
