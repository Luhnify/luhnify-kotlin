package com.bello.validationsdk.client

import com.bello.validationsdk.exception.ApiUsageLimitExceededException
import com.bello.validationsdk.exception.DocumentValidationException
import com.bello.validationsdk.model.ValidationPayload
import com.bello.validationsdk.model.ValidationResult
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ValidationClientTest {

    // companion object contiene elementos estáticos y se usa para configurar MockWebServer
    companion object {
        private lateinit var mockWebServer: MockWebServer
        private lateinit var client: ValidationClient
        private const val MOCK_API_KEY = "mock_key_123"

        @BeforeAll
        @JvmStatic
        fun setUp() {
            // 1. Iniciar MockWebServer
            mockWebServer = MockWebServer()
            mockWebServer.start()

            // 2. Obtener la URL base correcta del mock
            val baseUrl = mockWebServer.url("/").toString()
            
            // 3. Crear un OkHttpClient estándar para la inyección. 
            // Retrofit usará la 'baseUrl' inyectada para apuntar al mock.
            val standardOkHttpClient = OkHttpClient() 
            
            // 4. Inicializar el ValidationClient con la URL del mock y el cliente HTTP
            client = ValidationClient(MOCK_API_KEY, baseUrl, standardOkHttpClient)
        }

        @AfterAll
        @JvmStatic
        fun tearDown() {
            mockWebServer.shutdown()
        }
    }

    private val mockPayload = ValidationPayload("es", "dni", "12345678Z")

    @Test
    fun `validateDocument_shouldReturnResultOn200OK`() = runTest {
        // ARRANGE
        val jsonResponse = """
            {"valid": true, "message": "Document format is valid."}
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        // ACT
        val result: ValidationResult = client.validateDocument(mockPayload)
        
        // ASSERT
        assertTrue(result.isValid)
        assertEquals("Document format is valid.", result.message)
    }
    
    @Test
    fun `validateDocument_shouldThrowDocumentValidationException_on422`() = runTest {
        // ARRANGE
        val jsonResponse = """
            {
                "valid": false, 
                "message": "Validation failed due to format error.",
                "errors": "The document number is too short.", 
                "expected_format": "NNNNNNNNL"
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(422)
                .setBody(jsonResponse)
        )

        // ACT & ASSERT
        val exception = assertThrows<DocumentValidationException> {
            client.validateDocument(mockPayload)
        }
        
        assertEquals(422, exception.statusCode)
        assertEquals("The document number is too short.", exception.validationErrorDetails)
    }

    @Test
    fun `validateDocument_shouldThrowApiUsageLimitExceededException_on403`() = runTest {
        // ARRANGE
        val jsonResponse = """
            {
                "valid": false,
                "message": "Daily usage limit exceeded."
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(403)
                .setBody(jsonResponse)
        )

        // ACT & ASSERT
        val exception = assertThrows<ApiUsageLimitExceededException> {
            client.validateDocument(mockPayload)
        }

        assertEquals(403, exception.statusCode)
        assertEquals("Daily usage limit exceeded.", exception.message)
    }
}