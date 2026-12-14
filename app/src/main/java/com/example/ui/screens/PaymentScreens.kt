package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PaymentStatus
import com.example.data.ServiceRequestEntity
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.StatusAcceptedContainer
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusCompletedContainer
import com.example.ui.theme.StatusOnAcceptedContainer
import com.example.ui.theme.StatusOnCompletedContainer

@Composable
fun ClientPaymentScreen(
    request: ServiceRequestEntity?,
    onBack: () -> Unit,
    onSubmitPayment: (requestId: String, method: String, referenceNote: String) -> Unit,
) {
    var selectedMethod by rememberSaveable { mutableStateOf("Tarjeta") }
    var referenceNote by rememberSaveable { mutableStateOf("") }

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
            DetailTopBar(title = "Realizar pago", onBack = onBack)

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
                    // Amount & Service Summary Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Total a pagar",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                )
                                PaymentStatusBadge(paymentStatus = request.paymentStatus)
                            }
                            Text(
                                text = request.amountLabel,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            )
                            Text(
                                text = request.serviceTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = "Prestador: ${request.providerName} • ${request.dateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            )
                        }
                    }

                    if (request.paymentStatus == PaymentStatus.PENDING_PAYMENT) {
                        Text(
                            text = "Elige el método de pago",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        PaymentMethodOptionCard(
                            title = "Tarjeta de crédito o débito",
                            subtitle = "Pago inmediato con Visa o Mastercard",
                            icon = Icons.Default.CreditCard,
                            selected = selectedMethod == "Tarjeta",
                            onClick = { selectedMethod = "Tarjeta" },
                            testTag = "pay_method_card",
                        )

                        PaymentMethodOptionCard(
                            title = "Transferencia bancaria",
                            subtitle = "Banco Popular, Banreservas o BHD",
                            icon = Icons.Default.AccountBalance,
                            selected = selectedMethod == "Transferencia",
                            onClick = { selectedMethod = "Transferencia" },
                            testTag = "pay_method_transfer",
                        )

                        PaymentMethodOptionCard(
                            title = "Efectivo al técnico",
                            subtitle = "Pago directo en pesos dominicanos (RD$)",
                            icon = Icons.Default.Payments,
                            selected = selectedMethod == "Efectivo",
                            onClick = { selectedMethod = "Efectivo" },
                            testTag = "pay_method_cash",
                        )

                        if (selectedMethod != "Efectivo") {
                            OutlinedTextField(
                                value = referenceNote,
                                onValueChange = { referenceNote = it },
                                label = {
                                    Text(
                                        if (selectedMethod == "Tarjeta") {
                                            "Referencia o últimos 4 dígitos (opcional)"
                                        } else {
                                            "Número de comprobante (opcional)"
                                        },
                                    )
                                },
                                placeholder = {
                                    Text(if (selectedMethod == "Tarjeta") "Ej. VISA-4242" else "Ej. TRF-90821")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fixFlowOutlinedTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_reference_input"),
                            )
                        }

                        Button(
                            onClick = {
                                onSubmitPayment(request.id, selectedMethod, referenceNote)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("client_confirm_payment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Realizar pago (${request.amountLabel})",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    } else {
                        val isConfirmed = request.paymentStatus == PaymentStatus.CONFIRMED
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isConfirmed) StatusCompletedContainer else StatusAcceptedContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isConfirmed) {
                                            Icons.Default.Verified
                                        } else {
                                            Icons.Default.ReceiptLong
                                        },
                                        contentDescription = null,
                                        tint = if (isConfirmed) {
                                            StatusOnCompletedContainer
                                        } else {
                                            StatusOnAcceptedContainer
                                        },
                                    )
                                    Text(
                                        text = if (isConfirmed) {
                                            "¡Pago confirmado por el prestador!"
                                        } else {
                                            "Pago enviado — En espera de confirmación"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isConfirmed) {
                                            StatusOnCompletedContainer
                                        } else {
                                            StatusOnAcceptedContainer
                                        },
                                    )
                                }
                                Text(
                                    text = if (isConfirmed) {
                                        "${request.providerName} confirmó la recepción de tu pago de ${request.amountLabel}."
                                    } else {
                                        "Tu pago de ${request.amountLabel} por ${request.paymentMethod} fue registrado. ${request.providerName} lo confirmará en su sesión."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isConfirmed) {
                                        StatusOnCompletedContainer
                                    } else {
                                        StatusOnAcceptedContainer
                                    },
                                )
                                if (request.paymentReference.isNotEmpty()) {
                                    Text(
                                        text = "Referencia: ${request.paymentReference}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isConfirmed) {
                                            StatusOnCompletedContainer
                                        } else {
                                            StatusOnAcceptedContainer
                                        },
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = "Volver",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderPaymentConfirmScreen(
    request: ServiceRequestEntity?,
    onBack: () -> Unit,
    onConfirmPayment: (requestId: String) -> Unit,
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
            DetailTopBar(title = "Confirmar pago recibido", onBack = onBack)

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
                val isConfirmed = request.paymentStatus == PaymentStatus.CONFIRMED
                val isSubmitted = request.paymentStatus == PaymentStatus.PAYMENT_SUBMITTED

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Monto del servicio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                PaymentStatusBadge(paymentStatus = request.paymentStatus)
                            }
                            Text(
                                text = request.amountLabel,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = request.serviceTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Comprobante del cliente",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PaymentReceiptRow("Cliente", request.requesterName)
                            PaymentReceiptRow(
                                "Método",
                                request.paymentMethod.ifEmpty { "Pendiente" },
                            )
                            PaymentReceiptRow(
                                "Referencia",
                                request.paymentReference.ifEmpty { "Por asignar" },
                            )
                            PaymentReceiptRow("Fecha", request.dateLabel)
                        }
                    }

                    if (isSubmitted) {
                        Button(
                            onClick = { onConfirmPayment(request.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusCompleted,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("provider_confirm_payment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Confirmar pago recibido",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    } else if (isConfirmed) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StatusCompletedContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = StatusOnCompletedContainer,
                                )
                                Text(
                                    text = "Pago confirmado correctamente. El cliente ya recibió su comprobante.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusOnCompletedContainer,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = "Volver",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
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

@Composable
private fun PaymentMethodOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = if (selected) {
                    Icons.Default.CheckCircle
                } else {
                    Icons.Default.RadioButtonUnchecked
                },
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
            )
        }
    }
}
