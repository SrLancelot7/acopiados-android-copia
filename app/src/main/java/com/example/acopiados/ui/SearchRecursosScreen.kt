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
import com.example.acopiados.domain.model.Recurso
import com.example.acopiados.ui.centros.CentroAcopioViewModel

@Composable
fun getIconForName(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "waterdrop", "water_drop", "agua" -> Icons.Default.WaterDrop
        "weekend", "frazadas", "cama" -> Icons.Default.Weekend
        "restaurant", "comida", "arroz" -> Icons.Default.Restaurant
        "medicalservices", "medical_services", "salud", "botiquin" -> Icons.Default.MedicalServices
        "checkroom", "ropa", "abrigo" -> Icons.Default.Checkroom
        "childcare", "bebe", "panales" -> Icons.Default.ChildCare
        else -> Icons.Default.Inventory
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRecursosScreen(
    onProfile: () -> Unit,
    onBack: () -> Unit,
    onConfig: () -> Unit,
    onNotifications: () -> Unit = {},
    unreadCount: Int = 0,
    viewModel: CentroAcopioViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val recursos by viewModel.recursos.collectAsState()

    val filterAll = stringResource(R.string.filter_all)
    val filterAlimentos = stringResource(R.string.filter_alimentos)
    val filterRopa = stringResource(R.string.filter_ropa)
    val filterSalud = stringResource(R.string.filter_salud)
    val filterHigiene = stringResource(R.string.filter_higiene)
    val categorias = listOf(filterAll, filterAlimentos, filterRopa, filterSalud, filterHigiene)
    var selectedCategoria by remember { mutableStateOf(filterAll) }
    var searchQuery by remember { mutableStateOf("") }
    var soloDisponibles by remember { mutableStateOf(false) }

    // ponytail: DB stores full names ("Alimentos No Perecederos", "Ropa y Abrigo", etc.) — match by keyword
    val filterKeyword: String? = when (selectedCategoria) {
        filterAlimentos -> "Alimentos"
        filterRopa -> "Ropa"
        filterSalud -> "Médico"
        filterHigiene -> "Higiene"
        else -> null
    }
    val filtered = recursos.filter { r ->
        (filterKeyword == null || r.categoria.contains(filterKeyword, ignoreCase = true)) &&
        (!soloDisponibles || r.cantidad > 0) &&
        (searchQuery.isEmpty() || r.nombre.contains(searchQuery, ignoreCase = true))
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
                    .background(Brush.verticalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1976D2))))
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
                            stringResource(R.string.search_recursos_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.search_recursos_hint), color = Color.White.copy(alpha = 0.6f)) },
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
                items(categorias) { cat ->
                    val bg = if (selectedCategoria == cat) IndigoBar else Color.White
                    val tc = if (selectedCategoria == cat) Color.White else Color.Gray
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, if (selectedCategoria == cat) Color.Transparent else Color.LightGray, RoundedCornerShape(20.dp))
                            .background(bg)
                            .clickable { selectedCategoria = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(cat, fontSize = 13.sp, color = tc, fontWeight = if (selectedCategoria == cat) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.search_recursos_results, filtered.size), fontSize = 13.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.search_recursos_only_available), fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = soloDisponibles,
                        onCheckedChange = { soloDisponibles = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = IndigoBar)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { recurso ->
                    RecursoCard(recurso = recurso)
                }
            }
        }
    }
}

@Composable
private fun RecursoCard(recurso: Recurso) {
    val disponible = recurso.cantidad > 0
    val cantidadColor = if (disponible) Color(0xFF1B5E20) else Color(0xFFD50000)
    val centrosColor = if (recurso.centrosDisponibles > 0) Color(0xFF1B5E20) else Color(0xFFD50000)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (disponible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getIconForName(recurso.iconName),
                    contentDescription = null,
                    tint = if (disponible) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(recurso.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1C1E))
                Spacer(modifier = Modifier.height(2.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF0F4FF)) {
                    Text(
                        recurso.categoria,
                        fontSize = 11.sp,
                        color = IndigoBar,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (recurso.centroNombre.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(recurso.centroNombre, fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(stringResource(R.string.label_quantity), fontSize = 11.sp, color = Color.Gray)
                        Text("${recurso.cantidad}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = cantidadColor)
                    }
                    Column {
                        Text(stringResource(R.string.label_centers), fontSize = 11.sp, color = Color.Gray)
                        Text("${recurso.centrosDisponibles}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = centrosColor)
                    }
                }
            }
        }
    }
}
