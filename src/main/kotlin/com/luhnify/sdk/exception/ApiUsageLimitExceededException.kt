package com.luhnify.sdk.exception

class ApiUsageLimitExceededException(message: String) : ApiException(
    message,
    statusCode = 403 // Forbidden
)