package com.khaga.mobile.quick.distr

import android.os.Bundle
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.databinding.PicklistMainBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.dayend.DayEndFragment

class PicklistActivity : AppCompatActivity() {

    private lateinit var binding: PicklistMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = PicklistMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
      //  requestWindowFeature(Window.FEATURE_SUPPORT_ACTION_BAR);
        // Set toolbar as ActionBar
        setSupportActionBar(binding.toolbar)

        // Set dynamic title using login ID
        val loginId = PreferenceHelper.getLoginId(this)
        val loginName = PreferenceHelper.getLoginName(this)
        supportActionBar?.title = "Welcome, $loginName"
        DELIVEREY_ID = "$loginId"

        // Default fragment
        setupBottomMenu()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DeliverySummaryFragment())
            .commit()
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun setupBottomMenu() {
        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    loadFragment(DeliverySummaryFragment())
                    true
                }

                R.id.nav_dashboard -> {
                    loadFragment(ListFragment())
                    true
                }

                R.id.nav_profile -> {
                    loadFragment(DirectionFragment())
                    true
                }
                R.id.nav_day_rnd -> {
                    loadFragment(DayEndFragment())
                    true
                }

                else -> false
            }
        }
    }
}
