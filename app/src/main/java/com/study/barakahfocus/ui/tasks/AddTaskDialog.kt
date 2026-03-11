package com.study.barakahfocus.ui.tasks

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.study.barakahfocus.data.model.Task
import com.study.barakahfocus.databinding.FragmentTasksBinding
import java.util.*

class AddTaskDialog(private val onAdd: (Task) -> Unit) : BottomSheetDialogFragment() {
    private var deadline = 0L

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val v = i.inflate(com.study.barakahfocus.R.layout.dialog_add_task, c, false)
        return v
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        val etTitle = v.findViewById<com.google.android.material.textfield.TextInputEditText>(com.study.barakahfocus.R.id.etTaskTitle)
        val btnSave = v.findViewById<com.google.android.material.button.MaterialButton>(com.study.barakahfocus.R.id.btnSaveTask)
        btnSave.setOnClickListener {
            val title = etTitle?.text.toString().trim()
            if (title.isNotEmpty()) {
                onAdd(Task(title = title, deadline = deadline))
                dismiss()
            }
        }
    }
}
