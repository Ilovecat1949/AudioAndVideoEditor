package com.lovecatstack.audioandvideoeditor.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.os.Build
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.lovecatstack.audioandvideoeditor.model.AudioSourceOption
import com.lovecatstack.audioandvideoeditor.model.RecordingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    @SerialName("name") val name: String,
    @SerialName("body") val body: String,
    @SerialName("html_url") val htmlUrl: String,
    val assets: List<GitHubAsset>
)

@Serializable
data class GitHubAsset(
    val name: String,
    val size: Long,
    @SerialName("browser_download_url") val browserDownloadUrl: String
)

// 🌟 1. 定义 FFmpeg 参数模板数据结构
@Serializable
data class FFmpegTemplate(
    val id: String,           // 唯一标识（UUID 或时间戳）
    val name: String,         // 模板名称
    val context: String,      // FFmpeg 参数内容
    val isBuiltIn: Boolean,   // 是否为系统内置（true: 只读兜底, false: 用户自定义）
    val createdAt: Long       // 创建时间戳（用于自定义模板按时间倒序置顶）
)

object ConfigsUtils {

    var target_dir= Environment.getExternalStorageDirectory().path + "/Download"
        private set
    var AV_10MB=10*1024*1024L
        private set
    var AV_50MB=50*1024*1024L
        private set
    var AV_100MB=100*1024*1024L
        private set
    var AV_500MB=500*1024*1024L
        private set
    var AV_1GB=1024*1024*1024L
        private set
    var AV_2GB=2*1024*1024*1024L
        private set
    var AV_3GB=3*1024*1024*1024L
        private set
    var sizeForVideoEncodingTask=AV_50MB
        private set
    var sizeForAudioEncodingTask=AV_50MB
        private set
    var MAX_TASKS_NUM=1
        private set
    val English="english"
    val Simplified_Chinese="simplified_chinese"
    var language=Simplified_Chinese
        private set
    var show_crash_message_flag=false
    private set
    var show_on_screen_ad_again_flag=true
        private set
    var files_sort_flag=0
    private set
    var libx264_preset="ultrafast"
    private set
    var libx264_crf=23
        private set
//    var notificationsRemind=true
//        private set
//    var externalStoragePermissionRemind=true
//        private set
    var recordAudioType=0
    private set
    fun InitConfig(context: Context){
        val editor = context.getSharedPreferences("data", Context.MODE_PRIVATE).edit()
        val prefs = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        var target_dir_name=prefs.getString("target_dir","")!!
        if(target_dir_name.length==0){
            target_dir_name=target_dir
            editor.putString("target_dir",target_dir)
        }
        else{
            target_dir= target_dir_name
        }
        var size=prefs.getLong("sizeForVideoEncodingTask",-1)
        if(size<0){
            size=AV_50MB
            editor.putLong("sizeForVideoEncodingTask",size)
        }
        sizeForVideoEncodingTask=size
        size=prefs.getLong("sizeForAudioEncodingTask",-1)
        if(size<0){
            size=AV_50MB
            editor.putLong("sizeForAudioEncodingTask",size)
        }
        sizeForAudioEncodingTask=size
        MAX_TASKS_NUM=prefs.getInt("MAX_TASKS_NUM",-1)
        if(MAX_TASKS_NUM<0){
            MAX_TASKS_NUM=1
            editor.putInt("MAX_TASKS_NUM",MAX_TASKS_NUM)
        }
        language=prefs.getString("language","")!!
        if(language.length==0){
            language=Simplified_Chinese
            editor.putString("language",language)
        }
        show_crash_message_flag=prefs.getBoolean("show_crash_message_flag",false)
        show_on_screen_ad_again_flag=prefs.getBoolean("show_on_screen_ad_again_flag",true)
        files_sort_flag=prefs.getInt("files_sort_flag",1)
        libx264_preset = prefs.getString("libx264_preset","ultrafast")!!
        libx264_crf=prefs.getInt("libx264_crf",23)
//        notificationsRemind=prefs.getBoolean("notificationsRemind",true)
//        externalStoragePermissionRemind=prefs.getBoolean("externalStoragePermissionRemind",true)
        var type= prefs.getInt("recordAudioType",-1)
        if(type==-1){
            type=0
            editor.putInt("recordAudioType",type)
        }
        recordAudioType=type
        editor.apply()
    }
    fun setSizeForVideoEncodingTask(size:Long,context: Context){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            sizeForVideoEncodingTask = size
            putLong("sizeForVideoEncodingTask", size)
        }
    }
    fun setSizeForAudioEncodingTask(size:Long,context: Context){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            sizeForAudioEncodingTask = size
            putLong("sizeForAudioEncodingTask", size)
        }
    }
    fun setMaxTasksNum(size:Int,context: Context){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            MAX_TASKS_NUM = size
            putInt("MAX_TASKS_NUM", MAX_TASKS_NUM)
        }
    }
    fun setLanguage(new_language:String,context: Context){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            language = new_language
            putString("language", new_language)
        }
    }
    fun setTargetDir(new_target_dir_name:String,context: Context){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            target_dir = new_target_dir_name
            putString("target_dir", target_dir)
        }
    }
    private fun getLocaleLanguage():Locale{
        return when(language){
            English-> Locale.ENGLISH
            Simplified_Chinese->Locale.SIMPLIFIED_CHINESE
            else -> Locale.SIMPLIFIED_CHINESE
        }
    }
    fun setCurrLanguageMode(context: Context?):Context?{
        if(context!=null){
            val local = getLocaleLanguage()
            val res = context.applicationContext.resources
            val conf = res.configuration
            conf.setLocale(local)
            return context.createConfigurationContext(conf)
        }
        return context
    }
    fun setCrashMessageFlag(context: Context,flag:Boolean){
        val editor = context.getSharedPreferences("data", Context.MODE_PRIVATE).edit()
        editor.putBoolean("show_crash_message_flag",flag)
        editor.apply()
        show_crash_message_flag=flag
    }
    fun setShowOnScreenAdAgainFlag(context: Context,flag:Boolean){
        val editor = context.getSharedPreferences("data", Context.MODE_PRIVATE).edit()
        editor.putBoolean("show_on_screen_ad_again_flag",flag)
        editor.apply()
        show_on_screen_ad_again_flag=flag
    }
    fun setFilesSortFlag(context: Context,flag:Int){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            putInt("files_sort_flag", flag)
        }
        files_sort_flag=flag
    }
    fun setRecordAudioType(context: Context,type:Int){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            putInt("recordAudioType", type)
        }
        recordAudioType=type
    }

    fun saveRecordConfig(context: Context, config: RecordingConfig) {
        val prefs = context.getSharedPreferences("record_config_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt("video_width", config.videoWidth)
            putInt("video_height", config.videoHeight)
            putInt("video_bitrate", config.videoBitrate)
            putInt("frame_rate", config.frameRate)
            putInt("dpi", config.dpi)
            putString("audio_option", config.audioOption.name)
            putInt("sample_rate", config.sampleRate)
            putInt("audio_bitrate", config.audioBitrate)
            apply()
        }
    }
    fun setLibx264Preset(context: Context,preset: String){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            putString("libx264_preset", preset)
        }
        libx264_preset=preset
    }
    fun setLibx264Crf(context: Context,crf: Int){
        context.getSharedPreferences("data", Context.MODE_PRIVATE).edit {
            putInt("libx264_crf", crf)
        }
        libx264_crf=crf
    }

    fun loadRecordConfig(context: Context): RecordingConfig {
        val prefs = context.getSharedPreferences("record_config_prefs", Context.MODE_PRIVATE)
        val audioOptionName = prefs.getString("audio_option", AudioSourceOption.INTERNAL .name)
        val audioOption = runCatching { AudioSourceOption.valueOf(audioOptionName!!) }
            .getOrDefault(AudioSourceOption.INTERNAL )

        return RecordingConfig(
            videoWidth = prefs.getInt("video_width", 0),
            videoHeight = prefs.getInt("video_height", 0),
            videoBitrate = prefs.getInt("video_bitrate", 5 * 1024 * 1024),
            frameRate = prefs.getInt("frame_rate", 30),
            dpi = prefs.getInt("dpi", 320),
            audioOption = audioOption,
            sampleRate = prefs.getInt("sample_rate", 44100),
            audioBitrate = prefs.getInt("audio_bitrate", 128 * 1024)
        )
    }


    /**
     * 安全地重启应用并应用语言设置
     * @param activity 必须传入当前前台的 Activity 实例
     */
    fun restartAppWithNewLanguage(activity: Activity) {
        // 1. 停止你的后台服务（这里可以通过传进来的 activity 或全局 INSTANCE 停止）
        // var intent = Intent(activity, TasksService::class.java)
        // activity.stopService(intent)

        // 2. 构建重启主界面的 Intent（必须明确指定目标 Activity 的 Class，不能用 Context::class.java）
        // 假设你的主界面叫 MainActivity
        val restartIntent = activity.packageManager.getLaunchIntentForPackage(activity.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        if (restartIntent != null) {
            activity.startActivity(restartIntent)
            // 3. 干净利落地销毁当前界面
            activity.finish()
        }
    }



//    fun setPermissionRemind(context: Context,remindFlag:Boolean,permission:Int){
//        val editor = context.getSharedPreferences("data", Context.MODE_PRIVATE).edit()
//        when(permission){
//          0->  {
//              editor.putBoolean("externalStoragePermissionRemind",remindFlag)
//              externalStoragePermissionRemind=remindFlag
//          }
//          1->  {
//              editor.putBoolean("notificationsRemind",remindFlag)
//              notificationsRemind=remindFlag
//          }
//        }
//        editor.apply()
//    }
// 创建一个 Json 实例
private val json = Json { ignoreUnknownKeys = true }

var gitHubRelease by mutableStateOf<GitHubRelease?>(null)

    /**
     * 比较版本号，格式为 "vX.Y.Z"
     * @return 如果最新版本号大于当前版本号，返回 true
     */
fun isNewVersionAvailable(current: String, latest: String): Boolean {
        val currentParts = current.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val latestParts = latest.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }

        for (i in 0 until maxOf(currentParts.size, latestParts.size)) {
            val currentPart = currentParts.getOrElse(i) { 0 }
            val latestPart = latestParts.getOrElse(i) { 0 }
            if (latestPart > currentPart) {
                return true
            }
            if (latestPart < currentPart) {
                return false
            }
        }
        return false // 版本号相同
    }
