package com.bello.validationsdk.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ValidationPayload(
    @SerialName("country_code")
    val countryCode: String,

    @SerialName("document_type")
    val documentType: String,

    @SerialName("document_number")
    val documentNumber: String
)