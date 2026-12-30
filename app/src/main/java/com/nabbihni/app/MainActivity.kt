package com.nabbihni.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val prefs = getSharedPreferences("nabbihni_prefs", Context.MODE_PRIVATE)

        setContent {
            var enabled by remember { mutableStateOf(prefs.getBoolean("assistant_enabled", false)) }
            var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "").orEmpty()) }
            var savedMsg by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("نبهني — Gemini AI", style = MaterialTheme.typography.headlineSmall)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تفعيل مساعد Gemini لـ Teams")
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                            prefs.edit().putBoolean("assistant_enabled", it).apply()
                        }
                    )
                }

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("GEMINI_API_KEY") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        prefs.edit().putString("gemini_api_key", apiKey.trim()).apply()
                        savedMsg = "تم حفظ المفتاح بنجاح"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("حفظ المفتاح")
                }

                OutlinedButton(
                    onClick = {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("فتح إذن قراءة الإشعارات")
                }

                if (savedMsg.isNotEmpty()) {
                    Text(savedMsg, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
