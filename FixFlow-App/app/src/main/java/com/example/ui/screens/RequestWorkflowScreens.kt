package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.ServiceRequestEntity
import com.example.data.UserRole
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.RequestSummaryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusOnCancelledContainer
import com.example.ui.theme.StatusOnRejectedContainer
import com.example.ui.theme.StatusCancelledContainer
import com.example.ui.theme.StatusRejectedContainer

@Composable
fun RequestsListScreen(
    activeRole: UserRole,
    requests: List<ServiceRequestEntity>,
    selectedFilter: RequestStatus?,
    onSelectFilter: (RequestStatus?) -> Unit,
    onOpenRequest: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = remember(requests, selectedFilter) {
        if (selectedFilter == null) requests else requests.filter { it.status == selectedFilter }
    }

    val title = if (activeRole == UserRole.REQUESTER) "Mis solicitudes" else "Solicitudes recibidas"
    val subtitle = if (activeRole == UserRole.REQUESTER) {
        "Da seguimiento en tiempo real al estado de tus servicios."
    } else {
        "Revisa, acepta y actualiza el progreso de tus trabajos."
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryFilterChip(
                            label = "Todas",
                            selected = selectedFilter == null,
                            onClick = { onSelectFilter(null) },
                        )
                    }
                    items(RequestStatus.entries) { status ->
                        CategoryFilterChip(
                            label = status.labelEs,
                            selected = selectedFilter == status,
                            onClick = { onSelectFilter(status) },
                        )
                    }
                }
            }

            item {
                Text(
                    text = "${filtered.size} solicitudes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (filtered.isEmpty()) {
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
                                imageVector = Icons.Default.Inbox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = "Sin solicitudes en esta vista",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Cuando haya actividad con este estado, aparecerá aquí.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { req ->
                    val cardSubtitle = if (activeRole == UserRole.REQUESTER) {
                        "${req.dateLabel} • ${req.providerName}"
                    } else {
                        "Solicitante: ${req.requesterName} • ${req.dateLabel}"
                    }
                    RequestSummaryCard(
                        request = req,
                        subtitle = cardSubtitle,
                        onClick = { onOpenRequest(req.id) },
                    )
                }
            }
        }
    }
}

