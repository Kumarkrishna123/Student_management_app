package com.example.studentmanagementapp.model

import com.google.gson.annotations.SerializedName

// Response wrapper for DummyJSON users endpoint
data class StudentResponse(
    @SerializedName("users")
    val users: List<DummyUser>,
    
    @SerializedName("total")
    val total: Int,
    
    @SerializedName("skip")
    val skip: Int,
    
    @SerializedName("limit")
    val limit: Int
)

// DummyJSON user structure
data class DummyUser(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("firstName")
    val firstName: String,
    
    @SerializedName("lastName")
    val lastName: String,
    
    @SerializedName("age")
    val age: Int,
    
    @SerializedName("phone")
    val phone: String,
    
    @SerializedName("email")
    val email: String
)

// Extension function to convert DummyUser to Student
fun DummyUser.toStudent(): Student {
    return Student(
        id = this.id,
        name = "${this.firstName} ${this.lastName}",
        studentClass = "Class ${(this.age % 12) + 1}", // Generate class from age
        rollNo = String.format("%03d", this.id), // Generate roll number
        contact = this.phone.replace(Regex("[^0-9]"), "").take(10).padEnd(10, '0')
    )
}