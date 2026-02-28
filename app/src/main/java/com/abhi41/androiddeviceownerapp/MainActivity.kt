package com.abhi41.androiddeviceownerapp

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abhi41.androiddeviceownerapp.ui.theme.AndroidDeviceOwnerAppTheme

class MainActivity : ComponentActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //adb shell dpm set-device-owner com.abhi41.androiddeviceownerapp/.AirTrolAdminReceiver
        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, AirTrolAdminReceiver::class.java)

        enableEdgeToEdge()
        setContent {
            AndroidDeviceOwnerAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AirTrolDashBoardScreen(
                            dpm = devicePolicyManager,
                            admin = adminComponent,
                            context = this,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AirTrolDashBoardScreen(
    modifier: Modifier = Modifier,
    dpm: DevicePolicyManager,
    admin: ComponentName,
    context: MainActivity
) {
// Check if the app is currently a Device Owner
    val isDeviceOwner by remember { mutableStateOf(dpm.isDeviceOwnerApp(context.packageName)) }
    var cameraDisabled by remember { mutableStateOf(false) }

    AirTrolDashBoardContent(
        modifier = modifier,
        isDeviceOwner = isDeviceOwner,
        cameraDisabled = cameraDisabled,
        onLockDeviceClick = {
            if (isDeviceOwner || dpm.isAdminActive(admin)) {
                dpm.lockNow() // Locks the device instantly
            } else {
                Toast.makeText(context, "Requires Device Admin/Owner", Toast.LENGTH_SHORT).show()
            }
        },
        onToggleCameraClick = {
            if (isDeviceOwner) {
                cameraDisabled = !cameraDisabled
                dpm.setCameraDisabled(admin, cameraDisabled)
                Toast.makeText(context, "Camera Disabled: $cameraDisabled", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Requires Device Owner", Toast.LENGTH_SHORT).show()
            }
        },
        onToggleYouTubeClick = {
            if (isDeviceOwner) {
                // Example of hiding an app (e.g., YouTube)
                val targetApp = "com.google.android.youtube"
                val isHidden = dpm.isApplicationHidden(admin, targetApp)
                dpm.setApplicationHidden(admin, targetApp, !isHidden)
                Toast.makeText(context, "YouTube Hidden: ${!isHidden}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Requires Device Owner", Toast.LENGTH_SHORT).show()
            }
        }
    )

}

@Composable
fun AirTrolDashBoardContent(
    modifier: Modifier = Modifier,
    isDeviceOwner: Boolean,
    cameraDisabled: Boolean,
    onLockDeviceClick: () -> Unit,
    onToggleCameraClick: () -> Unit,
    onToggleYouTubeClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Devtrol Dashboard", style = MaterialTheme.typography.headlineMedium)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isDeviceOwner) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = if (isDeviceOwner) "Status: Device Owner ACTIVE" else "Status: Device Owner INACTIVE",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        Button(
            onClick = onLockDeviceClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lock Device")
        }
        Button(
            onClick = onToggleCameraClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cameraDisabled) "Enable Camera" else "Disable Camera")
        }
        Button(
            onClick = onToggleYouTubeClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Toggle YouTube Visibility")
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AirTrolDashBoardContentPreview() {
    AndroidDeviceOwnerAppTheme {
        AirTrolDashBoardContent(
            isDeviceOwner = true,
            cameraDisabled = false,
            onLockDeviceClick = {},
            onToggleCameraClick = {},
            onToggleYouTubeClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AirTrolDashBoardScreenPreview() {
    AndroidDeviceOwnerAppTheme {

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AirTrolDashBoardContent(
                    isDeviceOwner = false,
                    cameraDisabled = true,
                    onLockDeviceClick = {},
                    onToggleCameraClick = {},
                    onToggleYouTubeClick = {}
                )
            }
        }


    }
}
