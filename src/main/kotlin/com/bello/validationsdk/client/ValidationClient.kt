package com.bello.validationsdk.client

import com.bello.validationsdk.model.ValidationPayload
import com.bello.validationsdk.model.ValidationResult
import com.bello.validationsdk.exception.*
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit

class ValidationClient(
    private val apiKey: String,
    private val baseUrl: String = "https://api.bello.com/",
    // OkHttpClient inyectable para testing
    private val okHttpClient: OkHttpClient = OkHttpClient() 
) {
    private val authHeader = "Bearer $apiKey"
    
    // Configuración del serializador: ignora campos desconocidos en el JSON
    private val json = Json { ignoreUnknownKeys = true }
    private val apiService: ValidationApiService

    init {
        require(apiKey.isNotBlank()) { "API Key is required." }
        
        // Configuración de Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient) 
            // Usamos Kotlinx Serialization para la conversión JSON
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        apiService = retrofit.create(ValidationApiService::class.java)
    }

    suspend fun validateDocument(payload: ValidationPayload): ValidationResult {
        try {
            // Llamada al servicio con el encabezado de autorización
            return apiService.validateDocument(authHeader, payload)
        } catch (e: HttpException) {
            // Manejo de errores HTTP (400, 403, 422, 500)
            throw handleHttpError(e)
        } catch (e: Exception) {
            // Errores generales de red o deserialización
            throw ApiException("Network or unexpected error: ${e.message}", null)
        }
    }

    private fun handleHttpError(e: HttpException): ApiException {
        val status = e.code()
        
        // Intentar leer el cuerpo de error para deserializar el JSON de error
        val errorBodyString = e.response()?.errorBody()?.string() ?: "{}"
        val errorResult = try {
            json.decodeFromString<ValidationResult>(errorBodyString)
        } catch (jse: Exception) {
            null // Falló la deserialización del error
        }

        // Extraer mensajes de error
        val message = errorResult?.message ?: "Unknown API Error."
        val validationErrorDetails = errorResult?.errors

        return when (status) {
            403 -> ApiUsageLimitExceededException(message)
            422 -> DocumentValidationException(message, validationErrorDetails)
            else -> ApiException(message, status, validationErrorDetails)
        }
    }
}