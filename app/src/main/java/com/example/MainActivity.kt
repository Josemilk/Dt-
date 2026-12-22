package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.CubaConectaViewModel
import com.example.ui.screens.BusinessEcosystemScreen
import com.example.ui.screens.BusinessRegistrationScreen
import com.example.ui.screens.UserEcosystemScreen
import com.example.ui.screens.UserRegistrationScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CubaConectaTheme

const val ROUTE_WELCOME = "welcome"
const val ROUTE_BUSINESS_REGISTER = "business_register"
const val ROUTE_BUSINESS_HOME = "business_home"
const val ROUTE_USER_REGISTER = "user_register"
const val ROUTE_USER_HOME = "user_home"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CubaConectaTheme {
                CubaConectaNavRoot()
            }
        }
    }
}

@Composable
fun CubaConectaNavRoot(
    viewModel: CubaConectaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val ownBusiness by viewModel.ownBusiness.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val mqttState by viewModel.mqttState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.checkExpiredAccountDeletions()
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_WELCOME
    ) {
        composable(ROUTE_WELCOME) {
            LaunchedEffect(Unit) {
                viewModel.checkExpiredAccountDeletions()
            }
            WelcomeScreen(
                hasBusinessProfile = ownBusiness != null,
                hasUserProfile = userProfile != null,
                mqttState = mqttState,
                onRetryMqtt = { viewModel.reconnectMqtt() },
                onBusinessClick = {
                    if (ownBusiness != null) {
                        navController.navigate(ROUTE_BUSINESS_HOME) {
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(ROUTE_BUSINESS_REGISTER) {
                            launchSingleTop = true
                        }
                    }
                },
                onJobsClick = {
                    if (userProfile != null) {
                        navController.navigate(ROUTE_USER_HOME) {
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(ROUTE_USER_REGISTER) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(ROUTE_BUSINESS_REGISTER) {
            BusinessRegistrationScreen(
                onBack = {
                    if (!navController.popBackStack(ROUTE_WELCOME, inclusive = false)) {
                        navController.navigate(ROUTE_WELCOME) { launchSingleTop = true }
                    }
                },
                onSaveBusiness = { name, province, municipality, address, lat, lng, phone, cat, desc, img ->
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
                            navController.navigate(ROUTE_BUSINESS_HOME) {
                                popUpTo(ROUTE_BUSINESS_REGISTER) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            )
        }

        composable(ROUTE_BUSINESS_HOME) {
            BusinessEcosystemScreen(
                viewModel = viewModel,
                onSwitchToWelcome = {
                    if (!navController.popBackStack(ROUTE_WELCOME, inclusive = false)) {
                        navController.navigate(ROUTE_WELCOME) { launchSingleTop = true }
                    }
                }
            )
        }

        composable(ROUTE_USER_REGISTER) {
            UserRegistrationScreen(
                onBack = {
                    if (!navController.popBackStack(ROUTE_WELCOME, inclusive = false)) {
                        navController.navigate(ROUTE_WELCOME) { launchSingleTop = true }
                    }
                },
                onSaveUser = { name, province, municipality, phone, profession ->
                    viewModel.saveUserProfile(
                        name = name,
                        province = province,
                        municipality = municipality,
                        phone = phone,
                        profession = profession,
                        onSaved = {
                            navController.navigate(ROUTE_USER_HOME) {
                                popUpTo(ROUTE_USER_REGISTER) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            )
        }

        composable(ROUTE_USER_HOME) {
            UserEcosystemScreen(
                viewModel = viewModel,
                onSwitchToWelcome = {
                    if (!navController.popBackStack(ROUTE_WELCOME, inclusive = false)) {
                        navController.navigate(ROUTE_WELCOME) { launchSingleTop = true }
                    }
                }
            )
        }
    }
}
