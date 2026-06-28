package com.example.acopiados.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acopiados.R
import com.example.acopiados.ui.centros.CentroAcopioViewModel
import com.example.acopiados.ui.publicaciones.PublicacionViewModel

data class ArticuloSolicitud(
    val nombre: String,
    var cantidad: Int,
    val recursoId: Long = -1,
    val maxStock: Int = Int.MAX_VALUE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitarRecursosScreen(
    centroId: Long? = null,
    onBack: () -> Unit,
    onOpenProfile: (() -> Unit)? = null,
    viewModel: CentroAcopioViewModel = hiltViewModel(),
    pubViewModel: PublicacionViewModel = hiltViewModel()
) {
    val centrosList by viewModel.centros.collectAsState()
    val solicitudEnviada by pubViewModel.solicitudEnviada.collectAsState()
    val error by pubViewModel.error.collectAsState()

    var step by remember { mutableIntStateOf(1) }
    var selectedCentroId by remember { mutableStateOf(centroId ?: 0L) }
    var selectedCentroNombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var buscarRecurso by remember { mutableStateOf("") }
    var articulos by remember { mutableStateOf(emptyList<ArticuloSolicitud>()) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var categoriaSeleccionada by remember { mutableStateOf("Todos") }
    val context = LocalContext.current

    val recursosDisponibles by viewModel.recursosPorCentro.collectAsState()
    val categorias = remember(recursosDisponibles) {
        listOf("Todos") + recursosDisponibles.map { it.categoria }.distinct().sorted()
    }

    val recursosFiltrados = remember(buscarRecurso, categoriaSeleccionada, recursosDisponibles) {
        recursosDisponibles.filter { recurso ->
            val matchesSearch = recurso.nombre.contains(buscarRecurso, ignoreCase = true)
            val matchesCategory = categoriaSeleccionada == "Todos" || recurso.categoria == categoriaSeleccionada
            matchesSearch && matchesCategory
        }
    }

    BackHandler {
        if (step > 1) step-- else onBack()
    }

    LaunchedEffect(centrosList, centroId) {
        if (centrosList.isNotEmpty()) {
            val preselected = centrosList.find { it.id == centroId }
                ?: centrosList.first()
            selectedCentroId = preselected.id
            selectedCentroNombre = preselected.nombre
            viewModel.cargarRecursosPorCentro(selectedCentroId)
        }
    }

    LaunchedEffect(solicitudEnviada) {
        if (solicitudEnviada) {
            isSubmitting = false
            showSuccessDialog = true
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                pubViewModel.resetSolicitud()
                onBack()
            },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = GreenAccent,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text(stringResource(R.string.solicitar_success_dialog_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.solicitar_success_dialog_msg, selectedCentroNombre)) },
            confirmButton = {
                Button(
                    onClick = {
                        android.widget.Toast.makeText(context, context.getString(R.string.solicitar_toast_success), android.widget.Toast.LENGTH_SHORT).show()
                        showSuccessDialog = false
                        pubViewModel.resetSolicitud()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoBar)
                ) { Text(stringResource(R.string.solicitar_success_btn)) }
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        // Header dinámico
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Color(0xFFB71C1C), Color(0xFFE53935))
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (step > 1) step-- else onBack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            val stepName = when(step) {
                1 -> stringResource(R.string.solicitar_step1_name)
                2 -> stringResource(R.string.solicitar_step2_name)
                else -> stringResource(R.string.solicitar_step3_name)
            }
            Text(
                text = stringResource(R.string.solicitar_step_indicator, stepName),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.solicitar_step_counter, step),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when (step) {
                1 -> StepOneSolicitud(
                    selectedCentroNombre = selectedCentroNombre,
                    centrosList = centrosList,
                    expandedDropdown = expandedDropdown,
                    onExpandedChange = { expandedDropdown = it },
                    onCentroSelect = { id, nombre ->
                        selectedCentroId = id
                        selectedCentroNombre = nombre
                        viewModel.cargarRecursosPorCentro(id)
                    },
                    descripcion = descripcion,
                    onDescripcionChange = { descripcion = it },
                    onNext = { step = 2 },
                    onCancel = onBack
                )
                2 -> StepTwoSolicitudCart(
                    articulos = articulos,
                    onIncrement = { art ->
                        if (art.cantidad < art.maxStock) {
                            articulos = articulos.map { if (it === art) it.copy(cantidad = it.cantidad + 1) else it }
                        } else {
                            android.widget.Toast.makeText(context, context.getString(R.string.solicitar_toast_max_stock), android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDecrement = { art ->
                        articulos = articulos.map { if (it === art) it.copy(cantidad = (it.cantidad - 1).coerceAtLeast(1)) else it }
                    },
                    onSetQuantity = { art, qty ->
                        articulos = articulos.map { if (it === art) it.copy(cantidad = qty.coerceIn(1, art.maxStock)) else it }
                    },
                    onRemove = { art ->
                        articulos = articulos.filter { it !== art }
                    },
                    onAddMore = { step = 3 },
                    onConfirm = {
                        isSubmitting = true
                        pubViewModel.enviarSolicitud(selectedCentroId, articulos, descripcion)
                    },
                    onBack = { step = 1 },
                    isSubmitting = isSubmitting,
                    error = error
                )
                3 -> StepThreeSolicitudCatalog(
                    buscarRecurso = buscarRecurso,
                    onSearchChange = { buscarRecurso = it },
                    categorias = categorias,
                    categoriaSeleccionada = categoriaSeleccionada,
                    onCategorySelect = { categoriaSeleccionada = it },
                    recursosFiltrados = recursosFiltrados,
                    articulosAgregados = articulos,
                    onAddResource = { recurso ->
                        if (recurso.cantidad <= 0) {
                            android.widget.Toast.makeText(context, context.getString(R.string.solicitar_toast_no_stock), android.widget.Toast.LENGTH_SHORT).show()
                        } else if (articulos.none { it.recursoId == recurso.id }) {
                            articulos = articulos + ArticuloSolicitud(
                                nombre = recurso.nombre,
                                cantidad = 1,
                                recursoId = recurso.id,
                                maxStock = recurso.cantidad
                            )
                        }
                    },
                    onFinish = { step = 2 }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepOneSolicitud(
    selectedCentroNombre: String,
    centrosList: List<com.example.acopiados.domain.model.CentroAcopio>,
    expandedDropdown: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onCentroSelect: (Long, String) -> Unit,
    descripcion: String,
    onDescripcionChange: (String) -> Unit,
    onNext: () -> Unit,
    onCancel: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.solicitar_step1_question), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFB71C1C))
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.solicitar_step1_center_label), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expandedDropdown,
            onExpandedChange = onExpandedChange
        ) {
            OutlinedTextField(
                value = selectedCentroNombre,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFE53935))
            )
            ExposedDropdownMenu(expanded = expandedDropdown, onDismissRequest = { onExpandedChange(false) }) {
                centrosList.forEach { centro ->
                    DropdownMenuItem(
                        text = { Text(centro.nombre) },
                        onClick = {
                            onCentroSelect(centro.id, centro.nombre)
                            onExpandedChange(false)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.solicitar_step1_motivo_label), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = descripcion,
            onValueChange = onDescripcionChange,
            placeholder = { Text(stringResource(R.string.solicitar_step1_motivo_placeholder)) },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(stringResource(R.string.btn_cancel)) }
            Button(
                onClick = onNext,
                enabled = selectedCentroNombre.isNotEmpty() && descripcion.isNotBlank(),
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) { Text(stringResource(R.string.donate_step1_btn_next)) }
        }
    }
}

@Composable
fun StepTwoSolicitudCart(
    articulos: List<ArticuloSolicitud>,
    onIncrement: (ArticuloSolicitud) -> Unit,
    onDecrement: (ArticuloSolicitud) -> Unit,
    onSetQuantity: (ArticuloSolicitud, Int) -> Unit,
    onRemove: (ArticuloSolicitud) -> Unit,
    onAddMore: () -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    isSubmitting: Boolean,
    error: String?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(stringResource(R.string.solicitar_step2_title_local), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFB71C1C))
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAddMore,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C).copy(alpha = 0.1f), contentColor = Color(0xFFB71C1C))
        ) {
            Icon(Icons.Default.AddCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.solicitar_step2_add_inventory), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (articulos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.solicitar_step2_empty_local), color = Color.Gray)
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(articulos.size) { index ->
                        val art = articulos[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(art.nombre, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.solicitar_max_stock, art.maxStock), fontSize = 10.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { onDecrement(art) }) { Icon(Icons.Default.Remove, contentDescription = null) }
                            var cantidadText by remember(art) { mutableStateOf(art.cantidad.toString()) }
                            LaunchedEffect(art.cantidad) { cantidadText = art.cantidad.toString() }
                            OutlinedTextField(
                                value = cantidadText,
                                onValueChange = { text ->
                                    val digits = text.filter { it.isDigit() }
                                    val n = digits.toIntOrNull()
                                    if (n != null && n >= 1) {
                                        val clamped = n.coerceAtMost(art.maxStock)
                                        cantidadText = clamped.toString()
                                        onSetQuantity(art, clamped)
                                    } else {
                                        cantidadText = digits
                                    }
                                },
                                modifier = Modifier.width(60.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            )
                            IconButton(onClick = { onIncrement(art) }) { Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFB71C1C)) }
                            IconButton(onClick = { onRemove(art) }) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray) }
                        }
                    }
                }
            }
        }

        error?.let { Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(vertical = 4.dp)) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 16.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(stringResource(R.string.btn_back)) }
            Button(
                onClick = onConfirm,
                enabled = articulos.isNotEmpty() && !isSubmitting,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                if (isSubmitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(stringResource(R.string.solicitar_step2_btn_confirm))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepThreeSolicitudCatalog(
    buscarRecurso: String,
    onSearchChange: (String) -> Unit,
    categorias: List<String>,
    categoriaSeleccionada: String,
    onCategorySelect: (String) -> Unit,
    recursosFiltrados: List<com.example.acopiados.domain.model.Recurso>,
    articulosAgregados: List<ArticuloSolicitud>,
    onAddResource: (com.example.acopiados.domain.model.Recurso) -> Unit,
    onFinish: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = buscarRecurso,
            onValueChange = onSearchChange,
            placeholder = { Text(stringResource(R.string.solicitar_step3_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categorias.size) { index ->
                val cat = categorias[index]
                FilterChip(
                    selected = categoriaSeleccionada == cat,
                    onClick = { onCategorySelect(cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFB71C1C),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (recursosFiltrados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.solicitar_step3_not_found_local), color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recursosFiltrados.size) { index ->
                        val rec = recursosFiltrados[index]
                        ResourceCatalogCard(
                            recurso = rec,
                            onAdd = { onAddResource(rec) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C))
        ) {
            Text(stringResource(R.string.solicitar_step3_review_btn_local, articulosAgregados.size))
        }
    }
}
