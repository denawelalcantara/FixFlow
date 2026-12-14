package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.FixFlowCatalogDefaults
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.ServiceEntity
import com.example.data.ServiceRequestEntity
import com.example.data.UserRole
import com.example.ui.theme.FixFlowSecondary
import com.example.ui.theme.StatusAcceptedContainer
import com.example.ui.theme.StatusCancelledContainer
import com.example.ui.theme.StatusCompletedContainer
import com.example.ui.theme.StatusInProgressContainer
import com.example.ui.theme.StatusOnAcceptedContainer
import com.example.ui.theme.StatusOnCancelledContainer
import com.example.ui.theme.StatusOnCompletedContainer
import com.example.ui.theme.StatusOnInProgressContainer
import com.example.ui.theme.StatusOnPendingContainer
import com.example.ui.theme.StatusOnRejectedContainer
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusRejectedContainer

/**
 * Exact geometric FixFlow logo mark matching the Stitch HTML SVG (viewBox 40x40).
 */
@Composable
fun FixFlowLogoMark(
    modifier: Modifier = Modifier,
    markColor: Color = Color.White,
    accentDotColor: Color = FixFlowSecondary,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 40f
        val sy = size.height / 40f

        val path = Path().apply {
            moveTo(10f * sx, 12f * sy)
            cubicTo(
                10f * sx, 9.79086f * sy,
                11.7909f * sx, 8f * sy,
                14f * sx, 8f * sy,
            )
            lineTo(28f * sx, 8f * sy)
            lineTo(23f * sx, 16f * sy)
            lineTo(17f * sx, 16f * sy)
            lineTo(17f * sx, 21f * sy)
            lineTo(25f * sx, 21f * sy)
            lineTo(20f * sx, 29f * sy)
            lineTo(14f * sx, 29f * sy)
            cubicTo(
                11.7909f * sx, 29f * sy,
                10f * sx, 27.2091f * sy,
                10f * sx, 25f * sy,
            )
            close()
        }
        drawPath(path = path, color = markColor)

        val radius = 5f * minOf(sx, sy)
        drawCircle(
            color = accentDotColor,
            radius = radius,
            center = Offset(28f * sx, 28f * sy),
        )
    }
}

@Composable
fun FixFlowMainTopBar(
    title: String,
    activeRole: UserRole,
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    modifier: Modifier = Modifier,
    titleIsBrandPrimary: Boolean = false,
) {
    val isRequester = activeRole == UserRole.REQUESTER
    val badgeBg = if (isRequester) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeFg = if (isRequester) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val badgeIcon = if (isRequester) Icons.Default.PersonSearch else Icons.Default.Engineering

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        FixFlowLogoMark(
                            modifier = Modifier.size(20.dp),
                            markColor = MaterialTheme.colorScheme.onPrimary,
                            accentDotColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (titleIsBrandPrimary) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = badgeBg,
                        modifier = Modifier.testTag("session_role_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = activeRole.displayTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("topbar_notifications_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationsCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError,
                                    ) {
                                        Text(
                                            text = if (unreadNotificationsCount > 9) {
                                                "9+"
                                            } else {
                                                unreadNotificationsCount.toString()
                                            },
                                        )
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = if (unreadNotificationsCount > 0) {
                                    Icons.Filled.Notifications
                                } else {
                                    Icons.Outlined.Notifications
                                },
                                contentDescription = stringResource(R.string.cd_notifications_bell),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
        }
    }
}

