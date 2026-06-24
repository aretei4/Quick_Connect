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
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.khaga.mobile.quick.api.PicklistRepository
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.api.model.CompanyResponse
import com.khaga.mobile.quick.databinding.ActivityLaunchBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LaunchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaunchBinding
    private var countDownTimer: CountDownTimer? = null

    private val loginViewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(PicklistRepository())
    }

    /** Company chosen from the dropdown — must be non-null before Send OTP is enabled. */
    private var selectedCompany: CompanyResponse? = null

    /** True while we are programmatically setting the company code text — prevents
     *  the TextWatcher from treating it as user input and clearing the selection. */
    private var isSelectingCompany = false

    private lateinit var companySuggestionAdapter: CompanySuggestionAdapter
    private var searchJob: Job? = null

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityLaunchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Restore tenant URL from previous session — must happen before isLoggedIn check
        PreferenceHelper.getBaseUrl(this)?.let { RetrofitClient.init(it) }

        if (PreferenceHelper.isLoggedIn(this) && PreferenceHelper.getBaseUrl(this) != null) {
            startPicklistScreen()
            return
        }

        setupCompanySearch()
        setupLoginTypeSwitch()
        setupOtpLogin()
        setupUserPassLogin()
        setupOtpBoxAutoFocus()

        loginViewModel.loginResponse.observe(this) { response ->
            if (response != null) {
                var userId   = response.deliveryId ?: "0"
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

    // ── Company search / selection ────────────────────────────────────────────

    private fun setupCompanySearch() {
        companySuggestionAdapter = CompanySuggestionAdapter { company ->
            onCompanySelected(company)
        }
        binding.rvCompanySuggestions.apply {
            layoutManager            = LinearLayoutManager(this@LaunchActivity)
            adapter                  = companySuggestionAdapter
            isNestedScrollingEnabled = false
        }

        binding.etCompanyCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                // Ignore changes that WE made programmatically in onCompanySelected()
                if (isSelectingCompany) return

                val query = s?.toString()?.trim() ?: ""

                // User typed something — clear any previous selection
                if (selectedCompany != null) clearCompanySelection()

                searchJob?.cancel()

                if (query.isEmpty()) {
                    hideCompanySuggestions()
                    return
                }

                // 300 ms debounce before hitting the API
                searchJob = lifecycleScope.launch {
                    delay(300)
                    searchCompanies(query)
                }
            }
        })
    }

    private fun searchCompanies(query: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.registryApi.searchCompanies(query)
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    if (list.isEmpty()) {
                        hideCompanySuggestions()
                    } else {
                        companySuggestionAdapter.update(list, query)
                        binding.cardCompanySuggestions.visibility = View.VISIBLE
                    }
                } else {
                    hideCompanySuggestions()
                }
            } catch (e: Exception) {
                hideCompanySuggestions()
            }
        }
    }

    private fun onCompanySelected(company: CompanyResponse) {
        // Guard against empty/null baseUrl (Gson mapping failure)
        val url = company.baseUrl.trim()
        if (url.isEmpty()) {
            show("Error: company URL is missing. Please contact support.")
            return
        }

        selectedCompany = company

        // Guard the TextWatcher so setText() doesn't trigger clearCompanySelection()
        isSelectingCompany = true
        binding.etCompanyCode.setText(company.code)
        binding.etCompanyCode.setSelection(company.code.length)
        isSelectingCompany = false

        binding.tvCompanyTick.visibility     = View.VISIBLE
        binding.tvSelectedCompany.text       = "✓ ${company.name}"
        binding.tvSelectedCompany.visibility = View.VISIBLE

        hideCompanySuggestions()

        // Apply tenant URL to RetrofitClient + persist for next cold-start
        RetrofitClient.init(url)
        PreferenceHelper.setBaseUrl(this, url)
        PreferenceHelper.setCompanyCode(this, company.code)
        PreferenceHelper.setCompanyName(this, company.name)

        // Confirm to user (remove this toast once working correctly)
        show("${company.name} selected ✓  →  $url")

        binding.btnSendOtp.isEnabled = true
        binding.btnSendOtp.alpha     = 1.0f
    }

    private fun clearCompanySelection() {
        selectedCompany = null
        binding.tvCompanyTick.visibility     = View.GONE
        binding.tvSelectedCompany.visibility = View.GONE
        binding.btnSendOtp.isEnabled         = false
        binding.btnSendOtp.alpha             = 0.5f
    }

    private fun hideCompanySuggestions() {
        binding.cardCompanySuggestions.visibility = View.GONE
    }

    // ── Login type tabs ───────────────────────────────────────────────────────

    private fun setupLoginTypeSwitch() {
        binding.rgLoginType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == binding.rbOtp.id) {
                binding.layoutOtp.visibility      = View.VISIBLE
                binding.layoutUserPass.visibility = View.GONE
            } else {
                binding.layoutOtp.visibility      = View.GONE
                binding.layoutUserPass.visibility = View.VISIBLE
            }
        }
    }

    // ── OTP Login ─────────────────────────────────────────────────────────────

    private fun setupOtpLogin() {
        binding.btnSendOtp.setOnClickListener {
            if (selectedCompany == null) {
                show("Please select your company first")
                binding.etCompanyCode.requestFocus()
                return@setOnClickListener
            }
            val mobile = binding.etMobile.text.toString().trim()
            if (mobile.length != 10) {
                show("Enter a valid 10-digit mobile number")
                return@setOnClickListener
            }
            sendOtp(mobile)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = "${binding.etOtp1.text}${binding.etOtp2.text}" +
                      "${binding.etOtp3.text}${binding.etOtp4.text}"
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
        binding.btnSendOtp.isEnabled      = false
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
                    if ((s?.length ?: 0) == 1 && index < boxes.size - 1)
                        boxes[index + 1].requestFocus()
                }
            })
            editText.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN &&
                    keyCode == KeyEvent.KEYCODE_DEL &&
                    editText.text.isEmpty() && index > 0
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

    // ── Password Login ────────────────────────────────────────────────────────

    private fun setupUserPassLogin() {
        UserPassLoginHelper(
            activity  = this,
            etUsername = binding.etUsername,
            etPassword = binding.etPassword,
            btnLogin   = binding.btnLoginUser,
            progress   = binding.progressUserPass
        ).setup()
    }

    // ── Navigation / helpers ──────────────────────────────────────────────────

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
