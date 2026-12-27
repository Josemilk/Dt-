package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CubaGeography
import com.example.ui.components.CategoryPickerField
import com.example.ui.components.CubanPhoneField
import com.example.ui.components.EcosystemBackground
import com.example.ui.components.LocationShareCard
import com.example.ui.components.ProvinceMunicipalitySelector
import com.example.ui.components.formatCubanPhone
import com.example.ui.theme.DtoMidnightNavy
import com.example.ui.theme.LocalAdaptiveLayout
import com.example.util.ImageStorageHelper
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessRegistrationScreen(
    onBack: () -> Unit,
    onSaveBusiness: (
        name: String,
        province: String,
        municipality: String,
        address: String,
        latitude: Double?,
        longitude: Double?,
        phone: String,
        category: String,
        description: String,
        imagePath: String?
    ) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var imagePath by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var province by remember { mutableStateOf(CubaGeography.provinces.first()) }
    var municipality by remember {
        mutableStateOf(CubaGeography.municipalitiesFor(CubaGeography.provinces.first()).first())
    }
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var phoneDigits by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ImageStorageHelper.copyUriToInternalStorage(context, uri)
            if (saved != null) imagePath = saved
        }
    }

    EcosystemBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { Text("Registro de Empresa o Negocio") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DtoMidnightNavy.copy(alpha = 0.78f),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val adaptive = LocalAdaptiveLayout.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = adaptive.maxFormWidth)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = adaptive.formHorizontalPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Optional Business Image
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("business_image_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (imagePath != null) {
                            AsyncImage(
                                model = File(imagePath!!),
                                contentDescription = "Imagen del negocio",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddAPhoto,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Imagen de la empresa o negocio",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (imagePath == null) {
                                    "Opcional • Toca para seleccionar una foto"
                                } else {
                                    "Imagen seleccionada • Toca para cambiar"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Nombre de la Empresa o negocio") },
                    leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("business_name_input")
                )

                ProvinceMunicipalitySelector(
                    selectedProvince = province,
                    selectedMunicipality = municipality,
                    onProvinceSelected = { province = it },
                    onMunicipalitySelected = { municipality = it }
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; errorMsg = null },
                    label = { Text("Dirección exacta") },
                    placeholder = { Text("Calle, número, entre calles, reparto...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("business_address_input")
                )

                LocationShareCard(
                    businessName = name,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    onLocationCaptured = { lat, lng ->
                        latitude = lat
                        longitude = lng
                    }
                )

                CubanPhoneField(
                    digits = phoneDigits,
                    onDigitsChange = { phoneDigits = it; errorMsg = null },
                    isError = errorMsg != null && phoneDigits.length != 8,
                    modifier = Modifier.testTag("business_phone_input")
                )

                CategoryPickerField(
                    selectedCategory = category,
                    onCategorySelected = { category = it; errorMsg = null }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Descripción de la empresa o negocio") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("business_description_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        when {
                            name.isBlank() -> errorMsg = "Ingresa el nombre de la empresa o negocio."
                            address.isBlank() -> errorMsg = "Ingresa la dirección de la empresa."
                            phoneDigits.length != 8 -> errorMsg = "Ingresa los 8 dígitos del teléfono después de +53."
                            category.isBlank() -> errorMsg = "Selecciona una categoría."
                            description.isBlank() -> errorMsg = "Agrega una breve descripción de tu negocio."
                            else -> onSaveBusiness(
                                name, province, municipality, address,
                                latitude, longitude, formatCubanPhone(phoneDigits),
                                category, description, imagePath
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_business_button")
                ) {
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserRegistrationScreen(
    onBack: () -> Unit,
    onSaveUser: (
        name: String,
        province: String,
        municipality: String,
        phone: String,
        profession: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("") }
    var province by remember { mutableStateOf(CubaGeography.provinces.first()) }
    var municipality by remember {
        mutableStateOf(CubaGeography.municipalitiesFor(CubaGeography.provinces.first()).first())
    }
    var phoneDigits by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    EcosystemBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { Text("Registro Trabajos y Ofertas") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DtoMidnightNavy.copy(alpha = 0.78f),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val adaptive = LocalAdaptiveLayout.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = adaptive.maxFormWidth)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = adaptive.formHorizontalPadding, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                        Column {
                            Text(
                                text = "Tu perfil de oportunidades",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Completa tus datos para explorar empleos, tiendas y activar alertas locales.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Su nombre") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_name_input")
                )

                ProvinceMunicipalitySelector(
                    selectedProvince = province,
                    selectedMunicipality = municipality,
                    onProvinceSelected = { province = it },
                    onMunicipalitySelected = { municipality = it }
                )

                CubanPhoneField(
                    digits = phoneDigits,
                    onDigitsChange = { phoneDigits = it; errorMsg = null },
                    isError = errorMsg != null && phoneDigits.length != 8,
                    modifier = Modifier.testTag("user_phone_input")
                )

                OutlinedTextField(
                    value = profession,
                    onValueChange = { profession = it; errorMsg = null },
                    label = { Text("Profesión u oficio") },
                    leadingIcon = { Icon(Icons.Filled.WorkOutline, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_profession_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        when {
                            name.isBlank() -> errorMsg = "Ingresa tu nombre."
                            phoneDigits.length != 8 -> errorMsg = "Ingresa los 8 dígitos del teléfono después de +53."
                            profession.isBlank() -> errorMsg = "Indica tu profesión."
                            else -> onSaveUser(name, province, municipality, formatCubanPhone(phoneDigits), profession)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_user_button")
                ) {
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
    }
}
