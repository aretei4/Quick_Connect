package com.khaga.mobile.quick.distr

import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.khaga.mobile.quick.distr.valid.Lce
import com.khaga.mobile.quick.distr.valid.StorekeeperMainActivity
import com.khaga.mobile.quick.distr.valid.StorekeeperRepository
import com.khaga.mobile.quick.distr.valid.StorekeeperViewModel
import com.khaga.mobile.quick.distr.valid.StorekeeperViewModelFactory

/**
 * Wires up the username/password login block inside LaunchActivity.
 * Authenticates via /api/auth/login and navigates to StorekeeperMainActivity on success.
 */
class UserPassLoginHelper(
    private val activity: AppCompatActivity,
    private val etUsername: EditText,
    private val etPassword: EditText,
    private val btnLogin: Button,
    private val progress: ProgressBar
) {

    private val viewModel: StorekeeperViewModel by lazy {
        ViewModelProvider(
            activity,
            StorekeeperViewModelFactory(StorekeeperRepository())
        )[StorekeeperViewModel::class.java]
    }

    fun setup() {
        btnLogin.setOnClickListener {
            val user = etUsername.text.toString().trim()
            val pass = etPassword.text.toString()
            if (user.isEmpty()) { etUsername.error = "Enter username"; return@setOnClickListener }
            if (pass.isEmpty()) { etPassword.error = "Enter password"; return@setOnClickListener }
            viewModel.login(user, pass)
        }

        viewModel.auth.observe(activity) { lce ->
            when (lce) {
                is Lce.Loading -> {
                    progress.visibility  = View.VISIBLE
                    btnLogin.isEnabled   = false
                }
                is Lce.Success -> {
                    progress.visibility = View.GONE
                    btnLogin.isEnabled  = true
                    val token = lce.data.token ?: ""
                    if (token.isBlank()) {
                        toast("Login failed: no token received")
                        return@observe
                    }
                    activity.startActivity(
                        Intent(activity, StorekeeperMainActivity::class.java).apply {
                            putExtra("token",    token)
                            putExtra("username", lce.data.username ?: "")
                            putExtra("fullName", lce.data.fullName ?: "")
                        }
                    )
                }
                is Lce.Error -> {
                    progress.visibility = View.GONE
                    btnLogin.isEnabled  = true
                    toast(lce.msg)
                }
            }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
}
