package com.lonewalkerstudios.tiptatious

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.lonewalkerstudios.tiptatious.ui.ConvertFragment
import com.lonewalkerstudios.tiptatious.ui.GuideFragment
import com.lonewalkerstudios.tiptatious.ui.TipFragment

const val TAG = "MainActivity"
const val INITIAL_TIP_PERCENT = 15

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        bottomNav = findViewById(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, TipFragment(), tagFor(R.id.nav_tip))
                .commitNow()
        }
        showTab(bottomNav.selectedItemId)
    }

    /** Switches to the given tab, e.g. after picking a country in the guide. */
    fun selectTab(itemId: Int) {
        bottomNav.selectedItemId = itemId
    }

    private fun showTab(itemId: Int) {
        val fm = supportFragmentManager
        val tx = fm.beginTransaction()
        TABS.forEach { id ->
            val existing = fm.findFragmentByTag(tagFor(id))
            when {
                id == itemId && existing == null ->
                    tx.add(R.id.fragmentContainer, createFragment(id), tagFor(id))
                id == itemId -> tx.show(existing!!)
                existing != null -> tx.hide(existing)
            }
        }
        tx.commitNow()
    }

    private fun createFragment(itemId: Int): Fragment = when (itemId) {
        R.id.nav_convert -> ConvertFragment()
        R.id.nav_guide -> GuideFragment()
        else -> TipFragment()
    }

    private fun tagFor(itemId: Int) = "tab_$itemId"

    private companion object {
        val TABS = listOf(R.id.nav_tip, R.id.nav_convert, R.id.nav_guide)
    }
}
