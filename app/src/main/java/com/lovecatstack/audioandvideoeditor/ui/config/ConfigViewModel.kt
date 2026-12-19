package com.lovecatstack.audioandvideoeditor.ui.config

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lovecatstack.audioandvideoeditor.R
import com.lovecatstack.audioandvideoeditor.application.AppApplication
import com.lovecatstack.audioandvideoeditor.utils.ConfigsUtils
import kotlinx.coroutines.launch
import java.io.File

class ConfigViewModel: ViewModel()  {
    val sizeForVideoEncodingTaskText= mutableStateOf("")
    val editSizeForVideoEncodingTaskFlag= mutableStateOf(false)
    val checkSizeForVideoEncodingTaskFlag= mutableStateOf(0)
    val sizeForAudioEncodingTaskText= mutableStateOf("")
    val editSizeForAudioEncodingTaskFlag= mutableStateOf(false)
    val checkSizeForAudioEncodingTaskFlag= mutableStateOf(0)
    val sizeForMaxTasksNumText= mutableStateOf("")
    val editSizeForMaxTasksNumFlag= mutableStateOf(false)
    val checkSizeForMaxTasksNumFlag= mutableStateOf(0)
    val LanguageText= mutableStateOf("")
    val editLanguageFlag= mutableStateOf(false)
    val checkLanguageFlag= mutableStateOf(0)

    val showPathDialog= mutableStateOf(false)
    private val _downloadPath = mutableStateOf("")
    val downloadPath: State<String> = _downloadPath