enum class MainTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
) {
    HOME(
        route = "tab_home",
        label = "Inicio",
        activeIcon = Icons.Filled.Home,
        inactiveIcon = Icons.Outlined.Home,
    ),
    CATALOG(
        route = "tab_catalog",
        label = "Catálogo",
        activeIcon = Icons.Filled.Search,
        inactiveIcon = Icons.Outlined.Search,
    ),
    REQUESTS(
        route = "tab_requests",
        label = "Solicitudes",
        activeIcon = Icons.AutoMirrored.Filled.Assignment,
        inactiveIcon = Icons.AutoMirrored.Outlined.Assignment,
    ),
    PROVIDER_SERVICES(
        route = "tab_provider_services",
        label = "Servicios",
        activeIcon = Icons.Filled.Build,
        inactiveIcon = Icons.Outlined.Build,
    ),
    PROVIDER_RECEIVED(
        route = "tab_provider_received",
        label = "Recibidas",
        activeIcon = Icons.Filled.Inbox,
        inactiveIcon = Icons.Outlined.Inbox,
    ),
    PROFILE(
        route = "tab_profile",
        label = "Perfil",
        activeIcon = Icons.Filled.Person,
        inactiveIcon = Icons.Outlined.Person,
    );

    companion object {
        fun tabsForRole(role: UserRole): List<MainTab> = when (role) {
            UserRole.REQUESTER -> listOf(HOME, CATALOG, REQUESTS, PROFILE)
            UserRole.SERVICE_PROVIDER -> listOf(HOME, PROVIDER_SERVICES, PROVIDER_RECEIVED, PROFILE)
        }
    }
}

@Composable
fun FixFlowBottomNavBar(
    activeRole: UserRole,
    currentRoute: String,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = MainTab.tabsForRole(activeRole)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("bottom_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (status) {
        RequestStatus.PENDING -> StatusPendingContainer to StatusOnPendingContainer
        RequestStatus.ACCEPTED -> StatusAcceptedContainer to StatusOnAcceptedContainer
        RequestStatus.IN_PROGRESS -> StatusInProgressContainer to StatusOnInProgressContainer
        RequestStatus.COMPLETED -> StatusCompletedContainer to StatusOnCompletedContainer
        RequestStatus.REJECTED -> StatusRejectedContainer to StatusOnRejectedContainer
        RequestStatus.CANCELLED -> StatusCancelledContainer to StatusOnCancelledContainer
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = status.labelEs,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
fun PaymentStatusBadge(
    paymentStatus: PaymentStatus,
    modifier: Modifier = Modifier,
) {
    if (paymentStatus == PaymentStatus.NOT_DUE) return

    val (bg, fg) = when (paymentStatus) {
        PaymentStatus.NOT_DUE -> StatusCancelledContainer to StatusOnCancelledContainer
        PaymentStatus.PENDING_PAYMENT -> StatusPendingContainer to StatusOnPendingContainer
        PaymentStatus.PAYMENT_SUBMITTED -> StatusAcceptedContainer to StatusOnAcceptedContainer
        PaymentStatus.CONFIRMED -> StatusCompletedContainer to StatusOnCompletedContainer
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = paymentStatus.labelEs,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
    }
}

/**
 * Displays the service photo from Stitch URL via Coil, with crisp bundled category photography fallback.
 */
@Composable
fun ServicePhotoImage(
    imageUrl: String,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val fallbackRes = FixFlowCatalogDefaults.fallbackDrawableForCategory(category)

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        },
        error = {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@Composable
fun ServiceCatalogCard(
    service: ServiceEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            ) {
                ServicePhotoImage(
                    imageUrl = service.imageUrl,
                    category = service.category,
                    contentDescription = service.title,
                    modifier = Modifier.fillMaxSize(),
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.95f),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = service.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Por ${service.providerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = service.priceEstimate,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun RequestSummaryCard(
    request: ServiceRequestEntity,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("request_card_${request.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = request.serviceTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = request.status)
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (request.status == RequestStatus.COMPLETED && request.paymentStatus != PaymentStatus.NOT_DUE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = request.amountLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    PaymentStatusBadge(paymentStatus = request.paymentStatus)
                }
            }
        }
    }
}

@Composable
fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        shape = CircleShape,
        color = bg,
        border = border,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
        }
    }
}
