package com.lovecatstack.audioandvideoeditor.services

import android.os.Binder
import com.lovecatstack.audioandvideoeditor.entity.TaskInfo

class TasksBinder (service: TaskService) : Binder(){
    private var service: TaskService
    init{
        this.service=service
    }
//    fun initTasksDao(dao: TasksDao){
//        service.initTasksDao(dao)
//    }
    fun startTask(info: TaskInfo){
        service.startTask(info)
    }
    fun getAVInfo(path:String):String{
       return service.getAVStrInfo(path)
    }
    fun applyFastEdit(input_path: String,output_path: String,edit_commands: String):Int{
        return service.applyFastEdit(input_path,output_path,edit_commands)
    }
    fun getRemainingTasksNum():Int{
        return service.getRemainingTasksNum()
    }
    fun getTaskState(id:Long):Int{
        return service.getTaskState(id)
    }
    fun getTasksQueue():List<TaskInfo>{
        return service.getTasksQueue()
    }
    fun getWaitingTasksQueue():List<TaskInfo>{
        return service.getWaitingTasksQueue()
    }
    fun getRunningTasksQueue():List<TaskInfo>{
        return service.getRunningTasksQueue()
    }
    fun getTaskProgress(id:Long):Float{
        return service.getTaskProgress(id)
    }
    fun cancelTask(id: Long){
        service.cancelTask(id)
    }
    fun getFFmpegInfo(info_type:Int):String{
        return service.getFFmpegInfo(info_type)
    }
}