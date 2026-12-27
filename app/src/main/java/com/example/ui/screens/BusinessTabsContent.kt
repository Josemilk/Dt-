package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppCategories
import com.example.data.CubaConectaRepository
import com.example.data.local.BusinessEntity
import com.example.data.local.JobOfferEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductReviewEntity
import com.example.data.local.StoreRatingHistoryEntity
import com.example.ui.components.RatingStarsDisplay
import com.example.ui.components.StoreRatingTrendCard
import com.example.ui.components.formatDateTime
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldTertiary
import com.example.util.ExternalIntents
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun BusinessOffersTab(
    business: BusinessEntity?,
    offers: List<JobOfferEntity>,
    onPublishOrEditOffer: (offerId: String?, title: String, description: String) -> Unit,
    onCancelOffer: (offerId: String) -> Unit
) {
    val context = LocalContext.current
    var showOfferDialog by remember { mutableStateOf(false) }
    var editingOffer by remember { mutableStateOf<JobOfferEntity?>(null) }
    var expandedOfferId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF56B0FF).copy(alpha = 0.42f),
                contentColor = Color.White,
                border = BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.52f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ofertas de empleo activas (${offers.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toca cualquier tarjeta para ver detalles, editar o cerrar la plaza.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0ECFF)
                        )
                    }
                }
            }

            if (offers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkOutline,
                            contentDescription = null,
                            tint = Color(0xFFB3D4FF),
                            modifier = Modifier.size(60.dp)
                        )
                        Text(
                            text = "Aún no has publicado ofertas laborales",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                editingOffer = null
                                showOfferDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1976F3),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("empty_create_offer_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("Publicar primera oferta", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(offers, key = { it.id }) { offer ->
                        val isExpanded = expandedOfferId == offer.id
                        Card(
                            onClick = {
                                expandedOfferId = if (isExpanded) null else offer.id
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                                contentColor = Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isExpanded) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.30f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("biz_offer_card_${offer.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Compact rectangular header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = offer.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = if (isExpanded) 3 else 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatDateTime(offer.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE0ECFF)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (isExpanded) "Contraer" else "Expandir",
                                        tint = Color.White
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                                        if (offer.description.isNotBlank()) {
                                            Text(
                                                text = offer.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White
                                            )
                                        }

                                        // Address + Location responsive wrap
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Dirección: ${offer.address}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFE0ECFF),
                                                modifier = Modifier
                                                    .align(Alignment.CenterVertically)
                                                    .padding(end = 8.dp)
                                            )
                                            Surface(
                                                onClick = {
                                                    ExternalIntents.openGoogleMaps(
                                                        context = context,
                                                        latitude = offer.latitude,
                                                        longitude = offer.longitude,
                                                        label = offer.businessName,
                                                        fallbackAddress = offer.address
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFF0A245C).copy(alpha = 0.65f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Filled.LocationOn,
                                                        contentDescription = "Abrir ubicación",
                                                        tint = Color(0xFFB8EC2E),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Ubicación",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFB8EC2E),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Phone,
                                                contentDescription = null,
                                                tint = Color(0xFF9CD0FF),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Contacto: ${offer.phone}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = { onCancelOffer(offer.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFD6E9FF),
                                                    contentColor = Color(0xFFB91C1C)
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("cancel_offer_button_${offer.id}")
                                            ) {
                                                Icon(
                                                    Icons.Filled.Cancel,
                                                    contentDescription = null,
                                                    tint = Color(0xFFB91C1C),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    "Cancelar oferta",
                                                    color = Color(0xFFB91C1C),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    editingOffer = offer
                                                    showOfferDialog = true
                                                },
                                                modifier = Modifier.testTag("edit_offer_button_${offer.id}")
                                            ) {
                                                Icon(
                                                    Icons.Filled.Edit,
                                                    contentDescription = "Editar oferta",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingOffer = null
                showOfferDialog = true
            },
            containerColor = CoralSecondary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_new_offer")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Nueva oferta laboral")
        }
    }

    if (showOfferDialog) {
        JobOfferEditorDialog(
            initialOffer = editingOffer,
            business = business,
            onDismiss = { showOfferDialog = false },
            onSave = { title, desc ->
                onPublishOrEditOffer(editingOffer?.id, title, desc)
                showOfferDialog = false
            }
        )
    }
}

@Composable
private fun JobOfferEditorDialog(
    initialOffer: JobOfferEntity?,
    business: BusinessEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String) -> Unit
) {
    var title by remember(initialOffer) { mutableStateOf(initialOffer?.title.orEmpty()) }
    var description by remember(initialOffer) { mutableStateOf(initialOffer?.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialOffer == null) "Nueva oferta de trabajo" else "Editar oferta") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Oferta o puesto laboral") },
                    placeholder = { Text("Ej: Dependiente, Cocinero, Electricista...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detalles / horario / salario (opcional)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_desc_input")
                )
                if (business != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "Se incluirá automáticamente:\n• Dirección: ${business.address}, ${business.municipality}\n• Teléfono: ${business.phone}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, description) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_offer_dialog_button")
            ) {
                Text(if (initialOffer == null) "Publicar" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BusinessProductsTab(
    products: List<ProductEntity>,
    onPublishOrUpdateProduct: (
        productId: String?,
        title: String,
        description: String,
        priceText: String,
        category: String,
        otherCategoryDetail: String,
        measureUnit: String,
        measureValue: String,
        imagePaths: List<String>
    ) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val titleFocusRequester = remember { FocusRequester() }

    var editingProductId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AppCategories.productCategories.first()) }
    var otherCategoryDetail by remember { mutableStateOf("") }
    var measureUnit by remember { mutableStateOf(AppCategories.measureUnits.first()) }
    var measureValue by remember { mutableStateOf("") }
    var cmLength by remember { mutableStateOf("") }
    var cmHeight by remember { mutableStateOf("") }
    var cmWidth by remember { mutableStateOf("") }
    val selectedImages = remember { mutableStateListOf<String>() }
    var catExpanded by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        uris.forEach { uri ->
            ImageStorageHelper.copyUriToInternalStorage(context, uri)?.let { path ->
                selectedImages.add(path)
            }
        }
    }

    fun resetForm() {
        editingProductId = null
        title = ""
        priceText = ""
        description = ""
        category = AppCategories.productCategories.first()
        otherCategoryDetail = ""
        measureUnit = AppCategories.measureUnits.first()
        measureValue = ""
        cmLength = ""
        cmHeight = ""
        cmWidth = ""
        selectedImages.clear()
        formError = null
    }

    fun startNewProductForm() {
        resetForm()
        scope.launch {
            scrollState.animateScrollTo(0)
            try {
                titleFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    fun loadForEdit(product: ProductEntity) {
        editingProductId = product.id
        title = product.title
        priceText = product.priceText
        description = product.description
        category = product.category
        otherCategoryDetail = product.otherCategoryDetail
        measureUnit = product.measureUnit
        if (product.measureUnit == "Centímetros") {
            val parts = product.measureValue.split("x", "×").map { it.trim() }
            cmLength = parts.getOrNull(0).orEmpty()
            cmHeight = parts.getOrNull(1).orEmpty()
            cmWidth = parts.getOrNull(2).orEmpty()
            measureValue = ""
        } else {
            measureValue = product.measureValue
            cmLength = ""; cmHeight = ""; cmWidth = ""
        }
        selectedImages.clear()
        selectedImages.addAll(
            product.imagePathsJoined.split(CubaConectaRepository.IMAGE_DELIMITER).filter { it.isNotBlank() }
        )
        formError = null
        scope.launch { scrollState.animateScrollTo(0) }
    }

    BackHandler(enabled = editingProductId != null) {
        resetForm()
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Temu / AliExpress vibrant header banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(CoralSecondary, Color(0xFFFF8F00))
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Sell,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editingProductId == null) "Publicar producto o servicio" else "Editando producto",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sube varias fotos, medidas y detalles para atraer compradores.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Photo Upload Strip
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                contentColor = Color.White
            ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Fotos del producto (${selectedImages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    FilledTonalButtonCompat(
                        onClick = {
                            multiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        testTag = "add_product_photos_button"
                    )
                }

                if (selectedImages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(selectedImages) { path ->
                            Box(modifier = Modifier.size(88.dp)) {
                                AsyncImage(
                                    model = File(path),
                                    contentDescription = "Foto producto",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Surface(
                                    onClick = { selectedImages.remove(path) },
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "Quitar foto",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; formError = null },
            label = { Text("Nombre del producto o servicio") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(titleFocusRequester)
                .testTag("product_title_input")
        )

        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it },
            label = { Text("Precio (ej: 850 CUP / 12 USD)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("product_price_input")
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it; formError = null },
            label = { Text("Descripción del producto") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("product_desc_input")
        )

        // Category dropdown
        ExposedDropdownMenuBox(
            expanded = catExpanded,
            onExpandedChange = { catExpanded = !catExpanded }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoría del producto") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .testTag("product_category_selector")
            )
            ExposedDropdownMenu(
                expanded = catExpanded,
                onDismissRequest = { catExpanded = false }
            ) {
                AppCategories.productCategories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            category = cat
                            catExpanded = false
                        }
                    )
                }
            }
        }

        if (category == "Otros") {
            OutlinedTextField(
                value = otherCategoryDetail,
                onValueChange = { otherCategoryDetail = it },
                label = { Text("Breve descripción que lo identifique") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_other_cat_input")
            )
        }

        // Weight or Dimensions
        Text(
            text = "Peso o medidas del producto",
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppCategories.measureUnits.forEach { unit ->
                FilterChip(
                    selected = measureUnit == unit,
                    onClick = { measureUnit = unit },
                    label = {
                        Text(
                            if (unit == "Centímetros") "Cm (L×Al×An)" else unit
                        )
                    }
                )
            }
        }

        if (measureUnit == "Centímetros") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = cmLength,
                    onValueChange = { cmLength = it },
                    label = { Text("Largo") },
                    placeholder = { Text("cm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cmHeight,
                    onValueChange = { cmHeight = it },
                    label = { Text("Alto") },
                    placeholder = { Text("cm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cmWidth,
                    onValueChange = { cmWidth = it },
                    label = { Text("Ancho") },
                    placeholder = { Text("cm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            OutlinedTextField(
                value = measureValue,
                onValueChange = { measureValue = it },
                label = { Text("Cantidad en $measureUnit") },
                placeholder = { Text("Ej: 500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_measure_input")
            )
        }

        if (formError != null) {
            Text(
                text = formError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        val publishAction = {
            val computedMeasure = if (measureUnit == "Centímetros") {
                listOf(cmLength.trim(), cmHeight.trim(), cmWidth.trim())
                    .filter { it.isNotBlank() }
                    .joinToString(" × ")
            } else {
                measureValue.trim()
            }
            when {
                title.isBlank() -> formError = "Ingresa el nombre del producto."
                description.isBlank() -> formError = "Agrega una descripción del producto."
                category == "Otros" && otherCategoryDetail.isBlank() ->
                    formError = "Especifica brevemente la categoría en Otros."
                else -> {
                    onPublishOrUpdateProduct(
                        editingProductId,
                        title,
                        description,
                        priceText,
                        category,
                        otherCategoryDetail,
                        measureUnit,
                        computedMeasure,
                        selectedImages.toList()
                    )
                    resetForm()
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackButtons = maxWidth < 360.dp && editingProductId != null
            if (stackButtons) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { resetForm() },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Cancelar edición")
                    }
                    Button(
                        onClick = publishAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("publish_product_button")
                    ) {
                        Text(
                            text = "Guardar cambios",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (editingProductId != null) {
                        OutlinedButton(
                            onClick = { resetForm() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Cancelar edición")
                        }
                    }
                    Button(
                        onClick = publishAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("publish_product_button")
                    ) {
                        if (editingProductId == null) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = if (editingProductId == null) "Publicar producto" else "Guardar cambios",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (products.isNotEmpty()) {
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.22f),
                modifier = Modifier.padding(vertical = 6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Productos publicados (${products.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = { startNewProductForm() },
                    shape = RoundedCornerShape(12.dp),
                    color = CoralSecondary,
                    modifier = Modifier.testTag("header_new_product_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Publicar otro producto",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Nuevo",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            products.forEach { product ->
                val firstImg = product.imagePathsJoined
                    .split(CubaConectaRepository.IMAGE_DELIMITER)
                    .firstOrNull { it.isNotBlank() }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (firstImg != null) {
                            AsyncImage(
                                model = File(firstImg),
                                contentDescription = product.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0A245C).copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Sell,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = product.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (product.priceText.isNotBlank()) {
                                Text(
                                    text = product.priceText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFB8EC2E),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${product.category}${if (product.measureValue.isNotBlank()) " • ${product.measureValue} ${product.measureUnit}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { loadForEdit(product) },
                            modifier = Modifier.testTag("edit_product_${product.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar producto", tint = Color.White)
                        }
                        IconButton(
                            onClick = { onDeleteProduct(product.id) },
                            modifier = Modifier.testTag("delete_product_${product.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar producto", tint = Color(0xFFFFB4AB))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }

    FloatingActionButton(
        onClick = { startNewProductForm() },
        containerColor = CoralSecondary,
        contentColor = Color.White,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(18.dp)
            .testTag("fab_new_product")
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Publicar otro producto", tint = Color.White)
    }
    }
}

@Composable
private fun FilledTonalButtonCompat(
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AddPhotoAlternate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Subir fotos",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessMyStoreTab(
    business: BusinessEntity?,
    products: List<ProductEntity>,
    reviews: List<ProductReviewEntity>,
    ratingHistory: List<StoreRatingHistoryEntity>,
    onClearComments: (productId: String) -> Unit
) {
    val totalCount = products.sumOf { it.ratingCount }
    val totalSum = products.sumOf { it.ratingSum }
    val overallAvg = if (totalCount > 0) totalSum.toFloat() / totalCount.toFloat() else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StoreRatingTrendCard(
                averageRating = overallAvg,
                totalReviews = totalCount,
                history = ratingHistory
            )
        }

        item {
            Text(
                text = "Catálogo en Mi Tienda (${products.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (products.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.36f))
                ) {
                    Text(
                        text = "Publica productos en la pestaña Productos para verlos aquí junto a sus valoraciones y comentarios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0ECFF),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(products, key = { it.id }) { product ->
                val prodReviews = reviews.filter { it.productId == product.id }
                val images = product.imagePathsJoined
                    .split(CubaConectaRepository.IMAGE_DELIMITER)
                    .filter { it.isNotBlank() }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.36f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (images.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                images.forEach { path ->
                                    AsyncImage(
                                        model = File(path),
                                        contentDescription = product.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (product.priceText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0A245C).copy(alpha = 0.70f)
                                ) {
                                    Text(
                                        text = product.priceText,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFB8EC2E),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )

                        val catLabel = if (product.category == "Otros" && product.otherCategoryDetail.isNotBlank()) {
                            "Otros: ${product.otherCategoryDetail}"
                        } else product.category

                        Text(
                            text = "$catLabel${if (product.measureValue.isNotBlank()) " • ${product.measureValue} ${product.measureUnit}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0ECFF)
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.25f))

                        // Ratings & Comments section
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Valoración y comentarios",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                RatingStarsDisplay(
                                    rating = product.averageRating,
                                    ratingCount = product.ratingCount
                                )
                            }
                            if (prodReviews.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { onClearComments(product.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("clear_comments_${product.id}")
                                ) {
                                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Vaciar contenido", color = Color.White)
                                }
                            }
                        }

                        if (prodReviews.isEmpty()) {
                            Text(
                                text = if (product.ratingCount > 0) {
                                    "Comentarios vaciados (la valoración promedio se mantiene intacta)."
                                } else {
                                    "Sin comentarios todavía."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                prodReviews.forEach { rev ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF4287F5).copy(alpha = 0.50f),
                                        contentColor = Color.White,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = rev.authorName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "★".repeat(rev.rating),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFFFFD54F)
                                                )
                                            }
                                            if (rev.comment.isNotBlank()) {
                                                Text(
                                                    text = rev.comment,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFF0F6FF)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
