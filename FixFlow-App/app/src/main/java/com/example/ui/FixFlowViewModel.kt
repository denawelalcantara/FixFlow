package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FixFlowApi
import com.example.data.FixFlowDatabase
import com.example.data.FixFlowRepository
import com.example.data.NotificationEntity
import com.example.data.RequestStatus
import com.example.data.ServiceEntity
import com.example.data.ServiceRequestEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.notifications.FixFlowNotificationManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FixFlowUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val activeServices: List<ServiceEntity> = emptyList(),
    val providerServices: List<ServiceEntity> = emptyList(),
    val requesterRequests: List<ServiceRequestEntity> = emptyList(),
    val providerRequests: List<ServiceRequestEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val homeQuery: String = "",
    val homeCategory: String = "Todos",
    val catalogQuery: String = "",
    val catalogCategory: String = "Todos",
    val requestStatusFilter: RequestStatus? = null,
    val authError: String? = null,
) {
    val activeRole: UserRole
        get() = currentUser?.role ?: UserRole.REQUESTER

    val pendingCount: Int
        get() = providerRequests.count { it.status == RequestStatus.PENDING }

    val inProgressCount: Int
        get() = providerRequests.count { it.status == RequestStatus.IN_PROGRESS }

    val completedCount: Int
        get() = providerRequests.count { it.status == RequestStatus.COMPLETED }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FixFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs by lazy {
        application.getSharedPreferences("fixflow_session_prefs", Context.MODE_PRIVATE)
    }

    private val repository: FixFlowRepository by lazy {
        val db = FixFlowDatabase.getInstance(application)
        FixFlowRepository(db.fixFlowDao())
    }

    private val currentUserId = MutableStateFlow<String?>(null)
    private val isReadyFlow = MutableStateFlow(false)
    private val homeQuery = MutableStateFlow("")
    private val homeCategory = MutableStateFlow("Todos")
    private val catalogQuery = MutableStateFlow("")
    private val catalogCategory = MutableStateFlow("Todos")
    private val requestStatusFilter = MutableStateFlow<RequestStatus?>(null)
    private val authError = MutableStateFlow<String?>(null)

    private val currentUserFlow = currentUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(null) else repository.observeUser(uid)
    }

    private val activeServicesFlow = repository.observeActiveServices()

    private val providerServicesFlow = currentUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeProviderServices(uid)
    }

    private val requesterRequestsFlow = currentUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeRequesterRequests(uid)
    }

    private val providerRequestsFlow = currentUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeProviderRequests(uid)
    }

    private val notificationsFlow = currentUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeUserNotifications(uid)
    }

    val uiState: StateFlow<FixFlowUiState> = combine(
        isReadyFlow,
        currentUserFlow,
        activeServicesFlow,
        providerServicesFlow,
        requesterRequestsFlow,
        providerRequestsFlow,
        notificationsFlow,
        homeQuery,
        homeCategory,
        catalogQuery,
        catalogCategory,
        requestStatusFilter,
        authError,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        FixFlowUiState(
            isReady = values[0] as Boolean,
            currentUser = values[1] as UserEntity?,
            activeServices = values[2] as List<ServiceEntity>,
            providerServices = values[3] as List<ServiceEntity>,
            requesterRequests = values[4] as List<ServiceRequestEntity>,
            providerRequests = values[5] as List<ServiceRequestEntity>,
            notifications = values[6] as List<NotificationEntity>,
            homeQuery = values[7] as String,
            homeCategory = values[8] as String,
            catalogQuery = values[9] as String,
            catalogCategory = values[10] as String,
            requestStatusFilter = values[11] as RequestStatus?,
            authError = values[12] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FixFlowUiState(),
    )

    init {
        FixFlowNotificationManager.ensureChannels(application)
        viewModelScope.launch {
            repository.ensureSeeded()
            FixFlowApi.token = prefs.getString("api_token", null)
            val savedUid = prefs.getString("active_user_id", null)
            val savedUser = savedUid?.let { repository.getUserById(it) }
            if (savedUid != null && savedUser != null && FixFlowApi.token != null) {
                currentUserId.value = savedUid
                dispatchUndispatchedTrayNotifications(savedUid)
                syncQuietly(savedUser)
            } else {
                prefs.edit().remove("active_user_id").remove("api_token").apply()
                FixFlowApi.token = null
                currentUserId.value = null
            }
            isReadyFlow.value = true
        }
        // Mientras haya sesión, se refrescan servicios y solicitudes desde el backend cada 8 segundos.
        viewModelScope.launch {
            while (true) {
                delay(8_000)
                val uid = currentUserId.value ?: continue
                repository.getUserById(uid)?.let { syncQuietly(it) }
            }
        }
    }

    private suspend fun syncQuietly(user: UserEntity) {
        try {
            repository.syncFromServer(user)
        } catch (e: Exception) {
            Log.w("FixFlowSync", "No se pudo sincronizar con el backend: ${e.message}")
        }
    }

    private fun showError(e: Exception) {
        val message = e.message ?: "Ocurrió un error inesperado."
        Toast.makeText(getApplication(), message, Toast.LENGTH_LONG).show()
    }

    fun clearAuthError() {
        authError.value = null
    }

    fun loginWithCredentials(
        email: String,
        password: String,
        expectedRole: UserRole,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            authError.value = null
            val result = repository.login(email, password, expectedRole)
            result.onSuccess { user ->
                prefs.edit().putString("active_user_id", user.id).putString("api_token", FixFlowApi.token).apply()
                syncQuietly(user)
                currentUserId.value = user.id
                requestStatusFilter.value = null
                homeQuery.value = ""
                homeCategory.value = "Todos"
                catalogQuery.value = ""
                catalogCategory.value = "Todos"
                dispatchUndispatchedTrayNotifications(user.id)
                onSuccess()
            }.onFailure { err ->
                authError.value = err.message ?: "Revisa tu correo y contraseña e intenta nuevamente."
            }
        }
    }

    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            authError.value = null
            val result = repository.register(fullName, email, password, role)
            result.onSuccess { user ->
                prefs.edit().putString("active_user_id", user.id).putString("api_token", FixFlowApi.token).apply()
                syncQuietly(user)
                currentUserId.value = user.id
                requestStatusFilter.value = null
                homeQuery.value = ""
                homeCategory.value = "Todos"
                catalogQuery.value = ""
                catalogCategory.value = "Todos"
                onSuccess()
            }.onFailure { err ->
                authError.value = err.message ?: "No pudimos crear la cuenta."
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        prefs.edit().remove("active_user_id").remove("api_token").apply()
        FixFlowApi.token = null
        currentUserId.value = null
        homeQuery.value = ""
        homeCategory.value = "Todos"
        catalogQuery.value = ""
        catalogCategory.value = "Todos"
        requestStatusFilter.value = null
        authError.value = null
        onLoggedOut()
    }

    fun setHomeQuery(query: String) {
        homeQuery.value = query
    }

    fun setHomeCategory(category: String) {
        homeCategory.value = category
    }

    fun setCatalogQuery(query: String) {
        catalogQuery.value = query
    }

    fun setCatalogCategory(category: String) {
        catalogCategory.value = category
    }

    fun setRequestStatusFilter(status: RequestStatus?) {
        requestStatusFilter.value = status
    }

    fun observeService(serviceId: String) = repository.observeServiceById(serviceId)

    fun observeRequest(requestId: String) = repository.observeRequestById(requestId)

    fun saveService(
        existingId: String?,
        title: String,
        description: String,
        category: String,
        priceEstimate: String,
        durationEstimate: String,
        imageUrl: String? = null,
        onSaved: () -> Unit,
    ) {
        val provider = uiState.value.currentUser ?: return
        viewModelScope.launch {
            try {
                val (_, notification) = repository.saveServiceWithNotification(
                    existingId = existingId,
                    title = title,
                    description = description,
                    category = category,
                    priceEstimate = priceEstimate,
                    durationEstimate = durationEstimate,
                    imageUrl = imageUrl,
                    provider = provider,
                )
                notification?.let {
                    FixFlowNotificationManager.showNotification(getApplication(), it)
                }
                onSaved()
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    fun toggleServiceActive(service: ServiceEntity) {
        viewModelScope.launch {
            try {
                repository.toggleServiceActive(service)
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    fun createServiceRequest(
        service: ServiceEntity,
        address: String,
        notes: String,
        onCreated: (String) -> Unit,
    ) {
        val requester = uiState.value.currentUser ?: return
        viewModelScope.launch {
            try {
                val (created, notification) = repository.createRequestWithNotification(
                    service = service,
                    requester = requester,
                    address = address,
                    notes = notes,
                )
                FixFlowNotificationManager.showNotification(getApplication(), notification)
                onCreated(created.id)
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    fun updateRequestStatus(requestId: String, newStatus: RequestStatus) {
        viewModelScope.launch {
            try {
                val notification = repository.updateRequestStatus(requestId, newStatus)
                notification?.let {
                    FixFlowNotificationManager.showNotification(getApplication(), it)
                }
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    fun submitPayment(
        requestId: String,
        paymentMethod: String,
        referenceNote: String,
        onSubmitted: () -> Unit,
    ) {
        viewModelScope.launch {
            val notification = repository.submitClientPayment(requestId, paymentMethod, referenceNote)
            notification?.let {
                FixFlowNotificationManager.showNotification(getApplication(), it)
            }
            onSubmitted()
        }
    }

    fun confirmPayment(
        requestId: String,
        onConfirmed: () -> Unit,
    ) {
        viewModelScope.launch {
            val notification = repository.confirmProviderPayment(requestId)
            notification?.let {
                FixFlowNotificationManager.showNotification(getApplication(), it)
            }
            onConfirmed()
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(uid)
        }
    }

    private suspend fun dispatchUndispatchedTrayNotifications(userId: String) {
        val pending = repository.consumeUndispatchedNotifications(userId)
        pending.forEach { notification ->
            FixFlowNotificationManager.showNotification(getApplication(), notification)
        }
    }
}
