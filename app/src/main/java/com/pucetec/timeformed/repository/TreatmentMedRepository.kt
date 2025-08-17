package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.model.mapper.toRequest
import com.pucetec.timeformed.network.ApiClient
import java.io.IOException

class TreatmentMedRepository(
    private val api: com.pucetec.timeformed.network.ApiService = ApiClient.apiService
) {

    /**
     * Lista los TreatmentMed de un tratamiento específico.
     * FILTRO ARREGLADO: Primero filtra, después mapea.
     */
    suspend fun getByTreatmentId(treatmentId: Long): List<TreatmentMed> = try {
        api.getAllTreatmentMeds()
            .filter { response -> response.treatmentId == treatmentId }  // ✅ FILTRAR PRIMERO
            .map { it.toDomain(treatmentId) }  // ✅ DESPUÉS MAPEAR
    } catch (e: IOException) {
        throw IOException("No se pudo cargar los medicamentos del tratamiento $treatmentId. Verifica tu conexión.", e)
    } catch (e: Exception) {
        throw RuntimeException("Error al obtener los medicamentos del tratamiento $treatmentId.", e)
    }

    /**
     * Crea un TreatmentMed. Devuelve el recurso creado mapeado a dominio.
     */
    suspend fun create(treatmentMed: TreatmentMed): TreatmentMed = try {
        api.createTreatmentMed(treatmentMed.toRequest())
            .toDomain(treatmentMed.treatmentId)
    } catch (e: IOException) {
        throw IOException("No se pudo crear el medicamento del tratamiento. Revisa tu conexión.", e)
    } catch (e: Exception) {
        throw RuntimeException("Error al crear el medicamento del tratamiento.", e)
    }

    /**
     * Actualiza un TreatmentMed por id. Devuelve el recurso actualizado.
     */
    suspend fun update(treatmentMed: TreatmentMed): TreatmentMed = try {
        api.updateTreatmentMed(treatmentMed.id, treatmentMed.toRequest())
            .toDomain(treatmentMed.treatmentId)
    } catch (e: IOException) {
        throw IOException("No se pudo actualizar el medicamento del tratamiento. Revisa tu conexión.", e)
    } catch (e: Exception) {
        throw RuntimeException("Error al actualizar el medicamento del tratamiento.", e)
    }

    /**
     * Elimina un TreatmentMed por id.
     */
    suspend fun delete(id: Long) = try {
        api.deleteTreatmentMed(id)
    } catch (e: IOException) {
        throw IOException("No se pudo eliminar el registro ($id). Revisa tu conexión.", e)
    } catch (e: Exception) {
        throw RuntimeException("Error al eliminar el registro ($id).", e)
    }
}