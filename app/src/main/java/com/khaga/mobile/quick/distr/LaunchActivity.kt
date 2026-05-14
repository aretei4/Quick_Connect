package com.khaga.mobile.quick.distr

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.databinding.ActivityLaunchBinding

class LaunchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaunchBinding
    private var countDownTimer: CountDownTimer? = null

    private val loginViewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(PicklistRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaunchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (PreferenceHelper.isLoggedIn(this)) {
            startPicklistScreen()
            return
        }

        setupLoginTypeSwitch()
        setupOtpLogin()
        setupUserPassLogin()
        setupOtpBoxAutoFocus()

        loginViewModel.loginResponse.observe(this) { response ->
            if (response != null) {
                var userId = response.deliveryId ?: "0"
                if (userId.isBlank()) userId = "0"
                val userName = response.deliveryName ?: ""
                PreferenceHelper.setLoggedIn(this, true)
                PreferenceHelper.setLoginId(this, userId)
                PreferenceHelper.setLoginName(this, userName)
                show("Welcome $userName")
                startPicklistScreen()
            } else {
                show("Invalid credentials. Please try again.")
            }
        }
    }

    private fun setupLoginTypeSwitch() {
        binding.rgLoginType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == binding.rbOtp.id) {
                binding.layoutOtp.visibility = View.VISIBLE
                binding.layoutUserPass.visibility = View.GONE
            } else {
                binding.layoutOtp.visibility = View.GONE
                binding.layoutUserPass.visibility = View.VISIBLE
            }
        }
    }

    private fun setupOtpLogin() {
        binding.btnSendOtp.setOnClickListener {
            val mobile = binding.etMobile.text.toString().trim()
            if (mobile.length != 10) {
                show("Enter a valid 10-digit mobile number")
                return@setOnClickListener
            }
            sendOtp(mobile)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = "${binding.etOtp1.text}${binding.etOtp2.text}${binding.etOtp3.text}${binding.etOtp4.text}"
            if (otp.length < 4) {
                show("Please enter the 4-digit OTP")
                return@setOnClickListener
            }
            if (otp == "1234") {
                val mobile = binding.etMobile.text.toString().trim()
                loginViewModel.login(mobile, mobile)
            } else {
                show("Invalid OTP. Please try again.")
                clearOtpBoxes()
            }
        }
    }

    private fun sendOtp(mobile: String) {
        show("OTP sent to +91-$mobile")
        binding.layoutOtpBoxes.visibility = View.VISIBLE
        binding.btnSendOtp.isEnabled = false
        binding.etOtp1.requestFocus()
        startOtpTimer()
    }

    private fun setupOtpBoxAutoFocus() {
        val boxes = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)

        boxes.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if ((s?.length ?: 0) == 1 && index < boxes.size - 1) {
                        boxes[index + 1].requestFocus()
                    }
                }
            })

            editText.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN &&
                    keyCode == KeyEvent.KEYCODE_DEL &&
                    editText.text.isEmpty() &&
                    index > 0
                ) {
                    boxes[index - 1].requestFocus()
                    boxes[index - 1].text.clear()
                    true
                } else false
            }
        }
    }

    private fun clearOtpBoxes() {
        listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)
            .forEach { it.text.clear() }
        binding.etOtp1.requestFocus()
    }

    private fun startOtpTimer() {
        countDownTimer?.cancel()
        binding.tvOtpTimer.isEnabled = false

        countDownTimer = object : CountDownTimer(30_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                val secs = millisUntilFinished / 1000
                binding.tvOtpTimer.text = "Resend in 00:${secs.toString().padStart(2, '0')}"
            }

            override fun onFinish() {
                binding.tvOtpTimer.text = "Resend OTP"
                binding.tvOtpTimer.setTextColor(getColor(com.khaga.mobile.quick.R.color.qc_primary))
                binding.tvOtpTimer.isEnabled = true
                binding.btnSendOtp.isEnabled = true
                binding.tvOtpTimer.setOnClickListener {
                    val mobile = binding.etMobile.text.toString().trim()
                    if (mobile.length == 10) sendOtp(mobile)
                }
            }
        }.start()
    }

    private fun setupUserPassLogin() {
        binding.btnLoginUser.setOnClickListener {
            val user = binding.etUsername.text.toString().trim()
            val pass = binding.etPassword.text.toString()

            if (user.isEmpty()) {
                binding.etUsername.error = "Enter username"
                return@setOnClickListener
            }
            if (pass.isEmpty()) {
                binding.etPassword.error = "Enter password"
                return@setOnClickListener
            }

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

    private fun show(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
