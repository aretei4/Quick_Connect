package com.khaga.mobile.bakikhata.distr

import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.databinding.PicklistMainBinding



import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.khaga.mobile.bakikhata.distr.Constants_Distr.DELIVEREY_ID


class PicklistActivity : AppCompatActivity() {

    private lateinit var binding: PicklistMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = PicklistMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Set toolbar as ActionBar
        setSupportActionBar(binding.toolbar)

        // Set dynamic title using login ID
        val loginId = PreferenceHelper.getLoginId(this)
        val loginName = PreferenceHelper.getLoginName(this)
        supportActionBar?.title = "Welcome, $loginName"
        DELIVEREY_ID = ""+loginId
        // Default fragment
        buttomMenu()
        supportFragmentManager.beginTransaction()
           // .replace(R.id.fragmentContainer, ListFragment())
            .replace(R.id.fragmentContainer, DeliverySummaryFragment())
            .commit()
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
    fun buttomMenu(){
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
                    loadFragment(ListFragment())
                    true
                }
                else -> false
            }
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    // ✅ Handle toolbar menu clicks
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            R.id.menu_picklist -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ListFragment())
                    .commit()
                true
            }

            R.id.menu_update_customer -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, DirectionFragment())
                    .addToBackStack(null)
                    .commit()
                true
            }

            R.id.action_logout -> {
                PreferenceHelper.logout(this)
                startActivity(Intent(this, LaunchActivity::class.java))
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

}
