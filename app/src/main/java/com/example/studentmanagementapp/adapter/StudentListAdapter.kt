package com.example.studentmanagementapp.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studentmanagementapp.databinding.StudentItemCardBinding
import com.example.studentmanagementapp.model.Student

class StudentListAdapter(
    private val onEdit: (Student) -> Unit,
    private val onDelete: (Student) -> Unit
) : RecyclerView.Adapter<StudentListAdapter.StudentViewHolder>() {

    // Make this mutable
    private var students: MutableList<Student> = mutableListOf()

    companion object {
        private const val TAG = "StudentListAdapter"
    }

    inner class StudentViewHolder(private val binding: StudentItemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.apply {
                // Set student name
                tvStudentName.text = student.name

                // Set initial (first letter of name)
                val initial = student.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                tvInitial.text = initial

                // Set class
                tvClass.text = student.studentClass

                // Set roll number
                tvRollNo.text = "Roll: ${student.rollNo}"

                // Set contact
                tvContact.text = student.contact

                // Edit button
                btnEdit.setOnClickListener {
                    Log.d(TAG, "Edit clicked for: ${student.name} (ID: ${student.id})")
                    onEdit(student)
                }

                // Delete button
                btnDelete.setOnClickListener {
                    Log.d(TAG, "Delete clicked for: ${student.name} (ID: ${student.id})")
                    onDelete(student)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = StudentItemCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    // CRITICAL: This method MUST update the UI
    fun updateList(newList: List<Student>) {
        Log.d(TAG, "========== updateList CALLED ==========")
        Log.d(TAG, "Old list size: ${students.size}")
        Log.d(TAG, "New list size: ${newList.size}")

        // Clear and add all
        students.clear()
        students.addAll(newList)

        Log.d(TAG, "Students after update: ${students.size}")

        // Force UI update
        notifyDataSetChanged()

        Log.d(TAG, "notifyDataSetChanged() called - UI SHOULD UPDATE NOW")
        Log.d(TAG, "========== updateList END ==========")
    }

    // Get current list for debugging
    fun getCurrentList(): List<Student> = students.toList()
}