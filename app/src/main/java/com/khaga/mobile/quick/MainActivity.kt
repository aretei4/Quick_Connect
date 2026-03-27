package com.khaga.mobile.quick

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.khaga.mobile.quick.account.AccountViewModel
import com.khaga.mobile.quick.contact.ContactInfo
import com.khaga.mobile.quick.contact.parseContactDetails
import com.khaga.mobile.quick.databinding.ActivityMainBinding
import com.khaga.mobile.quick.db.AccountHeadDb
import com.khaga.mobile.quick.util.Constants.Companion.CONTACT_PICK_CODE
import com.khaga.mobile.quick.util.UserDetails

class MainActivity : BaseActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var accViewModel: AccountViewModel

    var businessId: Int = 0
    val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        accViewModel = ViewModelProvider(this)[AccountViewModel::class.java]
        accViewModel.setView(binding.root, this)

        setSupportActionBar(binding.toolbar)
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        navController = NavHostFragment.findNavController(navHost!!)

        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.accountFragment) {
                binding.toolbar.navigationIcon = null
            }
        }
    }

    fun setBusinessAccount(accHeadList: List<AccountHeadDb>) {
        val accList = ArrayList<String>()

        for (accHead in accHeadList) {
            accList.add(accHead.accName!!)
        }

        accList.add("add New")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, accList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.dropdownSpinner.adapter = adapter
        binding.dropdownSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position < accList.size - 1) {
                    businessId = accHeadList[position].achId
                    UserDetails.userLoginId = businessId
                    navigateFragment(R.id.accountFragment)
                } else {
                    businessId = -1
                    navigateFragment(R.id.businessEntryFragment)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                Log.d(TAG, "Nothing selected slected item")
            }
        }
    }

    fun setNavLavel(label: String) {
        navController.currentDestination!!.label = label
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    fun navigateFragment(navId: Int) {
        if (navId == R.id.accountFragment) {
            binding.toolbar.navigationIcon = null
        }

        navController.navigate(navId)
    }

    fun navigateBack(navId: Int) {
        navController.popBackStack(navId, true)
    }

    override fun onBackPressed() {
        if (navController.currentDestination!!.id == R.id.transactionFragment) {
            navigateFragment(R.id.accountFragment)
            return
        }
        super.onBackPressed()
    }

    override fun onActivityResult(reqCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(reqCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            // calls when user click a contact from contacts (intent) list
            if (reqCode == CONTACT_PICK_CODE) {
                val contactInfo: ContactInfo = parseContactDetails(data)
                UserDetails.SLECTED_CONTACT = contactInfo

                accViewModel.isAccExitsOrCreate(contactInfo) { isSuccess, response ->
                    if (isSuccess) {
                        UserDetails.SLECTED_ACC = response
                        navController.navigate(R.id.transactionFragment, null)
                        Toast.makeText(this, "selected is done", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Some problem occurs", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            // cancelled picking contact
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show()
        }
    }
}
