package com.bello.validationsdk.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ValidationResult(
    @SerialName("valid")
    val isValid: Boolean,

    @SerialName("message")
    val message: String?,

    // Campos presentes SOLO en caso de fallo (422)
    @SerialName("errors")
    val errors: String? = null,

    @SerialName("expected_format")
    val expectedFormat: String? = null
)