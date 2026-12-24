package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.CubaConectaRepository
import com.example.data.local.AppNotificationEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.JobOfferEntity
import com.example.ui.CubaConectaViewModel
import com.example.ui.components.CategoryPickerField
import com.example.ui.components.CubanPhoneField
import com.example.ui.components.EcosystemBackground
import com.example.ui.components.LocationShareCard
import com.example.ui.components.ProvinceMunicipalitySelector
import com.example.ui.components.TermsAndConditionsDialog
import com.example.ui.components.extractEightCubanDigits
import com.example.ui.components.formatCubanPhone
import com.example.ui.components.formatDateTime
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DtoMidnightNavy
import com.example.ui.theme.EmeraldTertiary
import com.example.util.ExternalIntents
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.launch
import java.io.File

enum class BusinessTab(val label: String) {
    MY_STORE("Mi tienda"),
    OFFERS("Ofertas"),
    PRODUCTS("Productos"),
    HISTORY("Historial"),
    NOTIFICATIONS("Alertas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessEcosystemScreen(
    viewModel: CubaConectaViewModel,
    onSwitchToWelcome: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val business by viewModel.ownBusiness.collectAsStateWithLifecycle()
    val activeOffers by viewModel.ownActiveOffers.collectAsStateWithLifecycle()
    val cancelledOffers by viewModel.ownCancelledOffers.collectAsStateWithLifecycle()
    val products by viewModel.ownProducts.collectAsStateWithLifecycle()
    val reviews by viewModel.ownBusinessReviews.collectAsStateWithLifecycle()
    val ratingHistory by viewModel.ownStoreRatingHistory.collectAsStateWithLifecycle()
    val notifications by viewModel.businessNotifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.businessUnreadCount.collectAsStateWithLifecycle()
    val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()

    // Default principal tab is Ofertas as requested
    var selectedTab by rememberSaveable { mutableStateOf(BusinessTab.OFFERS) }
    val tabHistory = remember { mutableStateListOf<BusinessTab>() }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDeletionFloatingNotice by rememberSaveable { mutableStateOf(false) }

    fun navigateToTab(target: BusinessTab) {
        if (target != selectedTab) {
            tabHistory.add(selectedTab)
            selectedTab = target
        }
    }

    // Request POST_NOTIFICATIONS on Android 13+ once on entry
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        viewModel.checkExpiredAccountDeletions(onPurgedOwnBusiness = onSwitchToWelcome)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (showSettings && business != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            BusinessSettingsScreen(
                business = business!!,
                onBack = { showSettings = false },
                onSaveChanges = { name, province, municipality, address, lat, lng, phone, cat, desc, img ->
                    viewModel.saveOwnBusiness(
                        name = name,
                        province = province,
                        municipality = municipality,
                        address = address,
                        latitude = lat,
                        longitude = lng,
                        phone = phone,
                        category = cat,
                        description = desc,
                        imagePath = img,
                        onSaved = {
                            showSettings = false
                            val msg = if (viewModel.pendingBusinessSyncCount.value > 0) {
                                "Guardado en cola. Se actualizará automáticamente al recuperar conexión."
                            } else {
                                "Datos de empresa actualizados"
                            }
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                },
                onRequestDeleteAccount = {
                    viewModel.scheduleOwnBusinessDeletion {
                        showDeletionFloatingNotice = true
                    }
                },
                onRestoreAccount = {
                    viewModel.restoreOwnBusinessAccount { restored ->
                        showDeletionFloatingNotice = false
                        if (restored) {
                            showSettings = false
                            scope.launch { snackbarHostState.showSnackbar("Cuenta restablecida. No se eliminará.") }
                        } else {
                            onSwitchToWelcome()
                        }
                    }
                },
                onSwitchEcosystem = {
                    showSettings = false
                    onSwitchToWelcome()
                }
            )

            if (showDeletionFloatingNotice) {
                AccountDeletionFloatingDialog(
                    onRecover = {
                        viewModel.restoreOwnBusinessAccount { restored ->
                            showDeletionFloatingNotice = false
                            if (restored) {
                                scope.launch { snackbarHostState.showSnackbar("Cuenta recuperada. No se eliminará.") }
                            } else {
                                onSwitchToWelcome()
                            }
                        }
                    },
                    onDismiss = { showDeletionFloatingNotice = false }
                )
            }
        }
        return
    }

    BackHandler(enabled = tabHistory.isNotEmpty() || selectedTab != BusinessTab.OFFERS) {
        if (tabHistory.isNotEmpty()) {
            selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
        } else {
            selectedTab = BusinessTab.OFFERS
        }
    }

    EcosystemBackground {
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = business?.name ?: "Mi Empresa",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedTab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettings = true },
                        modifier = Modifier.testTag("business_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Ajustes de la empresa"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DtoMidnightNavy.copy(alpha = 0.78f),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DtoMidnightNavy.copy(alpha = 0.88f)
            ) {
                NavigationBarItem(
                    selected = selectedTab == BusinessTab.MY_STORE,
                    onClick = { navigateToTab(BusinessTab.MY_STORE) },
                    icon = {
                        Icon(
                            if (selectedTab == BusinessTab.MY_STORE) Icons.Filled.Storefront else Icons.Outlined.Storefront,
                            contentDescription = "Mi tienda"
                        )
                    },
                    label = { Text("Mi tienda", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_biz_store")
                )
                NavigationBarItem(
                    selected = selectedTab == BusinessTab.OFFERS,
                    onClick = { navigateToTab(BusinessTab.OFFERS) },
                    icon = {
                        Icon(
                            if (selectedTab == BusinessTab.OFFERS) Icons.Filled.Work else Icons.Outlined.WorkOutline,
                            contentDescription = "Ofertas"
                        )
                    },
                    label = { Text("Ofertas", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_biz_offers")
                )
                NavigationBarItem(
                    selected = selectedTab == BusinessTab.PRODUCTS,
                    onClick = { navigateToTab(BusinessTab.PRODUCTS) },
                    icon = {
                        Icon(
                            if (selectedTab == BusinessTab.PRODUCTS) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag,
                            contentDescription = "Productos y servicios"
                        )
                    },
                    label = { Text("Productos", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_biz_products")
                )
                NavigationBarItem(
                    selected = selectedTab == BusinessTab.HISTORY,
                    onClick = { navigateToTab(BusinessTab.HISTORY) },
                    icon = {
                        Icon(
                            if (selectedTab == BusinessTab.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                            contentDescription = "Historial"
                        )
                    },
                    label = { Text("Historial", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_biz_history")
                )
                NavigationBarItem(
                    selected = selectedTab == BusinessTab.NOTIFICATIONS,
                    onClick = { navigateToTab(BusinessTab.NOTIFICATIONS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text("$unreadCount") }
                                }
                            }
                        ) {
                            Icon(
                                if (selectedTab == BusinessTab.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "Notificaciones"
                            )
                        }
                    },
                    label = { Text("Alertas", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_biz_notifications")
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (pendingSyncCount > 0) {
                Surface(
                    color = Color(0xFF1A4B9E).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFFB8EC2E).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.Sync,
                            contentDescription = null,
                            tint = Color(0xFFB8EC2E),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (pendingSyncCount == 1) {
                                "1 registro en cola • Se publicará al recuperar conexión"
                            } else {
                                "$pendingSyncCount cambios en cola • Se publicarán al recuperar conexión"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { viewModel.syncPendingNow() },
                            modifier = Modifier.testTag("retry_pending_sync_button")
                        ) {
                            Text(
                                text = "Reintentar",
                                color = Color(0xFFB8EC2E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            val scheduledAt = business?.deletionScheduledAt
            if (scheduledAt != null) {
                val daysLeft = (((scheduledAt - System.currentTimeMillis()).coerceAtLeast(0L) + 86_399_999L) / 86_400_000L)
                    .coerceAtLeast(1L)
                Surface(
                    color = AlertRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AlertRed, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Eliminación de cuenta en $daysLeft días",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AlertRed,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                viewModel.restoreOwnBusinessAccount { restored ->
                                    if (restored) {
                                        scope.launch { snackbarHostState.showSnackbar("Cuenta restablecida. No se eliminará.") }
                                    } else {
                                        onSwitchToWelcome()
                                    }
                                }
                            },
                            modifier = Modifier.testTag("banner_restore_account_button")
                        ) {
                            Text("Recuperar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    BusinessTab.MY_STORE -> BusinessMyStoreTab(
                        business = business,
                        products = products,
                        reviews = reviews,
                        ratingHistory = ratingHistory,
                        onClearComments = { productId ->
                            viewModel.clearProductCommentsKeepRating(productId)
                            scope.launch { snackbarHostState.showSnackbar("Comentarios vaciados; valoración conservada") }
                        }
                    )
                    BusinessTab.OFFERS -> BusinessOffersTab(
                        business = business,
                        offers = activeOffers,
                        onPublishOrEditOffer = { id, title, desc ->
                            viewModel.publishOrUpdateJobOffer(id, title, desc) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (id == null) "Oferta laboral publicada" else "Oferta actualizada"
                                    )
                                }
                            }
                        },
                        onCancelOffer = { offerId ->
                            viewModel.cancelJobOffer(offerId)
                            scope.launch { snackbarHostState.showSnackbar("Oferta cerrada y movida al historial") }
                        }
                    )
                    BusinessTab.PRODUCTS -> BusinessProductsTab(
                        products = products,
                        onPublishOrUpdateProduct = { id, title, desc, price, cat, otherCat, unit, measure, imgs ->
                            viewModel.publishOrUpdateProduct(
                                productId = id,
                                title = title,
                                description = desc,
                                priceText = price,
                                category = cat,
                                otherCategoryDetail = otherCat,
                                measureUnit = unit,
                                measureValue = measure,
                                imagePaths = imgs
                            ) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (id == null) "Producto publicado en tu tienda" else "Producto actualizado"
                                    )
                                }
                            }
                        },
                        onDeleteProduct = { productId ->
                            viewModel.deleteProduct(productId)
                            scope.launch { snackbarHostState.showSnackbar("Producto eliminado") }
                        }
                    )
                    BusinessTab.HISTORY -> BusinessHistoryTab(
                        cancelledOffers = cancelledOffers,
                        onClearHistory = {
                            viewModel.clearBusinessHistory()
                            scope.launch { snackbarHostState.showSnackbar("Historial vaciado") }
                        }
                    )
                    BusinessTab.NOTIFICATIONS -> BusinessNotificationsTab(
                        notifications = notifications,
                        hasPendingAccountDeletion = business?.deletionScheduledAt != null,
                        onRestoreAccount = {
                            viewModel.restoreOwnBusinessAccount { restored ->
                                if (restored) {
                                    scope.launch { snackbarHostState.showSnackbar("Cuenta restablecida. No se eliminará.") }
                                } else {
                                    onSwitchToWelcome()
                                }
                            }
                        },
                        onMarkRead = { viewModel.markNotificationRead(it) },
                        onClearAll = {
                            viewModel.clearBusinessNotifications()
                            scope.launch { snackbarHostState.showSnackbar("Notificaciones vaciadas") }
                        }
                    )
                }
            }
        }

        if (showDeletionFloatingNotice) {
            AccountDeletionFloatingDialog(
                onRecover = {
                    viewModel.restoreOwnBusinessAccount { restored ->
                        showDeletionFloatingNotice = false
                        if (restored) {
                            scope.launch { snackbarHostState.showSnackbar("Cuenta recuperada. No se eliminará.") }
                        } else {
                            onSwitchToWelcome()
                        }
                    }
                },
                onDismiss = { showDeletionFloatingNotice = false }
            )
        }
    }
    }
}

@Composable
private fun AccountDeletionFloatingDialog(
    onRecover: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = AlertRed
            )
        },
        title = {
            Text(
                text = "Eliminación de cuenta",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = CubaConectaRepository.ACCOUNT_DELETION_MESSAGE,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onRecover,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTertiary),
                modifier = Modifier.testTag("floating_recover_account_button")
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Recuperar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BusinessHistoryTab(
    cancelledOffers: List<JobOfferEntity>,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ofertas cerradas (${cancelledOffers.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            if (cancelledOffers.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearHistory,
                    modifier = Modifier.testTag("clear_biz_history_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Vaciar")
                }
            }
        }

        if (cancelledOffers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Outlined.History,
                        contentDescription = null,
                        tint = Color(0xFFB3D4FF),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "Las ofertas canceladas por plaza ocupada aparecerán aquí.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0ECFF),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cancelledOffers, key = { it.id }) { offer ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF235BC4).copy(alpha = 0.72f),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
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
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF0A245C).copy(alpha = 0.65f)
                                ) {
                                    Text(
                                        text = "Plaza ocupada",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFB8EC2E),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Creada: ${formatDateTime(offer.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0ECFF)
                            )
                            offer.cancelledAt?.let {
                                Text(
                                    text = "Cerrada: ${formatDateTime(it)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0ECFF)
                                )
                            }
                            Text(
                                text = "${offer.address} • Tel: ${offer.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BusinessNotificationsTab(
    notifications: List<AppNotificationEntity>,
    hasPendingAccountDeletion: Boolean,
    onRestoreAccount: () -> Unit,
    onMarkRead: (String) -> Unit,
    onClearAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Notificaciones (${notifications.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            if (notifications.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_biz_notifications_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Vaciar")
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFB3D4FF),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "No tienes notificaciones de valoraciones o comentarios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0ECFF),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    val isAccountDeletionNotif = notif.referenceId == CubaConectaRepository.ACCOUNT_DELETION_REF
                    Card(
                        onClick = { onMarkRead(notif.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isAccountDeletionNotif -> AlertRed.copy(alpha = 0.18f)
                                notif.isRead -> Color(0xFF1E4FA8).copy(alpha = 0.72f)
                                else -> Color(0xFF2869D6).copy(alpha = 0.80f)
                            },
                            contentColor = Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isAccountDeletionNotif -> AlertRed
                                notif.isRead -> Color.White.copy(alpha = 0.28f)
                                else -> Color.White.copy(alpha = 0.45f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAccountDeletionNotif) Color(0xFFFFB4AB) else Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!notif.isRead) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isAccountDeletionNotif) AlertRed else MaterialTheme.colorScheme.secondary
                                    ) {
                                        Text(
                                            text = "Nueva",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = notif.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE0ECFF)
                            )
                            if (isAccountDeletionNotif && hasPendingAccountDeletion) {
                                Button(
                                    onClick = onRestoreAccount,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTertiary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("notification_restore_account_button")
                                ) {
                                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Restablecer cuenta", fontWeight = FontWeight.Bold)
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = formatDateTime(notif.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                if (!notif.isRead) {
                                    TextButton(onClick = { onMarkRead(notif.id) }) {
                                        Text("Marcar leída")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusinessSettingsScreen(
    business: BusinessEntity,
    onBack: () -> Unit,
    onSaveChanges: (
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
    ) -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onRestoreAccount: () -> Unit,
    onSwitchEcosystem: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var imagePath by remember(business) { mutableStateOf(business.imagePath) }
    var name by remember(business) { mutableStateOf(business.name) }
    var province by remember(business) { mutableStateOf(business.province) }
    var municipality by remember(business) { mutableStateOf(business.municipality) }
    var address by remember(business) { mutableStateOf(business.address) }
    var latitude by remember(business) { mutableStateOf(business.latitude) }
    var longitude by remember(business) { mutableStateOf(business.longitude) }
    var phoneDigits by remember(business) { mutableStateOf(extractEightCubanDigits(business.phone)) }
    var category by remember(business) { mutableStateOf(business.category) }
    var description by remember(business) { mutableStateOf(business.description) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showTerms by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ImageStorageHelper.copyUriToInternalStorage(context, uri)?.let { imagePath = it }
        }
    }

    EcosystemBackground {
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Ajustes de Empresa") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (imagePath != null) {
                            AsyncImage(
                                model = File(imagePath!!),
                                contentDescription = "Foto de la empresa",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Foto de la empresa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Toca para cambiar la imagen", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Nombre de la Empresa o negocio") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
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
                    label = { Text("Dirección") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LocationShareCard(
                    businessName = name,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    onLocationCaptured = { lat, lng -> latitude = lat; longitude = lng }
                )

                CubanPhoneField(
                    digits = phoneDigits,
                    onDigitsChange = { phoneDigits = it; errorMsg = null },
                    label = "Teléfono",
                    isError = errorMsg != null && phoneDigits.length != 8,
                    modifier = Modifier.testTag("biz_settings_phone_input")
                )

                CategoryPickerField(
                    selectedCategory = category,
                    onCategorySelected = { category = it }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Descripción") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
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
                            address.isBlank() -> errorMsg = "Ingresa la dirección."
                            phoneDigits.length != 8 -> errorMsg = "Ingresa los 8 dígitos del teléfono después de +53."
                            else -> onSaveChanges(
                                name, province, municipality, address,
                                latitude, longitude, formatCubanPhone(phoneDigits),
                                category, description, imagePath
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_business_settings_button")
                ) {
                    Text("Guardar cambios", fontWeight = FontWeight.Bold)
                }

                HorizontalDivider()

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1A4B9E).copy(alpha = 0.80f),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Soporte técnico",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ExternalIntents.SUPPORT_EMAIL,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0EEFF),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Button(
                            onClick = {
                                ExternalIntents.openSupportEmail(
                                    context = context,
                                    ecosystemName = "Empresa o negocio",
                                    senderName = name
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1976F3),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("biz_support_email_button")
                        ) {
                            Icon(
                                Icons.Filled.Email,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Contactar soporte por correo",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showTerms = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biz_terms_button")
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Términos y condiciones de uso")
                }

                OutlinedButton(
                    onClick = onSwitchEcosystem,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biz_switch_ecosystem_button")
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a pantalla de bienvenida")
                }

                HorizontalDivider()

                if (business.deletionScheduledAt != null) {
                    val daysLeft = (((business.deletionScheduledAt - System.currentTimeMillis()).coerceAtLeast(0L) + 86_399_999L) / 86_400_000L)
                        .coerceAtLeast(1L)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E9FF)),
                        border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = Color(0xFFB91C1C))
                                Text(
                                    text = "Cuenta programada para eliminación ($daysLeft días restantes)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB91C1C)
                                )
                            }
                            Text(
                                text = CubaConectaRepository.ACCOUNT_DELETION_MESSAGE,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF081B4B)
                            )
                            Button(
                                onClick = onRestoreAccount,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldTertiary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("biz_settings_restore_account_button")
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Restablecer cuenta", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onRequestDeleteAccount,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD6E9FF),
                            contentColor = Color(0xFFB91C1C)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("biz_delete_account_button")
                    ) {
                        Icon(
                            Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = Color(0xFFB91C1C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Eliminar cuenta",
                            color = Color(0xFFB91C1C),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
    }

    if (showTerms) {
        TermsAndConditionsDialog(onDismiss = { showTerms = false })
    }
}
