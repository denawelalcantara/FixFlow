package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FixFlowCatalogDefaults
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.ui.FixFlowUiState
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.RequestSummaryCard
import com.example.ui.components.ServiceCatalogCard
import com.example.ui.theme.StatusAcceptedContainer
import com.example.ui.theme.StatusCompletedContainer
import com.example.ui.theme.StatusInProgressContainer
import com.example.ui.theme.StatusOnAcceptedContainer
import com.example.ui.theme.StatusOnCompletedContainer
import com.example.ui.theme.StatusOnInProgressContainer
import com.example.ui.theme.StatusOnPendingContainer
import com.example.ui.theme.StatusPendingContainer

@Composable
fun DashboardScreen(
    state: FixFlowUiState,
    onHomeQueryChange: (String) -> Unit,
    onHomeCategoryChange: (String) -> Unit,
    onOpenService: (String) -> Unit,
    onOpenRequest: (String) -> Unit,
    onOpenClientPayment: (String) -> Unit,
    onOpenProviderPaymentConfirm: (String) -> Unit,
    onViewAllRequesterRequests: () -> Unit,
    onViewProviderRequestsWithFilter: (RequestStatus?) -> Unit,
    onCreateNewService: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.currentUser
    val greetingName = user?.firstAndLastName ?: "Usuario"

    if (state.activeRole == UserRole.REQUESTER) {
        val query = state.homeQuery.trim().lowercase()
        val filteredServices = remember(state.activeServices, state.homeQuery, state.homeCategory) {
            state.activeServices.filter { s ->
                val matchCat = state.homeCategory == "Todos" || s.category == state.homeCategory
                val matchQuery = query.isEmpty() ||
                    s.title.lowercase().contains(query) ||
                    s.description.lowercase().contains(query) ||
                    s.providerName.lowercase().contains(query) ||
                    s.category.lowercase().contains(query)
                matchCat && matchQuery
            }
        }
        val pendingPaymentRequests = state.requesterRequests.filter {
            it.status == RequestStatus.COMPLETED && it.paymentStatus == PaymentStatus.PENDING_PAYMENT
        }
        val recentRequests = state.requesterRequests.take(2)

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Hola, $greetingName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "¿Qué necesitas reparar hoy?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Prominent Payment Due Prompt when a completed task needs payment
                if (pendingPaymentRequests.isNotEmpty()) {
                    items(pendingPaymentRequests, key = { "pay_due_${it.id}" }) { req ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StatusPendingContainer,
                            border = BorderStroke(1.dp, StatusOnPendingContainer.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("client_pending_payment_banner_${req.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Payments,
                                        contentDescription = null,
                                        tint = StatusOnPendingContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Tarea completada • Pago pendiente",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StatusOnPendingContainer,
                                    )
                                }
                                Text(
                                    text = "${req.serviceTitle} por ${req.providerName} (${req.amountLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusOnPendingContainer,
                                )
                                Button(
                                    onClick = { onOpenClientPayment(req.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("dashboard_pay_now_${req.id}"),
                                ) {
                                    Text(
                                        text = "Realizar pago (${req.amountLabel})",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Search Bar
                item {
                    OutlinedTextField(
                        value = state.homeQuery,
                        onValueChange = onHomeQueryChange,
                        placeholder = { Text("Buscar aire, electricidad, cómputo...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fixFlowOutlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input"),
                    )
                }

                // Category Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(FixFlowCatalogDefaults.categories) { category ->
                            CategoryFilterChip(
                                label = category,
                                selected = state.homeCategory == category,
                                onClick = { onHomeCategoryChange(category) },
                                modifier = Modifier.testTag("home_chip_$category"),
                            )
                        }
                    }
                }

                // Explore Services Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Explorar servicios",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${filteredServices.size} disponibles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (filteredServices.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = "Sin resultados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "No encontramos servicios con \"${state.homeQuery}\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(filteredServices, key = { it.id }) { service ->
                        ServiceCatalogCard(
                            service = service,
                            onClick = { onOpenService(service.id) },
                        )
                    }
                }

                // Recent Requests Section
                item {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Solicitudes recientes",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Ver todas",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable { onViewAllRequesterRequests() }
                                    .padding(vertical = 4.dp, horizontal = 6.dp)
                                    .testTag("home_view_all_requests"),
                            )
                        }

                        if (recentRequests.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Aún no tienes solicitudes enviadas. Elige un servicio arriba para comenzar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            recentRequests.forEach { req ->
                                RequestSummaryCard(
                                    request = req,
                                    subtitle = "${req.dateLabel} • ${req.providerName}",
                                    onClick = {
                                        if (req.status == RequestStatus.COMPLETED &&
                                            req.paymentStatus == PaymentStatus.PENDING_PAYMENT
                                        ) {
                                            onOpenClientPayment(req.id)
                                        } else {
                                            onOpenRequest(req.id)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // SERVICE_PROVIDER Dashboard
        val pendingRequests = state.providerRequests.filter { it.status == RequestStatus.PENDING }
        val paymentsToConfirm = state.providerRequests.filter {
            it.status == RequestStatus.COMPLETED && it.paymentStatus == PaymentStatus.PAYMENT_SUBMITTED
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Hola, $greetingName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Resumen de tu actividad",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Payments waiting for Provider confirmation
                if (paymentsToConfirm.isNotEmpty()) {
                    items(paymentsToConfirm, key = { "confirm_pay_${it.id}" }) { req ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StatusAcceptedContainer,
                            border = BorderStroke(1.dp, StatusOnAcceptedContainer.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("provider_confirm_payment_banner_${req.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusOnAcceptedContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Pago recibido por confirmar",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StatusOnAcceptedContainer,
                                    )
                                }
                                Text(
                                    text = "${req.requesterName} envió ${req.amountLabel} (${req.paymentMethod}) por ${req.serviceTitle}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusOnAcceptedContainer,
                                )
                                Button(
                                    onClick = { onOpenProviderPaymentConfirm(req.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("dashboard_confirm_payment_${req.id}"),
                                ) {
                                    Text(
                                        text = "Confirmar pago",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3 KPI Status Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProviderKpiCard(
                            count = state.pendingCount,
                            label = "Pendientes",
                            containerColor = StatusPendingContainer,
                            contentColor = StatusOnPendingContainer,
                            onClick = { onViewProviderRequestsWithFilter(RequestStatus.PENDING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_pending"),
                        )
                        ProviderKpiCard(
                            count = state.inProgressCount,
                            label = "En curso",
                            containerColor = StatusInProgressContainer,
                            contentColor = StatusOnInProgressContainer,
                            onClick = { onViewProviderRequestsWithFilter(RequestStatus.IN_PROGRESS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_in_progress"),
                        )
                        ProviderKpiCard(
                            count = state.completedCount,
                            label = "Completadas",
                            containerColor = StatusCompletedContainer,
                            contentColor = StatusOnCompletedContainer,
                            onClick = { onViewProviderRequestsWithFilter(RequestStatus.COMPLETED) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_completed"),
                        )
                    }
                }

                // Publish New Service CTA
                item {
                    Button(
                        onClick = onCreateNewService,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("provider_publish_service_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Publicar nuevo servicio",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                // Por atender Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Por atender",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Ver todas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable { onViewProviderRequestsWithFilter(null) }
                                .padding(vertical = 4.dp, horizontal = 6.dp)
                                .testTag("provider_view_all_requests"),
                        )
                    }
                }

                if (pendingRequests.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No tienes solicitudes pendientes por atender en este momento.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(pendingRequests, key = { it.id }) { req ->
                        RequestSummaryCard(
                            request = req,
                            subtitle = "Solicitante: ${req.requesterName} • ${req.dateLabel}",
                            onClick = { onOpenRequest(req.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderKpiCard(
    count: Int,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = contentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ProfileScreen(
    user: UserEntity?,
    onOpenStatesShowcase: () -> Unit,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    val isRequester = (user?.role ?: UserRole.REQUESTER) == UserRole.REQUESTER
    val roleBadgeBg = if (isRequester) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val roleBadgeFg = if (isRequester) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val roleIcon = if (isRequester) Icons.Default.PersonSearch else Icons.Default.Engineering

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Profile Identity Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(roleBadgeBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = user?.initials ?: "FF",
                                style = MaterialTheme.typography.headlineLarge,
                                color = roleBadgeFg,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = user?.fullName ?: "Usuario FixFlow",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            Surface(
                                shape = CircleShape,
                                color = roleBadgeBg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = roleIcon,
                                        contentDescription = null,
                                        tint = roleBadgeFg,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = user?.role?.displayTitle ?: "Cliente",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = roleBadgeFg,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Account Details (Read-Only)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        ProfileDetailRow(
                            icon = Icons.Default.Mail,
                            label = "Correo electrónico",
                            value = user?.email ?: "—",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileDetailRow(
                            icon = Icons.Default.VerifiedUser,
                            label = "Rol de la cuenta (solo lectura)",
                            value = user?.role?.detailLabel ?: "Cliente — Solicito servicios",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileDetailRow(
                            icon = Icons.Default.CalendarToday,
                            label = "Fecha de registro",
                            value = user?.registrationDateLabel ?: "14 de agosto de 2026",
                        )
                    }
                }
            }

            // Support Link to States Showcase
            item {
                Surface(
                    onClick = onOpenStatesShowcase,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_states_showcase_link"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Ver estados vacíos, carga y errores",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Logout Button
            item {
                Button(
                    onClick = { showLogoutDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_logout_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerrar sesión",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "¿Cerrar sesión?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = "Tendrás que volver a ingresar con tu correo y contraseña.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("logout_confirm_button"),
                ) {
                    Text(
                        text = "Cerrar sesión",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "Cancelar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        )
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
