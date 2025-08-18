package com.pucetec.timeformed.repository

import android.util.Log
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.model.mapper.TakeMapper
import com.pucetec.timeformed.network.ApiClient
import java.time.LocalDate

class TakeRepository {
    private val api = ApiClient.apiService
    private val takeMapper = TakeMapper()

    suspend fun getTakesByUser(userId: Long): List<Take> {
        Log.d("TakeRepository", "🌐 Llamando API con userId: $userId")
        try {
            val responses = api.getTakesByUser(userId)
            Log.d("TakeRepository", "📡 API devolvió ${responses.size} takes")
            val takes = takeMapper.toDomainList(responses)
            Log.d("TakeRepository", "🔄 Mapeadas ${takes.size} takes")

            // Log de cada take para ver los detalles
            takes.forEachIndexed { index, take ->
                Log.d("TakeRepository", "📋 Take $index: ID=${take.id}, treatmentMedId=${take.treatmentMedId}, fecha=${take.scheduledDateTime}")
            }

            return takes
        } catch (e: Exception) {
            Log.e("TakeRepository", "❌ Error en API: ${e.message}")
            Log.e("TakeRepository", "❌ Stack trace: ${e.stackTrace.contentToString()}")
            throw e
        }
    }

    // ✅ CAMBIADO: Para que aparezcan las takes en la presentación
    suspend fun getTodayTakesByUser(userId: Long): List<Take> {
        Log.d("TakeRepository", "📅 getTodayTakesByUser para userId: $userId")

        val allTakes = getTakesByUser(userId)
        Log.d("TakeRepository", "📊 Total takes obtenidas: ${allTakes.size}")

        val now = java.time.LocalDateTime.now()
        Log.d("TakeRepository", "⏰ Fecha/hora actual: $now")

        // Mostrar takes de las próximas 48 horas (incluye hoy y mañana)
        val filteredTakes = allTakes.filter { take ->
            val isAfterMinTime = take.scheduledDateTime.isAfter(now.minusHours(2))
            val isBeforeMaxTime = take.scheduledDateTime.isBefore(now.plusHours(48))

            Log.d("TakeRepository", "🔍 Take ID=${take.id}: ${take.scheduledDateTime} - Incluir: ${isAfterMinTime && isBeforeMaxTime}")

            isAfterMinTime && isBeforeMaxTime
        }.sortedBy { it.scheduledDateTime }

        Log.d("TakeRepository", "✅ Takes filtradas para mostrar: ${filteredTakes.size}")

        return filteredTakes
    }

    suspend fun create(take: Take): Take {
        Log.d("TakeRepository", "💾 Creando take: $take")
        val request = takeMapper.toRequest(take)
        val response = api.createTake(request)
        return takeMapper.toDomain(response)
    }

    suspend fun update(id: Long, take: Take): Take {
        Log.d("TakeRepository", "📝 Actualizando take ID=$id: $take")
        val request = takeMapper.toRequest(take)
        val response = api.updateTake(id, request)
        return takeMapper.toDomain(response)
    }

    // En TakeRepository.kt, SOLO reemplaza la función markAsTaken:

    suspend fun markAsTaken(takeId: Long, userId: Long): Take {
        Log.d("TakeRepository", "✅ Marcando take ID=$takeId como tomado para userId=$userId")

        try {
            // ✅ ARREGLADO: Usar el userId correcto en lugar de hardcodeado
            Log.d("TakeRepository", "🔍 Buscando en takes del userId=$userId")
            val allTakes = getTakesByUser(userId)
            Log.d("TakeRepository", "🔍 Buscando take ID=$takeId en ${allTakes.size} takes")

            val currentTake = allTakes.find { it.id == takeId }

            if (currentTake == null) {
                Log.e("TakeRepository", "❌ Take ID=$takeId NO ENCONTRADO en userId=$userId")
                Log.d("TakeRepository", "📋 Takes disponibles: ${allTakes.map { "ID=${it.id}" }}")
                throw Exception("Take no encontrado con ID: $takeId para usuario $userId")
            }

            Log.d("TakeRepository", "✅ Take encontrado: $currentTake")

            // Crear el take actualizado
            val updatedTake = currentTake.copy(
                takenDateTime = java.time.LocalDateTime.now(),
                wasTaken = true
            )

            Log.d("TakeRepository", "📤 Enviando take actualizado al servidor")
            // Enviarlo al servidor
            return update(takeId, updatedTake)

        } catch (e: Exception) {
            Log.e("TakeRepository", "❌ Error en markAsTaken: ${e.message}")
            throw e
        }
    }

    // Funciones útiles para notificaciones
    suspend fun getPendingTakes(userId: Long): List<Take> {
        Log.d("TakeRepository", "📋 Obteniendo takes pendientes para userId: $userId")
        return getTakesByUser(userId).filter { !it.wasTaken }
    }

    suspend fun getUpcomingTakes(userId: Long, hours: Int = 24): List<Take> {
        Log.d("TakeRepository", "⏰ Obteniendo takes próximas ($hours horas) para userId: $userId")
        val now = java.time.LocalDateTime.now()
        val limit = now.plusHours(hours.toLong())

        return getPendingTakes(userId).filter { take ->
            take.scheduledDateTime.isAfter(now) && take.scheduledDateTime.isBefore(limit)
        }
    }
}