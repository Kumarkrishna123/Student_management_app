package com.example.studentmanagementapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentmanagementapp.model.Student
import com.example.studentmanagementapp.model.toStudent
import com.example.studentmanagementapp.repository.StudentRepository
import kotlinx.coroutines.launch

class StudentViewmodel(private val repo: StudentRepository) : ViewModel() {

    // ✅ LOCAL list (this is the main fix)
    private val localStudentList = mutableListOf<Student>()

    val student = MutableLiveData<List<Student>>()
    val error = MutableLiveData<String?>()
    val isLoading = MutableLiveData<Boolean>()

    // ✅ Load initial dummy data from DummyJSON
    fun loadStudent() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = repo.getStudent()

                if (response.isSuccessful && response.body() != null) {
                    localStudentList.clear()

                    // ✅ Convert DummyUser → Student using extension function
                    response.body()!!.users.forEach { dummyUser ->
                        localStudentList.add(dummyUser.toStudent())
                    }

                    student.value = localStudentList.toList()
                } else {
                    error.value = "Failed to fetch data"
                }
            } catch (e: Exception) {
                error.value = e.message
            }
            isLoading.value = false
        }
    }

    // ✅ ADD STUDENT (local + fake API)
    fun addStudent(newStudent: Student, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                repo.addStudent(newStudent)

                // ✅ Generate new ID locally
                val newId = (localStudentList.maxOfOrNull { it.id ?: 0 } ?: 0) + 1

                // ✅ Add to local list
                localStudentList.add(newStudent.copy(id = newId))

                // ✅ Update UI
                student.value = localStudentList.toList()

                callback(true)
            } catch (e: Exception) {
                error.value = e.message
                callback(false)
            }
            isLoading.value = false
        }
    }

    // ✅ UPDATE STUDENT
    fun updateStudent(id: Int, updated: Student, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                repo.updateStudent(id, updated)

                val index = localStudentList.indexOfFirst { it.id == id }
                if (index != -1) {
                    localStudentList[index] = updated.copy(id = id)
                }

                student.value = localStudentList.toList()
                callback(true)

            } catch (e: Exception) {
                error.value = e.message
                callback(false)
            }
            isLoading.value = false
        }
    }

    // ✅ DELETE STUDENT
    fun deleteStudent(id: Int) {
        viewModelScope.launch {
            try {
                repo.deleteStudent(id)

                localStudentList.removeAll { it.id == id }
                student.value = localStudentList.toList()

            } catch (e: Exception) {
                error.value = e.message
            }
        }
    }
}
