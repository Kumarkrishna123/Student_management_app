package com.example.studentmanagementapp.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentmanagementapp.R
import com.example.studentmanagementapp.adapter.StudentListAdapter
import com.example.studentmanagementapp.databinding.ActivityStudentListBinding
import com.example.studentmanagementapp.repository.StudentRepository
import com.example.studentmanagementapp.viewmodel.StudentViewModelFactory
import com.example.studentmanagementapp.viewmodel.StudentViewmodel

class StudentListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentListBinding
    private lateinit var viewModel: StudentViewmodel
    private lateinit var adapter: StudentListAdapter

    companion object {
        private const val TAG = "StudentListActivity"
    }

    private val addStudentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "Activity result received: ${result.resultCode}")
        if (result.resultCode == RESULT_OK) {
            Log.d(TAG, "✅ RESULT_OK - Refreshing list")
            viewModel.loadStudent()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupRecyclerView()
        setupToolbar()
        setupFab()
        observeStudents()

        // Load students when activity starts
        Log.d(TAG, "Loading students on create")
        viewModel.loadStudent()
    }

    private fun setupViewModel() {
        val repo = StudentRepository()
        viewModel = ViewModelProvider(
            this,
            StudentViewModelFactory(repo)
        )[StudentViewmodel::class.java]
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "========== Setting up RecyclerView ==========")

        // Create adapter WITHOUT initial list
        adapter = StudentListAdapter(
            onEdit = { student ->
                Log.d(TAG, "Editing student: ${student.name} (ID: ${student.id})")
                val intent = Intent(this, AddStudentActivity::class.java).apply {
                    putExtra("STUDENT_ID", student.id)
                    putExtra("STUDENT_NAME", student.name)
                    putExtra("STUDENT_CLASS", student.studentClass)
                    putExtra("STUDENT_ROLL", student.rollNo)
                    putExtra("STUDENT_CONTACT", student.contact)
                }
                addStudentLauncher.launch(intent)
            },
            onDelete = { student ->
                Log.d(TAG, "Deleting student: ${student.name} (ID: ${student.id})")
                showDeleteConfirmation(student)
            }
        )

        // Set LayoutManager and adapter
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@StudentListActivity)
            adapter = this@StudentListActivity.adapter
            // Force refresh
            setHasFixedSize(false)
        }

        Log.d(TAG, "RecyclerView setup complete")
        Log.d(TAG, "Adapter: $adapter")
        Log.d(TAG, "LayoutManager: ${binding.recyclerView.layoutManager}")
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupFab() {
        binding.addStudent.setOnClickListener {
            Log.d(TAG, "FAB clicked - opening AddStudentActivity")
            val intent = Intent(this, AddStudentActivity::class.java)
            addStudentLauncher.launch(intent)
        }
    }

    private fun showDeleteConfirmation(student: com.example.studentmanagementapp.model.Student) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete ${student.name}?")
            .setPositiveButton("Delete") { dialog, _ ->
                Log.d(TAG, "User confirmed deletion")
                viewModel.deleteStudent(student.id!!)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeStudents() {
        Log.d(TAG, "========== Setting up observer ==========")

        viewModel.student.observe(this) { studentList ->
            Log.d(TAG, "========== OBSERVER TRIGGERED ==========")
            Log.d(TAG, "Received list with ${studentList.size} students")

            // Log each student
            studentList.forEachIndexed { index, student ->
                Log.d(TAG, "  [$index] ${student.name} (ID: ${student.id})")
            }

            // Update adapter
            Log.d(TAG, "Calling adapter.updateList()")
            adapter.updateList(studentList)

            // Verify adapter has data
            Log.d(TAG, "Adapter item count after update: ${adapter.itemCount}")

            // Show/hide empty state
            if (studentList.isEmpty()) {
                binding.recyclerView.visibility = View.GONE
                Log.d(TAG, "List is empty - hiding RecyclerView")
            } else {
                binding.recyclerView.visibility = View.VISIBLE
                Log.d(TAG, "List has ${studentList.size} items - showing RecyclerView")
            }

            // Force RecyclerView to refresh
            binding.recyclerView.post {
                Log.d(TAG, "🔄 Force refreshing RecyclerView")
                adapter.notifyDataSetChanged()
            }
        }

        // Also observe errors
        viewModel.error.observe(this) { error ->
            error?.let {
                Log.e(TAG, "Error: $it")
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }

        Log.d(TAG, "Observer setup complete")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "========== onResume ==========")
        Log.d(TAG, "Refreshing student list")
        viewModel.loadStudent()
    }
}