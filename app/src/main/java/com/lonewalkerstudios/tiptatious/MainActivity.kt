package com.lonewalkerstudios.tiptatious

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.lonewalkerstudios.tiptatious.ui.ConvertFragment
import com.lonewalkerstudios.tiptatious.ui.GuideFragment
import com.lonewalkerstudios.tiptatious.ui.SettingsFragment
import com.lonewalkerstudios.tiptatious.ui.TipFragment

const val TAG = "MainActivity"
const val INITIAL_TIP_PERCENT = 15

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var defaultNavBackground: Drawable? = null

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
        defaultNavBackground = bottomNav.background
        bottomNav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, TipFragment(), tagFor(R.id.nav_tip))
                .commitNow()
        }
        // Keep the current tab when the activity is recreated, e.g. after a theme change.
        val tab = savedInstanceState?.getInt(KEY_TAB, R.id.nav_tip) ?: R.id.nav_tip
        bottomNav.selectedItemId = tab
        showTab(tab)
        applyBackground()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, bottomNav.selectedItemId)
    }

    /** Paints the custom background color from Settings, or restores the theme's background. */
    fun applyBackground() {
        val root = findViewById<View>(R.id.main)
        val color = ThemeSettings.backgroundColor(this)
        if (color != null) {
            root.setBackgroundColor(color)
            // Tint the bottom bar a shade lighter or darker than the background so it still stands out.
            val shade = if (ThemeSettings.isDark(color)) Color.WHITE else Color.BLACK
            bottomNav.setBackgroundColor(ColorUtils.blendARGB(color, shade, 0.08f))
        } else {
            root.background = null
            bottomNav.background = defaultNavBackground
        }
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
        R.id.nav_settings -> SettingsFragment()
        else -> TipFragment()
    }

    private fun tagFor(itemId: Int) = "tab_$itemId"

    private companion object {
        const val KEY_TAB = "selected_tab"
        val TABS = listOf(R.id.nav_tip, R.id.nav_convert, R.id.nav_guide, R.id.nav_settings)
    }
}
