package com.lovecatstack.audioandvideoeditor.ui.config


import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lovecatstack.audioandvideoeditor.R
import com.lovecatstack.audioandvideoeditor.lifecycle.rememberLifecycle
import com.lovecatstack.audioandvideoeditor.navigation.Destination
import com.lovecatstack.audioandvideoeditor.utils.ConfigsUtils
import com.lovecatstack.audioandvideoeditor.utils.FilesUtils

@Composable
fun ConfigScreen(
    nextDestination: (route: String) -> Unit,
    configViewModel: ConfigViewModel= viewModel()
){
    val life= rememberLifecycle()
    val context=LocalContext.current
    life.onLifeCreate {
        configViewModel.initConfig(context)
    }
    ConfigScreen2(nextDestination, configViewModel)
}


@Composable
private fun showEditLanguageScreen(
    configViewModel: ConfigViewModel
){
    val context=LocalContext.current
    if(configViewModel.editLanguageFlag.value) {
        AlertDialog(
            onDismissRequest = { configViewModel.editLanguageFlag.value = false },
            title = {
                Text(text = LocalContext.current.getString(R.string.switch_language))
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement= Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
//                    Text(text= LocalContext.current.getString(R.string.tips_for_switching_languages),
//                    fontSize = 15.sp
//                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()){
                        Text(text = LocalContext.current.getString(R.string.simplified_chinese))
                        Checkbox(
                            checked =(configViewModel.checkLanguageFlag.value==0),
                            onCheckedChange = {
                                if(it){
                                    configViewModel.checkLanguageFlag.value=0
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()){
                        Text(text = LocalContext.current.getString(R.string.english))
                        Checkbox(
                            checked =(configViewModel.checkLanguageFlag.value==1),
                            onCheckedChange = {
                                if(it){
                                    configViewModel.checkLanguageFlag.value=1
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        configViewModel.setLanguage(context)
                        configViewModel.editLanguageFlag.value = false
                        // 寻找当前的 Activity 并安全重启
                        val currentActivity = context as? Activity
                        currentActivity?.let {
                            ConfigsUtils.restartAppWithNewLanguage(it)
                        }
                    }
                ) {
                    Text(LocalContext.current.getString(R.string.ok))
                }

            },
            dismissButton = {
                TextButton(
                    onClick = {
                        configViewModel.editLanguageFlag.value = false
                    }
                ) {
                    Text(LocalContext.current.getString(R.string.cancel))
                }
            }
        )
    }
}


@Composable
private fun ConfigScreen2(
    nextDestination: (route: String) -> Unit,
    configViewModel: ConfigViewModel
){
    val scrollState = rememberScrollState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement= Arrangement.Center,
        modifier = Modifier
            .verticalScroll(scrollState) // 关键的滚动修饰符
            .fillMaxWidth()
    ) {
        val currentVersion = LocalContext.current .packageManager.getPackageInfo(LocalContext.current.packageName, 0).versionName
        Column (
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Icon(
                painter = painterResource(id = R.drawable.movie_edit_24px)
                , contentDescription = null
                , modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                currentVersion!!
                , fontWeight = FontWeight.Bold
            )           
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    configViewModel.showUpdateDialogFlag.value = true
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(LocalContext.current.getString(R.string.check_for_updates)
                    , fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    configViewModel.editLanguageFlag.value = true
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(LocalContext.current.getString(R.string.switch_language)
                       , fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                {
                    Text(configViewModel.LanguageText.value)
                    Spacer(modifier = Modifier.width(10.dp))
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Libx264SettingDialog(configViewModel)
        //==== 设置页新增条目：libx264编码设置 ====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    configViewModel.showLibx264SettingDialog.value = true
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    stringResource(id = R.string.encode_settings),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }

        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    configViewModel.showPathDialog.value = true
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(LocalContext.current.resources.getString(R.string.target_dir)
                    , fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                {
                    Text(configViewModel.downloadPath.value)
                    Spacer(modifier = Modifier.width(10.dp))
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    nextDestination(Destination.PrivacyPolicy.route)
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.privacy_policy),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    nextDestination(Destination.APPInfo.route)
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.app_info),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    nextDestination(Destination.LogDisplay.route)
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.error_and_crash_logs),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    nextDestination(Destination.ContactDeveloper.route)
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.contact_developer),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    nextDestination(Destination.Permissions.route)
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.permissions),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    configViewModel.showClearFFmpegLogFilesDialogFlag.value = true
                }
        ){
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(id = R.string.clear_task_logs),fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray, thickness = 1.dp)
        }
    }
    showEditLanguageScreen( configViewModel)
    showEditPathScreen(configViewModel)
    ClearFFmpegLogFilesDialog(configViewModel)
    UpdateDialog(configViewModel)
    configViewModel.errorMessage.value?.let { ErrorDialog(it) { configViewModel.clearErrorMessage() } }
}
@Composable
fun ClearFFmpegLogFilesDialog(
    configViewModel: ConfigViewModel
){
    val context= LocalContext.current
    if(configViewModel.showClearFFmpegLogFilesDialogFlag.value) {
        AlertDialog(
            onDismissRequest = { configViewModel.showClearFFmpegLogFilesDialogFlag.value = false },
            title = {
                Text(text = LocalContext.current.getString(R.string.clear_task_logs))
            },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ){
                    Text(
                        text= stringResource(id = R.string.clear_tip2),
                        fontWeight = FontWeight.Bold
                    )
                }

            },
            confirmButton = {
                TextButton(
                    onClick = {
                        configViewModel.showClearFFmpegLogFilesDialogFlag.value = false
                        clearFFmpegLogFiles(context)
                        val toast = Toast.makeText(
                            context,
                            context.getString(R.string.clear_tip),
                            Toast.LENGTH_SHORT
                        );
                        toast.setGravity(Gravity.CENTER, 0, 0);
                        toast.show()
                    }
                ) {
                    Text(LocalContext.current.getString(R.string.ok))
                }

            },
            dismissButton = {
                TextButton(
                    onClick = {
                        configViewModel.showClearFFmpegLogFilesDialogFlag.value = false
                    }
                ) {
                    Text(LocalContext.current.getString(R.string.cancel))
                }
            }
        )
    }
}