suspend fun getLatestGitHubRelease(owner: String, repo: String): GitHubRelease? = withContext(
        Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        var reader: BufferedReader? = null

        try {
            val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val stream = connection.inputStream
                reader = BufferedReader(InputStreamReader(stream))
                val response = reader.readText()
                // 使用 kotlinx.serialization 来解析 JSON 字符串
                json.decodeFromString<GitHubRelease>(response)
            } else {
                null
            }
        } catch (e: Exception) {
            // 如果解析失败，可能是网络问题或 JSON 格式不匹配
            if (e is SerializationException) {
                // 记录序列化错误
            }
            e.printStackTrace()
            null
        } finally {
            reader?.close()
            connection?.disconnect()
        }
    }


    // 🌟 2. 保存用户自定义模板到独立 SharedPreferences
    fun saveCustomTemplates(context: Context, templates: List<FFmpegTemplate>) {
        val prefs = context.getSharedPreferences("ffmpeg_template_prefs", Context.MODE_PRIVATE)
        // 过滤出仅属于用户自定义的模板进行持久化
        val customList = templates.filter { !it.isBuiltIn }
        // 显式指定类型参数 <List<FFmpegTemplate>>
        val jsonStr = json.encodeToString<List<FFmpegTemplate>>(customList)
        prefs.edit().putString("custom_templates", jsonStr).apply()
    }

    // 🌟 3. 加载用户自定义模板
    fun loadCustomTemplates(context: Context): List<FFmpegTemplate> {
        val prefs = context.getSharedPreferences("ffmpeg_template_prefs", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("custom_templates", null) ?: return emptyList()
        return try {
            // 显式指定类型参数 <List<FFmpegTemplate>>
            json.decodeFromString<List<FFmpegTemplate>>(jsonStr)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }


    data class ProbeResult(
        val available: Boolean,          // 系统里有这个 codec
        val hardwareAccelerated: Boolean,// 且是真硬件
        val codecName: String? = null,
    ) {
        /** 真正可用于硬编/硬解的判据 */
        val usable: Boolean get() = available && hardwareAccelerated
    }

    // ---------------- 编码器 ----------------
    fun probeEncoder(
        mime: String,
        width: Int,
        height: Int,
        frameRate: Int = 30,
        bitRate: Int = 2_000_000,
    ): ProbeResult {
        val format = MediaFormat.createVideoFormat(mime, width, height).apply {
            // 带上这两个，避免部分设备因 format 信息不足而返回 null
            setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
        }
        return probeInternal(format, wantEncoder = true)
    }

    // ---------------- 解码器 ----------------
    fun probeDecoder(
        mime: String,
        width: Int,
        height: Int,
        frameRate: Int = 30,
    ): ProbeResult {
        val format = MediaFormat.createVideoFormat(mime, width, height).apply {
            setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
        }
        return probeInternal(format, wantEncoder = false)
    }

    private fun probeInternal(format: MediaFormat, wantEncoder: Boolean): ProbeResult {
        return runCatching {
            val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            val name = if (wantEncoder) list.findEncoderForFormat(format)
            else list.findDecoderForFormat(format)
            if (name == null) return ProbeResult(false, false)

            val info = list.codecInfos.firstOrNull { it.name == name }
                ?: return ProbeResult(true, false, name)

            ProbeResult(
                available = true,
                hardwareAccelerated = isHardwareAccelerated(info),
                codecName = name,
            )
        }.getOrDefault(ProbeResult(false, false))
    }

    private fun isHardwareAccelerated(info: MediaCodecInfo): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info.isHardwareAccelerated
        } else {
            val n = info.name.lowercase()
            !(n.startsWith("omx.google.") ||
                    n.startsWith("c2.android.") ||
                    n.contains(".sw.") ||
                    n.contains("software") ||
                    n.contains("goldfish"))   // 模拟器兜底
        }
    }

    private const val MIME_AVC = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val MIME_HEVC = MediaFormat.MIMETYPE_VIDEO_HEVC

    /** 硬编 H.264：结果缓存，进程内只探一次 */
    val h264Encoder: ProbeResult by lazy {
        probeEncoder(MIME_AVC, 1280, 720, 30, 2_000_000)
    }

    val hevcEncoder: ProbeResult by lazy {
        probeEncoder(MIME_HEVC, 1280, 720, 30, 2_000_000)
    }

    val h264Decoder: ProbeResult by lazy {
        probeDecoder(MIME_AVC, 1280, 720)
    }

    val hevcDecoder: ProbeResult by lazy {
        probeDecoder(MIME_HEVC, 1280, 720)
    }
}