package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.Switch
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
import com.example.data.local.AppNotificationEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.JobAlertSubscriptionEntity
import com.example.data.local.SavedHistoryItemEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.CubaConectaViewModel
import com.example.ui.components.ContactActionRow
import com.example.ui.components.CubanPhoneField
import com.example.ui.components.EcosystemBackground
import com.example.ui.components.ProvinceMunicipalitySelector
import com.example.ui.components.TermsAndConditionsDialog
import com.example.ui.components.extractEightCubanDigits
import com.example.ui.components.formatCubanPhone
import com.example.ui.components.formatDateTime
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DtoMidnightNavy
import com.example.ui.theme.EmeraldTertiary
import com.example.util.ExternalIntents
import kotlinx.coroutines.launch
import java.io.File

enum class UserTab(val label: String) {
    OFFERS("Ofertas"),
    IN_STORE("En tienda"),
    HISTORY("Historial"),
    NOTIFICATIONS("Alertas"),
    SETTINGS("Ajustes")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserEcosystemScreen(
    viewModel: CubaConectaViewModel,
    onSwitchToWelcome: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allBusinesses by viewModel.provinceBusinesses.collectAsStateWithLifecycle()
    val allOffers by viewModel.provinceActiveOffers.collectAsStateWithLifecycle()
    val allProducts by viewModel.provinceProducts.collectAsStateWithLifecycle()
    val userProvince = userProfile?.province.orEmpty()
    val savedHistory by viewModel.userSavedHistory.collectAsStateWithLifecycle()
    val notifications by viewModel.userNotifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.userUnreadCount.collectAsStateWithLifecycle()
    val alertSubs by viewModel.jobAlertSubscriptions.collectAsStateWithLifecycle()
    val followedIds by viewModel.followedBusinessIds.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshingMarketplace.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(UserTab.OFFERS) }
    val tabHistory = remember { mutableStateListOf<UserTab>() }
    var showAlertSelectorScreen by rememberSaveable { mutableStateOf(false) }
    var highlightedBusinessId by rememberSaveable { mutableStateOf<String?>(null) }
    var highlightedBusinessName by rememberSaveable { mutableStateOf<String?>(null) }

