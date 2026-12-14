package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.UserRole
import com.example.ui.FixFlowViewModel
import com.example.ui.components.FixFlowBottomNavBar
import com.example.ui.components.FixFlowMainTopBar
import com.example.ui.components.MainTab
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ClientPaymentScreen
import com.example.ui.screens.CreateEditServiceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProviderPaymentConfirmScreen
import com.example.ui.screens.ProviderServicesScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.RequestDetailScreen
import com.example.ui.screens.RequestsListScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatesShowcaseScreen
import com.example.ui.theme.FixFlowTheme

object FixFlowRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SERVICE_DETAIL = "service_detail/{serviceId}"
    const val REQUEST_DETAIL = "request_detail/{requestId}"
    const val CLIENT_PAYMENT = "payment_client/{requestId}"
    const val PROVIDER_PAYMENT_CONFIRM = "payment_provider_confirm/{requestId}"
    const val SERVICE_EDITOR = "service_editor?serviceId={serviceId}"
    const val STATES_SHOWCASE = "states_showcase"

    fun serviceDetail(serviceId: String) = "service_detail/$serviceId"
    fun requestDetail(requestId: String) = "request_detail/$requestId"
    fun clientPayment(requestId: String) = "payment_client/$requestId"
    fun providerPaymentConfirm(requestId: String) = "payment_provider_confirm/$requestId"
    fun serviceEditor(serviceId: String? = null) =
        if (serviceId == null) "service_editor" else "service_editor?serviceId=$serviceId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixFlowTheme {
                FixFlowApp()
            }
        }
    }
}

