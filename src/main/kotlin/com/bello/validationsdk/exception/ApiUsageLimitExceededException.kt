package com.bello.validationsdk.exception

class ApiUsageLimitExceededException(message: String) : ApiException(
    message,
    statusCode = 403 // Forbidden
)