package com.example.data

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.R

enum class UserRole(val displayTitle: String, val detailLabel: String) {
    REQUESTER("Cliente", "Cliente — Solicito servicios"),
    SERVICE_PROVIDER("Prestador", "Prestador — Ofrezco servicios"),
}

enum class RequestStatus(val labelEs: String) {
    PENDING("Pendiente"),
    ACCEPTED("Aceptada"),
    IN_PROGRESS("En curso"),
    COMPLETED("Completada"),
    REJECTED("Rechazada"),
    CANCELLED("Cancelada"),
}

enum class PaymentStatus(val labelEs: String) {
    NOT_DUE("Sin cobro"),
    PENDING_PAYMENT("Pendiente de pago"),
    PAYMENT_SUBMITTED("Pago enviado"),
    CONFIRMED("Pago confirmado"),
}

enum class NotificationCategory(val channelTag: String) {
    NEW_REQUEST("requests"),
    REQUEST_STATUS("requests"),
    PAYMENT_DUE("payments"),
    PAYMENT_SUBMITTED("payments"),
    PAYMENT_CONFIRMED("payments"),
    SERVICE_PUBLISHED("requests"),
}

enum class NotificationTargetAction {
    REQUEST_DETAIL,
    CLIENT_PAYMENT,
    PROVIDER_PAYMENT_CONFIRM,
    PROVIDER_SERVICES,
    NONE,
}

class FixFlowConverters {
    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name

    @TypeConverter
    fun toUserRole(value: String): UserRole =
        UserRole.entries.firstOrNull { it.name == value } ?: UserRole.REQUESTER

    @TypeConverter
    fun fromRequestStatus(status: RequestStatus): String = status.name

    @TypeConverter
    fun toRequestStatus(value: String): RequestStatus =
        RequestStatus.entries.firstOrNull { it.name == value } ?: RequestStatus.PENDING

    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String = status.name

    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus =
        PaymentStatus.entries.firstOrNull { it.name == value } ?: PaymentStatus.NOT_DUE

    @TypeConverter
    fun fromNotificationCategory(category: NotificationCategory): String = category.name

    @TypeConverter
    fun toNotificationCategory(value: String): NotificationCategory =
        NotificationCategory.entries.firstOrNull { it.name == value } ?: NotificationCategory.REQUEST_STATUS

    @TypeConverter
    fun fromNotificationTargetAction(action: NotificationTargetAction): String = action.name

    @TypeConverter
    fun toNotificationTargetAction(value: String): NotificationTargetAction =
        NotificationTargetAction.entries.firstOrNull { it.name == value } ?: NotificationTargetAction.NONE
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val registrationDateLabel: String,
    val isDemoAccount: Boolean = false,
) {
    val firstAndLastName: String
        get() = fullName.split(" ").take(2).joinToString(" ")

    val initials: String
        get() = fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "FF" }
}

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val providerId: String,
    val providerName: String,
    val imageUrl: String,
    val priceEstimate: String,
    val durationEstimate: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "service_requests")
data class ServiceRequestEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val serviceTitle: String,
    val serviceCategory: String,
    val requesterId: String,
    val requesterName: String,
    val providerId: String,
    val providerName: String,
    val status: RequestStatus,
    val dateLabel: String,
    val address: String,
    val notes: String,
    val amountLabel: String = "RD$ 1,800",
    val paymentStatus: PaymentStatus = PaymentStatus.NOT_DUE,
    val paymentMethod: String = "",
    val paymentReference: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val recipientUserId: String,
    val recipientRole: UserRole,
    val title: String,
    val message: String,
    val category: NotificationCategory,
    val targetAction: NotificationTargetAction,
    val referenceId: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val systemTrayDispatched: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

object FixFlowCatalogDefaults {
    val categories = listOf(
        "Todos",
        "Climatización",
        "Electricidad",
        "Cómputo",
        "Plomería",
        "Electrodomésticos",
    )

    val editableCategories = categories.drop(1)

