package com.bello.validationsdk.exception

class DocumentValidationException(
    message: String,
    val validationErrorDetails: String? // Contiene el detalle del campo 'errors' del JSON
) : ApiException(
    message,
    statusCode = 422, // Unprocessable Entity
    errors = validationErrorDetails
)