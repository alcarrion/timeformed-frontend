package com.pucetec.timeformed.network

import com.pucetec.timeformed.model.dto.MedRequest
import com.pucetec.timeformed.model.dto.MedResponse
import com.pucetec.timeformed.model.dto.TakeRequest
import com.pucetec.timeformed.model.dto.TakeResponse
import com.pucetec.timeformed.model.dto.TreatmentMedRequest
import com.pucetec.timeformed.model.dto.TreatmentMedResponse
import com.pucetec.timeformed.model.dto.TreatmentRequest
import com.pucetec.timeformed.model.dto.TreatmentResponse
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.model.dto.UserResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @GET("api/timeformed/users")
    suspend fun getAllUsers(): List<UserResponse>

    @POST("api/timeformed/users")
    suspend fun registerUser(@Body user: UserRequest): UserResponse

    @GET("api/timeformed/meds")
    suspend fun getAllMeds(): List<MedResponse>

    @GET("api/timeformed/meds/{id}")
    suspend fun getMedById(@Path("id") id: Long): MedResponse

    @POST("api/timeformed/meds")
    suspend fun createMed(@Body request: MedRequest): MedResponse

    @PUT("api/timeformed/meds/{id}")
    suspend fun updateMed(@Path("id") id: Long, @Body request: MedRequest): MedResponse

    @DELETE("api/timeformed/meds/{id}")
    suspend fun deleteMed(@Path("id") id: Long)

    @GET("api/timeformed/meds/by-user/{userId}")
    suspend fun getMedsByUser(@Path("userId") userId: Long): List<MedResponse>

    @GET("api/timeformed/treatments")
    suspend fun getAllTreatments(): List<TreatmentResponse>

    @POST("api/timeformed/treatments")
    suspend fun createTreatment(@Body request: TreatmentRequest): TreatmentResponse

    @PUT("api/timeformed/treatments/{id}")
    suspend fun updateTreatment(@Path("id") id: Long, @Body request: TreatmentRequest): TreatmentResponse

    @DELETE("api/timeformed/treatments/{id}")
    suspend fun deleteTreatment(@Path("id") id: Long)

    // ✅ CAMBIADO: En lugar del endpoint que no existe, usamos el que sí existe
    @GET("api/timeformed/treatment-meds")
    suspend fun getAllTreatmentMeds(): List<TreatmentMedResponse>

    @POST("api/timeformed/treatment-meds")
    suspend fun createTreatmentMed(@Body request: TreatmentMedRequest): TreatmentMedResponse

    @PUT("api/timeformed/treatment-meds/{id}")
    suspend fun updateTreatmentMed(
        @Path("id") id: Long,
        @Body request: TreatmentMedRequest
    ): TreatmentMedResponse

    @DELETE("api/timeformed/treatment-meds/{id}")
    suspend fun deleteTreatmentMed(@Path("id") id: Long)

    // AGREGAR al final de tu ApiService:

    @GET("api/timeformed/takes/user/{userId}")
    suspend fun getTakesByUser(@Path("userId") userId: Long): List<TakeResponse>

    @POST("api/timeformed/takes")
    suspend fun createTake(@Body request: TakeRequest): TakeResponse

    @PUT("api/timeformed/takes/{id}")
    suspend fun updateTake(@Path("id") id: Long, @Body request: TakeRequest): TakeResponse
}