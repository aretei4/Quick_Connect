package com.khaga.mobile.quick.distr

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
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

        // Default fragment — show new (status-9) assignments first
        setupBottomMenu()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ListFragment())
            .commit()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout") { _, _ ->
                        PreferenceHelper.setLoggedIn(this, false)
                        PreferenceHelper.setLoginId(this, "")
                        PreferenceHelper.setLoginName(this, "")
                        startActivity(Intent(this, LaunchActivity::class.java))
                        finish()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun navigateToDashboard() {
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    fun navigateToList(filter: String) {
        binding.bottomNavigation.selectedItemId = R.id.nav_home
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ListFragment.newInstance(filter))
            .commit()
    }

    private fun setupBottomMenu() {
        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    loadFragment(DeliverySummaryFragment())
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
