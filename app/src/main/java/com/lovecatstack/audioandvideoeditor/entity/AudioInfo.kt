package com.lovecatstack.audioandvideoeditor.entity

import android.net.Uri

data class AudioInfo(
    val id:Long,
    val uri: Uri,
    val path:String,
    val name: String,
    val duration: Long,
    val size: Long
)
