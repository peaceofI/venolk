package com.study.barakahfocus.ui.tasks

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.study.barakahfocus.data.model.Task
import com.study.barakahfocus.databinding.FragmentTasksBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TasksFragment : Fragment() {
    private var _b: FragmentTasksBinding? = null
    private val b get() = _b!!
    private val vm: TasksViewModel by viewModels()
    private lateinit var adapter: TasksAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentTasksBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        adapter = TasksAdapter(
            onComplete = { vm.completeTask(it.id) },
            onClick     = { /* TODO: open task detail */ }
        )
        b.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerTasks.adapter = adapter

        // Swipe to delete
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val task = adapter.currentList[vh.adapterPosition]
                vm.deleteTask(task)
                Snackbar.make(b.root, "Task deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") { vm.insertTask(task) }.show()
            }
        }).attachToRecyclerView(b.recyclerTasks)

        b.fabAddTask.setOnClickListener { AddTaskDialog { vm.insertTask(it) }.show(childFragmentManager, "add_task") }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.tasks.collectLatest { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
