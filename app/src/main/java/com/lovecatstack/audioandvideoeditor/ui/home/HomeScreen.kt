package com.lovecatstack.audioandvideoeditor.components

import PermissionsScreen
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState // 补充缺失的导入
import androidx.navigation.compose.rememberNavController
import com.lovecatstack.audioandvideoeditor.R
import com.lovecatstack.audioandvideoeditor.navigation.Destination
import com.lovecatstack.audioandvideoeditor.navigation.navigateSingleTopTo
import com.lovecatstack.audioandvideoeditor.showAdResultActivity
import com.lovecatstack.audioandvideoeditor.ui.avinfo.AVInfoScreen
import com.lovecatstack.audioandvideoeditor.ui.avmerge.AudioVideoMergeScreen
import com.lovecatstack.audioandvideoeditor.ui.config.ConfigScreen
import com.lovecatstack.audioandvideoeditor.ui.extractaudio.ExtractAudioScreen
import com.lovecatstack.audioandvideoeditor.ui.ffmpegcommand.FFmpegCommandsScreen
import com.lovecatstack.audioandvideoeditor.ui.ffmpeginfo.FFmpegInfoScreen
import com.lovecatstack.audioandvideoeditor.ui.formatconversion.VideoFormatConversionScreen
import com.lovecatstack.audioandvideoeditor.ui.functionscenter.FunctionsCenterScreen
import com.lovecatstack.audioandvideoeditor.ui.mediaconcat.MediaConcatScreen
import com.lovecatstack.audioandvideoeditor.ui.recording.RecordingScreen
import com.lovecatstack.audioandvideoeditor.ui.speedchange.SpeedChangeScreen
import com.lovecatstack.audioandvideoeditor.ui.taskcenter.TasksCenterScreen
import com.lovecatstack.audioandvideoeditor.ui.usercenter.UserCenterScreen
import com.lovecatstack.audioandvideoeditor.ui.videoaspectratio.VideoAspectRatioScreen
import com.lovecatstack.audioandvideoeditor.ui.videocompress.VideoCompressScreen
import com.lovecatstack.audioandvideoeditor.ui.videocrop.VideoCropScreen
import com.lovecatstack.audioandvideoeditor.ui.videomute.VideoMuteScreen
import com.lovecatstack.audioandvideoeditor.ui.videoplay.VideoPlayScreen
import com.lovecatstack.audioandvideoeditor.ui.videoregion.VideoRegionEditScreen
import com.lovecatstack.audioandvideoeditor.ui.videosegmenter.VideoSegmenterScreen
import com.lovecatstack.audioandvideoeditor.utils.ConfigsUtils
import com.lovecatstack.audioandvideoeditor.viewmodel.AdViewModel
import com.lovecatstack.audioandvideoeditor.viewmodel.HomeViewModel
import java.io.File // 补充File类导入（如果原有代码没导入的话）

/**
 * 主页面（优化后，职责单一：仅负责导航宿主和弹窗展示）
 */
