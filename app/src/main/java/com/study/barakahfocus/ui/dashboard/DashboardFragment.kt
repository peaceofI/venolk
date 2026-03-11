package com.study.barakahfocus.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.study.barakahfocus.data.model.IslamicQuotes
import com.study.barakahfocus.data.model.LevelSystem
import com.study.barakahfocus.databinding.FragmentDashboardBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class DashboardFragment : Fragment() {
    private var _b: FragmentDashboardBinding? = null
    private val b get() = _b!!
    private val vm: DashboardViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentDashboardBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)

        b.tvQuote.text = IslamicQuotes.getForToday()
        b.tvDate.text  = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())

        b.swipeRefresh.setOnRefreshListener { b.swipeRefresh.isRefreshing = false }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.todayMinutes.collectLatest { min ->
                b.tvTodayMinutes.text = "${min / 60}h ${min % 60}m"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            vm.stats.collectLatest { stats ->
                stats ?: return@collectLatest
                b.tvStreak.text = "${stats.currentStreak} days"
                b.tvPoints.text = "${stats.totalPoints} pts"
                val name = stats.studentName
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val greeting = when { hour < 12 -> "Good morning" hour < 17 -> "Good afternoon" else -> "Good evening" }
                b.tvGreeting.text = "$greeting, $name! 🌿"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            vm.dueCount.collectLatest { b.tvCardsDue.text = it.toString() }
        }

        b.btnStartFocus.setOnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                com.study.barakahfocus.R.id.bottom_navigation
            ).selectedItemId = com.study.barakahfocus.R.id.navigation_pomodoro
        }
        b.btnReviewCards.setOnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                com.study.barakahfocus.R.id.bottom_navigation
            ).selectedItemId = com.study.barakahfocus.R.id.navigation_flashcards
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
