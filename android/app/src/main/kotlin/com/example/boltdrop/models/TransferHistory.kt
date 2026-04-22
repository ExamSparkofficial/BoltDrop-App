package com.example.boltdrop.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "transfer_history")
class TransferHistory : Serializable {
    @PrimaryKey(autoGenerate = true) 
    var id: Int = 0
    var fileName: String = ""
    var fileSize: Long = 0
    var type: String = ""
    var timestamp: Long = 0
    var status: String = ""
}
