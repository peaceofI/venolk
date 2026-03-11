package com.study.barakahfocus.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.study.barakahfocus.R
import com.study.barakahfocus.databinding.ActivityOnboardingBinding
import com.study.barakahfocus.ui.MainActivity
import com.study.barakahfocus.ui.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {
    private lateinit var b: ActivityOnboardingBinding
    private val vm: MainViewModel by viewModels()

    data class Page(val title: String, val desc: String, val icon: Int, val bg: Int)

    private val pages = listOf(
        Page("🎯 Focus & Study",       "Use Pomodoro technique to study smarter. Every session logged automatically.",   R.drawable.ic_timer,     R.color.onboarding_1),
        Page("🃏 Smart Flashcards",    "SM-2 spaced repetition shows you cards at exactly the right time.",              R.drawable.ic_flashcard, R.color.onboarding_2),
        Page("🕌 Stay Connected",      "Never miss a prayer. Accurate prayer times and Azan reminders daily.",           R.drawable.ic_mosque,    R.color.onboarding_3)
    )

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.viewPager.adapter = Adapter(pages)
        TabLayoutMediator(b.tabDots, b.viewPager) { _, _ -> }.attach()

        b.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(pos: Int) {
                b.btnNext.text = if (pos == pages.lastIndex) "Get Started →" else "Next →"
            }
        })

        b.btnNext.setOnClickListener {
            if (b.viewPager.currentItem < pages.lastIndex) b.viewPager.currentItem++
            else finish()
        }
        b.btnSkip.setOnClickListener { finish() }
    }

    private fun finish() {
        lifecycleScope.launch {
            vm.setOnboardingSeen()
            startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
            this@OnboardingActivity.finish()
        }
    }
}

class Adapter(private val pages: List<OnboardingActivity.Page>) :
    RecyclerView.Adapter<Adapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v)

    override fun onCreateViewHolder(p: ViewGroup, vt: Int) =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_onboarding_page, p, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val page = pages[pos]
        h.itemView.setBackgroundResource(page.bg)
        h.itemView.findViewById<TextView>(R.id.tvPageTitle).text = page.title
        h.itemView.findViewById<TextView>(R.id.tvPageDesc).text  = page.desc
        h.itemView.findViewById<ImageView>(R.id.ivPageIcon).setImageResource(page.icon)
    }

    override fun getItemCount() = pages.size
}
