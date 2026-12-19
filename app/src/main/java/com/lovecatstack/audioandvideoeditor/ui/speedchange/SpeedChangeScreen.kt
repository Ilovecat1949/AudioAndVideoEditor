package com.lovecatstack.audioandvideoeditor.ui.speedchange

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults

import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.lovecatstack.audioandvideoeditor.R
import com.lovecatstack.audioandvideoeditor.application.AppApplication
import com.lovecatstack.audioandvideoeditor.entity.TaskInfo
import com.lovecatstack.audioandvideoeditor.utils.ConfigsUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private val TAG="SpeedChangeScreen"
@Composable
fun SpeedChangeScreen(
    file: File,
    nextDestination:()->Unit,
    viewModel: SpeedChangeViewModel = viewModel()
){
    SpeedChangeScreen2(file, nextDestination, viewModel)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedChangeScreen2(
    file: File,
    nextDestination:()->Unit,
    viewModel: SpeedChangeViewModel
){
    val context = LocalContext.current
    var duration by remember { mutableStateOf(0f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var playerView: PlayerView? = null
    var videoReady by remember { mutableStateOf(false) } // Track video readiness
    // *** IMPORTANT: Replace with your actual video URI or a test URI ***
    val sampleVideoUri = Uri.parse(file.path) // Example:  Uri.parse("android.resource://" + context.packageName + "/" + R.raw.your_video)
    if (viewModel.currentVideoUri == null) {
        viewModel.setVideoUri(sampleVideoUri)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                viewModel.initializeSource(context)

            } else if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.releasePlayer()
                videoReady = false // Reset when player is released
                viewModel.initialize_source_flag=false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            viewModel.releasePlayer()
            videoReady = false // Reset on dispose
            playerView = null //Important
        }
    }
    LaunchedEffect(viewModel.getExoPlayer()) {
        viewModel.getExoPlayer()?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    videoReady = true
                    duration = viewModel.getDuration().toFloat()
                }
            }
        })
    }
    if (viewModel.initialize_source_flag){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if(viewModel.currentVideoUri != null && videoReady){
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                factory = { ctx ->
                    playerView = PlayerView(ctx).apply {
                        player = viewModel.getExoPlayer()
                        useController = true // Important: Enable the default controls
                    }
                    playerView!!
                }
            )
            }
            else{
               Column(
                   modifier = Modifier
                       .fillMaxWidth()
                       .height(200.dp),
               ) {
                   Text("...")
               }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // 🌟 新增：硬件加速开关选项
            // 2. 右侧紧凑型硬件加速 Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = viewModel.hardwareAccelerationSupported) { viewModel.isHardwareAcceleration = !viewModel.isHardwareAcceleration }
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.enable_hardware_acceleration),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (viewModel.hardwareAccelerationSupported) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)  // 视觉变灰
                    }
                )
                Checkbox(
                    checked = viewModel.isHardwareAcceleration,
                    onCheckedChange =if(viewModel.hardwareAccelerationSupported) {{ viewModel.isHardwareAcceleration = it }} else { null},
                    enabled = viewModel.hardwareAccelerationSupported,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
            var sliderPosition by remember { mutableFloatStateOf(1.5f) }
            viewModel.speed_rate=sliderPosition
            Text(text = sliderPosition.toString())
            Slider(
                    value = sliderPosition,
                    onValueChange = {
                        sliderPosition = String.format("%.1f",it).toFloat()
                        viewModel.speed_rate=sliderPosition
                    },
                thumb = {
                    SliderDefaults.Thumb(
                        interactionSource = remember { MutableInteractionSource() },
                        thumbSize = DpSize(24.dp, 24.dp),
                        // 💡 修复方案 A：不写参数名，直接把主题色塞给第一个参数 (thumbColor)
                        colors = SliderDefaults.colors(MaterialTheme.colorScheme.primary)
                    )
                },
                // 💥 核心：覆盖默认轨道，强制关闭镂空缝隙！
                track = { sliderState ->
                    SliderDefaults.Track(
                        colors = SliderDefaults.colors().copy(
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                        ),
                        sliderState = sliderState,
                        thumbTrackGapSize = 0.dp // 👈 就是这个罪魁祸首！把它设为 0.dp，缝隙瞬间闭合。
                    )
                },
                   modifier = Modifier.fillMaxWidth(),
                   valueRange = 0.5f..10.0f,
//                   steps = ((10f-0.5f)/0.1f).toInt(),
            )
            Spacer(modifier = Modifier.height(40.dp))
            Column (
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.changeTargetFormatFlag.value = true
                    }
            ){
                Divider(color = Color.LightGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(15.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text= stringResource(id = R.string.target_format)
                        , fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                    {
                        Text(viewModel.targetFormatText.value)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
                Spacer(modifier = Modifier.height(15.dp))
                Divider(color = Color.LightGray, thickness = 1.dp)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = {
                viewModel.editFileNameFlag.value=true
            },
                modifier = Modifier.fillMaxWidth()
                )
            {
                Text(stringResource(id = R.string.export))
            }
        }
        editFileName(file, nextDestination, viewModel)
        selectTargetFormat(viewModel)
    }
    else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
//                CircularProgressIndicator(
//                    modifier = Modifier.width(64.dp),
//                    color = MaterialTheme.colorScheme.secondary,
//                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
//                )
            Text(context.getString(R.string.wait), textAlign = TextAlign.Center) // More informative message
        }
    }
}

