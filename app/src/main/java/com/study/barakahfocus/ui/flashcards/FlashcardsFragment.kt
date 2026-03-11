package com.study.barakahfocus.ui.flashcards

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.study.barakahfocus.databinding.FragmentFlashcardsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FlashcardsFragment : Fragment() {
    private var _b: FragmentFlashcardsBinding? = null
    private val b get() = _b!!
    private val vm: FlashcardsViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentFlashcardsBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)
        b.tabLayoutCards.addTab(b.tabLayoutCards.newTab().setText("Review"))
        b.tabLayoutCards.addTab(b.tabLayoutCards.newTab().setText("All Cards"))
        b.tabLayoutCards.addTab(b.tabLayoutCards.newTab().setText("Add Card"))
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
