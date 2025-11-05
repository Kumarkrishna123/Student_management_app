package com.example.studentmanagementapp.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.studentmanagementapp.databinding.ActivityAddStudentBinding
import com.example.studentmanagementapp.model.Student
import com.example.studentmanagementapp.repository.StudentRepository
import com.example.studentmanagementapp.viewmodel.StudentViewModelFactory
import com.example.studentmanagementapp.viewmodel.StudentViewmodel

class AddStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddStudentBinding
    private lateinit var viewModel: StudentViewmodel

    private var studentId: Int? = null
    private var isEditMode = false

    companion object {
        private const val TAG = "AddStudentActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupToolbar()
        loadStudentData()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupViewModel() {
        val repo = StudentRepository()
        viewModel = ViewModelProvider(
            this,
            StudentViewModelFactory(repo)
        )[StudentViewmodel::class.java]
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadStudentData() {
        // Check if we're editing an existing student
        studentId = intent.getIntExtra("STUDENT_ID", -1).takeIf { it != -1 }

        studentId?.let { id ->
            isEditMode = true
            binding.apply {
                toolbar.title = "Edit Student"
                etName.setText(intent.getStringExtra("STUDENT_NAME"))
                etClass.setText(intent.getStringExtra("STUDENT_CLASS"))
                etRoll.setText(intent.getStringExtra("STUDENT_ROLL"))
                etContact.setText(intent.getStringExtra("STUDENT_CONTACT"))
                btnSave.text = "UPDATE"
            }
            Log.d(TAG, "Edit mode for student ID: $id")
        } ?: run {
            isEditMode = false
            binding.apply {
                toolbar.title = "Add Student"
                btnSave.text = "SAVE"
            }
            Log.d(TAG, "Add mode")
        }
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            if (validateInputs()) {
                saveStudent()
            }
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        // Observe loading state to show/hide progress overlay
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE

            // Disable buttons while loading
            binding.btnSave.isEnabled = !isLoading
            binding.btnCancel.isEnabled = !isLoading
        }

        // Observe errors
        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        binding.apply {
            // Validate Name
            val name = etName.text.toString().trim()
            if (name.isEmpty()) {
                tilName.error = "Name is required"
                isValid = false
            } else {
                tilName.error = null
            }

            // Validate Class
            val studentClass = etClass.text.toString().trim()
            if (studentClass.isEmpty()) {
                tilClass.error = "Class is required"
                isValid = false
            } else {
                tilClass.error = null
            }

            // Validate Roll Number
            val rollNo = etRoll.text.toString().trim()
            if (rollNo.isEmpty()) {
                tilRoll.error = "Roll number is required"
                isValid = false
            } else {
                tilRoll.error = null
            }

            // Validate Contact
            val contact = etContact.text.toString().trim()
            if (contact.isEmpty()) {
                tilContact.error = "Contact is required"
                isValid = false
            } else if (contact.length < 10) {
                tilContact.error = "Contact must be 10 digits"
                isValid = false
            } else {
                tilContact.error = null
            }
        }

        return isValid
    }

    private fun saveStudent() {
        val student = Student(
            id = studentId,
            name = binding.etName.text.toString().trim(),
            studentClass = binding.etClass.text.toString().trim(),
            rollNo = binding.etRoll.text.toString().trim(),
            contact = binding.etContact.text.toString().trim()
        )

        Log.d(TAG, "Saving student: $student, isEditMode: $isEditMode")

        if (isEditMode && studentId != null) {
            // Update existing student
            viewModel.updateStudent(studentId!!, student) { success ->
                runOnUiThread {
                    if (success) {
                        Log.d(TAG, "Student updated successfully")
                        Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK) // CRITICAL: Set result before finishing
                        finish()
                    } else {
                        Log.e(TAG, "Failed to update student")
                        Toast.makeText(this, "Failed to update student", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            // Add new student
            viewModel.addStudent(student) { success ->
                runOnUiThread {
                    if (success) {
                        Log.d(TAG, "Student added successfully")
                        Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK) // CRITICAL: Set result before finishing
                        finish()
                    } else {
                        Log.e(TAG, "Failed to add student")
                        Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}