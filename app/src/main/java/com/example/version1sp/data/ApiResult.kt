package com.example.version1sp.data

/**
 * Sealed class representing the result of an API call.
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
    data object Loading : ApiResult<Nothing>()
}

// Custom Exceptions
class UnauthorizedException : Exception("Unauthorized - Please login again")
class NotFoundException : Exception("Resource not found")
class ApiException(val code: Int, message: String = "API Error: $code") : Exception(message)

/**
 * Wraps an API call in a try-catch and returns an ApiResult.
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(apiCall())
    } catch (e: UnauthorizedException) {
        ApiResult.Error("Unauthorized - Please login again", 401)
    } catch (e: NotFoundException) {
        ApiResult.Error("Resource not found", 404)
    } catch (e: ApiException) {
        ApiResult.Error(e.message ?: "API Error", e.code)
    } catch (e: retrofit2.HttpException) {
        val code = e.code()
        val message = when (code) {
            401 -> "Unauthorized"
            404 -> "Not Found"
            500 -> "Server Error"
            else -> "HTTP Error: $code"
        }
        ApiResult.Error(message, code)
    } catch (e: java.io.IOException) {
        ApiResult.Error("Network error - Check your connection")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Unknown error occurred")
    }
}
