package com.study.barakahfocus.ui.pomodoro

import android.content.*
import android.os.Bundle
import android.os.IBinder
import android.view.*
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.study.barakahfocus.R
import com.study.barakahfocus.databinding.FragmentPomodoroBinding
import com.study.barakahfocus.utils.PomodoroTimerService
import com.study.barakahfocus.utils.SoundManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PomodoroFragment : Fragment() {
    private var _b: FragmentPomodoroBinding? = null
    private val b get() = _b!!
    private val vm: PomodoroViewModel by viewModels()
    @Inject lateinit var soundManager: SoundManager

    private var timerService: PomodoroTimerService? = null
    private var bound = false

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(n: ComponentName?, binder: IBinder?) {
            timerService = (binder as? PomodoroTimerService.TimerBinder)?.get()
            bound = true; observeTimer()
        }
        override fun onServiceDisconnected(n: ComponentName?) { timerService = null; bound = false }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentPomodoroBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(v: View, s: Bundle?) {
        super.onViewCreated(v, s)

        // Bind to timer service
        requireContext().bindService(
            Intent(requireContext(), PomodoroTimerService::class.java), conn, Context.BIND_AUTO_CREATE)

        // Sound spinner
        val labels = soundManager.soundLabels.map { it.first }
        b.spinnerSound.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, labels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        b.btnStartPause.setOnClickListener {
            val svc = timerService ?: return@setOnClickListener
            if (svc.running.value) svc.pause() else {
                if (svc.leftMs <= 0L) {
                    val focusMs = vm.focusMs
                    // Set sound
                    val soundName = soundManager.soundLabels[b.spinnerSound.selectedItemPosition].second
                    svc.soundRes = soundManager.getRes(soundName)
                    svc.start(focusMs)
                } else svc.resume()
            }
        }
        b.btnReset.setOnClickListener { timerService?.reset() }
        b.btnSkip.setOnClickListener  { timerService?.skip() }
    }

    private fun observeTimer() {
        val svc = timerService ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            svc.remaining.collectLatest { ms ->
                val total = svc.totalMs.coerceAtLeast(1)
                val sweep = ((total - ms).toFloat() / total) * 360f
                b.timerArcView.setSweep(sweep)
                b.tvTimerDisplay.text = "%02d:%02d".format(ms / 60000, (ms % 60000) / 1000)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            svc.running.collectLatest { running ->
                b.btnStartPause.text = if (running) "Pause" else "Start"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            svc.sessionType.collectLatest { type ->
                b.tvSessionType.text = when (type) {
                    PomodoroTimerService.FOCUS       -> "🎯 Focus Session"
                    PomodoroTimerService.SHORT_BREAK -> "☕ Short Break"
                    PomodoroTimerService.LONG_BREAK  -> "😴 Long Break"
                    else -> type
                }
                val color = requireContext().getColor(when (type) {
                    PomodoroTimerService.FOCUS       -> R.color.timer_focus
                    PomodoroTimerService.SHORT_BREAK -> R.color.timer_break
                    else                             -> R.color.timer_long_break
                })
                b.timerArcView.animateColor(color)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            svc.completed.collectLatest { done ->
                if (done) {
                    vm.saveSession(svc.totalMs, svc.sessionType.value)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (bound) { requireContext().unbindService(conn); bound = false }
        _b = null
    }
}
