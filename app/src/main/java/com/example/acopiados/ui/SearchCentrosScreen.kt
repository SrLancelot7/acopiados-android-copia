package com.example.acopiados.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acopiados.R
import com.example.acopiados.domain.model.CentroAcopio
import com.example.acopiados.domain.model.EstadoCentro
import com.example.acopiados.ui.centros.CentroAcopioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCentrosScreen(
    onCentroClick: (Long) -> Unit,
    onProfile: () -> Unit,
    onBack: () -> Unit,
    onConfig: () -> Unit,
    onNotifications: () -> Unit = {},
    unreadCount: Int = 0,
    viewModel: CentroAcopioViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val centros by viewModel.centros.collectAsState()

    val filterAll = stringResource(R.string.filter_all)
    val filterOptions = listOf(
        filterAll,
        stringResource(R.string.filter_educativo),
        stringResource(R.string.filter_religioso),
        stringResource(R.string.filter_comunitario),
        stringResource(R.string.filter_emergencias)
    )
    var selectedFilter by remember { mutableStateOf(filterAll) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredCentros = centros.filter { centro ->
        (selectedFilter == filterAll || centro.tipo == selectedFilter) &&
        (searchQuery.isEmpty() || centro.nombre.contains(searchQuery, ignoreCase = true) ||
                centro.ubicacion.contains(searchQuery, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        AppTopBar(
            onProfileClick = onProfile,
            onConfigClick = onConfig,
            onNotificationsClick = onNotifications,
            unreadCount = unreadCount
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(IndigoDark, IndigoBar)))
                    .padding(bottom = 12.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                        }
                        Text(
                            stringResource(R.string.search_centros_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.search_centros_hint), color = Color.White.copy(alpha = 0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = null, tint = Color.White)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                            focusedBorderColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White,
                            cursorColor = Color.White
                        ),
                        singleLine = true
                    )
                }
            }

            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterOptions) { filter ->
                    FilterChipItem(
                        label = filter,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Text(
                stringResource(R.string.search_centros_results, filteredCentros.size),
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredCentros) { centro ->
                    CentroCard(centro = centro, onClick = { onCentroClick(centro.id) })
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) IndigoBar else Color.White
    val textColor = if (selected) Color.White else Color.Gray
    val border = if (selected) Color.Transparent else Color.LightGray

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 13.sp, color = textColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun CentroCard(centro: CentroAcopio, onClick: () -> Unit) {
    val estadoOpen = stringResource(R.string.label_open)
    val estadoFull = stringResource(R.string.label_full)
    val estadoClosed = stringResource(R.string.label_closed)

    val (estadoColor, estadoLabel) = when (centro.estado) {
        EstadoCentro.ABIERTO -> Color(0xFF00C853) to estadoOpen
        EstadoCentro.LLENO   -> Color(0xFFFF6D00) to estadoFull
        EstadoCentro.CERRADO -> Color(0xFFD50000) to estadoClosed
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(IndigoBar.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(centro.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A237E))
                    Text(centro.tipo, fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = estadoColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        estadoLabel,
                        color = estadoColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfoChip(icon = Icons.Default.LocationOn, text = centro.ubicacion)
                InfoChip(
                    icon = Icons.Default.Business,
                    text = stringResource(R.string.search_centros_capacity, centro.capacidad ?: 0)
                )
            }
        }
    }
}

@Composable
private fun InfoChip(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 12.sp, color = Color.Gray)
    }
}
