package com.khaga.mobile.bakikhata.distr


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.khaga.mobile.bakikhata.databinding.ActivityLaunchBinding


class LaunchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaunchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaunchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Skip login if already logged in
        if (PreferenceHelper.isLoggedIn(this)) {
            startActivity(Intent(this, PicklistActivity::class.java))
            finish()
            return
        }

        binding.btnSendOtp.setOnClickListener {
            val mobile = binding.etMobile.text.toString()
            if (mobile.length == 10) {
                sendOtp(mobile)
            } else {
                Toast.makeText(this, "Enter valid mobile number", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString()
            if (otp == "1234") { // simulate success
                val loginId = binding.etMobile.text.toString()
                PreferenceHelper.setLoggedIn(this, true)
                PreferenceHelper.setLoginId(this, loginId)

                Toast.makeText(this, "Login success", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, PicklistActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendOtp(mobile: String) {
        // Simulate OTP API
        Toast.makeText(this, "OTP sent to $mobile", Toast.LENGTH_SHORT).show()
        binding.etOtp.isEnabled = true
        binding.btnVerifyOtp.isEnabled = true
    }
}