@Composable
private fun UpdateDialog(
    configViewModel: ConfigViewModel
){
    val context= LocalContext.current
    val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName
    if(configViewModel.showUpdateDialogFlag.value) {
        if(
            ConfigsUtils.gitHubRelease!=null
            &&ConfigsUtils.isNewVersionAvailable(currentVersion!!, ConfigsUtils.gitHubRelease!!.tagName)
        ) {
            AlertDialog(
                onDismissRequest = { configViewModel.showUpdateDialogFlag.value = false },
                title = {
                    Text(
                        text = stringResource(id = R.string.updates_tip),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(id = R.string.updates_tip2)
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Spacer(modifier = Modifier.height(20.dp))
                            SelectionContainer {
                                Text(
                                    text = stringResource(id = R.string.releases_link),
                                    textDecoration = TextDecoration.Underline,
                                    color = Color.Blue,
                                    modifier = Modifier.clickable {
                                        FilesUtils.openWebLink(
                                            context,
                                            context.getString(R.string.releases_link)
                                        )
                                    }
                                )
                            }
//                            Spacer(modifier = Modifier.height(20.dp))
//                            SelectionContainer {
//                                Text(
//                                    text = stringResource(id = R.string.lanzout_link),
//                                    textDecoration = TextDecoration.Underline,
//                                    color = Color.Blue,
//                                    modifier = Modifier.clickable {
//                                        FilesUtils.openWebLink(
//                                            context,
//                                            context.getString(R.string.lanzout_link)
//                                        )
//                                    }
//                                )
//                            }
                        }

                    }

                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            configViewModel.showUpdateDialogFlag.value = false

                        }
                    ) {
                        Text(LocalContext.current.getString(R.string.ok))
                    }

                },
                dismissButton = {
                }
            )
        }
        else{
            AlertDialog(
                onDismissRequest = { configViewModel.showUpdateDialogFlag.value = false },
                title = {
                    Text(
                        text = stringResource(id = R.string.updates_tip3),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            configViewModel.showUpdateDialogFlag.value = false

                        }
                    ) {
                        Text(LocalContext.current.getString(R.string.ok))
                    }

                },
                dismissButton = {
                }
            )
        }
    }
}


@Composable
fun showEditPathScreen(
    configViewModel: ConfigViewModel
){
    val context=LocalContext.current
    if (configViewModel.showPathDialog.value) {
        var newDownloadPath by remember { mutableStateOf(configViewModel.downloadPath.value) }
        AlertDialog(
            onDismissRequest = { configViewModel.showPathDialog.value = false },
            title = { Text(stringResource(id = R.string.target_dir)) },
            text = {
                OutlinedTextField(
                    value = newDownloadPath,
                    onValueChange = { newDownloadPath = it },
                    label = { Text(stringResource(id = R.string.target_dir)) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    configViewModel.updateDownloadPath(newDownloadPath,context)
                    if (configViewModel.errorMessage.value == null) {
                        configViewModel.showPathDialog.value = false
                    }
                }) {
                    Text(stringResource(id = R.string.ok))
                }
            },
            dismissButton = {
                Button(onClick = { configViewModel.showPathDialog.value  = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
@Composable
private fun ErrorDialog(errorMessage: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 8.dp) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme .error,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMessage, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) }
            }
        }
    }
}


