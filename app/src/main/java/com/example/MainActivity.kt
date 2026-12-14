package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.NotificationTargetAction
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.UserRole
import com.example.notifications.FixFlowNotificationManager
import com.example.ui.FixFlowViewModel
import com.example.ui.components.FixFlowBottomNavBar
import com.example.ui.components.FixFlowMainTopBar
import com.example.ui.components.MainTab
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ClientPaymentScreen
import com.example.ui.screens.CreateEditServiceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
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
    const val NOTIFICATIONS = "notifications"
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

data class NotificationDeepLink(
    val notificationId: String,
    val referenceId: String,
    val targetAction: NotificationTargetAction,
)

class MainActivity : ComponentActivity() {
    private val pendingDeepLinkState = mutableStateOf<NotificationDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDeepLinkState.value = extractDeepLink(intent)
        setContent {
            FixFlowTheme {
                val pendingDeepLink by pendingDeepLinkState
                FixFlowApp(
                    pendingDeepLink = pendingDeepLink,
                    onConsumeDeepLink = { pendingDeepLinkState.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLinkState.value = extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?): NotificationDeepLink? {
        if (intent == null) return null
        val referenceId = intent.getStringExtra(FixFlowNotificationManager.EXTRA_REFERENCE_ID)
            ?: return null
        val actionRaw = intent.getStringExtra(FixFlowNotificationManager.EXTRA_TARGET_ACTION)
            ?: return null
        val notificationId = intent.getStringExtra(FixFlowNotificationManager.EXTRA_NOTIFICATION_ID)
            ?: ""
        val targetAction = NotificationTargetAction.entries.firstOrNull { it.name == actionRaw }
            ?: NotificationTargetAction.NONE
        return NotificationDeepLink(
            notificationId = notificationId,
            referenceId = referenceId,
            targetAction = targetAction,
        )
    }
}

@Composable
fun FixFlowApp(
    viewModel: FixFlowViewModel = viewModel(),
    pendingDeepLink: NotificationDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {},
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var hasNotificationPermission by remember {
        mutableStateOf(FixFlowNotificationManager.hasNotificationPermission(context))
    }
    var promptedNotificationPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted || FixFlowNotificationManager.hasNotificationPermission(context)
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = true
        }
    }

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

    val openTargetFromNotification: (NotificationTargetAction, String) -> Unit = { action, referenceId ->
        when (action) {
            NotificationTargetAction.CLIENT_PAYMENT -> {
                navController.navigate(FixFlowRoutes.clientPayment(referenceId)) {
                    launchSingleTop = true
                }
            }
            NotificationTargetAction.PROVIDER_PAYMENT_CONFIRM -> {
                navController.navigate(FixFlowRoutes.providerPaymentConfirm(referenceId)) {
                    launchSingleTop = true
                }
            }
            NotificationTargetAction.REQUEST_DETAIL -> {
                navController.navigate(FixFlowRoutes.requestDetail(referenceId)) {
                    launchSingleTop = true
                }
            }
            NotificationTargetAction.PROVIDER_SERVICES -> {
                navigateToMainTab(MainTab.PROVIDER_SERVICES.route)
            }
            NotificationTargetAction.NONE -> Unit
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

    // Request POST_NOTIFICATIONS permission on Android 13+ once signed in
    LaunchedEffect(state.isReady, state.currentUser?.id) {
        if (state.isReady &&
            state.currentUser != null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !FixFlowNotificationManager.hasNotificationPermission(context) &&
            !promptedNotificationPermission
        ) {
            promptedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Navigate when user taps a notification from the phone's notification tray
    LaunchedEffect(pendingDeepLink, state.isReady, state.currentUser?.id) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        if (state.isReady && state.currentUser != null) {
            if (link.notificationId.isNotEmpty()) {
                viewModel.markNotificationRead(link.notificationId)
            }
            openTargetFromNotification(link.targetAction, link.referenceId)
            onConsumeDeepLink()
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
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    onOpenNotifications = {
                        hasNotificationPermission = FixFlowNotificationManager.hasNotificationPermission(context)
                        navController.navigate(FixFlowRoutes.NOTIFICATIONS) {
                            launchSingleTop = true
                        }
                    },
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

                composable(FixFlowRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = state.notifications,
                        hasSystemNotificationPermission = hasNotificationPermission,
                        onRequestSystemNotificationPermission = requestNotificationPermission,
                        onBack = { navController.popBackStack() },
                        onNotificationClick = { notification ->
                            viewModel.markNotificationRead(notification.id)
                            openTargetFromNotification(
                                notification.targetAction,
                                notification.referenceId,
                            )
                        },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                    )
                }
            }
        }
    }
}
