package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.ui.components.InteractiveStarRatingBar
import com.example.ui.components.RatingStarsDisplay
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatDateTime
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DtoDeepRoyal
import com.example.ui.theme.DtoElectricBlue
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TenderYellowGreen
import com.example.util.ExternalIntents
import java.io.File

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UserOffersTab(
    allBusinesses: List<BusinessEntity>,
    allOffers: List<JobOfferEntity>,
    followedBusinessIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFollowBusiness: (BusinessEntity) -> Unit,
    onUnfollowBusiness: (BusinessEntity) -> Unit,
    onFollowAllBusinesses: () -> Unit,
    onSaveOfferToHistory: (JobOfferEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedBusinessForOffers by remember { mutableStateOf<BusinessEntity?>(null) }
    var expandedCardBusinessId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedBusinessForOffers != null || selectedCategory != null) {
        if (selectedBusinessForOffers != null) {
            selectedBusinessForOffers = null
        } else {
            selectedCategory = null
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
        selectedBusinessForOffers != null -> {
            val biz = selectedBusinessForOffers!!
            val bizOffers = remember(allOffers, biz.id) {
                allOffers.filter { it.businessId == biz.id }
            }
            val isFollowed = biz.id in followedBusinessIds

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedBusinessForOffers = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = biz.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${biz.municipality}, ${biz.province}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                if (isFollowed) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.16f) else SuccessGreen,
                                contentColor = if (isFollowed) SuccessGreen else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(if (isFollowed) "Siguiendo ✓" else "Seguir", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (bizOffers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Esta empresa no tiene ofertas activas ahora.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bizOffers, key = { it.id }) { offer ->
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
            }
        }

        selectedCategory != null -> {
            val cat = selectedCategory!!
            val businessesInCat = remember(allBusinesses, allOffers, cat) {
                allBusinesses.filter { biz ->
                    biz.category == cat && allOffers.any { it.businessId == biz.id }
                }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedCategory = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a categorías")
                        }
                        Column {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${businessesInCat.size} negocios con plazas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (businessesInCat.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay negocios ofertando plazas en esta categoría aún.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(businessesInCat, key = { it.id }) { biz ->
                            BusinessPresentationCard(
                                business = biz,
                                offerCount = allOffers.count { it.businessId == biz.id },
                                isFollowed = biz.id in followedBusinessIds,
                                isExpanded = expandedCardBusinessId == biz.id,
                                onToggleExpand = {
                                    expandedCardBusinessId = if (expandedCardBusinessId == biz.id) null else biz.id
                                },
                                onFollowToggle = {
                                    if (biz.id in followedBusinessIds) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                                },
                                onViewOffers = { selectedBusinessForOffers = biz }
                            )
                        }
                    }
                }
            }
        }

        else -> {
            // Main screen of User Ecosystem: Registered Businesses (with Seguir a todas + expandable cards + green Seguir button) + Categories grid
            val allFollowed = allBusinesses.isNotEmpty() && allBusinesses.all { it.id in followedBusinessIds }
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = "Empresas registradas (${allBusinesses.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Toca una empresa para ver detalles y pulsar Seguir.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onFollowAllBusinesses,
                                enabled = allBusinesses.isNotEmpty() && !allFollowed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SuccessGreen,
                                    contentColor = Color.White,
                                    disabledContainerColor = SuccessGreen.copy(alpha = 0.72f),
                                    disabledContentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .testTag("follow_all_businesses_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DoneAll,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (allFollowed) "Siguiendo" else "Seguir a todas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (allBusinesses.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Aún no hay empresas descubiertas",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Cuando una empresa se registre y publique por MQTT TLS aparecerá aquí con su enlace único.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(allBusinesses, key = { it.id }) { biz ->
                        BusinessPresentationCard(
                            business = biz,
                            offerCount = allOffers.count { it.businessId == biz.id },
                            isFollowed = biz.id in followedBusinessIds,
                            isExpanded = expandedCardBusinessId == biz.id,
                            onToggleExpand = {
                                expandedCardBusinessId = if (expandedCardBusinessId == biz.id) null else biz.id
                            },
                            onFollowToggle = {
                                if (biz.id in followedBusinessIds) onUnfollowBusiness(biz) else onFollowBusiness(biz)
                            },
                            onViewOffers = { selectedBusinessForOffers = biz }
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Explora ofertas por categoría",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 2-column grid of rounded square category tiles that expand vertically if font scale is large
                val chunkedCategories = AppCategories.businessCategories.chunked(2)
                items(chunkedCategories) { rowCategories ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCategories.forEach { cat ->
                            val idx = AppCategories.businessCategories.indexOf(cat)
                            val accent = tileColors[idx % tileColors.size]
                            val activeBizCount = allBusinesses.count { biz ->
                                biz.category == cat && allOffers.any { it.businessId == biz.id }
                            }

                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .defaultMinSize(minHeight = 118.dp)
                                    .testTag("category_tile_$idx")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val isDarkTheme = isSystemInDarkTheme()
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (isDarkTheme) {
                                                        TenderYellowGreen.copy(alpha = 0.16f)
                                                    } else {
                                                        DtoDeepRoyal
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIcon(cat),
                                                contentDescription = null,
                                                tint = TenderYellowGreen,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        if (activeBizCount > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = accent
                                            ) {
                                                Text(
                                                    text = "$activeBizCount",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (rowCategories.size == 1) {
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
private fun BusinessPresentationCard(
    business: BusinessEntity,
    offerCount: Int,
    isFollowed: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onFollowToggle: () -> Unit,
    onViewOffers: () -> Unit
) {
    val context = LocalContext.current

    Card(
        onClick = onToggleExpand,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isFollowed) SuccessGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("business_presentation_card_${business.id}")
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
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Business, contentDescription = null, tint = CobaltPrimary)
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
                        text = business.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${business.municipality}, ${business.province}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Ocultar detalles" else "Ver detalles"
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    HorizontalDivider()

                    if (business.description.isNotBlank()) {
                        Text(
                            text = business.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Dirección: ${business.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                ExternalIntents.openGoogleMaps(
                                    context = context,
                                    latitude = business.latitude,
                                    longitude = business.longitude,
                                    label = business.name,
                                    fallbackAddress = "${business.address}, ${business.municipality}, ${business.province}"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = "Ver ubicación",
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ver ubicación",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = "Teléfono: ${business.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )

                    if (business.connectionLink.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = business.connectionLink,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Green "Seguir" button directly below business description & details
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val stackActions = maxWidth < 330.dp
                        if (stackActions) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onFollowToggle,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.16f) else SuccessGreen,
                                        contentColor = if (isFollowed) SuccessGreen else Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("follow_business_button_${business.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFollowed) Icons.Filled.CheckCircle else Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isFollowed) "Siguiendo ✓" else "Seguir",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onViewOffers,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("view_business_offers_${business.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Ofertas ($offerCount)")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onFollowToggle,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowed) SuccessGreen.copy(alpha = 0.16f) else SuccessGreen,
                                        contentColor = if (isFollowed) SuccessGreen else Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("follow_business_button_${business.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFollowed) Icons.Filled.CheckCircle else Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isFollowed) "Siguiendo ✓" else "Seguir",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onViewOffers,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("view_business_offers_${business.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Ofertas ($offerCount)")
                                }
                            }
                        }
                    }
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Creada: ${formatDateTime(offer.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (offer.description.isNotBlank()) {
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodyMedium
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
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onOpenMap,
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldTertiary.copy(alpha = 0.14f),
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
                            tint = EmeraldTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Ubicación",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldTertiary,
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
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Contacto: ${offer.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider()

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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserInStoreTab(
    viewModel: CubaConectaViewModel,
    allBusinesses: List<BusinessEntity>,
    allProducts: List<ProductEntity>,
    followedBusinessIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onFollowAllBusinesses: () -> Unit,
    onSaveProductToHistory: (ProductEntity) -> Unit,
    onReviewSubmitted: () -> Unit
) {
    val context = LocalContext.current
    var selectedBusiness by remember { mutableStateOf<BusinessEntity?>(null) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = selectedProductId != null || selectedBusiness != null) {
        if (selectedProductId != null) {
            selectedProductId = null
        } else {
            selectedBusiness = null
        }
    }

    val selectedProduct = remember(allProducts, selectedProductId) {
        allProducts.firstOrNull { it.id == selectedProductId }
    }

    val followedBusinesses = remember(allBusinesses, followedBusinessIds) {
        allBusinesses.filter { it.id in followedBusinessIds }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .testTag("user_instore_pull_refresh")
    ) {
        when {
        selectedProduct != null -> {
            val product = selectedProduct
            val reviews by viewModel.observeReviewsForProduct(product.id).collectAsStateWithLifecycle()
            var ratingStars by remember { mutableIntStateOf(5) }
            var commentText by remember { mutableStateOf("") }
            val images = product.imagePathsJoined
                .split(CubaConectaRepository.IMAGE_DELIMITER)
                .filter { it.isNotBlank() }

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedProductId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a tienda")
                        }
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.titleMedium,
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
                        style = MaterialTheme.typography.bodyLarge
                    )

                    val catLabel = if (product.category == "Otros" && product.otherCategoryDetail.isNotBlank()) {
                        "Otros: ${product.otherCategoryDetail}"
                    } else product.category

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Categoría: $catLabel" +
                                if (product.measureValue.isNotBlank()) " • Medida: ${product.measureValue} ${product.measureUnit}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Vendido por: ${product.businessName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = product.businessAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        ExternalIntents.openGoogleMaps(
                                            context = context,
                                            latitude = product.businessLatitude,
                                            longitude = product.businessLongitude,
                                            label = product.businessName,
                                            fallbackAddress = product.businessAddress
                                        )
                                    },
                                    modifier = Modifier.testTag("product_detail_map_button")
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ver ubicación")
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

                            ContactActionRow(
                                phone = product.businessPhone,
                                prefillMessage = "Hola ${product.businessName}, me interesa el producto: ${product.title}"
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                            fontWeight = FontWeight.Bold
                        )
                        reviews.forEach { rev ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "★".repeat(rev.rating),
                                            color = Color(0xFFFFB300),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (rev.comment.isNotBlank()) {
                                        Text(
                                            text = rev.comment,
                                            style = MaterialTheme.typography.bodySmall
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

        selectedBusiness != null -> {
            val biz = selectedBusiness!!
            val bizProducts = remember(allProducts, biz.id) {
                allProducts.filter { it.businessId == biz.id }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedBusiness = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a tiendas")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = biz.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${bizProducts.size} productos disponibles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            color = EmeraldTertiary.copy(alpha = 0.14f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = "Ver ubicación",
                                    tint = EmeraldTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ubicación",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (bizProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Esta tienda aún no ha publicado productos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bizProducts, key = { it.id }) { product ->
                            val firstImg = product.imagePathsJoined
                                .split(CubaConectaRepository.IMAGE_DELIMITER)
                                .firstOrNull { it.isNotBlank() }

                            Card(
                                onClick = { selectedProductId = product.id },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.testTag("store_product_card_${product.id}")
                            ) {
                                Column {
                                    if (firstImg != null) {
                                        AsyncImage(
                                            model = File(firstImg),
                                            contentDescription = product.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.Sell,
                                                contentDescription = null,
                                                tint = CobaltPrimary,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = product.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (product.priceText.isNotBlank()) {
                                            Text(
                                                text = product.priceText,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CobaltPrimary,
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
                    }
                }
            }
        }

        else -> {
            // Shows connected/followed businesses and all their products
            val filteredBusinesses = remember(followedBusinesses, searchQuery) {
                if (searchQuery.isBlank()) followedBusinesses
                else followedBusinesses.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.municipality.contains(searchQuery, ignoreCase = true) ||
                        it.province.contains(searchQuery, ignoreCase = true)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SuccessGreen.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Tiendas conectadas (${followedBusinesses.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (allBusinesses.isNotEmpty() && followedBusinesses.size < allBusinesses.size) {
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

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar en tus tiendas seguidas...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (filteredBusinesses.isEmpty()) {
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
                                Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = if (allBusinesses.isEmpty()) {
                                    "Aún no hay empresas registradas."
                                } else {
                                    "Sigue a una o todas las empresas en Ofertas para conectarte a sus enlaces y ver sus productos aquí."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (allBusinesses.isNotEmpty()) {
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
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredBusinesses, key = { it.id }) { biz ->
                            val count = allProducts.count { it.businessId == biz.id }
                            Card(
                                onClick = { selectedBusiness = biz },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.testTag("user_store_card_${biz.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (!biz.imagePath.isNullOrBlank()) {
                                        AsyncImage(
                                            model = File(biz.imagePath),
                                            contentDescription = biz.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(62.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = CobaltPrimary)
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = biz.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = biz.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${biz.municipality}, ${biz.province}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SuccessGreen.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "$count prod.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
