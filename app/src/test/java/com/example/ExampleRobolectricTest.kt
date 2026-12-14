package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.FixFlowDatabase
import com.example.data.FixFlowRepository
import com.example.data.PaymentStatus
import com.example.data.RequestStatus
import com.example.data.UserRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun `seeded repository uses RD currency and enforces separate role logins and payment flow`() = runTest {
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

            val createdRequest = repo.createRequest(
                service = services.first(),
                requester = newUser,
                address = "Calle Sur 12",
                notes = "Revisión general",
            )
            assertEquals(RequestStatus.PENDING, createdRequest.status)
            assertEquals(PaymentStatus.NOT_DUE, createdRequest.paymentStatus)

            repo.updateRequestStatus(createdRequest.id, RequestStatus.ACCEPTED)
            val accepted = repo.observeRequestById(createdRequest.id).first()
            assertEquals(RequestStatus.ACCEPTED, accepted?.status)
            assertEquals(PaymentStatus.NOT_DUE, accepted?.paymentStatus)

            // Completing the task opens client payment
            repo.updateRequestStatus(createdRequest.id, RequestStatus.COMPLETED)
            val completed = repo.observeRequestById(createdRequest.id).first()
            assertEquals(RequestStatus.COMPLETED, completed?.status)
            assertEquals(PaymentStatus.PENDING_PAYMENT, completed?.paymentStatus)

            // Client submits payment -> ready for provider confirmation
            repo.submitClientPayment(createdRequest.id, "Tarjeta", "VISA-4242")
            val submitted = repo.observeRequestById(createdRequest.id).first()
            assertEquals(PaymentStatus.PAYMENT_SUBMITTED, submitted?.paymentStatus)
            assertEquals("Tarjeta", submitted?.paymentMethod)
            assertEquals("VISA-4242", submitted?.paymentReference)

            // Provider confirms payment received
            repo.confirmProviderPayment(createdRequest.id)
            val confirmed = repo.observeRequestById(createdRequest.id).first()
            assertEquals(PaymentStatus.CONFIRMED, confirmed?.paymentStatus)
        } finally {
            db.close()
        }
    }
}
