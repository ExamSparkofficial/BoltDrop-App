package com.example.boltdrop.network

sealed class TransferState {
    object Idle : TransferState()
    object Connecting : TransferState()
    data class Progress(
        val percentage: Float,
        val bytesTransferred: Long,
        val totalBytes: Long,
        val speedMbps: Double,
        val remainingTimeSeconds: Long
    ) : TransferState()
    data class Success(val fileName: String) : TransferState()
    data class Error(val message: String) : TransferState()
}
