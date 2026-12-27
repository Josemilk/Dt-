package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AppCategories
import com.example.data.CubaConectaRepository
import com.example.data.local.BusinessEntity
import com.example.data.local.JobOfferEntity
import com.example.data.local.ProductEntity
import com.example.ui.CubaConectaViewModel
import com.example.ui.components.ContactActionRow
import com.example.ui.components.CrystalGlassCard
import com.example.ui.components.InteractiveStarRatingBar
import com.example.ui.components.IridescentGlass3DCard
import com.example.ui.components.IridescentGlassIconBadge
import com.example.ui.components.RatingStarsDisplay
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatDateTime
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DtoElectricBlue
import com.example.ui.theme.DtoMidnightNavy
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.LocalAdaptiveLayout
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TenderYellowGreen
import com.example.util.ExternalIntents
import java.io.File

private enum class BusinessDetailFilter {
    ALL, OFFERS, STORE
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UserOffersTab(
    viewModel: CubaConectaViewModel,
    userProvince: String = "",
    allBusinesses: List<BusinessEntity>,
    allOffers: List<JobOfferEntity>,
    allProducts: List<ProductEntity>,
    followedBusinessIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFollowBusiness: (BusinessEntity) -> Unit,
    onUnfollowBusiness: (BusinessEntity) -> Unit,
    onSaveOfferToHistory: (JobOfferEntity) -> Unit,
    onSaveProductToHistory: (ProductEntity) -> Unit,
    onOpenInGlobalStore: (BusinessEntity) -> Unit = {},
    onReviewSubmitted: () -> Unit
) {
    val context = LocalContext.current
    val adaptive = LocalAdaptiveLayout.current
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedBusinessId by remember { mutableStateOf<String?>(null) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var showFullScreenStore by remember { mutableStateOf(false) }
    var detailFilter by remember { mutableStateOf(BusinessDetailFilter.ALL) }

    val selectedBusiness = remember(allBusinesses, selectedBusinessId) {
        allBusinesses.firstOrNull { it.id == selectedBusinessId }
    }
    val selectedProduct = remember(allProducts, selectedProductId) {
        allProducts.firstOrNull { it.id == selectedProductId }
    }

    BackHandler(enabled = selectedProduct != null || showFullScreenStore || selectedBusiness != null || selectedCategory != null) {
        when {
            selectedProduct != null -> selectedProductId = null
            showFullScreenStore -> {
                showFullScreenStore = false
                detailFilter = BusinessDetailFilter.ALL
            }
            selectedBusiness != null -> {
                selectedBusinessId = null
                showFullScreenStore = false
            }
            else -> selectedCategory = null
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .testTag("user_offers_pull_refresh")
    ) {
        when {
        selectedProduct != null -> {
            ProductDetailScreen(
                viewModel = viewModel,
                product = selectedProduct,
                business = allBusinesses.firstOrNull { it.id == selectedProduct.businessId },
                onBack = { selectedProductId = null },
                onSaveProductToHistory = onSaveProductToHistory,
                onReviewSubmitted = onReviewSubmitted
            )
        }

        selectedBusiness != null && showFullScreenStore -> {
            val biz = selectedBusiness
            val bizProducts = remember(allProducts, biz.id) {
                allProducts.filter { it.businessId == biz.id }
            }
            val isFollowed = biz.id in followedBusinessIds

            BusinessFullScreenStoreView(
                business = biz,
                products = bizProducts,
                isFollowed = isFollowed,
                onBack = {
                    showFullScreenStore = false
                    detailFilter = BusinessDetailFilter.ALL
                },
                onFollowToggle = {
                    if (isFollowed) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                },
                onProductClick = { product -> selectedProductId = product.id },
                onViewInGlobalStore = { onOpenInGlobalStore(biz) }
            )
        }

        selectedBusiness != null -> {
            val biz = selectedBusiness
            val bizOffers = remember(allOffers, biz.id) {
                allOffers.filter { it.businessId == biz.id }
            }
            val bizProducts = remember(allProducts, biz.id) {
                allProducts.filter { it.businessId == biz.id }
            }
            val isFollowed = biz.id in followedBusinessIds

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = DtoMidnightNavy.copy(alpha = 0.78f),
                    contentColor = Color.White,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedBusinessId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = biz.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${biz.municipality}, ${biz.province}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF)
                            )
                        }
                        Button(
                            onClick = {
                                if (isFollowed) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.24f) else SuccessGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .testTag("follow_business_button_${biz.id}")
                        ) {
                            Text(
                                text = if (isFollowed) "Siguiendo ✓" else "Seguir",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Business info header card
                    item {
                        CrystalGlassCard(
                            cornerRadiusDp = 20f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (!biz.imagePath.isNullOrBlank()) {
                                        AsyncImage(
                                            model = File(biz.imagePath),
                                            contentDescription = biz.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(DtoMidnightNavy.copy(alpha = 0.45f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.Business,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = biz.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = biz.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TenderYellowGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${biz.municipality}, ${biz.province}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE0ECFF)
                                        )
                                    }
                                }

                                if (biz.description.isNotBlank()) {
                                    Text(
                                        text = biz.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Dirección: ${biz.address}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE0ECFF),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = {
                                            ExternalIntents.openGoogleMaps(
                                                context = context,
                                                latitude = biz.latitude,
                                                longitude = biz.longitude,
                                                label = biz.name,
                                                fallbackAddress = "${biz.address}, ${biz.municipality}, ${biz.province}"
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = DtoMidnightNavy.copy(alpha = 0.65f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.LocationOn,
                                                contentDescription = "Ver ubicación",
                                                tint = TenderYellowGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Ver ubicación",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TenderYellowGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Tel: ${biz.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                    ContactActionRow(
                                        phone = biz.phone,
                                        prefillMessage = "Hola ${biz.name}, vi su negocio en Dtó."
                                    )
                                }
                            }
                        }
                    }

                    // Filter chips: Todo / Ofertas / Tienda
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = detailFilter == BusinessDetailFilter.ALL,
                                onClick = { detailFilter = BusinessDetailFilter.ALL },
                                label = { Text("Todo", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1976F3),
                                    selectedLabelColor = Color.White,
                                    containerColor = DtoMidnightNavy.copy(alpha = 0.65f),
                                    labelColor = Color(0xFFE0ECFF)
                                )
                            )
                            FilterChip(
                                selected = detailFilter == BusinessDetailFilter.OFFERS,
                                onClick = { detailFilter = BusinessDetailFilter.OFFERS },
                                label = { Text("Ofertas (${bizOffers.size})", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1976F3),
                                    selectedLabelColor = Color.White,
                                    containerColor = DtoMidnightNavy.copy(alpha = 0.65f),
                                    labelColor = Color(0xFFE0ECFF)
                                )
                            )
                            FilterChip(
                                selected = detailFilter == BusinessDetailFilter.STORE,
                                onClick = { showFullScreenStore = true },
                                label = { Text("En tienda (${bizProducts.size})", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1976F3),
                                    selectedLabelColor = Color.White,
                                    containerColor = DtoMidnightNavy.copy(alpha = 0.65f),
                                    labelColor = Color(0xFFE0ECFF)
                                ),
                                modifier = Modifier.testTag("business_open_store_fullscreen_chip")
                            )
                        }
                    }

                    if (detailFilter == BusinessDetailFilter.ALL || detailFilter == BusinessDetailFilter.OFFERS) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkOutline,
                                    contentDescription = null,
                                    tint = TenderYellowGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Ofertas de trabajo (${bizOffers.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (bizOffers.isEmpty()) {
                            item {
                                CrystalGlassCard(
                                    cornerRadiusDp = 16f,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Esta empresa no tiene ofertas de trabajo activas ahora.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFE0ECFF),
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(bizOffers, key = { "offer_${it.id}" }) { offer ->
                                OfferDetailCard(
                                    offer = offer,
                                    onOpenMap = {
                                        ExternalIntents.openGoogleMaps(
                                            context = context,
                                            latitude = offer.latitude,
                                            longitude = offer.longitude,
                                            label = offer.businessName,
                                            fallbackAddress = offer.address
                                        )
                                    },
                                    onSaveOfferToHistory = { onSaveOfferToHistory(offer) }
                                )
                            }
                        }
                    }

                    if (detailFilter == BusinessDetailFilter.ALL || detailFilter == BusinessDetailFilter.STORE) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = TenderYellowGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Lo que ofrece en tienda (${bizProducts.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (bizProducts.isEmpty()) {
                            item {
                                CrystalGlassCard(
                                    cornerRadiusDp = 16f,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Esta empresa aún no ha publicado productos en su tienda.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFE0ECFF),
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            val productRows = bizProducts.chunked(2)
                            items(productRows) { rowProducts ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowProducts.forEach { product ->
                                        StoreProductGridCard(
                                            product = product,
                                            onClick = { selectedProductId = product.id },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .testTag("biz_store_product_card_${product.id}")
                                        )
                                    }
                                    if (rowProducts.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }

        selectedCategory != null -> {
            val cat = selectedCategory!!
            val businessesInCat = remember(allBusinesses, cat) {
                allBusinesses.filter { it.category == cat }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = DtoMidnightNavy.copy(alpha = 0.78f),
                    contentColor = Color.White,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedCategory = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a categorías", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${businessesInCat.size} ${if (businessesInCat.size == 1) "empresa registrada" else "empresas registradas"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TenderYellowGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (businessesInCat.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CrystalGlassCard(
                            cornerRadiusDp = 20f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = null,
                                    tint = TenderYellowGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "No hay empresas registradas en esta categoría aún.",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (userProvince.isNotBlank()) {
                                        "Cuando una empresa o negocio de $userProvince se registre en $cat aparecerá aquí."
                                    } else {
                                        "Cuando una empresa o negocio se registre en $cat aparecerá aquí."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0ECFF),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(businessesInCat, key = { it.id }) { biz ->
                            val offerCount = allOffers.count { it.businessId == biz.id }
                            val productCount = allProducts.count { it.businessId == biz.id }
                            CategoryBusinessCard(
                                business = biz,
                                offerCount = offerCount,
                                productCount = productCount,
                                isFollowed = biz.id in followedBusinessIds,
                                onOpenBusiness = {
                                    detailFilter = BusinessDetailFilter.ALL
                                    selectedBusinessId = biz.id
                                },
                                onFollowToggle = {
                                    if (biz.id in followedBusinessIds) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                                }
                            )
                        }
                    }
                }
            }
        }

        else -> {
            // Main screen of User Ecosystem: Category cards only (registered businesses appear inside each category)
            val tileColors = listOf(
                CobaltPrimary,
                DtoElectricBlue,
                SuccessGreen,
                Color(0xFF0E44B5),
                Color(0xFF083592),
                Color(0xFF1565C0)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = adaptive.screenPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(adaptive.gridSpacing)
            ) {
                item {
                    CrystalGlassCard(
                        cornerRadiusDp = 20f,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Explora por categoría",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                if (userProvince.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DtoMidnightNavy.copy(alpha = 0.62f),
                                        border = BorderStroke(1.dp, TenderYellowGreen.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = TenderYellowGreen,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = userProvince,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TenderYellowGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (userProvince.isNotBlank()) {
                                    "Empresas y negocios registrados en $userProvince. Toca una categoría para ver sus ofertas y tiendas."
                                } else {
                                    "Toca una categoría para ver las empresas registradas, sus ofertas de trabajo y su tienda."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFEAF3FF)
                            )
                        }
                    }
                }

                // Adaptive grid of 3D iridescent glass category tiles (2 cols phone, 3 medium, 4 tablet)
                val gridColumns = adaptive.categoryGridColumns
                val chunkedCategories = AppCategories.businessCategories.chunked(gridColumns)
                items(chunkedCategories) { rowCategories ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(adaptive.gridSpacing)
                    ) {
                        rowCategories.forEach { cat ->
                            val idx = AppCategories.businessCategories.indexOf(cat)
                            val accent = tileColors[idx % tileColors.size]
                            val registeredBizCount = allBusinesses.count { it.category == cat }

                            IridescentGlass3DCard(
                                onClick = { selectedCategory = cat },
                                cornerRadius = adaptive.categoryCardCorner,
                                variantIndex = idx,
                                fillHeight = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .defaultMinSize(minHeight = adaptive.categoryCardMinHeight)
                                    .testTag("category_tile_$idx")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(adaptive.cardPadding),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        IridescentGlassIconBadge(
                                            size = adaptive.categoryIconBadgeSize,
                                            cornerRadius = adaptive.categoryIconBadgeCorner
                                        ) {
                                            Icon(
                                                imageVector = categoryIcon(cat),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(adaptive.categoryIconBadgeSize * 0.5f)
                                            )
                                        }
                                        if (registeredBizCount > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = accent.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                                            ) {
                                                Text(
                                                    text = "$registeredBizCount",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = cat,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (registeredBizCount == 1) {
                                                "1 empresa registrada"
                                            } else {
                                                "$registeredBizCount empresas registradas"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (registeredBizCount > 0) TenderYellowGreen else Color(0xFFD8E8FF),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                        repeat(gridColumns - rowCategories.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryBusinessCard(
    business: BusinessEntity,
    offerCount: Int,
    productCount: Int,
    isFollowed: Boolean,
    onOpenBusiness: () -> Unit,
    onFollowToggle: () -> Unit
) {
    CrystalGlassCard(
        onClick = onOpenBusiness,
        cornerRadiusDp = 20f,
        borderBrush = if (isFollowed) {
            Brush.linearGradient(listOf(SuccessGreen.copy(alpha = 0.90f), SuccessGreen.copy(alpha = 0.45f)))
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.78f),
                    Color(0xFF9CD0FF).copy(alpha = 0.36f),
                    Color(0xFF5CA6FF).copy(alpha = 0.22f)
                )
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_business_card_${business.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!business.imagePath.isNullOrBlank()) {
                    AsyncImage(
                        model = File(business.imagePath),
                        contentDescription = business.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DtoMidnightNavy.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Business,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = business.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isFollowed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Conectada",
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${business.municipality}, ${business.province}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECFF)
                    )
                    if (business.description.isNotBlank()) {
                        Text(
                            text = business.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC5DCFF),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Ver ofertas y tienda",
                    tint = Color.White
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DtoMidnightNavy.copy(alpha = 0.62f)
                    ) {
                        Text(
                            text = "$offerCount ${if (offerCount == 1) "oferta" else "ofertas"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TenderYellowGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DtoMidnightNavy.copy(alpha = 0.62f)
                    ) {
                        Text(
                            text = "$productCount en tienda",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9CD0FF),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Button(
                    onClick = onFollowToggle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.24f) else SuccessGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("follow_business_button_${business.id}")
                ) {
                    Icon(
                        imageVector = if (isFollowed) Icons.Filled.CheckCircle else Icons.Filled.PersonAdd,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isFollowed) "Siguiendo ✓" else "Seguir",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfferDetailCard(
    offer: JobOfferEntity,
    onOpenMap: () -> Unit,
    onSaveOfferToHistory: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
            contentColor = Color.White
        ),
        border = BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.52f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Creada: ${formatDateTime(offer.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE0ECFF)
            )
            if (offer.description.isNotBlank()) {
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Dirección: ${offer.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0ECFF),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onOpenMap,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A245C).copy(alpha = 0.65f),
                    modifier = Modifier.testTag("user_offer_map_${offer.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = "Abrir en Google Maps",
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

            HorizontalDivider(color = Color.White.copy(alpha = 0.25f))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContactActionRow(
                    phone = offer.phone,
                    prefillMessage = "Hola ${offer.businessName}, me interesa la plaza: ${offer.title}"
                )
                FilledTonalButton(
                    onClick = onSaveOfferToHistory,
                    modifier = Modifier.testTag("save_offer_history_${offer.id}")
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Guardar")
                }
            }
        }
    }
}

@Composable
private fun BusinessFullScreenStoreView(
    business: BusinessEntity,
    products: List<ProductEntity>,
    isFollowed: Boolean,
    onBack: () -> Unit,
    onFollowToggle: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onViewInGlobalStore: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = DtoMidnightNavy.copy(alpha = 0.86f),
                contentColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la empresa",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = business.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (products.size == 1) {
                                "1 producto o servicio disponible"
                            } else {
                                "${products.size} productos y servicios"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TenderYellowGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = onFollowToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.24f) else SuccessGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("fullscreen_store_follow_button")
                    ) {
                        Text(
                            text = if (isFollowed) "Siguiendo ✓" else "Seguir",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CrystalGlassCard(
                        cornerRadiusDp = 20f,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = TenderYellowGreen,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Esta empresa aún no ha publicado productos o servicios.",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Puedes tocar \"Ver en tienda\" para explorar todos los productos de las empresas que sigues.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                val adaptive = LocalAdaptiveLayout.current
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = adaptive.productCardMinWidth),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = adaptive.screenPadding, end = adaptive.screenPadding, top = 14.dp, bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(adaptive.gridSpacing),
                    verticalArrangement = Arrangement.spacedBy(adaptive.gridSpacing)
                ) {
                    items(products, key = { it.id }) { product ->
                        StoreProductGridCard(
                            product = product,
                            onClick = { onProductClick(product) },
                            modifier = Modifier.testTag("fullscreen_store_product_card_${product.id}")
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onViewInGlobalStore,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = "Ver en tienda",
                    modifier = Modifier.size(18.dp)
                )
            },
            text = {
                Text(
                    text = "Ver en tienda",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = TenderYellowGreen,
            contentColor = DtoMidnightNavy,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 18.dp)
                .testTag("view_in_global_store_fab")
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserInStoreTab(
    viewModel: CubaConectaViewModel,
    userProvince: String = "",
    allBusinesses: List<BusinessEntity>,
    allProducts: List<ProductEntity>,
    followedBusinessIds: Set<String>,
    highlightedBusinessId: String? = null,
    highlightedBusinessName: String? = null,
    onClearHighlight: () -> Unit = {},
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFollowAllBusinesses: () -> Unit,
    onSaveProductToHistory: (ProductEntity) -> Unit,
    onReviewSubmitted: () -> Unit
) {
    val adaptive = LocalAdaptiveLayout.current
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = selectedProductId != null) {
        selectedProductId = null
    }

    val selectedProduct = remember(allProducts, selectedProductId) {
        allProducts.firstOrNull { it.id == selectedProductId }
    }

    val visibleStoreProducts = remember(allProducts, followedBusinessIds, highlightedBusinessId) {
        val base = allProducts.filter {
            it.businessId in followedBusinessIds ||
                (highlightedBusinessId != null && it.businessId == highlightedBusinessId)
        }
        if (highlightedBusinessId != null) {
            base.sortedByDescending { it.businessId == highlightedBusinessId }
        } else {
            base
        }
    }

    val filteredProducts = remember(visibleStoreProducts, searchQuery) {
        if (searchQuery.isBlank()) {
            visibleStoreProducts
        } else {
            visibleStoreProducts.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true) ||
                    it.otherCategoryDetail.contains(searchQuery, ignoreCase = true) ||
                    it.businessName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .testTag("user_instore_pull_refresh")
    ) {
        if (selectedProduct != null) {
            ProductDetailScreen(
                viewModel = viewModel,
                product = selectedProduct,
                business = allBusinesses.firstOrNull { it.id == selectedProduct.businessId },
                onBack = { selectedProductId = null },
                onSaveProductToHistory = onSaveProductToHistory,
                onReviewSubmitted = onReviewSubmitted
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = adaptive.screenPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(adaptive.gridSpacing)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF56B0FF).copy(alpha = 0.40f),
                    contentColor = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.52f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = TenderYellowGreen,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "En tienda (${visibleStoreProducts.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (allBusinesses.isNotEmpty() && followedBusinessIds.size < allBusinesses.size) {
                            Surface(
                                onClick = onFollowAllBusinesses,
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessGreen
                            ) {
                                Text(
                                    text = "Seguir a todas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (highlightedBusinessId != null) {
                    val labelName = highlightedBusinessName
                        ?.takeIf { it.isNotBlank() }
                        ?: allBusinesses.firstOrNull { it.id == highlightedBusinessId }?.name
                        ?: "esta empresa"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DtoMidnightNavy.copy(alpha = 0.82f),
                        border = BorderStroke(1.5.dp, TenderYellowGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("highlighted_business_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = TenderYellowGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Señalando productos de $labelName",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearHighlight,
                                modifier = Modifier.testTag("clear_business_highlight_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Quitar señalización",
                                    tint = TenderYellowGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Buscar productos publicados...",
                            color = Color(0xFFC5DCFF)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = Color(0xFFE0ECFF)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0A245C).copy(alpha = 0.55f),
                        unfocusedContainerColor = Color(0xFF0A245C).copy(alpha = 0.45f),
                        focusedBorderColor = Color(0xFF8AB4FF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.32f),
                        cursorColor = TenderYellowGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("in_store_search_field")
                )

                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        CrystalGlassCard(
                            cornerRadiusDp = 20f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Sell,
                                    contentDescription = null,
                                    tint = TenderYellowGreen,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = when {
                                        allBusinesses.isEmpty() && userProvince.isNotBlank() ->
                                            "Aún no hay empresas registradas en $userProvince."
                                        allBusinesses.isEmpty() ->
                                            "Aún no hay empresas registradas."
                                        followedBusinessIds.isEmpty() && highlightedBusinessId == null ->
                                            "Aún no sigues ninguna empresa."
                                        visibleStoreProducts.isEmpty() ->
                                            "Las empresas que sigues aún no han publicado productos."
                                        else -> "No se encontraron productos para \"$searchQuery\"."
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when {
                                        allBusinesses.isEmpty() -> "Cuando se registren negocios y publiquen productos aparecerán aquí."
                                        followedBusinessIds.isEmpty() && highlightedBusinessId == null ->
                                            "Entra a una categoría en Ofertas y pulsa Seguir en una empresa para ver aquí los productos que publique."
                                        visibleStoreProducts.isEmpty() ->
                                            "Cuando alguna de las empresas que sigues publique un producto, aparecerá directamente aquí."
                                        else -> "Prueba buscando con otro nombre o categoría."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0ECFF),
                                    textAlign = TextAlign.Center
                                )
                                if (allBusinesses.isNotEmpty() && followedBusinessIds.isEmpty()) {
                                    Button(
                                        onClick = onFollowAllBusinesses,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SuccessGreen,
                                            contentColor = Color.White,
                                            disabledContainerColor = SuccessGreen.copy(alpha = 0.72f),
                                            disabledContentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.testTag("in_store_follow_all_button")
                                    ) {
                                        Icon(
                                            Icons.Filled.DoneAll,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Seguir a todas (${allBusinesses.size})",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = adaptive.productCardMinWidth),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(adaptive.gridSpacing),
                        verticalArrangement = Arrangement.spacedBy(adaptive.gridSpacing)
                    ) {
                        items(filteredProducts, key = { it.id }) { product ->
                            val isHighlighted = highlightedBusinessId != null &&
                                product.businessId == highlightedBusinessId
                            StoreProductGridCard(
                                product = product,
                                businessName = product.businessName,
                                isHighlighted = isHighlighted,
                                onClick = {
                                    if (highlightedBusinessId != null && product.businessId != highlightedBusinessId) {
                                        onClearHighlight()
                                    }
                                    selectedProductId = product.id
                                },
                                modifier = Modifier.testTag("store_product_card_${product.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreProductGridCard(
    product: ProductEntity,
    businessName: String? = null,
    isHighlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveLayout.current
    val firstImg = product.imagePathsJoined
        .split(CubaConectaRepository.IMAGE_DELIMITER)
        .firstOrNull { it.isNotBlank() }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) {
                Color(0xFF6EC4FF).copy(alpha = 0.52f)
            } else {
                Color(0xFF56B0FF).copy(alpha = 0.40f)
            },
            contentColor = Color.White
        ),
        border = if (isHighlighted) {
            BorderStroke(2.2.dp, TenderYellowGreen)
        } else {
            BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.54f))
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 7.dp else 3.dp),
        modifier = modifier
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (firstImg != null) {
                    AsyncImage(
                        model = File(firstImg),
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(adaptive.productImageHeight)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(adaptive.productImageHeight)
                            .background(Color(0xFF0A245C).copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Sell,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                if (isHighlighted) {
                    Surface(
                        shape = RoundedCornerShape(bottomStart = 12.dp, topEnd = 16.dp),
                        color = DtoMidnightNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, TenderYellowGreen),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("highlighted_product_badge_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Producto de la empresa seleccionada",
                                tint = TenderYellowGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Señalado",
                                style = MaterialTheme.typography.labelSmall,
                                color = TenderYellowGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!businessName.isNullOrBlank()) {
                    Text(
                        text = businessName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighlighted) TenderYellowGreen else Color(0xFFC5DCFF),
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (product.priceText.isNotBlank()) {
                    Text(
                        text = product.priceText,
                        style = MaterialTheme.typography.labelLarge,
                        color = TenderYellowGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                RatingStarsDisplay(
                    rating = product.averageRating,
                    ratingCount = product.ratingCount
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailScreen(
    viewModel: CubaConectaViewModel,
    product: ProductEntity,
    business: BusinessEntity? = null,
    onBack: () -> Unit,
    onSaveProductToHistory: (ProductEntity) -> Unit,
    onReviewSubmitted: () -> Unit
) {
    val context = LocalContext.current
    val reviews by viewModel.observeReviewsForProduct(product.id).collectAsStateWithLifecycle()
    var ratingStars by remember { mutableIntStateOf(5) }
    var commentText by remember { mutableStateOf("") }
    val images = product.imagePathsJoined
        .split(CubaConectaRepository.IMAGE_DELIMITER)
        .filter { it.isNotBlank() }

    val displayBusinessName = business?.name?.ifBlank { product.businessName } ?: product.businessName
    val displayBusinessAddress = business?.address?.ifBlank { product.businessAddress } ?: product.businessAddress
    val displayBusinessPhone = business?.phone?.ifBlank { product.businessPhone } ?: product.businessPhone
    val displayBusinessLat = business?.latitude ?: product.businessLatitude
    val displayBusinessLng = business?.longitude ?: product.businessLongitude

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = DtoMidnightNavy.copy(alpha = 0.78f),
            contentColor = Color.White,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a tienda", tint = Color.White)
                }
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (images.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    images.forEach { path ->
                        AsyncImage(
                            model = File(path),
                            contentDescription = product.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                if (product.priceText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CobaltPrimary
                    ) {
                        Text(
                            text = product.priceText,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            RatingStarsDisplay(
                rating = product.averageRating,
                ratingCount = product.ratingCount
            )

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )

            val catLabel = if (product.category == "Otros" && product.otherCategoryDetail.isNotBlank()) {
                "Otros: ${product.otherCategoryDetail}"
            } else product.category

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF4296F5).copy(alpha = 0.36f),
                contentColor = Color.White,
                border = BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.48f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Categoría: $catLabel" +
                        if (product.measureValue.isNotBlank()) " • Medida: ${product.measureValue} ${product.measureUnit}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0ECFF),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, Color(0xFFC8E8FF).copy(alpha = 0.52f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Datos de la empresa que lo publicó",
                        style = MaterialTheme.typography.labelMedium,
                        color = TenderYellowGreen,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val bizImagePath = business?.imagePath
                        if (!bizImagePath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(bizImagePath),
                                contentDescription = displayBusinessName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DtoMidnightNavy.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = displayBusinessName,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (business != null && business.category.isNotBlank()) {
                                Text(
                                    text = business.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TenderYellowGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (business != null && (business.municipality.isNotBlank() || business.province.isNotBlank())) {
                                Text(
                                    text = "${business.municipality}, ${business.province}".trim(',', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE0ECFF)
                                )
                            }
                        }
                    }

                    if (business != null && business.description.isNotBlank()) {
                        Text(
                            text = business.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }

                    if (displayBusinessAddress.isNotBlank()) {
                        Text(
                            text = "Dirección: $displayBusinessAddress",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0ECFF)
                        )
                    }

                    if (displayBusinessPhone.isNotBlank()) {
                        Text(
                            text = "Teléfono: $displayBusinessPhone",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openGoogleMaps(
                                    context = context,
                                    latitude = displayBusinessLat,
                                    longitude = displayBusinessLng,
                                    label = displayBusinessName,
                                    fallbackAddress = if (business != null) {
                                        "$displayBusinessAddress, ${business.municipality}, ${business.province}"
                                    } else {
                                        displayBusinessAddress
                                    }
                                )
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("product_detail_map_button")
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ver ubicación", color = Color.White)
                        }

                        FilledTonalButton(
                            onClick = { onSaveProductToHistory(product) },
                            modifier = Modifier.testTag("save_product_history_button")
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Guardar")
                        }
                    }

                    if (displayBusinessPhone.isNotBlank()) {
                        ContactActionRow(
                            phone = displayBusinessPhone,
                            prefillMessage = "Hola $displayBusinessName, me interesa el producto: ${product.title}"
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF56B0FF).copy(alpha = 0.42f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.2.dp, Color(0xFFC8E8FF).copy(alpha = 0.54f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Valorar y comentar producto",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    InteractiveStarRatingBar(
                        selectedStars = ratingStars,
                        onStarsSelected = { ratingStars = it }
                    )
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        label = { Text("Escribe tu comentario") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_comment_input")
                    )
                    Button(
                        onClick = {
                            viewModel.submitProductReview(product, ratingStars, commentText) {
                                commentText = ""
                                onReviewSubmitted()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_product_review_button")
                    ) {
                        Text("Enviar valoración", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (reviews.isNotEmpty()) {
                Text(
                    text = "Comentarios recientes (${reviews.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                reviews.forEach { rev ->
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
                                    color = Color(0xFFFFD54F),
                                    style = MaterialTheme.typography.labelMedium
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

            Spacer(Modifier.height(16.dp))
        }
    }
}