@Composable
fun FixFlowApp(
    viewModel: FixFlowViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val mainRoutes = setOf(
        MainTab.HOME.route,
        MainTab.CATALOG.route,
        MainTab.REQUESTS.route,
        MainTab.PROVIDER_SERVICES.route,
        MainTab.PROVIDER_RECEIVED.route,
        MainTab.PROFILE.route,
    )
    val isMainTabRoute = currentRoute in mainRoutes

    val navigateToMainTab: (String) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateAfterAuth: () -> Unit = {
        navController.navigate(MainTab.HOME.route) {
            popUpTo(FixFlowRoutes.SPLASH) { inclusive = false }
            launchSingleTop = true
        }
    }

    // Automatically restore the currently signed-in user's separate session on app launch
    LaunchedEffect(state.isReady, state.currentUser?.id) {
        if (state.isReady && state.currentUser != null && currentRoute == FixFlowRoutes.SPLASH) {
            navController.navigate(MainTab.HOME.route) {
                popUpTo(FixFlowRoutes.SPLASH) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val topBarTitle = when (currentRoute) {
        MainTab.HOME.route -> "FixFlow"
        MainTab.CATALOG.route -> "Catálogo"
        MainTab.REQUESTS.route -> "Mis solicitudes"
        MainTab.PROVIDER_SERVICES.route -> "Mis servicios"
        MainTab.PROVIDER_RECEIVED.route -> "Solicitudes recibidas"
        MainTab.PROFILE.route -> "Mi perfil"
        else -> "FixFlow"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (isMainTabRoute) {
                FixFlowMainTopBar(
                    title = topBarTitle,
                    activeRole = state.activeRole,
                    titleIsBrandPrimary = currentRoute == MainTab.HOME.route,
                )
            }
        },
        bottomBar = {
            if (isMainTabRoute && currentRoute != null) {
                FixFlowBottomNavBar(
                    activeRole = state.activeRole,
                    currentRoute = currentRoute,
                    onSelectTab = { tab -> navigateToMainTab(tab.route) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = FixFlowRoutes.SPLASH,
            ) {
                composable(FixFlowRoutes.SPLASH) {
                    SplashScreen(
                        onNavigateToLogin = {
                            viewModel.clearAuthError()
                            navController.navigate(FixFlowRoutes.LOGIN)
                        },
                        onNavigateToRegister = {
                            viewModel.clearAuthError()
                            navController.navigate(FixFlowRoutes.REGISTER)
                        },
                    )
                }

                composable(FixFlowRoutes.LOGIN) {
                    LoginScreen(
                        authError = state.authError,
                        onClearError = { viewModel.clearAuthError() },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(FixFlowRoutes.SPLASH) {
                                    popUpTo(FixFlowRoutes.LOGIN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onSubmitLogin = { email, password, expectedRole ->
                            viewModel.loginWithCredentials(
                                email = email,
                                password = password,
                                expectedRole = expectedRole,
                                onSuccess = navigateAfterAuth,
                            )
                        },
                        onNavigateToRegister = {
                            viewModel.clearAuthError()
                            navController.navigate(FixFlowRoutes.REGISTER)
                        },
                    )
                }

                composable(FixFlowRoutes.REGISTER) {
                    RegisterScreen(
                        authError = state.authError,
                        onClearError = { viewModel.clearAuthError() },
                        onBack = { navController.popBackStack() },
                        onSubmitRegister = { fullName, email, password, role ->
                            viewModel.registerUser(fullName, email, password, role, navigateAfterAuth)
                        },
                        onNavigateToLogin = {
                            viewModel.clearAuthError()
                            navController.navigate(FixFlowRoutes.LOGIN) {
                                popUpTo(FixFlowRoutes.LOGIN) { inclusive = true }
                            }
                        },
                    )
                }

                composable(MainTab.HOME.route) {
                    DashboardScreen(
                        state = state,
                        onHomeQueryChange = viewModel::setHomeQuery,
                        onHomeCategoryChange = viewModel::setHomeCategory,
                        onOpenService = { serviceId ->
                            navController.navigate(FixFlowRoutes.serviceDetail(serviceId))
                        },
                        onOpenRequest = { requestId ->
                            navController.navigate(FixFlowRoutes.requestDetail(requestId))
                        },
                        onOpenClientPayment = { requestId ->
                            navController.navigate(FixFlowRoutes.clientPayment(requestId))
                        },
                        onOpenProviderPaymentConfirm = { requestId ->
                            navController.navigate(FixFlowRoutes.providerPaymentConfirm(requestId))
                        },
                        onViewAllRequesterRequests = {
                            viewModel.setRequestStatusFilter(null)
                            navigateToMainTab(MainTab.REQUESTS.route)
                        },
                        onViewProviderRequestsWithFilter = { filter ->
                            viewModel.setRequestStatusFilter(filter)
                            navigateToMainTab(MainTab.PROVIDER_RECEIVED.route)
                        },
                        onCreateNewService = {
                            navController.navigate(FixFlowRoutes.serviceEditor(null))
                        },
                    )
                }

                composable(MainTab.CATALOG.route) {
                    CatalogScreen(
                        state = state,
                        onQueryChange = viewModel::setCatalogQuery,
                        onCategoryChange = viewModel::setCatalogCategory,
                        onOpenService = { serviceId ->
                            navController.navigate(FixFlowRoutes.serviceDetail(serviceId))
                        },
                    )
                }

                composable(MainTab.REQUESTS.route) {
                    RequestsListScreen(
                        activeRole = UserRole.REQUESTER,
                        requests = state.requesterRequests,
                        selectedFilter = state.requestStatusFilter,
                        onSelectFilter = viewModel::setRequestStatusFilter,
                        onOpenRequest = { requestId ->
                            val req = state.requesterRequests.firstOrNull { it.id == requestId }
                            if (req?.status == RequestStatus.COMPLETED &&
                                req.paymentStatus == PaymentStatus.PENDING_PAYMENT
                            ) {
                                navController.navigate(FixFlowRoutes.clientPayment(requestId))
                            } else {
                                navController.navigate(FixFlowRoutes.requestDetail(requestId))
                            }
                        },
                    )
                }

                composable(MainTab.PROVIDER_SERVICES.route) {
                    ProviderServicesScreen(
                        services = state.providerServices,
                        onCreateService = {
                            navController.navigate(FixFlowRoutes.serviceEditor(null))
                        },
                        onEditService = { serviceId ->
                            navController.navigate(FixFlowRoutes.serviceEditor(serviceId))
                        },
                        onToggleActive = viewModel::toggleServiceActive,
                    )
                }

                composable(MainTab.PROVIDER_RECEIVED.route) {
                    RequestsListScreen(
                        activeRole = UserRole.SERVICE_PROVIDER,
                        requests = state.providerRequests,
                        selectedFilter = state.requestStatusFilter,
                        onSelectFilter = viewModel::setRequestStatusFilter,
                        onOpenRequest = { requestId ->
                            val req = state.providerRequests.firstOrNull { it.id == requestId }
                            if (req?.status == RequestStatus.COMPLETED &&
                                req.paymentStatus == PaymentStatus.PAYMENT_SUBMITTED
                            ) {
                                navController.navigate(FixFlowRoutes.providerPaymentConfirm(requestId))
                            } else {
                                navController.navigate(FixFlowRoutes.requestDetail(requestId))
                            }
                        },
                    )
                }

                composable(MainTab.PROFILE.route) {
                    ProfileScreen(
                        user = state.currentUser,
                        onOpenStatesShowcase = {
                            navController.navigate(FixFlowRoutes.STATES_SHOWCASE)
                        },
                        onConfirmLogout = {
                            viewModel.logout {
                                navController.navigate(FixFlowRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }

                composable(
                    route = FixFlowRoutes.SERVICE_DETAIL,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType }),
                ) { entry ->
                    val serviceId = entry.arguments?.getString("serviceId") ?: ""
                    val service by viewModel.observeService(serviceId).collectAsStateWithLifecycle(
                        initialValue = state.activeServices.firstOrNull { it.id == serviceId },
                    )
                    ServiceDetailScreen(
                        service = service,
                        activeRole = state.activeRole,
                        currentUserId = state.currentUser?.id,
                        onBack = { navController.popBackStack() },
                        onEditService = { id ->
                            navController.navigate(FixFlowRoutes.serviceEditor(id))
                        },
                        onSubmitRequest = { svc, address, notes ->
                            viewModel.createServiceRequest(svc, address, notes) { createdId ->
                                navController.navigate(FixFlowRoutes.requestDetail(createdId)) {
                                    popUpTo(FixFlowRoutes.serviceDetail(svc.id)) { inclusive = true }
                                }
                            }
                        },
                    )
                }

                composable(
                    route = FixFlowRoutes.REQUEST_DETAIL,
                    arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
                ) { entry ->
                    val requestId = entry.arguments?.getString("requestId") ?: ""
                    val allKnown = state.requesterRequests + state.providerRequests
                    val request by viewModel.observeRequest(requestId).collectAsStateWithLifecycle(
                        initialValue = allKnown.firstOrNull { it.id == requestId },
                    )
                    RequestDetailScreen(
                        request = request,
                        activeRole = state.activeRole,
                        onBack = { navController.popBackStack() },
                        onUpdateStatus = viewModel::updateRequestStatus,
                        onOpenClientPayment = { id ->
                            navController.navigate(FixFlowRoutes.clientPayment(id))
                        },
                        onOpenProviderPaymentConfirm = { id ->
                            navController.navigate(FixFlowRoutes.providerPaymentConfirm(id))
                        },
                    )
                }

                composable(
                    route = FixFlowRoutes.CLIENT_PAYMENT,
                    arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
                ) { entry ->
                    val requestId = entry.arguments?.getString("requestId") ?: ""
                    val allKnown = state.requesterRequests + state.providerRequests
                    val request by viewModel.observeRequest(requestId).collectAsStateWithLifecycle(
                        initialValue = allKnown.firstOrNull { it.id == requestId },
                    )
                    ClientPaymentScreen(
                        request = request,
                        onBack = { navController.popBackStack() },
                        onSubmitPayment = { id, method, ref ->
                            viewModel.submitPayment(id, method, ref) {
                                // Stay on screen to display confirmation receipt or user taps back
                            }
                        },
                    )
                }

                composable(
                    route = FixFlowRoutes.PROVIDER_PAYMENT_CONFIRM,
                    arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
                ) { entry ->
                    val requestId = entry.arguments?.getString("requestId") ?: ""
                    val allKnown = state.requesterRequests + state.providerRequests
                    val request by viewModel.observeRequest(requestId).collectAsStateWithLifecycle(
                        initialValue = allKnown.firstOrNull { it.id == requestId },
                    )
                    ProviderPaymentConfirmScreen(
                        request = request,
                        onBack = { navController.popBackStack() },
                        onConfirmPayment = { id ->
                            viewModel.confirmPayment(id) {
                                // Receipt updates reactively in place
                            }
                        },
                    )
                }

                composable(
                    route = FixFlowRoutes.SERVICE_EDITOR,
                    arguments = listOf(
                        navArgument("serviceId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) { entry ->
                    val serviceId = entry.arguments?.getString("serviceId")
                    val existingService = if (serviceId != null) {
                        val observed by viewModel.observeService(serviceId).collectAsStateWithLifecycle(
                            initialValue = state.providerServices.firstOrNull { it.id == serviceId },
                        )
                        observed
                    } else {
                        null
                    }
                    CreateEditServiceScreen(
                        existingService = existingService,
                        onBack = { navController.popBackStack() },
                        onSave = { title, desc, cat, price, duration, imageUrl ->
                            viewModel.saveService(
                                existingId = serviceId,
                                title = title,
                                description = desc,
                                category = cat,
                                priceEstimate = price,
                                durationEstimate = duration,
                                imageUrl = imageUrl,
                                onSaved = { navController.popBackStack() },
                            )
                        },
                    )
                }

                composable(FixFlowRoutes.STATES_SHOWCASE) {
                    StatesShowcaseScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
