package com.lovecatstack.audioandvideoeditor.recorder.engine

import android.media.projection.MediaProjection
import android.os.ParcelFileDescriptor
import com.lovecatstack.audioandvideoeditor.model.RecordingConfig

interface IRecorderEngine {
    fun start(config: RecordingConfig, projection: MediaProjection, pfd: ParcelFileDescriptor)
    fun pause()
    fun resume()
    fun stop()
    fun release()
}