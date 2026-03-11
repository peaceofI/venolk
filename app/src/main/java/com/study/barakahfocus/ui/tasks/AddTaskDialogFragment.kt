package com.study.barakahfocus.ui.tasks

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.study.barakahfocus.data.model.Subject
import com.study.barakahfocus.data.model.Task
import com.study.barakahfocus.databinding.DialogAddTaskBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class AddTaskDialogFragment : DialogFragment() {

    private var _binding: DialogAddTaskBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TasksViewModel by viewModels({ requireParentFragment() })

    private var selectedDeadline = 0L
    private var subjects = listOf<Subject>()
    private var existingTask: Task? = null

    companion object {
        fun newInstance(task: Task): AddTaskDialogFragment {
            return AddTaskDialogFragment().apply {
                arguments = Bundle().apply {
                    putLong("task_id", task.id)
                    putString("task_title", task.title)
                    putString("task_desc", task.description)
                    putLong("task_deadline", task.deadline)
                    putInt("task_priority", task.priority)
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Pre-fill if editing
        arguments?.let { args ->
            existingTask = Task(
                id = args.getLong("task_id"),
                title = args.getString("task_title", ""),
                description = args.getString("task_desc", ""),
                deadline = args.getLong("task_deadline"),
                priority = args.getInt("task_priority", 1)
            )
            binding.etTitle.setText(existingTask!!.title)
            binding.etDescription.setText(existingTask!!.description)
            selectedDeadline = existingTask!!.deadline
            binding.btnPickDate.text = if (selectedDeadline > 0)
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(selectedDeadline))
            else "Pick Deadline"
            binding.btnSave.text = "Update Task"
        }

        // Subject spinner
        lifecycleScope.launch {
            viewModel.subjects.collect { list ->
                subjects = list
                val names = list.map { it.name }.toMutableList().also { it.add(0, "No Subject") }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerSubject.adapter = adapter
            }
        }

        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                cal.set(year, month, day)
                selectedDeadline = cal.timeInMillis
                binding.btnPickDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            if (title.isEmpty()) { binding.etTitle.error = "Required"; return@setOnClickListener }

            val priority = when (binding.rgPriority.checkedRadioButtonId) {
                binding.rbHigh.id -> 3
                binding.rbMedium.id -> 2
                else -> 1
            }
            val subjectPos = binding.spinnerSubject.selectedItemPosition
            val subject = if (subjectPos > 0) subjects[subjectPos - 1] else null

            val task = (existingTask ?: Task(title = "")).copy(
                title = title,
                description = binding.etDescription.text.toString().trim(),
                subjectId = subject?.id ?: 0,
                subjectName = subject?.name ?: "",
                deadline = selectedDeadline,
                priority = priority,
                estimatedMinutes = binding.etEstimated.text.toString().toIntOrNull() ?: 30
            )

            if (existingTask != null) viewModel.updateTask(task) else viewModel.addTask(task)
            dismiss()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
