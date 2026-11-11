package com.example.data.sync

sealed class SyncResult {
    open val errorLog: String = ""

    data class Success(
        val message: String,
        val timestamp: Long = System.currentTimeMillis()
    ) : SyncResult()

    data class Offline(val message: String, override val errorLog: String = "") : SyncResult()

    data class AuthError(val message: String, override val errorLog: String = "") : SyncResult()

    data class NetworkError(val message: String, override val errorLog: String = "") : SyncResult()

    data class ServerError(val code: Int, val message: String, override val errorLog: String = "") : SyncResult()

    data class NotConfigured(val message: String, override val errorLog: String = "") : SyncResult()

    val isSuccess: Boolean get() = this is Success
}
