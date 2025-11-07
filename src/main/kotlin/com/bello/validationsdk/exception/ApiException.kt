package com.bello.validationsdk.exception

import java.io.IOException

// Clase base, heredamos de IOException para manejar errores de red comunes
open class ApiException(
    message: String,
    val statusCode: Int? = null,
    val errors: Any? = null 
) : IOException(message)