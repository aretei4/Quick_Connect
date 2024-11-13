package com.khaga.mobile.mokhata

import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.khaga.mobile.mokhata.account.AccountFragment
import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.contact.parseContactDetails
import com.khaga.mobile.mokhata.databinding.ActivityMainBinding
import com.khaga.mobile.mokhata.util.Constants.Companion.CONTACT_INFO
import com.khaga.mobile.mokhata.util.Constants.Companion.CONTACT_PICK_CODE
import com.khaga.mobile.mokhata.util.UserDetails

class MainActivity : BaseActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
       val  navhost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        //
        // Fragment navhost = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main)
        navController = NavHostFragment.findNavController(navhost!!);
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)


    }

    fun setNavLavel(label:String){
        navController.currentDestination!!.label = label
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    fun navigateFragment(navId:Int){
        navController.navigate(navId)
    }
    fun navigateBack(navId:Int){
        navController.popBackStack(navId,true)
     //   navController.navigate(navId)
    }

    override fun onBackPressed(){
        if(navController.currentDestination!!.id == R.id.transactionFragment){
            navigateFragment(R.id.accountFragment)
            return
        }
        super.onBackPressed()
    }
    override fun onActivityResult(reqCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(reqCode,resultCode,data)
        if (resultCode == RESULT_OK){
            //calls when user click a contact from contacts (intent) list
            if (reqCode == CONTACT_PICK_CODE){
                var contactInfo: ContactInfo = parseContactDetails(data)
                UserDetails.SLECTED_CONTACT = contactInfo
                navController.navigate(R.id.transactionFragment,null)

            }
            Toast.makeText(this, "selected is done", Toast.LENGTH_SHORT).show()
        }
        else{
            //cancelled picking contact
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
        }


    }

}