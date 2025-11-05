package com.example.studentmanagementapp.repository

import com.example.studentmanagementapp.RetrofitInstance.RetrofitInstance
import com.example.studentmanagementapp.model.Student

class StudentRepository {


    suspend fun getStudent() = RetrofitInstance.api.getStudent()
    suspend fun addStudent( student: Student) = RetrofitInstance.api.addStudent(student)
    suspend fun updateStudent(id : Int ,student : Student) = RetrofitInstance.api.updateStudent(id, student)
    suspend fun deleteStudent(id: Int)= RetrofitInstance.api.deleteStudent(id)




}