private fun startSpeedChange(
    context: Context,
    file: File,
    nextDestination:()->Unit,
    viewModel: SpeedChangeViewModel
){
    val target_path="${ConfigsUtils.target_dir}/${viewModel.target_name}.${viewModel.targetFormatText.value.lowercase()}"
    //val cmd_str="ffmpeg -i ${file.path}  -vf \"setpts=PTS/${viewModel.speed_rate}\" -af atempo=${viewModel.speed_rate} ${target_path}"
    var cmd_str=""
    val vcodes_str=if(viewModel.isHardwareAcceleration && viewModel.hardwareAccelerationSupported){
        "h264_mediacodec"
    }
    else{
        "libx264 -preset ${ConfigsUtils.libx264_preset} -crf ${ConfigsUtils.libx264_crf}"
    }
    if(viewModel.info.video_bit_rate!=-1L && viewModel.info.audio_bit_rate!=-1L){
        cmd_str="ffmpeg -i input_file -vcodec ${vcodes_str} -filter_complex [0:v]setpts=PTS/${viewModel.speed_rate}[v];[0:a]${viewModel.buildAudioAtempoFilter(viewModel.speed_rate)}[a] -map [v] -map [a] output_file"
    }
    else if(viewModel.info.video_bit_rate!=-1L){
        cmd_str="ffmpeg -i input_file -vcodec ${vcodes_str} -filter_complex [0:v]setpts=PTS/${viewModel.speed_rate}[v] -map [v] output_file"
    }
    else if(viewModel.info.audio_bit_rate!=-1L){
        cmd_str="ffmpeg -i input_file -filter_complex [0:a]${viewModel.buildAudioAtempoFilter(viewModel.speed_rate)}[a] -map [a] output_file"
    }

//    Log.d(TAG,"cmd_str:${cmd_str}")
    val command_arg_list=cmd_str.trim().split("[\\s\\n]+".toRegex())
        .map {
            when(it){
                "input_file"->file.path
                "output_file"->target_path
                else -> it
            }
        }
    val int_arr=ArrayList<Int>()
    int_arr.add(3)
    int_arr.add(command_arg_list.size)
    val long_arr=ArrayList<Long>()
    long_arr.add((viewModel.getDuration()/viewModel.speed_rate).toLong())
    val str_arr=ArrayList<String>()
    str_arr.add(target_path)
    val date= Date(System.currentTimeMillis())
    val formatter= SimpleDateFormat("yyyyMMddHHmmss", context.resources.configuration.locales[0])
    val task_log_path= context.filesDir.absolutePath+"/ffmpeg"+formatter.format(date)+".log"
    str_arr.add(task_log_path)
    str_arr.addAll(command_arg_list)
    val float_arr=ArrayList<Float>()
    val info= TaskInfo(
        int_arr,
        long_arr,
        str_arr,
        float_arr
    )
    AppApplication.INSTANCE.taskRepository.startNewTask(info)
    viewModel.setVideoUri(null)
    nextDestination()
}

@Composable
private fun editFileName(
    file: File,
    nextDestination:()->Unit,
    viewModel: SpeedChangeViewModel
){
    val context=LocalContext.current
    if(viewModel.editFileNameFlag.value){
        val currentTime = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        var text by remember { mutableStateOf(currentTime) }
        AlertDialog(
            onDismissRequest = {  viewModel.editFileNameFlag.value = false },
            title = { Text(stringResource(id = R.string.file_name)) },
            text = {
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                    },
                    label = { Text(stringResource(id = R.string.file_name)) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.target_name=text
                    startSpeedChange(context, file, nextDestination, viewModel)
                    viewModel.editFileNameFlag.value = false
                }) {
                    Text(stringResource(id = R.string.ok))
                }
            },
            dismissButton = {
                Button(onClick = { viewModel.editFileNameFlag.value = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}


@Composable
private fun selectTargetFormat(
    viewModel: SpeedChangeViewModel
){
    var select_target_format_text  by remember {
        mutableStateOf(viewModel.targetFormatText.value)
    }
    if(viewModel.changeTargetFormatFlag.value){
        AlertDialog(
            onDismissRequest = { viewModel.changeTargetFormatFlag.value = false },
            title = { Text(stringResource(id = R.string.target_format) )},
            text = {
                //viewModel.targetFormatText.value=viewModel.targetFormatOptions[0]
                Column(modifier=Modifier.selectableGroup()) {
                    viewModel.targetFormatOptions.forEach {
                            text ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .selectable(
                                    selected = (text == select_target_format_text),
                                    onClick = {
                                        select_target_format_text = text
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (text == select_target_format_text),
                                onClick = null // null recommended for accessibility with screen readers
                            )
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }

                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.targetFormatText.value = select_target_format_text
                    viewModel.checkTargetFormatFlag.value =
                        viewModel.targetFormatOptions.indexOf(select_target_format_text)
                    viewModel.changeTargetFormatFlag.value = false
                }) {
                    Text(stringResource(id = R.string.ok))
                }
            },
            dismissButton = {
                Button(onClick = { viewModel.changeTargetFormatFlag.value  = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}