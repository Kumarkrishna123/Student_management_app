package com.example.studentmanagementapp.model


data class Student(
    val id: Int? = null,     // For edit & delete
    val name: String,
    val studentClass: String,
    val rollNo: String,
    val contact: String
)