    fun initConfig(context: Context){
        when(ConfigsUtils.sizeForVideoEncodingTask){
            ConfigsUtils.AV_10MB->{sizeForVideoEncodingTaskText.value="10MB"
                checkSizeForVideoEncodingTaskFlag.value=0
            }
            ConfigsUtils.AV_50MB->{sizeForVideoEncodingTaskText.value="50MB"
                checkSizeForVideoEncodingTaskFlag.value=1
            }
            ConfigsUtils.AV_100MB->{sizeForVideoEncodingTaskText.value="100MB"
                checkSizeForVideoEncodingTaskFlag.value=2
            }
            ConfigsUtils.AV_500MB->{sizeForVideoEncodingTaskText.value="500MB"
                checkSizeForVideoEncodingTaskFlag.value=3
            }
            ConfigsUtils.AV_1GB->{sizeForVideoEncodingTaskText.value="1GB"
                checkSizeForVideoEncodingTaskFlag.value=4
            }
            ConfigsUtils.AV_2GB->{sizeForVideoEncodingTaskText.value="2GB"
                checkSizeForVideoEncodingTaskFlag.value=5
            }
            ConfigsUtils.AV_3GB->{sizeForVideoEncodingTaskText.value="3GB"
                checkSizeForVideoEncodingTaskFlag.value=6
            }
        }
        when(ConfigsUtils.sizeForAudioEncodingTask){
            ConfigsUtils.AV_10MB->{sizeForAudioEncodingTaskText.value="10MB"
                checkSizeForAudioEncodingTaskFlag.value=0
            }
            ConfigsUtils.AV_50MB->{sizeForAudioEncodingTaskText.value="50MB"
                checkSizeForAudioEncodingTaskFlag.value=1
            }
            ConfigsUtils.AV_100MB->{sizeForAudioEncodingTaskText.value="100MB"
                checkSizeForAudioEncodingTaskFlag.value=2
            }
            ConfigsUtils.AV_500MB->{sizeForAudioEncodingTaskText.value="500MB"
                checkSizeForAudioEncodingTaskFlag.value=3
            }
            ConfigsUtils.AV_1GB->{sizeForAudioEncodingTaskText.value="1GB"
                checkSizeForAudioEncodingTaskFlag.value=4
            }
            ConfigsUtils.AV_2GB->{sizeForAudioEncodingTaskText.value="2GB"
                checkSizeForAudioEncodingTaskFlag.value=5
            }
            ConfigsUtils.AV_3GB->{sizeForAudioEncodingTaskText.value="3GB"
                checkSizeForAudioEncodingTaskFlag.value=6
            }
        }
        sizeForMaxTasksNumText.value= ConfigsUtils.MAX_TASKS_NUM.toString()
        checkSizeForMaxTasksNumFlag.value= ConfigsUtils.MAX_TASKS_NUM-2
        when(ConfigsUtils.language){
            ConfigsUtils.English->{
                LanguageText.value=context.resources.getString(R.string.english)
                checkLanguageFlag.value=1
            }
            else->{
                LanguageText.value=context.resources.getString(R.string.simplified_chinese)
                checkLanguageFlag.value=0
            }
        }
        _downloadPath.value= ConfigsUtils.target_dir
    }

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage
    fun clearErrorMessage() {
        _errorMessage.value = null
    }
    fun updateDownloadPath(newPath: String,context: Context) {
        viewModelScope.launch {
            try {
                val file = File(newPath)
                if (!file.exists() && !file.mkdirs()) {
                    throw Exception("Failed to create directory.")
                }
                _downloadPath.value = newPath

                ConfigsUtils.setTargetDir(newPath,context)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            }
        }
    }
    fun setSizeForVideoEncodingTask(context: Context){
        var size=0L
        when(checkSizeForVideoEncodingTaskFlag.value){
            0->{size= ConfigsUtils.AV_10MB
                sizeForVideoEncodingTaskText.value="10MB"
            }
            1->{size= ConfigsUtils.AV_50MB
                sizeForVideoEncodingTaskText.value="50MB"
            }
            2->{size= ConfigsUtils.AV_100MB
                sizeForVideoEncodingTaskText.value="100MB"
            }
            3->{size= ConfigsUtils.AV_500MB
                sizeForVideoEncodingTaskText.value="500MB"
            }
            4->{size= ConfigsUtils.AV_1GB
                sizeForVideoEncodingTaskText.value="1GB"
            }
            5->{size= ConfigsUtils.AV_2GB
                sizeForVideoEncodingTaskText.value="2GB"
            }
            6->{size= ConfigsUtils.AV_3GB
                sizeForVideoEncodingTaskText.value="3GB"
            }
        }
        ConfigsUtils.setSizeForVideoEncodingTask(size,context)
    }
    fun setSizeForAudioEncodingTask(context: Context){
        var size=0L
        when(checkSizeForAudioEncodingTaskFlag.value){
            0->{size= ConfigsUtils.AV_10MB
                sizeForAudioEncodingTaskText.value="10MB"
            }
            1->{size= ConfigsUtils.AV_50MB
                sizeForAudioEncodingTaskText.value="50MB"
            }
            2->{size= ConfigsUtils.AV_100MB
                sizeForAudioEncodingTaskText.value="100MB"
            }
            3->{size= ConfigsUtils.AV_500MB
                sizeForAudioEncodingTaskText.value="500MB"
            }
            4->{size= ConfigsUtils.AV_1GB
                sizeForAudioEncodingTaskText.value="1GB"
            }
            5->{size= ConfigsUtils.AV_2GB
                sizeForAudioEncodingTaskText.value="2GB"
            }
            6->{size= ConfigsUtils.AV_3GB
                sizeForAudioEncodingTaskText.value="3GB"
            }
        }
        ConfigsUtils.setSizeForAudioEncodingTask(size,context)
    }
    fun setMaxTasksNum(context: Context){
        sizeForMaxTasksNumText.value=(checkSizeForMaxTasksNumFlag.value+2).toString()
        ConfigsUtils.setMaxTasksNum(checkSizeForMaxTasksNumFlag.value+2,context)
    }
    fun setLanguage(context: Context){
        when(checkLanguageFlag.value){
            1->{
                ConfigsUtils.setLanguage(ConfigsUtils.English,context)
                LanguageText.value=context.resources.getString(R.string.english)
            }
            else->{
                ConfigsUtils.setLanguage(ConfigsUtils.Simplified_Chinese,context)
                LanguageText.value=context.resources.getString(R.string.simplified_chinese)
            }
        }
//        activity.setCurrLanguageMode()
    }
    var showClearFFmpegLogFilesDialogFlag = mutableStateOf(false)
    var showUpdateDialogFlag = mutableStateOf(false)

    // libx264编码设置弹窗开关
    val showLibx264SettingDialog = mutableStateOf(false)

    val allX264PresetList = listOf(
        Pair("ultrafast", R.string.preset_ultrafast),
        Pair("superfast", R.string.preset_superfast),
        Pair("veryfast", R.string.preset_veryfast),
        Pair("faster", R.string.preset_faster),
        Pair("fast", R.string.preset_fast),
        Pair("medium", R.string.preset_medium),
        Pair("slow", R.string.preset_slow),
        Pair("slower", R.string.preset_slower),
        Pair("veryslow", R.string.preset_veryslow),
        Pair("placebo", R.string.preset_placebo),
    )

    // 默认值
    val MIN_CRF = 0
    val MAX_CRF = 51

    val DEFAULT_X264_PRESET = "ultrafast"
    val DEFAULT_X264_CRF = 23

    // 持久化存储的配置
    val selectedX264Preset = mutableStateOf(ConfigsUtils.libx264_preset)
    val selectedX264Crf = mutableStateOf(ConfigsUtils.libx264_crf)


}