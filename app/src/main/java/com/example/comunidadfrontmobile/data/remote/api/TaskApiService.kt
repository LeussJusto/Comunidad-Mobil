package com.example.comunidadfrontmobile.data.remote.api

import com.example.comunidadfrontmobile.data.remote.dto.EvidencesResponse
import com.example.comunidadfrontmobile.data.remote.dto.TaskDetailResponse
import com.example.comunidadfrontmobile.data.remote.dto.TasksResponse
import com.example.comunidadfrontmobile.data.remote.dto.VouchersResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface TaskApiService {
    
    @GET("tasks/my-tasks")
    suspend fun getMyTasks(): Response<TasksResponse>
    
    @GET("tasks/{id}")
    suspend fun getTaskById(@Path("id") taskId: String): Response<TaskDetailResponse>
    
    @GET("tasks/{id}/evidences")
    suspend fun getTaskEvidences(@Path("id") taskId: String): Response<EvidencesResponse>
    
    @GET("tasks/{id}/vouchers")
    suspend fun getTaskVouchers(@Path("id") taskId: String): Response<VouchersResponse>
    
    @PATCH("tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Path("id") taskId: String,
        @Body body: Map<String, String>
    ): Response<Any>
    
    @Multipart
    @POST("tasks/{id}/evidence")
    suspend fun uploadEvidence(
        @Path("id") taskId: String,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("amount") amount: RequestBody?,
        @Part file: MultipartBody.Part
    ): Response<Any>
}