@Composable
fun RequestDetailScreen(
    request: ServiceRequestEntity?,
    activeRole: UserRole,
    onBack: () -> Unit,
    onUpdateStatus: (requestId: String, newStatus: RequestStatus) -> Unit,
    onOpenClientPayment: (requestId: String) -> Unit,
    onOpenProviderPaymentConfirm: (requestId: String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            DetailTopBar(title = "Detalle de solicitud", onBack = onBack)

            if (request == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Solicitud no encontrada.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Header Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = request.serviceCategory,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                StatusBadge(status = request.status)
                            }

                            Text(
                                text = request.serviceTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Progress Timeline
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Progreso del flujo",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            if (request.status == RequestStatus.REJECTED || request.status == RequestStatus.CANCELLED) {
                                val bg = if (request.status == RequestStatus.REJECTED) {
                                    StatusRejectedContainer
                                } else {
                                    StatusCancelledContainer
                                }
                                val fg = if (request.status == RequestStatus.REJECTED) {
                                    StatusOnRejectedContainer
                                } else {
                                    StatusOnCancelledContainer
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = if (request.status == RequestStatus.REJECTED) {
                                            "Esta solicitud fue rechazada por el prestador."
                                        } else {
                                            "Esta solicitud fue cancelada por el solicitante."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = fg,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            } else {
                                val steps = listOf(
                                    RequestStatus.PENDING to "Solicitud enviada",
                                    RequestStatus.ACCEPTED to "Aceptada por el técnico",
                                    RequestStatus.IN_PROGRESS to "Trabajo en curso",
                                    RequestStatus.COMPLETED to "Servicio completado",
                                )
                                val currentIdx = steps.indexOfFirst { it.first == request.status }
                                steps.forEachIndexed { index, (_, label) ->
                                    val reached = index <= currentIdx
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (reached) {
                                                Icons.Default.CheckCircle
                                            } else {
                                                Icons.Default.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (reached) {
                                                StatusCompleted
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(
                                            text = label,
                                            style = if (reached) {
                                                MaterialTheme.typography.labelLarge
                                            } else {
                                                MaterialTheme.typography.bodyMedium
                                            },
                                            color = if (reached) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Details Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            RequestDetailInfoRow(
                                icon = Icons.Default.Person,
                                label = if (activeRole == UserRole.REQUESTER) "Prestador" else "Solicitante",
                                value = if (activeRole == UserRole.REQUESTER) request.providerName else request.requesterName,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            RequestDetailInfoRow(
                                icon = Icons.Default.CalendarToday,
                                label = "Fecha",
                                value = request.dateLabel,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            RequestDetailInfoRow(
                                icon = Icons.Default.LocationOn,
                                label = "Dirección",
                                value = request.address,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            RequestDetailInfoRow(
                                icon = Icons.Default.Notes,
                                label = "Detalles del trabajo",
                                value = request.notes,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            RequestDetailInfoRow(
                                icon = Icons.Default.Payments,
                                label = "Monto del servicio",
                                value = request.amountLabel,
                            )
                        }
                    }

                    // Post-completion payment status card
                    if (request.status == RequestStatus.COMPLETED && request.paymentStatus != PaymentStatus.NOT_DUE) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Estado del pago",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    PaymentStatusBadge(paymentStatus = request.paymentStatus)
                                }

                                if (request.paymentMethod.isNotEmpty()) {
                                    Text(
                                        text = "Método: ${request.paymentMethod} • Ref: ${request.paymentReference}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Text(
                                        text = if (activeRole == UserRole.REQUESTER) {
                                            "El técnico completó la tarea. Realiza el pago de ${request.amountLabel} para finalizar."
                                        } else {
                                            "Esperando que el cliente realice el pago de ${request.amountLabel}."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (activeRole == UserRole.REQUESTER && request.paymentStatus == PaymentStatus.PENDING_PAYMENT) {
                                    Button(
                                        onClick = { onOpenClientPayment(request.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            contentColor = MaterialTheme.colorScheme.onSecondary,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("detail_go_to_payment_button"),
                                    ) {
                                        Text(
                                            text = "Realizar pago (${request.amountLabel})",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }

                                if (activeRole == UserRole.SERVICE_PROVIDER && request.paymentStatus == PaymentStatus.PAYMENT_SUBMITTED) {
                                    Button(
                                        onClick = { onOpenProviderPaymentConfirm(request.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = StatusCompleted,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("detail_confirm_payment_button"),
                                    ) {
                                        Text(
                                            text = "Confirmar pago recibido",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Role-specific Workflow Actions
                    if (activeRole == UserRole.SERVICE_PROVIDER) {
                        when (request.status) {
                            RequestStatus.PENDING -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(request.id, RequestStatus.REJECTED) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("request_reject_button"),
                                    ) {
                                        Text(
                                            text = "Rechazar",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                    Button(
                                        onClick = { onUpdateStatus(request.id, RequestStatus.ACCEPTED) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("request_accept_button"),
                                    ) {
                                        Text(
                                            text = "Aceptar",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                            RequestStatus.ACCEPTED -> {
                                Button(
                                    onClick = { onUpdateStatus(request.id, RequestStatus.IN_PROGRESS) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("request_start_button"),
                                ) {
                                    Text(
                                        text = "Iniciar trabajo",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                            RequestStatus.IN_PROGRESS -> {
                                Button(
                                    onClick = { onUpdateStatus(request.id, RequestStatus.COMPLETED) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StatusCompleted,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("request_complete_button"),
                                ) {
                                    Text(
                                        text = "Marcar como completada",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                            else -> Unit
                        }
                    } else {
                        if (request.status == RequestStatus.PENDING || request.status == RequestStatus.ACCEPTED) {
                            OutlinedButton(
                                onClick = { onUpdateStatus(request.id, RequestStatus.CANCELLED) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("request_cancel_button"),
                            ) {
                                Text(
                                    text = "Cancelar solicitud",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestDetailInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatesShowcaseScreen(
    onBack: () -> Unit,
) {
    var simulatedRetryCount by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            DetailTopBar(title = "Estados de interfaz", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = "Estados de flujo de trabajo",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FlowRow(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RequestStatus.entries.forEach { status ->
                            StatusBadge(status = status)
                        }
                    }
                }

                Text(
                    text = "Estado de carga",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                        )
                        Column {
                            Text(
                                text = "Cargando servicios...",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Sincronizando catálogo y solicitudes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Text(
                    text = "Estado vacío",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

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
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Sin elementos por mostrar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Aquí aparecerán tus solicitudes o servicios cuando existan registros.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Text(
                    text = "Estado de error",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "No se pudo completar la acción",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = if (simulatedRetryCount == 0) {
                                        "Verifica tu conexión e intenta nuevamente."
                                    } else {
                                        "Reintento #$simulatedRetryCount ejecutado correctamente."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { simulatedRetryCount++ },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Reintentar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
