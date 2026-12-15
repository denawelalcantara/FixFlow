package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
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

        val initialNotifications = listOf(
            NotificationEntity(
                id = "notif_carlos_1",
                recipientUserId = DEMO_PROVIDER_ID,
                recipientRole = UserRole.SERVICE_PROVIDER,
                title = "Nueva solicitud de Sofía Mendoza",
                message = "Solicitó Reparación de aire acondicionado (RD$ 2,500) en Av. Winston Churchill 245.",
                category = NotificationCategory.NEW_REQUEST,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = "req_1",
                timeLabel = "12 oct 2026",
                isRead = false,
                systemTrayDispatched = true,
                createdAt = now - 9_000L,
            ),
            NotificationEntity(
                id = "notif_sofia_1",
                recipientUserId = DEMO_REQUESTER_ID,
                recipientRole = UserRole.REQUESTER,
                title = "Solicitud confirmada por Elena Vargas",
                message = "Elena Vargas aceptó tu solicitud de Soporte de computadoras (RD$ 1,500).",
                category = NotificationCategory.REQUEST_STATUS,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = "req_sofia_2",
                timeLabel = "09 oct 2026",
                isRead = false,
                systemTrayDispatched = true,
                createdAt = now - 39_000L,
            ),
            NotificationEntity(
                id = "notif_sofia_2",
                recipientUserId = DEMO_REQUESTER_ID,
                recipientRole = UserRole.REQUESTER,
                title = "Pago de servicio confirmado",
                message = "Roberto Salinas confirmó tu pago de RD$ 1,800 por Plomería y detección de fugas.",
                category = NotificationCategory.PAYMENT_CONFIRMED,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = "req_sofia_3",
                timeLabel = "03 oct 2026",
                isRead = true,
                systemTrayDispatched = true,
                createdAt = now - 49_000L,
            ),
        )
        dao.insertNotifications(initialNotifications)
    }

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUserById(userId)

    suspend fun getUserById(userId: String): UserEntity? = dao.getUserById(userId)

    suspend fun login(
        email: String,
        password: String,
        expectedRole: UserRole,
    ): Result<UserEntity> {
        // Llamada real al backend: POST /api/auth/login
        val auth = try {
            FixFlowApi.login(email.trim().lowercase(), password)
        } catch (e: ApiException) {
            return Result.failure(e)
        }

        if (auth.user.role != expectedRole) {
            val correctTab = auth.user.role.displayTitle
            return Result.failure(
                IllegalArgumentException(
                    "Este correo pertenece a una cuenta de $correctTab. Selecciona la pestaña $correctTab para iniciar sesión.",
                ),
            )
        }

        return Result.success(storeSession(auth))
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

        // Llamada real al backend: POST /api/auth/register
        val auth = try {
            FixFlowApi.register(trimmedName.take(120), trimmedEmail, password, role)
        } catch (e: ApiException) {
            return Result.failure(e)
        }
        return Result.success(storeSession(auth))
    }

    /** Guarda el token del backend y deja una copia del usuario en Room (sin contraseña). */
    private suspend fun storeSession(auth: ApiAuth): UserEntity {
        FixFlowApi.token = auth.token
        val user = UserEntity(
            id = auth.user.id,
            fullName = auth.user.fullName,
            email = auth.user.email,
            password = "",
            role = auth.user.role,
            registrationDateLabel = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "DO"))
                .format(Date(isoToMillis(auth.user.createdAt))),
            isDemoAccount = false,
        )
        dao.insertUsers(listOf(user))
        return user
    }

    /**
     * Descarga del backend los servicios (GET /api/services) y las solicitudes (GET /api/requests)
     * y los guarda en Room, que sigue siendo la caché que alimenta las pantallas.
     */
    suspend fun syncFromServer(user: UserEntity) {
        val remoteServices = LinkedHashMap<String, ApiService>()
        FixFlowApi.listServices().forEach { remoteServices[it.id] = it }
        if (user.role == UserRole.SERVICE_PROVIDER) {
            FixFlowApi.listMyServices().forEach { remoteServices[it.id] = it }
        }
        val services = remoteServices.values.map { mapService(it) }
        dao.insertServices(services)
        dao.deleteServicesNotIn(services.map { it.id })

        FixFlowApi.listRequests().forEach { remote ->
            dao.upsertRequest(mapRequest(remote, dao.getRequestById(remote.id)))
        }
    }

    private fun isoToMillis(iso: String): Long = runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .parse(iso)!!.time
    }.getOrDefault(System.currentTimeMillis())

    private fun mapService(remote: ApiService) = ServiceEntity(
        id = remote.id,
        title = remote.title,
        description = remote.description,
        category = remote.category,
        providerId = remote.providerId,
        providerName = remote.providerName.split(" ").take(2).joinToString(" "),
        imageUrl = FixFlowCatalogDefaults.categoryImagePresets[remote.category]
            ?: FixFlowCatalogDefaults.categoryImagePresets.values.first(),
        priceEstimate = remote.priceEstimate,
        durationEstimate = remote.durationEstimate,
        isActive = remote.isActive,
        createdAt = isoToMillis(remote.createdAt),
    )

    private fun encodeDescription(notes: String, address: String): String {
        val cleanNotes = notes.trim().ifEmpty { "Solicitud de servicio técnico." }
        val cleanAddress = address.trim().ifEmpty { "Dirección registrada" }
        return "$cleanNotes\nDirección: $cleanAddress"
    }

    private fun mapRequest(remote: ApiRequest, existing: ServiceRequestEntity?): ServiceRequestEntity {
        val parts = remote.description.split("\nDirección: ", limit = 2)
        val paymentStatus = when {
            existing == null ->
                if (remote.status == RequestStatus.COMPLETED) PaymentStatus.PENDING_PAYMENT else PaymentStatus.NOT_DUE
            existing.paymentStatus == PaymentStatus.NOT_DUE && remote.status == RequestStatus.COMPLETED ->
                PaymentStatus.PENDING_PAYMENT
            else -> existing.paymentStatus
        }
        return ServiceRequestEntity(
            id = remote.id,
            serviceId = remote.serviceId,
            serviceTitle = remote.serviceTitle,
            serviceCategory = remote.serviceCategory,
            requesterId = remote.requesterId,
            requesterName = remote.requesterName.split(" ").take(2).joinToString(" "),
            providerId = remote.providerId,
            providerName = remote.providerName.split(" ").take(2).joinToString(" "),
            status = remote.status,
            dateLabel = SimpleDateFormat("dd MMM yyyy", Locale("es", "DO"))
                .format(Date(isoToMillis(remote.createdAt))).replace(".", ""),
            address = parts.getOrNull(1)?.trim().orEmpty().ifEmpty { "Dirección registrada" },
            notes = parts[0].trim().ifEmpty { "Solicitud de servicio técnico." },
            amountLabel = remote.priceEstimate,
            paymentStatus = paymentStatus,
            paymentMethod = existing?.paymentMethod ?: "",
            paymentReference = existing?.paymentReference ?: "",
            createdAt = isoToMillis(remote.createdAt),
            updatedAt = isoToMillis(remote.updatedAt),
        )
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
    ): ServiceEntity = saveServiceWithNotification(
        existingId = existingId,
        title = title,
        description = description,
        category = category,
        priceEstimate = priceEstimate,
        durationEstimate = durationEstimate,
        imageUrl = imageUrl,
        provider = provider,
    ).first

    suspend fun saveServiceWithNotification(
        existingId: String?,
        title: String,
        description: String,
        category: String,
        priceEstimate: String,
        durationEstimate: String,
        imageUrl: String? = null,
        provider: UserEntity,
    ): Pair<ServiceEntity, NotificationEntity?> {
        val existing = existingId?.let { dao.getServiceById(it) }
        val resolvedImage = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: existing?.imageUrl
            ?: FixFlowCatalogDefaults.categoryImagePresets[category]
            ?: FixFlowCatalogDefaults.categoryImagePresets.values.first()
        val cleanPrice = priceEstimate.trim().ifEmpty { "RD$ 1,500" }
        val cleanDuration = durationEstimate.trim().ifEmpty { "1 - 2 horas" }
        // Llamada real al backend: POST /api/services (nuevo) o PATCH /api/services/:id (edición)
        val remote = if (existing == null) {
            FixFlowApi.publishService(title.trim(), description.trim(), category, cleanPrice, cleanDuration)
        } else {
            FixFlowApi.editService(existing.id, title.trim(), description.trim(), category, cleanPrice, cleanDuration)
        }
        val service = ServiceEntity(
            id = remote.id,
            title = remote.title,
            description = remote.description,
            category = remote.category,
            providerId = provider.id,
            providerName = provider.firstAndLastName,
            imageUrl = resolvedImage,
            priceEstimate = remote.priceEstimate,
            durationEstimate = remote.durationEstimate,
            isActive = remote.isActive,
            createdAt = isoToMillis(remote.createdAt),
        )
        dao.upsertService(service)
        val notification = if (existing == null) {
            buildNotification(
                recipientUserId = provider.id,
                recipientRole = UserRole.SERVICE_PROVIDER,
                title = "Nuevo servicio publicado",
                message = "${service.title} (${service.priceEstimate}) ya está disponible en el catálogo.",
                category = NotificationCategory.SERVICE_PUBLISHED,
                targetAction = NotificationTargetAction.PROVIDER_SERVICES,
                referenceId = service.id,
            ).also { dao.insertNotification(it) }
        } else {
            null
        }
        return service to notification
    }

    suspend fun toggleServiceActive(service: ServiceEntity) {
        // Llamada real al backend: PATCH /api/services/:id
        val remote = FixFlowApi.editService(service.id, isActive = !service.isActive)
        dao.updateService(service.copy(isActive = remote.isActive))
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
        return createRequestWithNotification(service, requester, address, notes).first
    }

    suspend fun createRequestWithNotification(
        service: ServiceEntity,
        requester: UserEntity,
        address: String,
        notes: String,
    ): Pair<ServiceRequestEntity, NotificationEntity> {
        // Llamada real al backend: POST /api/requests
        val remote = FixFlowApi.createRequest(service.id, encodeDescription(notes, address))
        val request = mapRequest(remote, null)
        dao.upsertRequest(request)

        val notification = buildNotification(
            recipientUserId = service.providerId,
            recipientRole = UserRole.SERVICE_PROVIDER,
            title = "Nueva solicitud para ${service.providerName}",
            message = "${requester.firstAndLastName} solicitó ${service.title} (${service.priceEstimate}).",
            category = NotificationCategory.NEW_REQUEST,
            targetAction = NotificationTargetAction.REQUEST_DETAIL,
            referenceId = request.id,
        )
        dao.insertNotification(notification)
        return request to notification
    }

    suspend fun updateRequestStatus(requestId: String, newStatus: RequestStatus): NotificationEntity? {
        // Llamada real al backend: PATCH /api/requests/:id/status
        val action = when (newStatus) {
            RequestStatus.ACCEPTED -> "accept"
            RequestStatus.REJECTED -> "reject"
            RequestStatus.CANCELLED -> "cancel"
            RequestStatus.IN_PROGRESS -> "start"
            RequestStatus.COMPLETED -> "complete"
            RequestStatus.PENDING -> null
        }
        if (action != null) FixFlowApi.changeRequestStatus(requestId, action)

        val existing = dao.getRequestById(requestId)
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
        if (existing == null) return null

        val notification = when (newStatus) {
            RequestStatus.ACCEPTED -> buildNotification(
                recipientUserId = existing.requesterId,
                recipientRole = UserRole.REQUESTER,
                title = "Solicitud confirmada por el técnico",
                message = "${existing.providerName} aceptó tu solicitud de ${existing.serviceTitle}.",
                category = NotificationCategory.REQUEST_STATUS,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = existing.id,
            )

            RequestStatus.IN_PROGRESS -> buildNotification(
                recipientUserId = existing.requesterId,
                recipientRole = UserRole.REQUESTER,
                title = "Servicio en curso",
                message = "${existing.providerName} inició el servicio de ${existing.serviceTitle}.",
                category = NotificationCategory.REQUEST_STATUS,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = existing.id,
            )

            RequestStatus.COMPLETED -> buildNotification(
                recipientUserId = existing.requesterId,
                recipientRole = UserRole.REQUESTER,
                title = "Servicio completado • Realiza tu pago",
                message = "${existing.providerName} finalizó ${existing.serviceTitle}. Monto pendiente: ${existing.amountLabel}.",
                category = NotificationCategory.PAYMENT_DUE,
                targetAction = NotificationTargetAction.CLIENT_PAYMENT,
                referenceId = existing.id,
            )

            RequestStatus.REJECTED -> buildNotification(
                recipientUserId = existing.requesterId,
                recipientRole = UserRole.REQUESTER,
                title = "Solicitud rechazada",
                message = "${existing.providerName} no pudo aceptar la solicitud de ${existing.serviceTitle}.",
                category = NotificationCategory.REQUEST_STATUS,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = existing.id,
            )

            RequestStatus.CANCELLED -> buildNotification(
                recipientUserId = existing.providerId,
                recipientRole = UserRole.SERVICE_PROVIDER,
                title = "Solicitud cancelada",
                message = "${existing.requesterName} canceló la solicitud de ${existing.serviceTitle}.",
                category = NotificationCategory.REQUEST_STATUS,
                targetAction = NotificationTargetAction.REQUEST_DETAIL,
                referenceId = existing.id,
            )

            RequestStatus.PENDING -> null
        }

        if (notification != null) {
            dao.insertNotification(notification)
        }
        return notification
    }

    suspend fun submitClientPayment(
        requestId: String,
        paymentMethod: String,
        customReference: String,
    ): NotificationEntity? {
        val existing = dao.getRequestById(requestId)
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
        if (existing == null) return null

        val notification = buildNotification(
            recipientUserId = existing.providerId,
            recipientRole = UserRole.SERVICE_PROVIDER,
            title = "Confirmación de pago pendiente",
            message = "${existing.requesterName} registró el pago de ${existing.amountLabel} ($paymentMethod) por ${existing.serviceTitle}. Toca para confirmar.",
            category = NotificationCategory.PAYMENT_SUBMITTED,
            targetAction = NotificationTargetAction.PROVIDER_PAYMENT_CONFIRM,
            referenceId = existing.id,
        )
        dao.insertNotification(notification)
        return notification
    }

    suspend fun confirmProviderPayment(requestId: String): NotificationEntity? {
        val existing = dao.getRequestById(requestId)
        dao.updatePaymentStatus(
            requestId = requestId,
            paymentStatus = PaymentStatus.CONFIRMED,
            updatedAt = System.currentTimeMillis(),
        )
        if (existing == null) return null

        val notification = buildNotification(
            recipientUserId = existing.requesterId,
            recipientRole = UserRole.REQUESTER,
            title = "Pago de servicio confirmado",
            message = "${existing.providerName} confirmó tu pago de ${existing.amountLabel} por ${existing.serviceTitle}.",
            category = NotificationCategory.PAYMENT_CONFIRMED,
            targetAction = NotificationTargetAction.REQUEST_DETAIL,
            referenceId = existing.id,
        )
        dao.insertNotification(notification)
        return notification
    }

    fun observeUserNotifications(userId: String): Flow<List<NotificationEntity>> =
        dao.observeUserNotifications(userId)

    suspend fun getLatestNotificationForReference(
        recipientUserId: String,
        referenceId: String,
    ): NotificationEntity? =
        dao.getUndispatchedNotifications(recipientUserId).lastOrNull { it.referenceId == referenceId }

    suspend fun consumeUndispatchedNotifications(userId: String): List<NotificationEntity> {
        val pending = dao.getUndispatchedNotifications(userId)
        pending.forEach { dao.markNotificationTrayDispatched(it.id) }
        return pending
    }

    suspend fun markNotificationRead(notificationId: String) {
        dao.markNotificationRead(notificationId)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        dao.markAllNotificationsRead(userId)
    }

    private fun buildNotification(
        recipientUserId: String,
        recipientRole: UserRole,
        title: String,
        message: String,
        category: NotificationCategory,
        targetAction: NotificationTargetAction,
        referenceId: String,
        systemTrayDispatched: Boolean = true,
    ): NotificationEntity {
        val timeLabel = SimpleDateFormat("hh:mm a", Locale("es", "DO")).format(Date())
        return NotificationEntity(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            recipientUserId = recipientUserId,
            recipientRole = recipientRole,
            title = title,
            message = message,
            category = category,
            targetAction = targetAction,
            referenceId = referenceId,
            timeLabel = timeLabel,
            isRead = false,
            systemTrayDispatched = systemTrayDispatched,
            createdAt = System.currentTimeMillis(),
        )
    }
}
