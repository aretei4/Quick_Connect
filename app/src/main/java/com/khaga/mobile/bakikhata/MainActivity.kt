package com.khaga.mobile.bakikhata

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.khaga.mobile.bakikhata.account.AccountViewModel
import com.khaga.mobile.bakikhata.contact.ContactInfo
import com.khaga.mobile.bakikhata.contact.parseContactDetails
import com.khaga.mobile.bakikhata.databinding.ActivityMainBinding
import com.khaga.mobile.bakikhata.db.AccountHeadDb
import com.khaga.mobile.bakikhata.util.Constants.Companion.CONTACT_PICK_CODE
import com.khaga.mobile.bakikhata.util.UserDetails

class MainActivity : BaseActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private  lateinit var accViewModel: AccountViewModel
   var businessId:Int = 0
    val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        accViewModel =
            ViewModelProvider(this).get(AccountViewModel::class.java)
        accViewModel.setView(binding.root,this)

        setSupportActionBar(binding.toolbar)
       val  navhost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        //
        // Fragment navhost = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main)
        navController = NavHostFragment.findNavController(navhost!!);

        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.accountFragment) {
                binding.toolbar.navigationIcon = null
            }
            }



        }

fun setBusinessAccount(accHeadList:List<AccountHeadDb>){

    var accList = ArrayList<String>()

    for (accHead in accHeadList){
        accList.add(accHead.accName!!)
    }
    accList.add("add New")
    val adapter = ArrayAdapter(this,android.R.layout.simple_spinner_item,accList)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

    binding.dropdownSpinner.adapter = adapter
    binding.dropdownSpinner.onItemSelectedListener = object:AdapterView.OnItemSelectedListener{
        override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
           // Log.d(TAG,p2.toString()+"  selected "+accList.size)
            if(p2 < (accList.size-1)){
                 businessId = accHeadList.get(p2).achId
                UserDetails.userLoginId = businessId
               // Log.d(TAG,p2.toString()+"  selected id "+businessId)

                navigateFragment(R.id.accountFragment)
            }else{
                businessId = -1
                navigateFragment(R.id.businessEntryFragment)
            }

        }

        override fun onNothingSelected(p0: AdapterView<*>?) {
            Log.d(TAG,"Nothing selected   slected item ")
          //  navigateFragment(R.id.businessEntryFragment)
        }
    }
}

    fun setNavLavel(label:String){
        navController.currentDestination!!.label = label
       // navController.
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
        //    R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    fun navigateFragment(navId:Int){
         if(navId == R.id.accountFragment){
            binding.toolbar.navigationIcon = null
        }

        navController.navigate(navId)
    }
    fun navigateBack(navId:Int){
        navController.popBackStack(navId,true)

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
                accViewModel.isAccExitsOrCreate(contactInfo){ isSuccess, response ->
                    if(isSuccess){
                        UserDetails.SLECTED_ACC = response
                        navController.navigate(R.id.transactionFragment,null)
                        Toast.makeText(this, "selected is done", Toast.LENGTH_SHORT).show()
                    }else{
                        Toast.makeText(this, "Some problem occurs", Toast.LENGTH_SHORT).show()
                    }
                }
            }

        }
        else{
            //cancelled picking contact
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
        }


    }

}