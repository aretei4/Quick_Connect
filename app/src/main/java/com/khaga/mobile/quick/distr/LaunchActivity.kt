package com.khaga.mobile.quick.distr

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.databinding.ActivityLaunchBinding

class LaunchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaunchBinding


    private val loginViewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(
            PicklistRepository()
        )
    }





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaunchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Auto login if already logged in
        if (PreferenceHelper.isLoggedIn(this)) {
            startPicklistScreen()
            return
        }

        setupLoginTypeSwitch()
        setupOtpLogin()
        setupUserPassLogin()

        loginViewModel.loginResponse.observe(this) { response ->

            if (response != null) {

                var userId = response.deliveryId!!
                if(userId.isNullOrBlank()){
                    userId = "0"
                }
                val user_Name = response.deliveryName!!

                PreferenceHelper.setLoggedIn(this, true)
                PreferenceHelper.setLoginId(this, userId)

                PreferenceHelper.setLoggedIn(this, true)
                PreferenceHelper.setLoginName(this, user_Name)

                Toast.makeText(
                    this,
                    "Welcome ${user_Name}",
                    Toast.LENGTH_SHORT
                ).show()

                startPicklistScreen()

            } else {
                Toast.makeText(
                    this,
                    "Invalid username or password",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    }

    // -------------------------------
    // SWITCH LOGIN MODE
    // -------------------------------
    private fun setupLoginTypeSwitch() {
        binding.rgLoginType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == binding.rbOtp.id) {
                binding.layoutOtp.visibility = android.view.View.VISIBLE
                binding.layoutUserPass.visibility = android.view.View.GONE
            } else {
                binding.layoutOtp.visibility = android.view.View.GONE
                binding.layoutUserPass.visibility = android.view.View.VISIBLE
            }
        }
    }

    // -------------------------------
    // OTP LOGIN
    // -------------------------------
    private fun setupOtpLogin() {

        binding.btnSendOtp.setOnClickListener {
            val mobile = binding.etMobile.text.toString()

            if (mobile.length != 10) {
                show("Enter valid mobile number")
                return@setOnClickListener
            }

            sendOtp(mobile)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString()

            if (otp == "1234") {  // dummy OTP success
               // PreferenceHelper.setLoggedIn(this, true)
                //PreferenceHelper.setLoginId(this, binding.etMobile.text.toString())
                val mobile = binding.etMobile.text.toString()
                loginViewModel.login(mobile,mobile)
              //  show("OTP Login Successful")
               // startPicklistScreen()
            } else {
                show("Invalid OTP")
            }
        }
    }

    private fun sendOtp(mobile: String) {
        show("OTP sent to $mobile")
        binding.etOtp.isEnabled = true
        binding.btnVerifyOtp.isEnabled = true
    }

    // -------------------------------
    // USERNAME + PASSWORD LOGIN
    // -------------------------------
    private fun setupUserPassLogin() {

        binding.btnLoginUser.setOnClickListener {

            val user = binding.etUsername.text.toString()
            val pass = binding.etPassword.text.toString()

            if (user.isEmpty()) {
                binding.etUsername.error = "Enter username"
                return@setOnClickListener
            }
            if (pass.isEmpty()) {
                binding.etPassword.error = "Enter password"
                return@setOnClickListener
            }

            // Dummy authentication
            if (user.isNotBlank() && pass.isNotBlank()) {
                PreferenceHelper.setLoggedIn(this, true)
                PreferenceHelper.setLoginId(this, "9535205051")
                show("Login Successful")
                startPicklistScreen()
            } else {
                show("Invalid Username / Password")
            }
        }
    }

    private fun startPicklistScreen() {
        startActivity(Intent(this, PicklistActivity::class.java))
        finish()
    }

    private fun show(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
