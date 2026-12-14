package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class FixFlowRepository(private val dao: FixFlowDao) {

    companion object {
        const val DEMO_REQUESTER_ID = "user_sofia"
        const val DEMO_PROVIDER_ID = "user_carlos"
    }

    suspend fun ensureSeeded() {
        if (dao.getUserCount() > 0) return

        val demoUsers = listOf(
            UserEntity(
                id = DEMO_REQUESTER_ID,
                fullName = "Sofía Mendoza Ríos",
                email = "sofia.mendoza@correo.com",
                password = "FixFlow2026",
                role = UserRole.REQUESTER,
                registrationDateLabel = "14 de agosto de 2026",
                isDemoAccount = true,
            ),
            UserEntity(
                id = DEMO_PROVIDER_ID,
                fullName = "Carlos Méndez Torres",
                email = "carlos.mendez@fixflow.do",
                password = "FixFlow2026",
                role = UserRole.SERVICE_PROVIDER,
                registrationDateLabel = "02 de junio de 2026",
                isDemoAccount = true,
            ),
            UserEntity(
                id = "user_elena",
                fullName = "Elena Vargas",
                email = "elena.vargas@fixflow.do",
                password = "FixFlow2026",
                role = UserRole.SERVICE_PROVIDER,
                registrationDateLabel = "19 de mayo de 2026",
                isDemoAccount = true,
            ),
            UserEntity(
                id = "user_roberto",
                fullName = "Roberto Salinas",
                email = "roberto.salinas@fixflow.do",
                password = "FixFlow2026",
                role = UserRole.SERVICE_PROVIDER,
                registrationDateLabel = "11 de julio de 2026",
                isDemoAccount = true,
            ),
            UserEntity(
                id = "user_lucia",
                fullName = "Lucía Paredes",
                email = "lucia.paredes@fixflow.do",
                password = "FixFlow2026",
                role = UserRole.SERVICE_PROVIDER,
                registrationDateLabel = "28 de junio de 2026",
                isDemoAccount = true,
            ),
        )
        dao.insertUsers(demoUsers)

        val now = System.currentTimeMillis()
        val services = listOf(
            ServiceEntity(
                id = "svc_ac",
                title = "Reparación de aire acondicionado",
                description = "Diagnóstico, carga de gas, limpieza de filtros y fugas.",
                category = "Climatización",
                providerId = DEMO_PROVIDER_ID,
                providerName = "Carlos Méndez",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrD7g8iZcCM9x5xcwQmuh2atnM9cUQdSnUydWDEdL9NvLRBTHDVNUdW3dN4eygFpT_zOglyu8F909bMyhcF3ZyXhmQ3rg_cRzV4slyzZCTKBmLn37gTWdBIEC4kw9ng41xFp21xFyM6Qd-eXXWFbwRdBQciEyfA6Bsxc8BHZAVFQArHfCMajSYH0wLCw_HrAcBNpOf3TK_Ilo2e4sfb8LCzsPcQidnczKE-O5Bc407WTZ9nw",
                priceEstimate = "RD$ 2,500",
                durationEstimate = "1.5 - 2 horas",
                isActive = true,
                createdAt = now - 1_000L,
            ),
            ServiceEntity(
                id = "svc_electrical",
                title = "Instalación eléctrica residencial",
                description = "Tableros, pastillas térmicas, luminarias y cortocircuitos.",
                category = "Electricidad",
                providerId = DEMO_PROVIDER_ID,
                providerName = "Carlos Méndez",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrA8wF4n5y0G1lXvJg0yb-cmuvxmUyFMQsDlLew2QQ1CSkN0QQiZnh-0U90-UGYHWpfBVoP9SusSkSHPBqcJuqjV6cQ9q2C5Zkx16FDs2pg8QCnE9vZpO8v-0pg-DqTatkTDUbm9Q-TA2x8oNlmaz-FOV8y-YjigUCA0EqSgZ70IbgHUZ0UXuHQw3zfsPOVYr3Z2ywsiR7pmFscb96NVdUS5CVwgEx7y8aYfIFxmGwschjGWo0lQyXDTHQea",
                priceEstimate = "RD$ 2,000",
                durationEstimate = "1 - 3 horas",
                isActive = true,
                createdAt = now - 2_000L,
            ),
            ServiceEntity(
                id = "svc_computer",
                title = "Soporte de computadoras",
                description = "Mantenimiento preventivo, cambio a SSD y optimización.",
                category = "Cómputo",
                providerId = "user_elena",
                providerName = "Elena Vargas",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrB7soiPOiYnak5ZkYjeGrFvwSttxJVTCoT3Gbw1A9HaCBTxZU5F-6zGcko2TAszilhFceZjPj59T8o_EwQhAelp3zID688oY44pMQPwWEZP1gIZDuRB2il4Yva2NXiLSoH67wtKjhDDoBDRwbj1HBHUHEPcooo2F7vII2f2pA_vc_g5EKGGZFjaCP3Bn2JRyFtZecEZ6VausMVpBVHZ-Ctpkk2pqU5H35ySOkXFs7CLFYcvkUSF7-O1zw",
                priceEstimate = "RD$ 1,500",
                durationEstimate = "1 - 2 horas",
                isActive = true,
                createdAt = now - 3_000L,
            ),
            ServiceEntity(
                id = "svc_plumbing",
                title = "Plomería y detección de fugas",
                description = "Tuberías, llaves mezcladoras, bombas de agua y tinacos.",
                category = "Plomería",
                providerId = "user_roberto",
                providerName = "Roberto Salinas",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCci11c2qzT_m1fftl656A1pyUlBDazSpqN8GfeJ5mWU03z4CS03AuRLcytHECPImvxkCGPn9GjRNikwLrCLl0PxfZrFxfaoxx3J2Ef1wK5DoXtfTA3-stB6t-EIBu_NWTUCkjyICKcg2yvObzF-kyiZgxYJau_nwfQHISOozQgQUmye6Mz7SIv5sbhi0U1joVM9Yt-hNPhBNYyBHm5FaR7iwYtN328_9FMekZMgk8Trr2B-fT6MalP",
                priceEstimate = "RD$ 1,800",
                durationEstimate = "1 - 2 horas",
                isActive = true,
                createdAt = now - 4_000L,
            ),
            ServiceEntity(
                id = "svc_washer",
                title = "Mantenimiento de lavadoras",
                description = "Cambio de bomba de desagüe, amortiguadores y calibración.",
                category = "Electrodomésticos",
                providerId = "user_lucia",
                providerName = "Lucía Paredes",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrB5kNlsgNrshp5zOej1vEHtzUsbVQ-J3YEPTYZDhkjrFPaK75j3kOrh5KCb4gaMjwpcjtooVj0E_9ismqRSSEcld5pa-iRsbIqKBt-qpAMGB62etYlDhktLZg-1Jq63uywZB2e0IXB7kqLiX1rpPD2cEtgwTMDOyFOaCNlaWjbfGdG-kF9jxeiw8ygmRWgLE0umqi8VCqA8gF0ulRnqVcQL95unyIRGcTFLKNC4brIQ5gJhJa6Cfw",
                priceEstimate = "RD$ 2,200",
                durationEstimate = "1.5 horas",
                isActive = true,
                createdAt = now - 5_000L,
            ),
            ServiceEntity(
                id = "svc_cctv",
                title = "Instalación de cámaras y redes",
                description = "Configuración de Wi-Fi, cableado estructurado y CCTV.",
                category = "Cómputo",
                providerId = "user_elena",
                providerName = "Elena Vargas",
                imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrDFYG24j7fZzivM2phRcZ6iw2TEuwrLbkuvGYNzFPMQ0QPzfUO9AdoJfLw30M5De0hS-w5w-lqmdbvhm1ZkTRsjVQ0L-6VlkjOqboDvN2bRBrWxKoxj_8dhjZbBVOwnVBl8FtrZVUQYBpNxnEUBFoN59NhvCW4_XvUhzWNYmwZtlNgZ2fkNKEFJ3rArVc1e9Hk3_XOuZ-87iX4Xwul2qjGqSSg6jHLhATte0mN9JLmg66nhyWk",
                priceEstimate = "RD$ 3,200",
                durationEstimate = "2 - 4 horas",
                isActive = true,
                createdAt = now - 6_000L,
            ),
        )
        dao.insertServices(services)

        val requests = mutableListOf(
            ServiceRequestEntity(
                id = "req_1",
                serviceId = "svc_ac",
                serviceTitle = "Reparación de aire acondicionado",
                serviceCategory = "Climatización",
                requesterId = DEMO_REQUESTER_ID,
                requesterName = "Sofía Mendoza",
                providerId = DEMO_PROVIDER_ID,
                providerName = "Carlos Méndez",
                status = RequestStatus.PENDING,
                dateLabel = "12 oct 2026",
                address = "Av. Winston Churchill 245, Apto 4B",
                notes = "El equipo enciende pero no enfría lo suficiente y gotea en la unidad interior.",
                amountLabel = "RD$ 2,500",
                paymentStatus = PaymentStatus.NOT_DUE,
                createdAt = now - 10_000L,
                updatedAt = now - 10_000L,
            ),
            ServiceRequestEntity(
                id = "req_2",
                serviceId = "svc_electrical",
                serviceTitle = "Instalación eléctrica residencial",
                serviceCategory = "Electricidad",
                requesterId = "user_javier",
                requesterName = "Javier Morales",
                providerId = DEMO_PROVIDER_ID,
                providerName = "Carlos Méndez",
                status = RequestStatus.PENDING,
                dateLabel = "11 oct 2026",
                address = "Calle El Conde 88, Zona Colonial",
                notes = "Revisión de breaker de cocina que se dispara al usar el microondas.",
                amountLabel = "RD$ 2,000",
                paymentStatus = PaymentStatus.NOT_DUE,
                createdAt = now - 20_000L,
                updatedAt = now - 20_000L,
            ),
            ServiceRequestEntity(
                id = "req_3",
                serviceId = "svc_ac",
                serviceTitle = "Reparación de aire acondicionado",
                serviceCategory = "Climatización",
                requesterId = "user_ana",
                requesterName = "Ana Lucía Ruiz",
                providerId = DEMO_PROVIDER_ID,
                providerName = "Carlos Méndez",
                status = RequestStatus.IN_PROGRESS,
                dateLabel = "10 oct 2026",
                address = "Calle Los Álamos 14, Naco",
                notes = "Limpieza profunda de serpentín y recarga de refrigerante R410A.",
                amountLabel = "RD$ 2,500",
                paymentStatus = PaymentStatus.NOT_DUE,
                createdAt = now - 30_000L,
                updatedAt = now - 30_000L,
            ),
            ServiceRequestEntity(
                id = "req_sofia_2",
                serviceId = "svc_computer",
                serviceTitle = "Soporte de computadoras",
                serviceCategory = "Cómputo",
                requesterId = DEMO_REQUESTER_ID,
                requesterName = "Sofía Mendoza",
                providerId = "user_elena",
                providerName = "Elena Vargas",
                status = RequestStatus.ACCEPTED,
                dateLabel = "09 oct 2026",
                address = "Av. Winston Churchill 245, Apto 4B",
                notes = "Cambio de disco duro mecánico a SSD NVMe de 1 TB con respaldo.",
                amountLabel = "RD$ 1,500",
                paymentStatus = PaymentStatus.NOT_DUE,
                createdAt = now - 40_000L,
                updatedAt = now - 40_000L,
            ),
            ServiceRequestEntity(
                id = "req_sofia_3",
                serviceId = "svc_plumbing",
                serviceTitle = "Plomería y detección de fugas",
                serviceCategory = "Plomería",
                requesterId = DEMO_REQUESTER_ID,
                requesterName = "Sofía Mendoza",
                providerId = "user_roberto",
                providerName = "Roberto Salinas",
                status = RequestStatus.COMPLETED,
                dateLabel = "03 oct 2026",
                address = "Av. Winston Churchill 245, Apto 4B",
                notes = "Cambio de mezcladora en fregadero de cocina y sello de empaques.",
                amountLabel = "RD$ 1,800",
                paymentStatus = PaymentStatus.CONFIRMED,
                paymentMethod = "Tarjeta",
                paymentReference = "FF-3094",
                createdAt = now - 50_000L,
                updatedAt = now - 50_000L,
            ),
        )

        val sampleClients = listOf(
            "Mariana Ortega", "Diego Navarro", "Valeria Campos", "Fernando Silva",
            "Gabriela Herrera", "Andrés Guzmán", "Paula Ríos", "Mateo Castro",
            "Camila Vega", "Ricardo León", "Daniela Cruz", "Hugo Domínguez",
            "Patricia Soto", "Luis Romero",
        )
        sampleClients.forEachIndexed { idx, client ->
            val isAc = idx % 2 == 0
            val day = 28 - idx
            requests.add(
                ServiceRequestEntity(
                    id = "req_hist_${idx + 1}",
                    serviceId = if (isAc) "svc_ac" else "svc_electrical",
                    serviceTitle = if (isAc) "Reparación de aire acondicionado" else "Instalación eléctrica residencial",
                    serviceCategory = if (isAc) "Climatización" else "Electricidad",
                    requesterId = "hist_client_$idx",
                    requesterName = client,
                    providerId = DEMO_PROVIDER_ID,
                    providerName = "Carlos Méndez",
                    status = RequestStatus.COMPLETED,
                    dateLabel = "$day sep 2026",
                    address = "Distrito Nacional #${100 + idx}",
                    notes = if (isAc) "Mantenimiento preventivo y limpieza de filtros." else "Instalación de luminarias LED y revisión de tierra física.",
                    amountLabel = if (isAc) "RD$ 2,500" else "RD$ 2,000",
                    paymentStatus = PaymentStatus.CONFIRMED,
                    paymentMethod = if (idx % 2 == 0) "Transferencia" else "Efectivo",
                    paymentReference = "FF-10${10 + idx}",
                    createdAt = now - (100_000L + idx * 10_000L),
                    updatedAt = now - (100_000L + idx * 10_000L),
                ),
            )
        }

        dao.insertRequests(requests)
    }

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUserById(userId)

    suspend fun getUserById(userId: String): UserEntity? = dao.getUserById(userId)

    suspend fun login(
        email: String,
        password: String,
        expectedRole: UserRole,
    ): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        val existing = dao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(
                IllegalArgumentException("No encontramos ninguna cuenta registrada con ese correo."),
            )

        if (existing.password != password) {
            return Result.failure(
                IllegalArgumentException("Contraseña incorrecta. Verifica tus datos e intenta nuevamente."),
            )
        }

        if (existing.role != expectedRole) {
            val correctTab = existing.role.displayTitle
            return Result.failure(
                IllegalArgumentException(
                    "Este correo pertenece a una cuenta de $correctTab. Selecciona la pestaña $correctTab para iniciar sesión.",
                ),
            )
        }

        return Result.success(existing)
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<UserEntity> {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim().lowercase()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Ingresa tu nombre completo."))
        }
        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Ingresa un correo electrónico válido."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        if (dao.getUserByEmail(trimmedEmail) != null) {
            return Result.failure(IllegalArgumentException("Ya existe una cuenta registrada con ese correo."))
        }

        val formattedDate = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "DO")).format(Date())
        val newUser = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            fullName = trimmedName.take(120),
            email = trimmedEmail,
            password = password,
            role = role,
            registrationDateLabel = formattedDate,
            isDemoAccount = false,
        )
        dao.insertUser(newUser)
        return Result.success(newUser)
    }

    fun observeActiveServices(): Flow<List<ServiceEntity>> = dao.observeActiveServices()

    fun observeProviderServices(providerId: String): Flow<List<ServiceEntity>> =
        dao.observeProviderServices(providerId)

    fun observeServiceById(serviceId: String): Flow<ServiceEntity?> =
        dao.observeServiceById(serviceId)

    suspend fun getServiceById(serviceId: String): ServiceEntity? = dao.getServiceById(serviceId)

    suspend fun saveService(
        existingId: String?,
        title: String,
        description: String,
        category: String,
        priceEstimate: String,
        durationEstimate: String,
        imageUrl: String? = null,
        provider: UserEntity,
    ): ServiceEntity {
        val existing = existingId?.let { dao.getServiceById(it) }
        val resolvedImage = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: existing?.imageUrl
            ?: FixFlowCatalogDefaults.categoryImagePresets[category]
            ?: FixFlowCatalogDefaults.categoryImagePresets.values.first()
        val service = ServiceEntity(
            id = existing?.id ?: "svc_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            description = description.trim(),
            category = category,
            providerId = provider.id,
            providerName = provider.firstAndLastName,
            imageUrl = resolvedImage,
            priceEstimate = priceEstimate.trim().ifEmpty { "RD$ 1,500" },
            durationEstimate = durationEstimate.trim().ifEmpty { "1 - 2 horas" },
            isActive = existing?.isActive ?: true,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
        )
        dao.upsertService(service)
        return service
    }

    suspend fun toggleServiceActive(service: ServiceEntity) {
        dao.updateService(service.copy(isActive = !service.isActive))
    }

    fun observeRequesterRequests(requesterId: String): Flow<List<ServiceRequestEntity>> =
        dao.observeRequesterRequests(requesterId)

    fun observeProviderRequests(providerId: String): Flow<List<ServiceRequestEntity>> =
        dao.observeProviderRequests(providerId)

    fun observeRequestById(requestId: String): Flow<ServiceRequestEntity?> =
        dao.observeRequestById(requestId)

    suspend fun createRequest(
        service: ServiceEntity,
        requester: UserEntity,
        address: String,
        notes: String,
    ): ServiceRequestEntity {
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale("es", "DO"))
            .format(Date())
            .replace(".", "")
        val now = System.currentTimeMillis()
        val request = ServiceRequestEntity(
            id = "req_${UUID.randomUUID().toString().take(8)}",
            serviceId = service.id,
            serviceTitle = service.title,
            serviceCategory = service.category,
            requesterId = requester.id,
            requesterName = requester.firstAndLastName,
            providerId = service.providerId,
            providerName = service.providerName,
            status = RequestStatus.PENDING,
            dateLabel = dateLabel,
            address = address.trim().ifEmpty { "Dirección registrada" },
            notes = notes.trim().ifEmpty { "Solicitud de servicio técnico." },
            amountLabel = service.priceEstimate,
            paymentStatus = PaymentStatus.NOT_DUE,
            createdAt = now,
            updatedAt = now,
        )
        dao.upsertRequest(request)
        return request
    }

    suspend fun updateRequestStatus(requestId: String, newStatus: RequestStatus) {
        val nextPaymentStatus = if (newStatus == RequestStatus.COMPLETED) {
            PaymentStatus.PENDING_PAYMENT
        } else {
            PaymentStatus.NOT_DUE
        }
        dao.updateRequestAndPaymentStatus(
            requestId = requestId,
            status = newStatus,
            paymentStatus = nextPaymentStatus,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun submitClientPayment(
        requestId: String,
        paymentMethod: String,
        customReference: String,
    ) {
        val ref = customReference.trim().ifEmpty {
            "FF-${UUID.randomUUID().toString().take(4).uppercase()}"
        }
        dao.submitPayment(
            requestId = requestId,
            paymentStatus = PaymentStatus.PAYMENT_SUBMITTED,
            paymentMethod = paymentMethod,
            paymentReference = ref,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun confirmProviderPayment(requestId: String) {
        dao.updatePaymentStatus(
            requestId = requestId,
            paymentStatus = PaymentStatus.CONFIRMED,
            updatedAt = System.currentTimeMillis(),
        )
    }
}