/**
 * 清空应用 filesDir 目录下符合特定模式的日志文件。
 *
 * @param context 应用上下文
 * @param prefix 日志文件名的前缀，例如 "ffmpeg"
 * @param suffix 日志文件名的后缀，例如 ".log"
 */
fun clearFFmpegLogFiles(context: Context, prefix: String = "ffmpeg", suffix: String = ".log") {
    val filesDir = context.filesDir // 获取应用的内部文件目录

    // 确保目录存在
    if (!filesDir.exists() || !filesDir.isDirectory) {
        return
    }

    // 定义文件名模式的正则表达式
    // 这里假设日期时间格式是 "yyyyMMddHHmmss"
    val pattern = Regex("$prefix\\d{14}$suffix") // \\d{14} 匹配14位数字

    // 遍历 filesDir 目录下的所有文件和子目录
    filesDir.listFiles()?.forEach { file ->
        if (file.isFile) { // 只处理文件，不处理子目录
            if (file.name.matches(pattern)) { // 如果文件名符合模式
                val deleted = file.delete() // 尝试删除文件
                if (deleted) {
                    //println("已删除日志文件: ${file.name}") // 可以在这里添加日志输出或Toast提示
                    // Log.d("LogCleaner", "已删除日志文件: ${file.name}")
                } else {
                    //println("未能删除日志文件: ${file.name}")
                    // Log.w("LogCleaner", "未能删除日志文件: ${file.name}")
                }
            }
        }
    }
}





@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Libx264SettingDialog(configViewModel: ConfigViewModel) {
    if(!configViewModel.showLibx264SettingDialog.value) return

    val context = LocalContext.current
    // 弹窗内临时状态，不直接修改ViewModel，点确定才写入
    var tempSelectPreset by remember { mutableStateOf(configViewModel.selectedX264Preset.value) }
    var tempCrf by remember { mutableStateOf(configViewModel.selectedX264Crf.value) }
    var expanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { configViewModel.showLibx264SettingDialog.value = false },
        title = { Text(stringResource(R.string.libx264_setting_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.libx264_encode_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(stringResource(R.string.preset_label), fontWeight = FontWeight.Medium)
                Text(
                    stringResource(R.string.preset_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                // preset单选列表
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.height(80.dp),
                ) {
                    OutlinedTextField(
                        value = stringResource(configViewModel.allX264PresetList.find { it.first== tempSelectPreset}?.second
                            ?: R.string.preset_ultrafast),
                        onValueChange = { },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        configViewModel.allX264PresetList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(stringResource(id = item.second)) },
                                onClick = {
                                    tempSelectPreset = item.first
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(R.string.crf_label), fontWeight = FontWeight.Medium)
                Text(
                    stringResource(R.string.crf_recommend_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Text(text = "CRF: $tempCrf")
                Slider(
                    value = tempCrf.toFloat(),
                    valueRange = configViewModel.MIN_CRF.toFloat()..configViewModel.MAX_CRF.toFloat(),
                    steps = configViewModel.MAX_CRF - configViewModel.MIN_CRF,
                    thumb = {
                        SliderDefaults.Thumb(
                            interactionSource = remember { MutableInteractionSource() },
                            thumbSize = DpSize(20.dp, 20.dp),
                            colors = SliderDefaults.colors(MaterialTheme.colorScheme.primary)
                        )
                    },
                    track = { sliderState ->
                        SliderDefaults.Track(
                            colors = SliderDefaults.colors().copy(
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                            ),
                            sliderState = sliderState,
                            thumbTrackGapSize = 0.dp
                        )
                    },
                    onValueChange = { tempCrf = it.toInt() }
                )

                // CRF边界警告提示
                val warnText = when{
                    tempCrf < 18 -> stringResource(R.string.crf_warn_high_quality)
                    tempCrf > 30 -> stringResource(R.string.crf_warn_low_quality)
                    else -> null
                }
                warnText?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                configViewModel.showLibx264SettingDialog.value = false
            }) {
                Text(stringResource(android.R.string.cancel))
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = {
                    tempSelectPreset = configViewModel.DEFAULT_X264_PRESET
                    tempCrf = configViewModel.DEFAULT_X264_CRF
                }) {
                    Text(stringResource(R.string.btn_reset_default))
                }
                Button(onClick = {
                    // 确认：写入并持久化
                    configViewModel.selectedX264Preset.value = tempSelectPreset
                    configViewModel.selectedX264Crf.value = tempCrf
                    ConfigsUtils.setLibx264Preset(context,tempSelectPreset)
                    ConfigsUtils.setLibx264Crf(context,tempCrf)
                    configViewModel.showLibx264SettingDialog.value = false
                }) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        }
    )
}
