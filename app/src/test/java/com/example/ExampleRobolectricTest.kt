package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.FixFlowDatabase
import com.example.data.FixFlowRepository
import com.example.data.NotificationCategory
import com.example.data.NotificationTargetAction
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.UserRole
import com.example.notifications.FixFlowNotificationManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches FixFlow`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("FixFlow", appName)
    }

    @Test
    fun `seeded repository uses RD currency and enforces separate role logins payment and notifications`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, FixFlowDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = FixFlowRepository(db.fixFlowDao())
            repo.ensureSeeded()

            val services = repo.observeActiveServices().first()
            assertEquals(6, services.size)
            assertTrue(services.all { it.priceEstimate.startsWith("RD$") })

            // Client email succeeds only on REQUESTER login tab
            assertTrue(
                repo.login("sofia.mendoza@correo.com", "FixFlow2026", UserRole.REQUESTER).isSuccess,
            )
            assertTrue(
                repo.login("sofia.mendoza@correo.com", "FixFlow2026", UserRole.SERVICE_PROVIDER).isFailure,
            )

            // Provider email succeeds only on SERVICE_PROVIDER login tab
            assertTrue(
                repo.login("carlos.mendez@fixflow.do", "FixFlow2026", UserRole.SERVICE_PROVIDER).isSuccess,
            )
            assertTrue(
                repo.login("carlos.mendez@fixflow.do", "FixFlow2026", UserRole.REQUESTER).isFailure,
            )

            // Unknown email fails
            assertTrue(
                repo.login("desconocido@correo.com", "FixFlow2026", UserRole.REQUESTER).isFailure,
            )

            val regResult = repo.register(
                fullName = "Andrea Torres",
                email = "andrea@correo.com",
                password = "Password123",
                role = UserRole.REQUESTER,
            )
            assertTrue(regResult.isSuccess)
            val newUser = regResult.getOrThrow()

            // 1. Client creates request -> Technician receives NEW_REQUEST notification
            val targetService = services.first { it.providerId == FixFlowRepository.DEMO_PROVIDER_ID }
            val (createdRequest, newReqNotif) = repo.createRequestWithNotification(
                service = targetService,
                requester = newUser,
                address = "Calle Sur 12",
                notes = "Revisión general",
            )
            assertEquals(RequestStatus.PENDING, createdRequest.status)
            assertEquals(PaymentStatus.NOT_DUE, createdRequest.paymentStatus)
            assertEquals(FixFlowRepository.DEMO_PROVIDER_ID, newReqNotif.recipientUserId)
            assertEquals(NotificationCategory.NEW_REQUEST, newReqNotif.category)
            assertEquals(NotificationTargetAction.REQUEST_DETAIL, newReqNotif.targetAction)

            // Dispatch Android notification cleanly in Robolectric
            FixFlowNotificationManager.showNotification(context, newReqNotif)

            // 2. Technician accepts request -> Client receives REQUEST_STATUS notification
            val acceptedNotif = repo.updateRequestStatus(createdRequest.id, RequestStatus.ACCEPTED)
            assertNotNull(acceptedNotif)
            assertEquals(newUser.id, acceptedNotif?.recipientUserId)
            assertEquals(NotificationCategory.REQUEST_STATUS, acceptedNotif?.category)
            val accepted = repo.observeRequestById(createdRequest.id).first()
            assertEquals(RequestStatus.ACCEPTED, accepted?.status)

            // 3. Technician completes task -> Client receives PAYMENT_DUE notification targeting CLIENT_PAYMENT
            val completedNotif = repo.updateRequestStatus(createdRequest.id, RequestStatus.COMPLETED)
            assertNotNull(completedNotif)
            assertEquals(newUser.id, completedNotif?.recipientUserId)
            assertEquals(NotificationCategory.PAYMENT_DUE, completedNotif?.category)
            assertEquals(NotificationTargetAction.CLIENT_PAYMENT, completedNotif?.targetAction)
            val completed = repo.observeRequestById(createdRequest.id).first()
            assertEquals(RequestStatus.COMPLETED, completed?.status)
            assertEquals(PaymentStatus.PENDING_PAYMENT, completed?.paymentStatus)

            // 4. Client submits payment -> Technician receives PAYMENT_SUBMITTED notification
            val paymentSubmittedNotif = repo.submitClientPayment(createdRequest.id, "Tarjeta", "VISA-4242")
            assertNotNull(paymentSubmittedNotif)
            assertEquals(FixFlowRepository.DEMO_PROVIDER_ID, paymentSubmittedNotif?.recipientUserId)
            assertEquals(NotificationCategory.PAYMENT_SUBMITTED, paymentSubmittedNotif?.category)
            assertEquals(
                NotificationTargetAction.PROVIDER_PAYMENT_CONFIRM,
                paymentSubmittedNotif?.targetAction,
            )

            // 5. Technician confirms payment -> Client receives PAYMENT_CONFIRMED notification
            val paymentConfirmedNotif = repo.confirmProviderPayment(createdRequest.id)
            assertNotNull(paymentConfirmedNotif)
            assertEquals(newUser.id, paymentConfirmedNotif?.recipientUserId)
            assertEquals(NotificationCategory.PAYMENT_CONFIRMED, paymentConfirmedNotif?.category)
            val confirmed = repo.observeRequestById(createdRequest.id).first()
            assertEquals(PaymentStatus.CONFIRMED, confirmed?.paymentStatus)

            // Verify recipient inbox queries & mark-all-read
            val clientInbox = repo.observeUserNotifications(newUser.id).first()
            assertEquals(3, clientInbox.size)
            assertTrue(clientInbox.all { !it.isRead })
            repo.markAllNotificationsRead(newUser.id)
            val clientInboxAfterRead = repo.observeUserNotifications(newUser.id).first()
            assertTrue(clientInboxAfterRead.all { it.isRead })
        } finally {
            db.close()
        }
    }
}
