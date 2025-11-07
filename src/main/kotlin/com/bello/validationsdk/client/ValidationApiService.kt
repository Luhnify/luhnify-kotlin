package com.bello.validationsdk.client

import com.bello.validationsdk.model.ValidationPayload
import com.bello.validationsdk.model.ValidationResult
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ValidationApiService {
    @POST("v1/validate-document") // Endpoint
    suspend fun validateDocument(
        @Header("Authorization") authHeader: String,
        @Body payload: ValidationPayload
    ): ValidationResult
}