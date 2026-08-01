package com.luhnify.sdk.client

import com.luhnify.sdk.model.ValidationPayload
import com.luhnify.sdk.model.ValidationResult
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ValidationApiService {
    @POST("api/v1/validate") // Endpoint
    suspend fun validateDocument(
        @Header("X-API-KEY") authHeader: String,
        @Body payload: ValidationPayload
    ): ValidationResult
}