    val categoryImagePresets = mapOf(
        "Climatización" to "https://lh3.googleusercontent.com/aida/ALJJyrD7g8iZcCM9x5xcwQmuh2atnM9cUQdSnUydWDEdL9NvLRBTHDVNUdW3dN4eygFpT_zOglyu8F909bMyhcF3ZyXhmQ3rg_cRzV4slyzZCTKBmLn37gTWdBIEC4kw9ng41xFp21xFyM6Qd-eXXWFbwRdBQciEyfA6Bsxc8BHZAVFQArHfCMajSYH0wLCw_HrAcBNpOf3TK_Ilo2e4sfb8LCzsPcQidnczKE-O5Bc407WTZ9nw",
        "Electricidad" to "https://lh3.googleusercontent.com/aida/ALJJyrA8wF4n5y0G1lXvJg0yb-cmuvxmUyFMQsDlLew2QQ1CSkN0QQiZnh-0U90-UGYHWpfBVoP9SusSkSHPBqcJuqjV6cQ9q2C5Zkx16FDs2pg8QCnE9vZpO8v-0pg-DqTatkTDUbm9Q-TA2x8oNlmaz-FOV8y-YjigUCA0EqSgZ70IbgHUZ0UXuHQw3zfsPOVYr3Z2ywsiR7pmFscb96NVdUS5CVwgEx7y8aYfIFxmGwschjGWo0lQyXDTHQea",
        "Cómputo" to "https://lh3.googleusercontent.com/aida/ALJJyrB7soiPOiYnak5ZkYjeGrFvwSttxJVTCoT3Gbw1A9HaCBTxZU5F-6zGcko2TAszilhFceZjPj59T8o_EwQhAelp3zID688oY44pMQPwWEZP1gIZDuRB2il4Yva2NXiLSoH67wtKjhDDoBDRwbj1HBHUHEPcooo2F7vII2f2pA_vc_g5EKGGZFjaCP3Bn2JRyFtZecEZ6VausMVpBVHZ-Ctpkk2pqU5H35ySOkXFs7CLFYcvkUSF7-O1zw",
        "Plomería" to "https://lh3.googleusercontent.com/aida/ALJJyrCci11c2qzT_m1fftl656A1pyUlBDazSpqN8GfeJ5mWU03z4CS03AuRLcytHECPImvxkCGPn9GjRNikwLrCLl0PxfZrFxfaoxx3J2Ef1wK5DoXtfTA3-stB6t-EIBu_NWTUCkjyICKcg2yvObzF-kyiZgxYJau_nwfQHISOozQgQUmye6Mz7SIv5sbhi0U1joVM9Yt-hNPhBNYyBHm5FaR7iwYtN328_9FMekZMgk8Trr2B-fT6MalP",
        "Electrodomésticos" to "https://lh3.googleusercontent.com/aida/ALJJyrB5kNlsgNrshp5zOej1vEHtzUsbVQ-J3YEPTYZDhkjrFPaK75j3kOrh5KCb4gaMjwpcjtooVj0E_9ismqRSSEcld5pa-iRsbIqKBt-qpAMGB62etYlDhktLZg-1Jq63uywZB2e0IXB7kqLiX1rpPD2cEtgwTMDOyFOaCNlaWjbfGdG-kF9jxeiw8ygmRWgLE0umqi8VCqA8gF0ulRnqVcQL95unyIRGcTFLKNC4brIQ5gJhJa6Cfw",
    )

    @DrawableRes
    fun fallbackDrawableForCategory(category: String): Int = when (category) {
        "Climatización" -> R.drawable.img_service_ac_1797261989960
        "Electricidad" -> R.drawable.img_service_electrical_1797261990195
        "Cómputo" -> R.drawable.img_service_computer_1797261991049
        "Plomería", "Electrodomésticos" -> R.drawable.img_service_plumbing_1797261990364
        else -> R.drawable.img_service_ac_1797261989960
    }
}
