package com.example.studentmanagementapp.viewmodel

import android.widget.ViewSwitcher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studentmanagementapp.repository.StudentRepository

class StudentViewModelFactory(private val repo : StudentRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StudentViewmodel(repo) as  T
    }
}