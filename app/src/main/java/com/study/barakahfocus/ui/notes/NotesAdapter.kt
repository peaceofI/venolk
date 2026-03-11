package com.study.barakahfocus.ui.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.study.barakahfocus.data.model.Note
import com.study.barakahfocus.databinding.ItemNoteBinding
import java.text.SimpleDateFormat
import java.util.*

class NotesAdapter(private val onDelete: (Note) -> Unit) :
    ListAdapter<Note, NotesAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemNoteBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(n: Note) {
            b.tvNoteTitle.text   = n.title.ifEmpty { "Untitled" }
            b.tvNotePreview.text = n.content.take(100)
            b.tvNoteDate.text    = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(n.updatedAt))
            b.root.setOnLongClickListener { onDelete(n); true }
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, vt: Int) =
        VH(ItemNoteBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Note>() {
            override fun areItemsTheSame(a: Note, b: Note) = a.id == b.id
            override fun areContentsTheSame(a: Note, b: Note) = a == b
        }
    }
}
