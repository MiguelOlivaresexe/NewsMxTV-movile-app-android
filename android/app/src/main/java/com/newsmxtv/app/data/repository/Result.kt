package com.newsmxtv.app.data.repository

/**
 * Wrapper para representar el resultado de operaciones de red.
 * Separa la logica de red de la UI de forma limpia.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null) : Result<Nothing>()

    val isSuccess get() = this is Success
    val isError get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
}

/**
 * Ejecuta un bloque de red y captura excepciones de forma uniforme.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.Success(block())
    } catch (e: retrofit2.HttpException) {
        val code = e.code()
        val errorBody = e.response()?.errorBody()?.string()
        val message = try {
            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            json.decodeFromString<com.newsmxtv.app.data.model.ApiError>(errorBody ?: "").message
        } catch (_: Exception) {
            "Error del servidor ($code)"
        }
        Result.Error(message, code)
    } catch (e: java.io.IOException) {
        Result.Error("Sin conexion a internet")
    } catch (e: Exception) {
        Result.Error(e.message ?: "Error desconocido")
    }
}
