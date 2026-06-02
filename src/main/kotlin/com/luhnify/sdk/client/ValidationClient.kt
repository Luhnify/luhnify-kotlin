package com.luhnify.sdk.client

import com.luhnify.sdk.model.ValidationPayload
import com.luhnify.sdk.model.ValidationResult
import com.luhnify.sdk.exception.*
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit

class ValidationClient(
    private val apiKey: String,
    private val baseUrl: String = "https://api.luhnify.com/",
    private val okHttpClient: OkHttpClient = OkHttpClient() 
) {
    private val authHeader = "$apiKey"
    
    private val json = Json { ignoreUnknownKeys = true }
    private val apiService: ValidationApiService

    init {
        require(apiKey.isNotBlank()) { "API Key is required." }
        
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient) 
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        apiService = retrofit.create(ValidationApiService::class.java)
    }

    suspend fun validateDocument(payload: ValidationPayload): ValidationResult {
        try {
            return apiService.validateDocument(authHeader, payload)
        } catch (e: HttpException) {
            throw handleHttpError(e)
        } catch (e: Exception) {
            throw ApiException("Network or unexpected error: ${e.message}", null)
        }
    }

    private fun handleHttpError(e: HttpException): ApiException {
        val status = e.code()
        
        val errorBodyString = e.response()?.errorBody()?.string() ?: "{}"
        val errorResult = try {
            json.decodeFromString<ValidationResult>(errorBodyString)
        } catch (jse: Exception) {
            null
        }

        val message = errorResult?.message ?: "Unknown API Error."
        val validationErrorDetails = errorResult?.errors

        return when (status) {
            403 -> ApiUsageLimitExceededException(message)
            422 -> DocumentValidationException(message, validationErrorDetails)
            else -> ApiException(message, status, validationErrorDetails)
        }
    }
}