package com.example.studentmanagementapp.services

import com.example.studentmanagementapp.model.Student
import com.example.studentmanagementapp.model.StudentResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Get all students (users from DummyJSON)
    @GET("users")
    suspend fun getStudent(): Response<StudentResponse>

    // Add a student (DummyJSON will fake this)
    @POST("users/add")
    @Headers("Content-Type: application/json")
    suspend fun addStudent(@Body student: Student): Response<Student>

    // Update a student (DummyJSON will fake this)
    @PUT("users/{id}")
    @Headers("Content-Type: application/json")
    suspend fun updateStudent(
        @Path("id") id: Int,
        @Body student: Student
    ): Response<Student>

    // Delete a student (DummyJSON will fake this)
    @DELETE("users/{id}")
    suspend fun deleteStudent(@Path("id") id: Int): Response<Student>
}