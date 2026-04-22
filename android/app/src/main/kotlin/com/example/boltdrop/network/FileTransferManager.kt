package com.example.boltdrop.network

import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.boltdrop.models.FileMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.*
import java.net.ServerSocket
import java.net.Socket
import kotlin.math.roundToLong

class FileTransferManager(private val context: Context) {

    private val _transferState = MutableStateFlow<TransferState>(TransferState.Idle)
    val transferState: StateFlow<TransferState> = _transferState

    private val PORT = 8888
    // Optimized buffer size for high-speed local network transfer (64KB - 128KB is sweet spot for WiFi)
    private val BUFFER_SIZE = 128 * 1024 

    suspend fun sendFile(fileMetadata: FileMetadata, receiverIp: String) = withContext(Dispatchers.IO) {
        try {
            _transferState.value = TransferState.Connecting
            val socket = Socket(receiverIp, PORT)
            // Enable TCP_NODELAY to reduce latency
            socket.tcpNoDelay = true
            // Increase send buffer size
            socket.sendBufferSize = BUFFER_SIZE

            val outputStream = DataOutputStream(BufferedOutputStream(socket.getOutputStream(), BUFFER_SIZE))
            val fileUri = Uri.parse(fileMetadata.uri)
            val inputStream = context.contentResolver.openInputStream(fileUri) ?: throw Exception("Cannot open file")
            val bufferedInput = BufferedInputStream(inputStream, BUFFER_SIZE)

            // Send metadata
            outputStream.writeUTF(fileMetadata.name)
            outputStream.writeLong(fileMetadata.size)

            val buffer = ByteArray(BUFFER_SIZE)
            var bytesRead: Int
            var totalBytesSent: Long = 0
            var startTime = System.currentTimeMillis()
            var lastUpdate = startTime

            while (bufferedInput.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalBytesSent += bytesRead
                
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastUpdate >= 500) { // Update UI every 500ms
                    val timeElapsedSec = (currentTime - startTime) / 1000.0
                    val speed = if (timeElapsedSec > 0) (totalBytesSent / (1024.0 * 1024.0)) / timeElapsedSec else 0.0
                    val progress = (totalBytesSent.toFloat() / fileMetadata.size.toFloat())
                    
                    val remainingBytes = fileMetadata.size - totalBytesSent
                    val remainingTime = if (speed > 0) (remainingBytes / (1024.0 * 1024.0) / speed).roundToLong() else 0L
                    
                    _transferState.value = TransferState.Progress(
                        progress, totalBytesSent, fileMetadata.size, speed, remainingTime
                    )
                    lastUpdate = currentTime
                }
            }

            outputStream.flush()
            socket.close()
            bufferedInput.close()
            _transferState.value = TransferState.Success(fileMetadata.name)
        } catch (e: Exception) {
            _transferState.value = TransferState.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun receiveFile() = withContext(Dispatchers.IO) {
        var serverSocket: ServerSocket? = null
        try {
            _transferState.value = TransferState.Connecting
            serverSocket = ServerSocket(PORT)
            val socket = serverSocket.accept()
            socket.receiveBufferSize = BUFFER_SIZE
            
            val inputStream = DataInputStream(BufferedInputStream(socket.getInputStream(), BUFFER_SIZE))

            // Read metadata
            val fileName = inputStream.readUTF()
            val fileSize = inputStream.readLong()

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val outputFile = File(downloadsDir, fileName)
            val outputStream = BufferedOutputStream(FileOutputStream(outputFile), BUFFER_SIZE)

            val buffer = ByteArray(BUFFER_SIZE)
            var bytesRead: Int
            var totalBytesReceived: Long = 0
            var startTime = System.currentTimeMillis()
            var lastUpdate = startTime

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalBytesReceived += bytesRead
                
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastUpdate >= 500) {
                    val timeElapsedSec = (currentTime - startTime) / 1000.0
                    val speed = if (timeElapsedSec > 0) (totalBytesReceived / (1024.0 * 1024.0)) / timeElapsedSec else 0.0
                    val progress = (totalBytesReceived.toFloat() / fileSize.toFloat())
                    
                    val remainingBytes = fileSize - totalBytesReceived
                    val remainingTime = if (speed > 0) (remainingBytes / (1024.0 * 1024.0) / speed).roundToLong() else 0L
                    
                    _transferState.value = TransferState.Progress(
                        progress, totalBytesReceived, fileSize, speed, remainingTime
                    )
                    lastUpdate = currentTime
                }
            }

            outputStream.flush()
            outputStream.close()
            socket.close()
            serverSocket.close()
            _transferState.value = TransferState.Success(fileName)
        } catch (e: Exception) {
            serverSocket?.close()
            _transferState.value = TransferState.Error(e.message ?: "Unknown error occurred")
        }
    }
}
