package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity

import ru.mypackege.atelierapp.R
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.auth.AuthResponse
import ru.mypackege.atelierapp.data.model.auth.RegisterRequest
import ru.mypackege.atelierapp.data.remote.MessageResponse
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import ru.mypackege.atelierapp.ClientHomeActivity

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
/**
 * Экран регистрации нового клиента ателье.
 *
 * Отправляет код подтверждения на e-mail, проверяет
 * данные формы, регистрирует аккаунт и сохраняет токен.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var lastNameEditText: EditText
    private lateinit var firstNameEditText: EditText
    private lateinit var middleNameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var verificationCodeEditText: EditText

    private lateinit var sendCodeButton: Button
    private lateinit var registerSubmitButton: Button
    private lateinit var registerErrorText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        lastNameEditText = findViewById(R.id.lastNameEditText)
        firstNameEditText = findViewById(R.id.firstNameEditText)
        middleNameEditText = findViewById(R.id.middleNameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        phoneEditText = findViewById(R.id.phoneEditText)

        usernameEditText =
            findViewById(R.id.registerUsernameEditText)

        passwordEditText =
            findViewById(R.id.registerPasswordEditText)

        verificationCodeEditText =
            findViewById(R.id.verificationCodeEditText)

        sendCodeButton = findViewById(R.id.sendCodeButton)
        registerSubmitButton =
            findViewById(R.id.registerSubmitButton)

        registerErrorText =
            findViewById(R.id.registerErrorText)

        sendCodeButton.setOnClickListener {
            sendCode()
        }

        registerSubmitButton.setOnClickListener {
            register()
        }
    }

    private fun sendCode() {

        val email = emailEditText.text.toString().trim()

        if (email.isEmpty()) {
            registerErrorText.text = "Введите электронную почту"
            return
        }

        if (!EmailValidator.isValid(email)) {
            registerErrorText.text = "Введите корректный адрес электронной почты"
            return
        }

        sendCodeButton.isEnabled = false
        registerErrorText.text = "Отправка кода..."

        RetrofitClient.authApi.sendCode(email)
            .enqueue(object : Callback<MessageResponse> {

                override fun onResponse(
                    call: Call<MessageResponse>,
                    response: Response<MessageResponse>
                ) {
                    sendCodeButton.isEnabled = true

                    if (response.isSuccessful) {
                        registerErrorText.text =
                            response.body()?.message
                                ?: "Код отправлен на почту"
                    } else {
                        registerErrorText.text =
                            "Не удалось отправить код. Попробуйте позже"
                    }
                }

                override fun onFailure(
                    call: Call<MessageResponse>,
                    t: Throwable
                ) {
                    sendCodeButton.isEnabled = true
                    registerErrorText.text =
                        "Ошибка подключения к серверу"
                }
            })
    }

    private fun register() {

        val lastName = lastNameEditText.text.toString().trim()
        val firstName = firstNameEditText.text.toString().trim()
        val middleName = middleNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val username = usernameEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        val code = verificationCodeEditText.text.toString().trim()

        if (lastName.isEmpty() ||
            firstName.isEmpty() ||
            email.isEmpty() ||
            username.isEmpty() ||
            password.isEmpty() ||
            code.isEmpty()
        ) {
            registerErrorText.text = "Заполните обязательные поля"
            return
        }

        if (!EmailValidator.isValid(email)) {
            registerErrorText.text = "Введите корректный адрес электронной почты"
            return
        }

        if (password.length < 8) {
            registerErrorText.text =
                "Пароль должен содержать не менее 8 символов"
            return
        }

        if (code.length != 6) {
            registerErrorText.text =
                "Введите шестизначный код"
            return
        }

        val request = RegisterRequest(
            username = username,
            password = password,
            lastName = lastName,
            firstName = firstName,
            middleName = middleName.ifEmpty { null },
            email = email,
            phone = phone.ifEmpty { null },
            verificationCode = code
        )

        registerSubmitButton.isEnabled = false
        registerErrorText.text = "Регистрация..."

        RetrofitClient.authApi.register(request)
            .enqueue(object : Callback<AuthResponse> {

                override fun onResponse(
                    call: Call<AuthResponse>,
                    response: Response<AuthResponse>
                ) {
                    registerSubmitButton.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {

                        val authResponse = response.body()!!

                        TokenManager(this@RegisterActivity)
                            .saveAuth(authResponse)

                        startActivity(
                            Intent(
                                this@RegisterActivity,
                                ClientHomeActivity::class.java
                            )
                        )

                        finish()

                    } else {
                        registerErrorText.text =
                            "Ошибка регистрации. Проверьте данные и код"
                    }
                }

                override fun onFailure(
                    call: Call<AuthResponse>,
                    t: Throwable
                ) {
                    registerSubmitButton.isEnabled = true
                    registerErrorText.text =
                        "Ошибка подключения к серверу"
                }
            })
    }
}