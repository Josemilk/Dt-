package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.AppCategories
import com.example.data.CubaGeography
import com.example.data.local.StoreRatingHistoryEntity
import com.example.data.mqtt.MqttConnectionState
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.StarGold
import com.example.ui.theme.SuccessGreen
import com.example.util.ExternalIntents
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy • hh:mm a", Locale("es", "CU"))
    return sdf.format(Date(timestamp))
}

fun categoryIcon(category: String): ImageVector = when (category) {
    "Comercio de venta de alimentos" -> Icons.Filled.Storefront
    "Restaurante, cafetería, pizzería" -> Icons.Filled.Restaurant
    "Almacén o depósito" -> Icons.Filled.Inventory2
    "Trabajos de Construcción" -> Icons.Filled.Construction
    "Jardinería" -> Icons.Filled.Yard
    "Carpintería" -> Icons.Filled.Build
    "Trabajos de Electricista" -> Icons.Filled.ElectricalServices
    "Cocinero, repostería" -> Icons.Filled.Restaurant
    "Salón de eventos" -> Icons.Filled.Celebration
    "Salón de belleza" -> Icons.Filled.FaceRetouchingNatural
    else -> Icons.Filled.Category
}

@Composable
fun MqttStatusPill(
    state: MqttConnectionState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, bgColor, fgColor, icon) = when (state) {
        is MqttConnectionState.Connected -> Quad(
            "MQTT TLS",
            EmeraldTertiary.copy(alpha = 0.14f),
            EmeraldTertiary,
            Icons.Filled.CloudDone
        )
        is MqttConnectionState.Connecting -> Quad(
            "Conectando...",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
            Icons.Filled.CloudDone
        )
        is MqttConnectionState.Error,
        is MqttConnectionState.Disconnected -> Quad(
            "Local",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.secondary,
            Icons.Filled.CloudOff
        )
    }

    Surface(
        onClick = onRetry,
        shape = RoundedCornerShape(50),
        color = bgColor,
        modifier = modifier.testTag("mqtt_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvinceMunicipalitySelector(
    selectedProvince: String,
    selectedMunicipality: String,
    onProvinceSelected: (String) -> Unit,
    onMunicipalitySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var provinceExpanded by remember { mutableStateOf(false) }
    var municipalityExpanded by remember { mutableStateOf(false) }
    val municipalities = remember(selectedProvince) {
        CubaGeography.municipalitiesFor(selectedProvince)
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExposedDropdownMenuBox(
            expanded = provinceExpanded,
            onExpandedChange = { provinceExpanded = !provinceExpanded }
        ) {
            OutlinedTextField(
                value = selectedProvince,
                onValueChange = {},
                readOnly = true,
                label = { Text("Provincia") },
                placeholder = { Text("Selecciona una provincia de Cuba") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = provinceExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .testTag("province_selector"),
                shape = RoundedCornerShape(14.dp)
            )
            ExposedDropdownMenu(
                expanded = provinceExpanded,
                onDismissRequest = { provinceExpanded = false }
            ) {
                CubaGeography.provinces.forEach { province ->
                    DropdownMenuItem(
                        text = { Text(province) },
                        onClick = {
                            onProvinceSelected(province)
                            val validMunicipalities = CubaGeography.municipalitiesFor(province)
                            if (selectedMunicipality !in validMunicipalities) {
                                onMunicipalitySelected(validMunicipalities.firstOrNull().orEmpty())
                            }
                            provinceExpanded = false
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = municipalityExpanded,
            onExpandedChange = {
                if (municipalities.isNotEmpty()) {
                    municipalityExpanded = !municipalityExpanded
                }
            }
        ) {
            OutlinedTextField(
                value = selectedMunicipality,
                onValueChange = {},
                readOnly = true,
                enabled = municipalities.isNotEmpty(),
                label = { Text("Municipio") },
                placeholder = { Text("Selecciona el municipio") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = municipalityExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .testTag("municipality_selector"),
                shape = RoundedCornerShape(14.dp)
            )
            ExposedDropdownMenu(
                expanded = municipalityExpanded,
                onDismissRequest = { municipalityExpanded = false }
            ) {
                municipalities.forEach { municipality ->
                    DropdownMenuItem(
                        text = { Text(municipality) },
                        onClick = {
                            onMunicipalitySelected(municipality)
                            municipalityExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPickerField(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría del negocio") },
            placeholder = { Text("Toca para elegir una categoría") },
            trailingIcon = {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Seleccionar categoría")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("business_category_field"),
            shape = RoundedCornerShape(14.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDialog = true }
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Selecciona la categoría") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppCategories.businessCategories.forEach { cat ->
                        val isSelected = cat == selectedCategory
                        Surface(
                            onClick = {
                                onCategorySelected(cat)
                                showDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            contentColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Seleccionada",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LocationShareCard(
    businessName: String,
    address: String,
    latitude: Double?,
    longitude: Double?,
    onLocationCaptured: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isFetching by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showEnableGpsDialog by remember { mutableStateOf(false) }
    var pendingGpsReturn by remember { mutableStateOf(false) }

    val isDeviceLocationEnabled = remember(context) {
        {
            val lm = context.getSystemService(LocationManager::class.java)
            lm != null && LocationManagerCompat.isLocationEnabled(lm)
        }
    }

    val fetchCurrentGps = remember(context) {
        {
            isFetching = true
            statusMessage = "Cargando ubicación GPS..."
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onLocationCaptured(loc.latitude, loc.longitude)
                        statusMessage = "Ubicación GPS cargada. Toca Guardar para guardarla."
                        isFetching = false
                    } else {
                        fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                            if (lastLoc != null) {
                                onLocationCaptured(lastLoc.latitude, lastLoc.longitude)
                                statusMessage = "Ubicación GPS cargada. Toca Guardar para guardarla."
                            } else {
                                statusMessage = "GPS sin señal aún. Muévete a un espacio abierto e inténtalo de nuevo."
                            }
                            isFetching = false
                        }.addOnFailureListener {
                            statusMessage = "No se pudo obtener la ubicación GPS."
                            isFetching = false
                        }
                    }
                }
                .addOnFailureListener {
                    statusMessage = "Error al obtener la ubicación GPS."
                    isFetching = false
                }
        }
    }

    val gpsResolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            fetchCurrentGps()
        } else {
            isFetching = false
            statusMessage = "Debes habilitar el GPS para registrar la ubicación."
            if (!isDeviceLocationEnabled()) {
                showEnableGpsDialog = true
            }
        }
    }

    val ensureGpsAndFetch = remember(context) {
        {
            isFetching = true
            statusMessage = "Verificando GPS..."
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L).build()
            val settingsRequest = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)
                .setAlwaysShow(true)
                .build()

            LocationServices.getSettingsClient(context)
                .checkLocationSettings(settingsRequest)
                .addOnSuccessListener {
                    fetchCurrentGps()
                }
                .addOnFailureListener { exception ->
                    if (exception is ResolvableApiException) {
                        try {
                            gpsResolutionLauncher.launch(
                                IntentSenderRequest.Builder(exception.resolution).build()
                            )
                        } catch (_: Exception) {
                            isFetching = false
                            showEnableGpsDialog = true
                        }
                    } else if (!isDeviceLocationEnabled()) {
                        isFetching = false
                        showEnableGpsDialog = true
                    } else {
                        fetchCurrentGps()
                    }
                }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && pendingGpsReturn) {
                pendingGpsReturn = false
                if (isDeviceLocationEnabled()) {
                    fetchCurrentGps()
                } else {
                    statusMessage = "El GPS sigue desactivado. Actívalo para registrar la ubicación."
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            ensureGpsAndFetch()
        } else {
            statusMessage = "Permiso de ubicación denegado. Habilítalo para registrar la ubicación GPS."
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (latitude != null && longitude != null) {
                Color(0xFF14533C).copy(alpha = 0.72f)
            } else {
                Color(0xFF56B0FF).copy(alpha = 0.42f)
            },
            contentColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (latitude != null && longitude != null) EmeraldTertiary.copy(alpha = 0.7f) else Color(0xFFC8E8FF).copy(alpha = 0.52f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (latitude != null) EmeraldTertiary else Color(0xFF1976F3)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (latitude != null && longitude != null) {
                            "Ubicación registrada"
                        } else {
                            "Registrar ubicación"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (latitude != null && longitude != null) {
                            "Lat: ${"%.5f".format(latitude)}, Lng: ${"%.5f".format(longitude)}"
                        } else {
                            "Habilita el GPS para guardar el enlace de ubicación hacia Google Maps o tu app de navegación."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECFF)
                    )
                }
            }

            if (latitude != null && longitude != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A245C),
                    border = BorderStroke(1.dp, EmeraldTertiary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ExternalIntents.buildGoogleMapsUrl(
                            latitude = latitude,
                            longitude = longitude,
                            label = businessName,
                            fallbackAddress = address
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9CD0FF),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val hasFine = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasFine || hasCoarse) {
                            ensureGpsAndFetch()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = !isFetching,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976F3),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF1976F3).copy(alpha = 0.6f),
                        disabledContentColor = Color.White
                    ),
                    modifier = Modifier.testTag("share_location_button")
                ) {
                    if (isFetching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Cargando GPS...", color = Color.White)
                    } else {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Registrar ubicación", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (latitude != null && longitude != null) {
                    OutlinedButton(
                        onClick = {
                            ExternalIntents.openGoogleMaps(
                                context = context,
                                latitude = latitude,
                                longitude = longitude,
                                label = businessName.ifBlank { "Mi Negocio" },
                                fallbackAddress = address
                            )
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("open_map_preview_button")
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ver ubicación", color = Color.White)
                    }
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB8EC2E)
                )
            }
        }
    }

    if (showEnableGpsDialog) {
        AlertDialog(
            onDismissRequest = { showEnableGpsDialog = false },
            title = { Text("Habilitar GPS") },
            text = {
                Text(
                    "Para registrar la ubicación de tu empresa o negocio debes habilitar el GPS del dispositivo. Cuando cargue la ubicación, toca Guardar."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEnableGpsDialog = false
                        pendingGpsReturn = true
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) {
                            pendingGpsReturn = false
                            statusMessage = "Activa el GPS desde los ajustes del teléfono."
                        }
                    }
                ) {
                    Text("Activar GPS")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEnableGpsDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ContactActionRow(
    phone: String,
    prefillMessage: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = { ExternalIntents.dialPhone(context, phone) },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .size(48.dp)
                .testTag("contact_phone_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Llamar por teléfono",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Surface(
            onClick = { ExternalIntents.openWhatsApp(context, phone, prefillMessage) },
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .size(48.dp)
                .testTag("contact_whatsapp_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.ic_whatsapp),
                    contentDescription = "Contactar por WhatsApp",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
            }
        }

        Surface(
            onClick = { ExternalIntents.sendSms(context, phone, prefillMessage) },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .size(48.dp)
                .testTag("contact_sms_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Sms,
                    contentDescription = "Enviar SMS",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun RatingStarsDisplay(
    rating: Float,
    ratingCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 1..5) {
            val filled = rating >= i - 0.3f
            Icon(
                imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (filled) StarGold else Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (ratingCount > 0) "${"%.1f".format(rating)} ($ratingCount)" else "Sin valorar",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFE0ECFF)
        )
    }
}

@Composable
fun InteractiveStarRatingBar(
    selectedStars: Int,
    onStarsSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            IconButton(
                onClick = { onStarsSelected(i) },
                modifier = Modifier.testTag("star_rate_$i")
            ) {
                Icon(
                    imageVector = if (i <= selectedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "$i estrellas",
                    tint = if (i <= selectedStars) StarGold else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreRatingTrendCard(
    averageRating: Float,
    totalReviews: Int,
    history: List<StoreRatingHistoryEntity>,
    modifier: Modifier = Modifier
) {
    val points = remember(history, averageRating) {
        when {
            history.size >= 2 -> history.takeLast(12).map { it.averageRating }
            history.size == 1 -> listOf(history.first().averageRating, history.first().averageRating)
            averageRating > 0f -> listOf(averageRating, averageRating)
            else -> emptyList()
        }
    }

    val delta = remember(points) {
        if (points.size >= 2) points.last() - points[points.size - 2] else 0f
    }

    val (trendText, trendColor, trendIcon) = when {
        totalReviews == 0 -> Triple("Sin valoraciones aún", Color(0xFFE0ECFF), Icons.AutoMirrored.Filled.TrendingFlat)
        delta > 0.02f -> Triple("Subió +${"%.2f".format(delta)}", Color(0xFFB8EC2E), Icons.AutoMirrored.Filled.TrendingUp)
        delta < -0.02f -> Triple("Bajó ${"%.2f".format(delta)}", Color(0xFFFF8A80), Icons.AutoMirrored.Filled.TrendingDown)
        else -> Triple("Valoración estable", Color(0xFF9CD0FF), Icons.AutoMirrored.Filled.TrendingFlat)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
            contentColor = Color.White
        ),
        border = BorderStroke(1.2.dp, Color(0xFFC8E8FF).copy(alpha = 0.54f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        text = "Valoración de tu tienda",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$totalReviews valoraciones acumuladas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECFF)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A245C).copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = trendText,
                            style = MaterialTheme.typography.labelMedium,
                            color = trendColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (totalReviews > 0) "${"%.1f".format(averageRating)}" else "0.0",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    RatingStarsDisplay(rating = averageRating, ratingCount = totalReviews)
                }
            }

            val lineColor = Color(0xFFB8EC2E)
            val fillStart = Color(0xFFB8EC2E).copy(alpha = 0.30f)
            val gridColor = Color.White.copy(alpha = 0.22f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B255E).copy(alpha = 0.60f))
                    .padding(12.dp)
            ) {
                if (points.isEmpty()) {
                    Text(
                        text = "Aquí verás la gráfica cuando los usuarios valoren tus productos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECFF),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Horizontal reference lines (1..5 stars)
                        for (level in 1..4) {
                            val y = h - (level / 5f) * h
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val stepX = if (points.size > 1) w / (points.size - 1) else w
                        val coords = points.mapIndexed { idx, value ->
                            val clamped = value.coerceIn(0f, 5f)
                            val x = idx * stepX
                            val y = h - (clamped / 5f) * (h * 0.86f) - h * 0.07f
                            Offset(x, y)
                        }

                        val linePath = Path().apply {
                            coords.forEachIndexed { idx, pt ->
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                        }

                        val areaPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().x, h)
                            lineTo(coords.first().x, h)
                            close()
                        }

                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                listOf(fillStart, Color.Transparent)
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        coords.forEach { pt ->
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = lineColor,
                                radius = 3.2.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EcosystemBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_ecosystem_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        content()
    }
}

@Composable
fun CrystalGlassCard(
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 20f,
    fillHeight: Boolean = false,
    borderBrush: Brush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.78f),
            Color(0xFF9CD0FF).copy(alpha = 0.36f),
            Color(0xFF5CA6FF).copy(alpha = 0.22f)
        )
    ),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadiusDp.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 850f
        ),
        label = "crystal_card_press"
    )

    Box(
        modifier = modifier
            .padding(bottom = 9.dp)
            .drawBehind {
                val r = cornerRadiusDp.dp.toPx()
                val farOffsetY = (8f - 5.5f * pressProgress).dp.toPx()
                val midOffsetY = (5f - 3.5f * pressProgress).dp.toPx()
                val edgeOffsetY = (2.8f - 2.3f * pressProgress).dp.toPx()
                val shadowExpand = (2f - 1.5f * pressProgress).dp.toPx()

                // Far ambient floating shadow
                drawRoundRect(
                    color = Color(0xFF000412).copy(alpha = 0.44f - 0.16f * pressProgress),
                    topLeft = Offset(-shadowExpand, farOffsetY),
                    size = Size(size.width + shadowExpand * 2f, size.height),
                    cornerRadius = CornerRadius(r + shadowExpand, r + shadowExpand)
                )
                // Mid soft shadow
                drawRoundRect(
                    color = Color(0xFF00061C).copy(alpha = 0.54f - 0.12f * pressProgress),
                    topLeft = Offset(0f, midOffsetY),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(r, r)
                )
                // 3D glass slab bottom thickness edge (compresses as keycap sinks)
                drawRoundRect(
                    color = Color(0xFF0A2E75).copy(alpha = 0.90f),
                    topLeft = Offset(0f, edgeOffsetY + (4.5f * pressProgress).dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
                // Subtle luminous edge highlight around the floating card
                drawRoundRect(
                    color = Color(0xFF72BAFF).copy(alpha = 0.20f * (1f - 0.6f * pressProgress)),
                    topLeft = Offset(-1.dp.toPx(), -1.dp.toPx()),
                    size = Size(size.width + 2.dp.toPx(), size.height + 2.dp.toPx()),
                    cornerRadius = CornerRadius(r + 1.dp.toPx(), r + 1.dp.toPx())
                )
            }
    ) {
        val sizeMod = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
        val keycapMotionMod = sizeMod.graphicsLayer {
            translationY = (4.5f * pressProgress).dp.toPx()
            val scale = 1f - 0.026f * pressProgress
            scaleX = scale
            scaleY = scale
        }
        val innerModifier = sizeMod
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF7EC8FF).copy(alpha = 0.42f - 0.06f * pressProgress),
                        Color(0xFF4CA2FF).copy(alpha = 0.38f),
                        Color(0xFF2E7EEF).copy(alpha = 0.44f + 0.08f * pressProgress)
                    )
                )
            )
            .background(
                Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.26f * (1f - 0.55f * pressProgress)),
                    0.45f to Color.White.copy(alpha = 0.06f * (1f - 0.5f * pressProgress)),
                    1.0f to Color(0xFF061E54).copy(alpha = 0.18f * pressProgress)
                )
            )

        if (onClick != null) {
            Surface(
                onClick = onClick,
                interactionSource = interactionSource,
                shape = shape,
                color = Color.Transparent,
                contentColor = Color.White,
                border = BorderStroke(1.3.dp, borderBrush),
                modifier = keycapMotionMod
            ) {
                Box(modifier = innerModifier, content = content)
            }
        } else {
            Surface(
                shape = shape,
                color = Color.Transparent,
                contentColor = Color.White,
                border = BorderStroke(1.3.dp, borderBrush),
                modifier = keycapMotionMod
            ) {
                Box(modifier = innerModifier, content = content)
            }
        }
    }
}

@Composable
fun TermsAndConditionsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.terms_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.terms_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Entendido")
            }
        }
    )
}

fun extractEightCubanDigits(storedPhone: String): String {
    val digits = storedPhone.filter { it.isDigit() }
    return when {
        digits.startsWith("53") && digits.length > 8 -> digits.drop(2).take(8)
        else -> digits.take(8)
    }
}

fun formatCubanPhone(eightDigits: String): String {
    val clean = eightDigits.filter { it.isDigit() }.take(8)
    return "+53 $clean"
}

@Composable
fun CubanPhoneField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Número de teléfono",
    isError: Boolean = false
) {
    OutlinedTextField(
        value = digits,
        onValueChange = { input ->
            onDigitsChange(input.filter { it.isDigit() }.take(8))
        },
        label = { Text(label) },
        leadingIcon = {
            Icon(Icons.Filled.Call, contentDescription = null)
        },
        prefix = {
            Text(
                text = "+53 ",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        placeholder = { Text("51234567") },
        supportingText = {
            Text(
                text = "Formato +53 xxxxxxxx (${digits.length}/8 dígitos)",
                style = MaterialTheme.typography.labelSmall
            )
        },
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    )
}
