package com.study.barakahfocus.ui.tasks

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.study.barakahfocus.data.model.Task
import com.study.barakahfocus.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class TasksAdapter(
    private val onComplete: (Task) -> Unit,
    private val onClick:    (Task) -> Unit
) : ListAdapter<Task, TasksAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(t: Task) {
            b.tvTaskTitle.text = t.title
            b.cbTask.isChecked = t.isCompleted
            b.tvPriority.text  = when (t.priority) { 3 -> "HIGH"; 2 -> "MED"; else -> "LOW" }
            b.tvPriority.setBackgroundColor(b.root.context.getColor(
                when (t.priority) { 3 -> com.study.barakahfocus.R.color.priority_high
                    2 -> com.study.barakahfocus.R.color.priority_medium
                    else -> com.study.barakahfocus.R.color.priority_low }
            ))
            if (t.deadline > 0) {
                b.tvTaskDeadline.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(t.deadline))
            } else b.tvTaskDeadline.text = ""
            b.cbTask.setOnClickListener { onComplete(t) }
            b.root.setOnClickListener   { onClick(t) }
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, vt: Int) =
        VH(ItemTaskBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(a: Task, b: Task) = a.id == b.id
            override fun areContentsTheSame(a: Task, b: Task) = a == b
        }
    }
}