@Composable
fun HomeScreen(
    // 🌟 接收外部传入的通知跳转信号
    initialRoute: String? = null,
    onRouteConsumed: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    val homeNavController = rememberNavController()
    val currentDestination by homeNavController.currentBackStackEntryAsState()
    val currentScreen = Destination.entries.find { it.route == currentDestination?.destination?.route }
        ?: Destination.FunctionsCenter
    val adViewModel: AdViewModel = viewModel()
    val context = LocalContext.current

    // 预加载广告
    LaunchedEffect(Unit) {
        adViewModel.preloadAd(context.getString(R.string.link), context)


        if (!initialRoute.isNullOrEmpty()) {
            try {
                homeNavController.navigateSingleTopTo(initialRoute)
                Log.d("NotificationNav", "成功从通知栏跳转到指定路由: $initialRoute")
            } catch (e: Exception) {
                Log.e("NotificationNav", "路由跳转失败，请检查路由名称是否拼写正确", e)
            } finally {
                // 3. 🌟 闭环：无论跳转是否成功，立刻通知 Activity 把变量置空！
                // 这彻底切断了“屏幕旋转导致重复跳转”的经典 Android 恶性 Bug 链条
                onRouteConsumed()
            }
        }
    }

    // 主布局
    Scaffold(
        bottomBar = {
            SootheBottomNavigation(
                onTabSelected = { screen -> homeNavController.navigateSingleTopTo(screen.route) },
                currentScreen = currentScreen
            )
        }
    ) { innerPadding ->
        // 导航宿主
        NavHost(
            navController = homeNavController,
            startDestination = Destination.FunctionsCenter.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 功能中心
            composable(Destination.FunctionsCenter.route) {
                FunctionsCenterScreen(
                    nextDestination = { homeNavController.navigateSingleTopTo(it) },
                    setNextToNextDestination = {
//                        homeViewModel.nextDestination =
//                            { homeNavController.navigateSingleTopTo(it) }
                        homeViewModel.target_route=it
                    }
                )
            }

            // 任务中心
            composable(Destination.TasksCenter.route) {
                TasksCenterScreen(
                    { path_or_uri, route, flag ->
                        homeViewModel.path_or_uri = path_or_uri
                        homeViewModel.route_flag = flag
                        homeNavController.navigateSingleTopTo(route)
                    }
                )
            }

            // 用户中心
            composable(Destination.UserCenter.route) {
                UserCenterScreen { homeNavController.navigateSingleTopTo(it) }
            }

            // 文件选择
            composable(Destination.FileSelection.route) {
                FileSelectionScreen(
                    backDestination = { homeNavController.popBackStack() },
                    onFilesSelected = { homeViewModel.path_or_uri = it[0].path },
                    nextDestination =
//                        homeViewModel.nextDestination
                        {
                            // 核心优化点：文件选完了，直接在顶层读取刚才存的标志位
                            val nextRoute = homeViewModel.target_route
                            if (nextRoute.isNotEmpty()) {
                                // 精准去往目标剪辑页面（如视频裁剪页），完全不需要借助任何复杂闭包！
                                homeNavController.navigateSingleTopTo(nextRoute)
                                // 消费掉该标志位，防止重复跳转
//                                homeViewModel.target_route = ""
                            }
                        }
                )
            }
            composable(Destination.FileSelection2.route) {
                FileSelectionScreen(
                    backDestination = { homeNavController.popBackStack() },
                    onFilesSelected = { homeViewModel.path_or_uri2 = it[0].path },
                    nextDestination =
//                        homeViewModel.nextDestination
                        {
                            // 核心优化点：文件选完了，直接在顶层读取刚才存的标志位
                            val nextRoute = homeViewModel.target_route
                            if (nextRoute.isNotEmpty()) {
                                // 精准去往目标剪辑页面（如视频裁剪页），完全不需要借助任何复杂闭包！
                                homeNavController.navigateSingleTopTo(nextRoute)
                                // 消费掉该标志位，防止重复跳转
//                                homeViewModel.target_route = ""
                            }
                        }
                )
            }
            composable(Destination.MultiFileSelection.route) {
                FileSelectionScreen(
                    selectionMode=1,
                    backDestination = { homeNavController.popBackStack() },
                    onFilesSelected = {
                        homeViewModel.file_list = it},
                    nextDestination =
//                        homeViewModel.nextDestination
                        {
                            // 核心优化点：文件选完了，直接在顶层读取刚才存的标志位
                            val nextRoute = homeViewModel.target_route
                            if (nextRoute.isNotEmpty()) {
                                // 精准去往目标剪辑页面（如视频裁剪页），完全不需要借助任何复杂闭包！
                                homeNavController.navigateSingleTopTo(nextRoute)
                                // 消费掉该标志位，防止重复跳转
//                                homeViewModel.target_route = ""
                            }
                        }
                )
            }

            // 其他页面（仅保留结构，具体实现不变）
            composable(Destination.ReEncoding.route) {
                ReEncodingScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = { homeNavController.navigateSingleTopTo(Destination.TasksCenter.route) }
                )
            }

            composable(Destination.AudioAndVideoInfo.route) {
                AVInfoScreen(
                    File(homeViewModel.path_or_uri).path,
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
//                        homeViewModel.show_interstistial_ad = true
                        showAdResultActivity(context,0)
                    }
                    )
            }

            composable(Destination.VideoFilesList.route) {
                VideoFilesListScreen (
                    { file, route ->
                        homeViewModel.path_or_uri = file.path
                        homeNavController.navigateSingleTopTo(route)
                    }
                )
            }

            composable(Destination.FFmpegInfo.route) {
                FFmpegInfoScreen()
            }

            composable(Destination.Config.route) {
                ConfigScreen(
                    nextDestination = { homeNavController.navigateSingleTopTo(it) }
                )
            }

            composable(Destination.VideoPlay.route) {
                VideoPlayScreen(
                    modifier = Modifier.fillMaxSize(),
                    path_or_uri = homeViewModel.path_or_uri
                )
            }

            composable(Destination.RePackaging.route) {
                RePackagingScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = { homeNavController.navigateSingleTopTo(Destination.TasksCenter.route) }
                )
            }

            composable(Destination.FFmpegCommands.route) {
                FFmpegCommandsScreen(
                    onTaskSubmitted = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                        homeViewModel.file_list=null
                    },
                    onNavigateToFilePicker = {
                        homeNavController.navigateSingleTopTo(it)
                    },
                    onSaveReturnRoute = {
                        homeViewModel.target_route=it
                    },
                    file_list = homeViewModel.file_list
                )
            }

            composable(Destination.FilesList.route) {
                FilesListScreen()
            }

            composable(Destination.FilesList2.route) {
                FilesListScreen2 ({ file, route ->
                    homeViewModel.path_or_uri = file.path
                    homeNavController.navigateSingleTopTo(route)
                }
                )
            }

            composable(Destination.VideoSegmenter.route) {
                VideoSegmenterScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.PrivacyPolicy.route) {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(scrollState)
                    ,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ){
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(stringResource(id = R.string.privacy_policy), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(stringResource(id = R.string.privacy_policy_context))
                }
            }

            composable(Destination.APPInfo.route) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                    ,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ){
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(stringResource(id = R.string.app_name), fontWeight = FontWeight.Bold, fontSize = 30.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(stringResource(id = R.string.app_info_context))
                }
            }

            composable(Destination.ContactDeveloper.route) {
                ContactDeveloperScreen()
            }

            composable(Destination.VideoFormatConversion.route) {
                VideoFormatConversionScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
//                        homeViewModel.show_interstistial_ad = true
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.SpeedChange.route) {
                SpeedChangeScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.ExtractAudio.route) {
                ExtractAudioScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }

                )
            }

            composable(Destination.VideoMute.route) {
                VideoMuteScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.VideoAspectRatio.route) {
                VideoAspectRatioScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.VideoCrop.route) {
                VideoCropScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.VideoRegion.route) {
                VideoRegionEditScreen(
                    file = File(homeViewModel.path_or_uri),
                    onTaskSubmitted = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                    },
                    onNavigateToFilePicker = {
                        homeNavController.navigateSingleTopTo(it)
                    },//功能内部点击文件选择器图标后跳转的页面（就是跳到文件选择器页面）
                    onSaveReturnRoute = {
                        homeViewModel.target_route=it
                    },//文件选择器页面选择好文件后要跳转的页面（就是自己）
                    watermarkFile =if(homeViewModel.path_or_uri2.isEmpty()) null else File(homeViewModel.path_or_uri2)//文件选择器页面选好的文件（默认为null,没选时就是null）
                )
            }

            composable(Destination.FileRead.route) {
                FileReadingScreen(File(homeViewModel.path_or_uri), homeViewModel.route_flag)
            }

            composable(Destination.LogDisplay.route) {
                LogDisplayScreen2()
            }

            composable(Destination.APPTest.route) {
                APPTestScreen()
            }

            composable(Destination.Permissions.route) {
                PermissionsScreen()
            }

            composable(Destination.VideoCompress.route) {
                VideoCompressScreen(
                    file = File(homeViewModel.path_or_uri),
                    nextDestination = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
//                        homeViewModel.show_interstistial_ad = true
                        showAdResultActivity(context,0)
                    }
                )
            }

            composable(Destination.Recording.route) {
                RecordingScreen({ uri, route ->
                    homeViewModel.path_or_uri = uri
                    homeNavController.navigateSingleTopTo(route)
                }
                )
//                RecordingScreenTest()
            }

            composable(Destination.AudioVideoMerge.route){
                AudioVideoMergeScreen(
                    onTaskSubmitted = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                        homeViewModel.path_or_uri=""
                    },
                    onNavigateToFilePicker = {
                        homeNavController.navigateSingleTopTo(it)
                    },
                    onSaveReturnRoute = {
                        homeViewModel.target_route=it
                    },
                    pickedFiles= File(homeViewModel.path_or_uri)
                )
            }

            composable(Destination.MediaConcat.route){
                MediaConcatScreen(
                    onTaskSubmitted = {
                        homeNavController.navigateSingleTopTo(Destination.TasksCenter.route)
                        showAdResultActivity(context,0)
                        homeViewModel.file_list =null
                    },
                    onNavigateToFilePicker = {
                        homeNavController.navigateSingleTopTo(it)
                    },
                    onSaveReturnRoute = {
                        homeViewModel.target_route=it
                    },
                    pickedFiles= homeViewModel.file_list
                )
            }
        }

        // 弹窗展示逻辑
        homeViewModel.show_crash_message_flag = ConfigsUtils.show_crash_message_flag
        val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName

        // 崩溃日志弹窗
        if (homeViewModel.show_crash_message_flag) {
            homeViewModel.show_on_screen_ad = false
            CrashMessageDialog(
                viewModel = homeViewModel,
                onDismiss = {
                    homeViewModel.show_crash_message_flag = false
                    ConfigsUtils.setCrashMessageFlag(context, false)
                }
            )
        }
        // 版本更新弹窗
        else if (
            ConfigsUtils.gitHubRelease != null &&
            ConfigsUtils.isNewVersionAvailable(currentVersion!!, ConfigsUtils.gitHubRelease!!.tagName) &&
            homeViewModel.showUpdateDialogFlag
        ) {
            UpdateDialog(
                onDismiss = { homeViewModel.showUpdateDialogFlag = false }
            )
        }
        // 屏幕内广告弹窗
        else if (homeViewModel.show_on_screen_ad && ConfigsUtils.show_on_screen_ad_again_flag) {
            OnScreenAdDialog(
                viewModel = homeViewModel,
                onDismiss = { homeViewModel.show_on_screen_ad = false },
                onDontRemindAgain = { ConfigsUtils.setShowOnScreenAdAgainFlag(context, false) }
            )
        }
        // 插屏广告弹窗
//        else if (homeViewModel.show_interstistial_ad) {
//            InterstitialAdDialog(
//                adViewModel = adViewModel,
//                onDismiss = { homeViewModel.show_interstistial_ad = false }
//            )
//        }
//        else if(AppApplication.INSTANCE.adManager.showADFlag){
//            showAdResultActivity(context,1)
//        }
    }
}

