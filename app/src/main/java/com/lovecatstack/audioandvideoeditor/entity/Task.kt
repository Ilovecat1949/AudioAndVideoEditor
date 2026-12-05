package com.lovecatstack.audioandvideoeditor.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Task(
    @PrimaryKey
    var task_id:Long,
    var type:Int,
    var status:Int,
    var file_name: String="",
    var path:String="",
    var log_path:String="",
    var uri:String="",
    var date:String
)
