package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FixFlowDao {
    // Users
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserEntity?>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    // Services
    @Query("SELECT * FROM services ORDER BY createdAt DESC")
    fun observeAllServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE isActive = 1 ORDER BY createdAt DESC")
    fun observeActiveServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE providerId = :providerId ORDER BY createdAt DESC")
    fun observeProviderServices(providerId: String): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    fun observeServiceById(serviceId: String): Flow<ServiceEntity?>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: String): ServiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Query("DELETE FROM services WHERE id NOT IN (:keepIds)")
    suspend fun deleteServicesNotIn(keepIds: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertService(service: ServiceEntity)

    @Update
    suspend fun updateService(service: ServiceEntity)

    // Service Requests
    @Query("SELECT * FROM service_requests WHERE requesterId = :requesterId ORDER BY updatedAt DESC")
    fun observeRequesterRequests(requesterId: String): Flow<List<ServiceRequestEntity>>

    @Query("SELECT * FROM service_requests WHERE providerId = :providerId ORDER BY updatedAt DESC")
    fun observeProviderRequests(providerId: String): Flow<List<ServiceRequestEntity>>

    @Query("SELECT * FROM service_requests WHERE id = :requestId LIMIT 1")
    fun observeRequestById(requestId: String): Flow<ServiceRequestEntity?>

    @Query("SELECT * FROM service_requests WHERE id = :requestId LIMIT 1")
    suspend fun getRequestById(requestId: String): ServiceRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequests(requests: List<ServiceRequestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRequest(request: ServiceRequestEntity)

    @Query(
        "UPDATE service_requests SET status = :status, paymentStatus = :paymentStatus, updatedAt = :updatedAt WHERE id = :requestId",
    )
    suspend fun updateRequestAndPaymentStatus(
        requestId: String,
        status: RequestStatus,
        paymentStatus: PaymentStatus,
        updatedAt: Long,
    )

    @Query(
        "UPDATE service_requests SET paymentStatus = :paymentStatus, paymentMethod = :paymentMethod, paymentReference = :paymentReference, updatedAt = :updatedAt WHERE id = :requestId",
    )
    suspend fun submitPayment(
        requestId: String,
        paymentStatus: PaymentStatus,
        paymentMethod: String,
        paymentReference: String,
        updatedAt: Long,
    )

    @Query(
        "UPDATE service_requests SET paymentStatus = :paymentStatus, updatedAt = :updatedAt WHERE id = :requestId",
    )
    suspend fun updatePaymentStatus(
        requestId: String,
        paymentStatus: PaymentStatus,
        updatedAt: Long,
    )

    // Notifications
    @Query("SELECT * FROM app_notifications WHERE recipientUserId = :userId ORDER BY createdAt DESC")
    fun observeUserNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query(
        "SELECT * FROM app_notifications WHERE recipientUserId = :userId AND systemTrayDispatched = 0 ORDER BY createdAt ASC",
    )
    suspend fun getUndispatchedNotifications(userId: String): List<NotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE recipientUserId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    @Query("UPDATE app_notifications SET systemTrayDispatched = 1 WHERE id = :notificationId")
    suspend fun markNotificationTrayDispatched(notificationId: String)
}
