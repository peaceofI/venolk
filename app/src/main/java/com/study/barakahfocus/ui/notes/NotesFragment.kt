package com.study.barakahfocus.ui.notes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.study.barakahfocus.data.model.Note
import com.study.barakahfocus.databinding.FragmentNotesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotesFragment : Fragment() {
    private var _b: FragmentNotesBinding? = null
    private val b get() = _b!!
    private val vm: NotesViewModel by viewModels()
    private lateinit var adapter: NotesAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentNotesBinding.inflate(i, c, false).also { _b = it }.root

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        adapter = NotesAdapter { note -> vm.deleteNote(note) }
        b.recyclerNotes.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerNotes.adapter = adapter

        // Search with debounce
        val queryFlow = MutableStateFlow("")
        b.etSearch.addTextChangedListener { queryFlow.value = it.toString() }

        viewLifecycleOwner.lifecycleScope.launch {
            queryFlow.debounce(300).flatMapLatest { q ->
                if (q.isBlank()) vm.allNotes else vm.search(q)
            }.collectLatest { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
