package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity

import ru.mypackege.atelierapp.R
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.auth.LoginRequest
import ru.mypackege.atelierapp.data.model.auth.AuthResponse
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import ru.mypackege.atelierapp.ClientHomeActivity
import ru.mypackege.atelierapp.ReceiverHomeActivity
import ru.mypackege.atelierapp.CutterHomeActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
/**
 * Экран входа пользователя в приложение.
 *
 * Выполняет аутентификацию, сохраняет токен и открывает
 * главный экран в соответствии с ролью пользователя.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginSubmitButton: Button
    private lateinit var loginErrorText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        usernameEditText = findViewById(R.id.usernameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginSubmitButton = findViewById(R.id.loginSubmitButton)
        loginErrorText = findViewById(R.id.loginErrorText)

        loginSubmitButton.setOnClickListener {
            login()
        }
    }

    private fun login() {

        val username = usernameEditText.text.toString().trim()
        val password = passwordEditText.text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            loginErrorText.text = "Заполните все поля"
            return
        }

        loginSubmitButton.isEnabled = false
        loginErrorText.text = "Выполняется вход..."

        val request = LoginRequest(
            username = username,
            password = password
        )

        RetrofitClient.authApi.login(request)
            .enqueue(object : Callback<AuthResponse> {

                override fun onResponse(
                    call: Call<AuthResponse>,
                    response: Response<AuthResponse>
                ) {
                    loginSubmitButton.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {

                        val authResponse = response.body()!!

                        TokenManager(this@LoginActivity)
                            .saveAuth(authResponse)

                        openRoleScreen(authResponse.role)

                    } else {
                        loginErrorText.text =
                            "Неверный логин или пароль"
                    }
                }

                override fun onFailure(
                    call: Call<AuthResponse>,
                    t: Throwable
                ) {
                    loginSubmitButton.isEnabled = true
                    loginErrorText.text =
                        "Ошибка подключения к серверу"
                }
            })
    }

    private fun openRoleScreen(role: String) {

        val intent = when (role) {
            "CLIENT" -> Intent(this, ClientHomeActivity::class.java)
            "RECEIVER" -> Intent(this, ReceiverHomeActivity::class.java)
            "CUTTER" -> Intent(this, CutterHomeActivity::class.java)
            else -> {
                loginErrorText.text = "Эта роль недоступна в приложении"
                return
            }
        }

        startActivity(intent)
        finish()
    }
}