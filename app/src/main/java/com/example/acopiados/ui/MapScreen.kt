package com.example.acopiados.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acopiados.R
import com.example.acopiados.ui.centros.CentroAcopioViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

private val CONCEPCION = GeoPoint(-36.8201, -73.0444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onCentroClick: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: CentroAcopioViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var locationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }

    val centros by viewModel.centros.collectAsState()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        }
    )

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            launcher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    LaunchedEffect(centros, mapView) {
        val map = mapView ?: return@LaunchedEffect
        val markersToRemove = map.overlays.filterIsInstance<Marker>()
        map.overlays.removeAll(markersToRemove)

        centros.forEach { centro ->
            val marker = Marker(map)
            marker.position = GeoPoint(centro.latitud, centro.longitud)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = centro.nombre
            marker.snippet = centro.capacidad?.let { "Capacidad: $it personas" }
            marker.setOnMarkerClickListener { _, _ ->
                onCentroClick(centro.id)
                true
            }
            map.overlays.add(marker)
        }
        map.invalidate()
    }

    // Usamos Box para que el mapa esté realmente de fondo y la barra arriba
    Box(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        
        val scaffoldState = rememberBottomSheetScaffoldState()
        
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = 240.dp,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetContainerColor = Color.White,
            sheetShadowElevation = 10.dp,
            sheetContent = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        stringResource(R.string.map_list_title),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = IndigoDark,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp),
                        contentPadding = PaddingValues(bottom = 40.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(centros) { centro ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCentroClick(centro.id) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(IndigoBar.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Store, contentDescription = null, tint = IndigoBar, modifier = Modifier.size(24.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(centro.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1C1E))
                                    Text(centro.ubicacion, fontSize = 12.sp, color = Color.Gray)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = GreenAccent.copy(alpha = 0.1f)) {
                                    Text(
                                        "Cap: ${centro.capacidad ?: "N/A"}",
                                        fontSize = 10.sp,
                                        color = GreenDark,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            // El contenido del Scaffold es el Mapa, que ocupa todo el fondo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding())
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(14.5)
                            controller.setCenter(CONCEPCION)

                            val overlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                            overlay.enableMyLocation()
                            overlays.add(overlay)
                            locationOverlay = overlay
                            mapView = this
                        }
                    }
                )

                FloatingActionButton(
                    onClick = {
                        locationOverlay?.let { overlay ->
                            val myLoc = overlay.myLocation
                            if (myLoc != null) mapView?.controller?.animateTo(myLoc)
                            else overlay.enableFollowLocation()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp),
                    containerColor = IndigoBar,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.map_my_location))
                }
            }
        }

        // BARRA SUPERIOR: La dibujamos FUERA del Scaffold para que siempre esté encima de todo (Z-index superior)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(IndigoDark, IndigoBar)))
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.btn_back), tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(stringResource(R.string.map_title), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(stringResource(R.string.map_subtitle), fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(GreenAccent))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.map_active_count, centros.size),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
