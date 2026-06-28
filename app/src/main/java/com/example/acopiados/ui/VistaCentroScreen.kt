package com.example.acopiados.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.example.acopiados.R
import com.example.acopiados.domain.model.CentroMetricas
import com.example.acopiados.domain.model.EstadoCentro
import com.example.acopiados.domain.model.Publicacion
import com.example.acopiados.ui.centros.CentroAcopioViewModel
import com.example.acopiados.ui.centros.CentroDetalleUiState
import com.example.acopiados.ui.centros.CentroMetricasUiState
import com.example.acopiados.ui.centros.SubscriptionViewModel
import com.example.acopiados.ui.publicaciones.PublicacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VistaCentroScreen(
    centroId: Long,
    onDonar: (Long) -> Unit,
    onSolicitar: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: CentroAcopioViewModel = hiltViewModel(),
    pubViewModel: PublicacionViewModel = hiltViewModel(),
    subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
) {
    val uiState by viewModel.centroDetalle.collectAsState()
    val posts by pubViewModel.posts.collectAsState()
    val postsLoading by pubViewModel.isLoading.collectAsState()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    val subscriptionLoading by subscriptionViewModel.isLoading.collectAsState()
    val metricasState by viewModel.metricas.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, centroId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.obtenerDetalle(centroId)
                viewModel.obtenerMetricas(centroId)
                pubViewModel.cargarPosts(centroId)
                subscriptionViewModel.checkSubscription(centroId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        // Fire immediately if already resumed (observer would miss a past ON_RESUME event)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.obtenerDetalle(centroId)
            viewModel.obtenerMetricas(centroId)
            pubViewModel.cargarPosts(centroId)
            subscriptionViewModel.checkSubscription(centroId)
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    var prevLoading by remember { mutableStateOf(false) }
    LaunchedEffect(subscriptionLoading) {
        if (prevLoading && !subscriptionLoading) {
            viewModel.obtenerMetricas(centroId)
        }
        prevLoading = subscriptionLoading
    }

    val totalComments = remember(posts) { posts.sumOf { it.comentarios.size } }
    var prevCommentsCount by remember { mutableStateOf(-1) }
    LaunchedEffect(totalComments) {
        if (prevCommentsCount != -1 && totalComments > prevCommentsCount) {
            viewModel.obtenerMetricas(centroId)
        }
        prevCommentsCount = totalComments
    }

    when (val state = uiState) {
        is CentroDetalleUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(BackgroundLight),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = IndigoBar)
            }
        }

        is CentroDetalleUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().background(BackgroundLight),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = state.message, color = Color.Red, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.obtenerDetalle(centroId) }) {
                        Text(stringResource(R.string.vista_centro_reintentar))
                    }
                }
            }
        }

        is CentroDetalleUiState.Success -> {
            if (state.data.id != centroId) return

            val centro = state.data
            val (statusLabel, statusColor, statusBg) = when (centro.estado) {
                EstadoCentro.ABIERTO -> Triple("Abierto", Color(0xFF69F0AE), Color(0xFF00C853).copy(alpha = 0.25f))
                EstadoCentro.LLENO -> Triple("Lleno", Color(0xFFFFD740), Color(0xFFFFC400).copy(alpha = 0.25f))
                EstadoCentro.CERRADO -> Triple("Cerrado", Color(0xFFFF5252), Color(0xFFD50000).copy(alpha = 0.25f))
            }

            Scaffold(
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { subscriptionViewModel.toggleSubscription(centro.id) },
                            enabled = !subscriptionLoading,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isSubscribed) IndigoBar else IndigoDark,
                                containerColor = if (isSubscribed) IndigoBar.copy(alpha = 0.08f) else Color.Transparent
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSubscribed) IndigoBar else IndigoDark
                            )
                        ) {
                            Icon(
                                if (isSubscribed) Icons.Default.Notifications else Icons.Outlined.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                stringResource(if (isSubscribed) R.string.btn_subscribed else R.string.btn_subscribe),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { onSolicitar(centro.id) },
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedAccent),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, RedAccent)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.vista_btn_solicitar), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = { onDonar(centro.id) },
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_donate), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundLight)
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // TopBar con botón back real
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IndigoDark)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                        }
                        Text(stringResource(R.string.vista_centro_screen_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    // Hero con gradiente
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(IndigoDark, IndigoBar)))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Store, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        centro.nombre,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Surface(shape = RoundedCornerShape(10.dp), color = statusBg) {
                                        Text(
                                            statusLabel,
                                            color = statusColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                InfoPill(icon = Icons.Default.LocationOn, text = centro.ubicacion)
                                InfoPill(icon = Icons.Default.Schedule, text = centro.horario ?: stringResource(R.string.vista_centro_no_informado))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val capacidadText = when {
                                centro.capacidad == null -> "Desconocida"
                                centro.capacidad > 100 -> "Alta"
                                centro.capacidad > 30 -> "Media"
                                else -> "Baja"
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                InfoPill(icon = Icons.Default.Phone, text = centro.telefono ?: stringResource(R.string.vista_centro_no_informado))
                                InfoPill(icon = Icons.Default.Person, text = stringResource(R.string.vista_centro_capacidad, capacidadText))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                            ) {
                                Text(
                                    centro.descripcion ?: stringResource(R.string.vista_centro_sin_descripcion),
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    lineHeight = 19.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    MetricasRendimientoSection(
                        uiState = metricasState,
                        onRetry = { viewModel.obtenerMetricas(centroId) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sección publicaciones
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Article, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.vista_centro_publicaciones),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = IndigoDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (postsLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = IndigoBar, modifier = Modifier.size(28.dp))
                        }
                    } else if (posts.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Inbox, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(stringResource(R.string.vista_centro_no_publicaciones), color = Color.Gray, fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            posts.forEach { post ->
                                PostCard(post = post, onComentarSubmit = { body ->
                                    pubViewModel.comentar(post.id, body)
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MetricasRendimientoSection(
    uiState: CentroMetricasUiState,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Article, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                stringResource(R.string.metricas_title),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = IndigoDark
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (uiState) {
            is CentroMetricasUiState.Loading -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = IndigoBar, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.metricas_loading), color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }

            is CentroMetricasUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            uiState.message,
                            modifier = Modifier.weight(1f),
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                        TextButton(onClick = onRetry) {
                            Text(stringResource(R.string.vista_centro_reintentar), color = IndigoBar)
                        }
                    }
                }
            }

            is CentroMetricasUiState.Success -> {
                MetricasGrid(metricas = uiState.data)
            }
        }
    }
}

@Composable
private fun MetricasGrid(metricas: CentroMetricas) {
    val items = listOf(
        MetricaItem(Icons.Default.Article, stringResource(R.string.metricas_publicaciones), metricas.publicaciones),
        MetricaItem(Icons.Default.Comment, stringResource(R.string.metricas_comentarios), metricas.comentarios),
        MetricaItem(Icons.Default.Favorite, stringResource(R.string.metricas_donaciones), metricas.donaciones),
        MetricaItem(Icons.AutoMirrored.Filled.HelpOutline, stringResource(R.string.metricas_solicitudes), metricas.solicitudes),
        MetricaItem(Icons.Default.Notifications, stringResource(R.string.metricas_suscripciones), metricas.suscripciones),
        MetricaItem(Icons.Default.ThumbUp, stringResource(R.string.metricas_reacciones), metricas.reacciones),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { item ->
                    MetricaCard(item = item, modifier = Modifier.weight(1f))
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetricaCard(item: MetricaItem, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.heightIn(min = 78.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(IndigoBar.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.value.formatMetricValue(),
                    color = IndigoDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    item.label,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class MetricaItem(
    val icon: ImageVector,
    val label: String,
    val value: Long,
)

private fun Long.formatMetricValue(): String = when {
    this >= 1_000_000 -> {
        val value = this / 1_000_000.0
        if (value % 1.0 == 0.0) "${value.toLong()}M" else String.format(java.util.Locale.US, "%.1fM", value)
    }
    this >= 1_000 -> {
        val value = this / 1_000.0
        if (value % 1.0 == 0.0) "${value.toLong()}K" else String.format(java.util.Locale.US, "%.1fK", value)
    }
    else -> toString()
}

@Composable
private fun PostCard(post: Publicacion, onComentarSubmit: (String) -> Unit) {
    var expandirComentarios by remember { mutableStateOf(false) }
    var nuevoComentario by remember { mutableStateOf("") }
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Autor y fecha
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(IndigoBar),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        post.autorNombre.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(post.autorNombre, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = IndigoDark)
                    post.fechaCreacion?.take(10)?.let {
                        Text(it, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(post.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF212121))
            Spacer(modifier = Modifier.height(4.dp))
            Text(post.contenido, fontSize = 13.sp, color = Color(0xFF424242), lineHeight = 19.sp)

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = Color(0xFFF0F0F0))

            Spacer(modifier = Modifier.height(6.dp))

            // Interacciones: Like y Comentarios
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            isLiked = !isLiked
                            likeCount = if (isLiked) likeCount + 1 else maxOf(0, likeCount - 1)
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = null,
                        tint = if (isLiked) IndigoBar else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "$likeCount",
                        fontSize = 12.sp,
                        color = if (isLiked) IndigoBar else Color.Gray
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expandirComentarios = !expandirComentarios }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Comment,
                        contentDescription = null,
                        tint = if (expandirComentarios) IndigoBar else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${post.comentarios.size} comentario${if (post.comentarios.size != 1) "s" else ""}",
                        fontSize = 12.sp,
                        color = if (expandirComentarios) IndigoBar else Color.Gray
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    if (expandirComentarios) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expandirComentarios) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFEEEEEE))

                    post.comentarios.forEach { comentario ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8EAF6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    comentario.autorNombre.take(1).uppercase(),
                                    color = IndigoBar,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    comentario.autorNombre,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IndigoDark
                                )
                                Text(comentario.body, fontSize = 12.sp, color = Color(0xFF424242), lineHeight = 17.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Input nuevo comentario
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = nuevoComentario,
                            onValueChange = { nuevoComentario = it },
                            placeholder = { Text(stringResource(R.string.vista_comment_placeholder), fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IndigoBar,
                                unfocusedBorderColor = Color.LightGray
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (nuevoComentario.isNotBlank()) {
                                    onComentarSubmit(nuevoComentario.trim())
                                    nuevoComentario = ""
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (nuevoComentario.isNotBlank()) IndigoBar else Color.LightGray)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.cd_send),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
    }
}
