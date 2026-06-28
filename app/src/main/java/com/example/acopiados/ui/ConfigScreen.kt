package com.example.acopiados.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acopiados.R

@Composable
fun ConfigScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit = {},
    unreadCount: Int = 0
) {
    var showHelpDialog by remember { mutableStateOf(false) }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Acerca de Acopiados") },
            text = {
                Text(
                    "Acopiados conecta a ciudadanos con centros de acopio durante emergencias.\n\n" +
                    "• Registra donaciones y solicitudes de recursos\n" +
                    "• Encuentra centros cercanos en el mapa\n" +
                    "• Consulta disponibilidad de recursos en tiempo real\n" +
                    "• Recibe notificaciones sobre el estado de tus aportes\n" +
                    "• Gestiona tu perfil y suscripciones a centros"
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Cerrar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        AppTopBar(
            onProfileClick = onProfile,
            onConfigClick = onBack,
            onNotificationsClick = onNotifications,
            unreadCount = unreadCount
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.config_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = IndigoDark,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            ConfigOption(
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                text = stringResource(R.string.config_get_help),
                onClick = { showHelpDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ConfigOption(
                icon = Icons.AutoMirrored.Filled.Logout,
                text = stringResource(R.string.config_logout),
                onClick = onLogout,
                color = RedAccent
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoBar),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.btn_back))
            }
        }
    }
}

@Composable
fun ConfigOption(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    color: Color = IndigoDark
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}