    fun navigateToTab(target: UserTab) {
        if (target != selectedTab) {
            tabHistory.add(selectedTab)
            selectedTab = target
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        viewModel.checkExpiredAccountDeletions()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (showAlertSelectorScreen) {
        JobAlertBusinessPickerScreen(
            allBusinesses = allBusinesses,
            currentSubscriptions = alertSubs,
            onBack = { showAlertSelectorScreen = false },
            onSaveSubscriptions = { selected ->
                viewModel.saveJobAlertSubscriptions(selected) {
                    showAlertSelectorScreen = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Alertas guardadas (${selected.size} empresas)")
                    }
                }
            }
        )
        return
    }

    BackHandler(enabled = tabHistory.isNotEmpty() || selectedTab != UserTab.OFFERS) {
        if (tabHistory.isNotEmpty()) {
            selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
        } else {
            selectedTab = UserTab.OFFERS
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
                            text = userProfile?.name?.takeIf { it.isNotBlank() } ?: "Trabajos y Ofertas",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DtoMidnightNavy.copy(alpha = 0.78f),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = DtoMidnightNavy.copy(alpha = 0.88f)) {
                NavigationBarItem(
                    selected = selectedTab == UserTab.OFFERS,
                    onClick = { navigateToTab(UserTab.OFFERS) },
                    icon = {
                        Icon(
                            if (selectedTab == UserTab.OFFERS) Icons.Filled.Work else Icons.Outlined.WorkOutline,
                            contentDescription = "Ofertas"
                        )
                    },
                    label = { Text("Ofertas", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_user_offers")
                )
                NavigationBarItem(
                    selected = selectedTab == UserTab.IN_STORE,
                    onClick = { navigateToTab(UserTab.IN_STORE) },
                    icon = {
                        Icon(
                            if (selectedTab == UserTab.IN_STORE) Icons.Filled.Store else Icons.Outlined.Store,
                            contentDescription = "En tienda"
                        )
                    },
                    label = { Text("En tienda", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_user_store")
                )
                NavigationBarItem(
                    selected = selectedTab == UserTab.HISTORY,
                    onClick = { navigateToTab(UserTab.HISTORY) },
                    icon = {
                        Icon(
                            if (selectedTab == UserTab.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                            contentDescription = "Historial"
                        )
                    },
                    label = { Text("Historial", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_user_history")
                )
                NavigationBarItem(
                    selected = selectedTab == UserTab.NOTIFICATIONS,
                    onClick = { navigateToTab(UserTab.NOTIFICATIONS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text("$unreadCount") }
                                }
                            }
                        ) {
                            Icon(
                                if (selectedTab == UserTab.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "Notificaciones"
                            )
                        }
                    },
                    label = { Text("Alertas", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_user_notifications")
                )
                NavigationBarItem(
                    selected = selectedTab == UserTab.SETTINGS,
                    onClick = { navigateToTab(UserTab.SETTINGS) },
                    icon = {
                        Icon(
                            if (selectedTab == UserTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = "Ajustes"
                        )
                    },
                    label = { Text("Ajustes", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_user_settings")
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                UserTab.OFFERS -> UserOffersTab(
                    viewModel = viewModel,
                    userProvince = userProvince,
                    allBusinesses = allBusinesses,
                    allOffers = allOffers,
                    allProducts = allProducts,
                    followedBusinessIds = followedIds.toSet(),
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        viewModel.refreshUserMarketplace {
                            scope.launch {
                                snackbarHostState.showSnackbar("Actualización exitosa")
                            }
                        }
                    },
                    onFollowBusiness = { biz ->
                        viewModel.followBusiness(biz) {
                            scope.launch { snackbarHostState.showSnackbar("Conectado a ${biz.name} por enlace directo") }
                        }
                    },
                    onUnfollowBusiness = { biz ->
                        viewModel.unfollowBusiness(biz.id) {
                            scope.launch { snackbarHostState.showSnackbar("Dejaste de seguir a ${biz.name}") }
                        }
                    },
                    onSaveOfferToHistory = { offer ->
                        viewModel.saveOfferToHistory(offer)
                        scope.launch { snackbarHostState.showSnackbar("Oferta guardada en Historial") }
                    },
                    onSaveProductToHistory = { product ->
                        viewModel.saveProductToHistory(product)
                        scope.launch { snackbarHostState.showSnackbar("Producto guardado en Historial") }
                    },
                    onOpenInGlobalStore = { biz ->
                        highlightedBusinessId = biz.id
                        highlightedBusinessName = biz.name
                        navigateToTab(UserTab.IN_STORE)
                    },
                    onReviewSubmitted = {
                        scope.launch { snackbarHostState.showSnackbar("¡Gracias por tu valoración y comentario!") }
                    }
                )
                UserTab.IN_STORE -> UserInStoreTab(
                    viewModel = viewModel,
                    userProvince = userProvince,
                    allBusinesses = allBusinesses,
                    allProducts = allProducts,
                    followedBusinessIds = followedIds.toSet(),
                    highlightedBusinessId = highlightedBusinessId,
                    highlightedBusinessName = highlightedBusinessName,
                    onClearHighlight = {
                        highlightedBusinessId = null
                        highlightedBusinessName = null
                    },
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        viewModel.refreshUserMarketplace {
                            scope.launch {
                                snackbarHostState.showSnackbar("Actualización exitosa")
                            }
                        }
                    },
                    onFollowAllBusinesses = {
                        viewModel.followAllBusinesses(allBusinesses) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Conectado a las empresas de $userProvince (${allBusinesses.size})")
                            }
                        }
                    },
                    onSaveProductToHistory = { product ->
                        viewModel.saveProductToHistory(product)
                        scope.launch { snackbarHostState.showSnackbar("Producto guardado en Historial") }
                    },
                    onReviewSubmitted = {
                        scope.launch { snackbarHostState.showSnackbar("¡Gracias por tu valoración y comentario!") }
                    }
                )
                UserTab.HISTORY -> UserHistoryTab(
                    items = savedHistory,
                    onDeleteItem = { viewModel.deleteSavedHistoryItem(it) },
                    onClearAll = {
                        viewModel.clearUserSavedHistory()
                        scope.launch { snackbarHostState.showSnackbar("Historial vaciado") }
                    }
                )
                UserTab.NOTIFICATIONS -> UserNotificationsTab(
                    notifications = notifications,
                    onReadNotification = { viewModel.markNotificationRead(it) },
                    onClearAll = {
                        viewModel.clearUserNotifications()
                        scope.launch { snackbarHostState.showSnackbar("Notificaciones vaciadas") }
                    }
                )
                UserTab.SETTINGS -> UserSettingsTab(
                    profile = userProfile,
                    subscriptionsCount = alertSubs.size,
                    onSaveProfile = { name, prov, mun, phone, prof ->
                        viewModel.saveUserProfile(name, prov, mun, phone, prof) {
                            scope.launch { snackbarHostState.showSnackbar("Datos actualizados") }
                        }
                    },
                    onToggleAlerts = { enabled ->
                        viewModel.setJobAlertsEnabled(enabled)
                    },
                    onOpenAlertBusinessPicker = { showAlertSelectorScreen = true },
                    onDeleteAccount = {
                        viewModel.deleteUserAccount {
                            onSwitchToWelcome()
                        }
                    },
                    onSwitchEcosystem = onSwitchToWelcome
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserHistoryTab(
    items: List<SavedHistoryItemEntity>,
    onDeleteItem: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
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
                text = "Elementos guardados (${items.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            if (items.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_user_history_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Vaciar historial")
                }
            }
        }

        if (items.isEmpty()) {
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
                        Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = Color(0xFFB3D4FF),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "Guarda ofertas laborales o productos para revisarlos luego.",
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
                items(items, key = { it.id }) { saved ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF235BC4).copy(alpha = 0.74f),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!saved.imagePath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(saved.imagePath),
                                        contentDescription = saved.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF0A245C).copy(alpha = 0.65f)
                                    ) {
                                        Text(
                                            text = saved.badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFB8EC2E),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = saved.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = saved.businessName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFB3D4FF)
                                    )
                                }
                                IconButton(onClick = { onDeleteItem(saved.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color(0xFFFFB4AB))
                                }
                            }

                            if (saved.subtitle.isNotBlank()) {
                                Text(
                                    text = saved.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0ECFF)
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
                                            latitude = saved.latitude,
                                            longitude = saved.longitude,
                                            label = saved.businessName,
                                            fallbackAddress = saved.address
                                        )
                                    }
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mapa")
                                }
                                ContactActionRow(
                                    phone = saved.phone,
                                    prefillMessage = "Hola ${saved.businessName}, me interesa: ${saved.title}"
                                )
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
private fun UserNotificationsTab(
    notifications: List<AppNotificationEntity>,
    onReadNotification: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    var openedNotification by remember { mutableStateOf<AppNotificationEntity?>(null) }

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
                text = "Alertas de empleo (${notifications.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            if (notifications.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_user_notifications_button")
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
                        text = "Activa alertas de empleo en Ajustes para recibir avisos aquí.",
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
                    Card(
                        onClick = {
                            onReadNotification(notif.id)
                            openedNotification = notif
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) {
                                Color(0xFF1E4FA8).copy(alpha = 0.72f)
                            } else {
                                Color(0xFF2869D6).copy(alpha = 0.80f)
                            },
                            contentColor = Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (notif.isRead) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.48f)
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
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!notif.isRead) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondary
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
                                TextButton(
                                    onClick = {
                                        onReadNotification(notif.id)
                                        openedNotification = notif
                                    }
                                ) {
                                    Text("Leer oferta")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    openedNotification?.let { notif ->
        AlertDialog(
            onDismissRequest = { openedNotification = null },
            title = { Text(notif.offerTitle.ifBlank { notif.title }) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Empresa: ${notif.businessName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (notif.address.isNotBlank()) {
                        Text(
                            text = "Dirección: ${notif.address}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (notif.phone.isNotBlank()) {
                        Text(
                            text = "Contacto: ${notif.phone}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "Publicado: ${formatDateTime(notif.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (notif.address.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openGoogleMaps(
                                    context = context,
                                    latitude = notif.latitude,
                                    longitude = notif.longitude,
                                    label = notif.businessName,
                                    fallbackAddress = notif.address
                                )
                            }
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ver en Google Maps")
                        }
                    }
                    if (notif.phone.isNotBlank()) {
                        ContactActionRow(
                            phone = notif.phone,
                            prefillMessage = "Hola ${notif.businessName}, vi su oferta de ${notif.offerTitle}."
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { openedNotification = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
private fun UserSettingsTab(
    profile: UserProfileEntity?,
    subscriptionsCount: Int,
    onSaveProfile: (name: String, province: String, municipality: String, phone: String, profession: String) -> Unit,
    onToggleAlerts: (Boolean) -> Unit,
    onOpenAlertBusinessPicker: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSwitchEcosystem: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(profile) { mutableStateOf(profile?.name.orEmpty()) }
    var province by remember(profile) { mutableStateOf(profile?.province ?: "La Habana") }
    var municipality by remember(profile) { mutableStateOf(profile?.municipality ?: "Plaza de la Revolución") }
    var phoneDigits by remember(profile) { mutableStateOf(extractEightCubanDigits(profile?.phone.orEmpty())) }
    var profession by remember(profile) { mutableStateOf(profile?.profession.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showTerms by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Job Alerts Configuration Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = EmeraldTertiary.copy(alpha = 0.14f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, EmeraldTertiary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = EmeraldTertiary
                            )
                            Column {
                                Text(
                                    text = "Alertas de empleos",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (profile?.alertsEnabled != false) {
                                        "Activadas • $subscriptionsCount empresas seleccionadas"
                                    } else {
                                        "Desactivadas"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = profile?.alertsEnabled ?: true,
                            onCheckedChange = onToggleAlerts,
                            modifier = Modifier.testTag("job_alerts_switch")
                        )
                    }

                    FilledTonalButton(
                        onClick = onOpenAlertBusinessPicker,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("configure_job_alerts_button")
                    ) {
                        Text("Activar alerta de trabajo (Elegir empresas)")
                    }
                }
            }

            Text(
                text = "Tus datos personales",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Su nombre") },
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

            CubanPhoneField(
                digits = phoneDigits,
                onDigitsChange = { phoneDigits = it; errorMsg = null },
                isError = errorMsg != null && phoneDigits.length != 8,
                modifier = Modifier.testTag("user_settings_phone_input")
            )

            OutlinedTextField(
                value = profession,
                onValueChange = { profession = it; errorMsg = null },
                label = { Text("Profesión") },
                singleLine = true,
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
                        name.isBlank() -> errorMsg = "Ingresa tu nombre."
                        phoneDigits.length != 8 -> errorMsg = "Ingresa los 8 dígitos del teléfono después de +53."
                        else -> onSaveProfile(name, province, municipality, formatCubanPhone(phoneDigits), profession)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_user_settings_button")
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
                                ecosystemName = "Trabajos y Ofertas",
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
                            .testTag("user_support_email_button")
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
                    .testTag("user_terms_button")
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
                    .testTag("user_switch_ecosystem_button")
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Volver a pantalla de bienvenida")
            }

            HorizontalDivider()

            Button(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD6E9FF),
                    contentColor = Color(0xFFB91C1C)
                ),
                border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("user_delete_account_button")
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

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showTerms) {
        TermsAndConditionsDialog(onDismiss = { showTerms = false })
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar cuenta", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "¿Seguro que deseas eliminar tu cuenta? Se borrarán tus datos personales, empresas seguidas, alertas e historial guardado."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.testTag("confirm_user_delete_account_button")
                ) {
                    Text("Eliminar cuenta", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobAlertBusinessPickerScreen(
    allBusinesses: List<BusinessEntity>,
    currentSubscriptions: List<JobAlertSubscriptionEntity>,
    onBack: () -> Unit,
    onSaveSubscriptions: (List<BusinessEntity>) -> Unit
) {
    BackHandler(onBack = onBack)

    val selectedIds = remember(currentSubscriptions) {
        mutableStateListOf<String>().apply {
            addAll(currentSubscriptions.map { it.businessId })
        }
    }

    EcosystemBackground {
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Alertas por empresa") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Selecciona una o varias empresas. Te notificaremos cuando publiquen una nueva oferta laboral.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE0ECFF)
            )

            if (allBusinesses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no se han descubierto empresas registradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0ECFF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allBusinesses, key = { it.id }) { biz ->
                        val isChecked = biz.id in selectedIds
                        Card(
                            onClick = {
                                if (isChecked) selectedIds.remove(biz.id) else selectedIds.add(biz.id)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChecked) {
                                    Color(0xFF2869D6).copy(alpha = 0.80f)
                                } else {
                                    Color(0xFF1E4FA8).copy(alpha = 0.72f)
                                },
                                contentColor = Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isChecked) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.30f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked && biz.id !in selectedIds) {
                                            selectedIds.add(biz.id)
                                        } else if (!checked) {
                                            selectedIds.remove(biz.id)
                                        }
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = biz.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${biz.category} • ${biz.municipality}, ${biz.province}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE0ECFF)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val chosen = allBusinesses.filter { it.id in selectedIds }
                    onSaveSubscriptions(chosen)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_job_alerts_button")
            ) {
                Text("Guardar alertas (${selectedIds.size})", fontWeight = FontWeight.Bold)
            }
        }
    }
    }
}
