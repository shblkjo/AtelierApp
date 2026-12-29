package ru.mypackege.atelierapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.auth.ChangePasswordRequest
import ru.mypackege.atelierapp.data.remote.MessageResponse
import ru.mypackege.atelierapp.data.remote.RetrofitClient

/**
 * Экран смены пароля текущего пользователя.
 *
 * Проверяет корректность введённых данных и отправляет
 * запрос на обновление пароля на сервер.
 */
class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var currentPasswordEdit: EditText
    private lateinit var newPasswordEdit: EditText
    private lateinit var confirmPasswordEdit: EditText
    private lateinit var statusText: TextView
    private lateinit var saveButton: Button

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        tokenManager = TokenManager(this)

        currentPasswordEdit = findViewById(R.id.currentPasswordEdit)
        newPasswordEdit = findViewById(R.id.newPasswordEdit)
        confirmPasswordEdit = findViewById(R.id.confirmPasswordEdit)
        statusText = findViewById(R.id.changePasswordStatus)
        saveButton = findViewById(R.id.savePasswordButton)

        saveButton.setOnClickListener {
            changePassword()
        }

        findViewById<Button>(R.id.cancelPasswordButton).setOnClickListener {
            finish()
        }
    }

    private fun changePassword() {

        val currentPassword = currentPasswordEdit.text.toString()
        val newPassword = newPasswordEdit.text.toString()
        val confirmPassword = confirmPasswordEdit.text.toString()

        if (currentPassword.isEmpty() ||
            newPassword.isEmpty() ||
            confirmPassword.isEmpty()
        ) {
            statusText.text = "Заполните все поля"
            return
        }

        if (newPassword.length < 6) {
            statusText.text = "Новый пароль должен содержать минимум 6 символов"
            return
        }

        if (newPassword != confirmPassword) {
            statusText.text = "Новые пароли не совпадают"
            return
        }

        val token = tokenManager.getValidToken()

        if (token == null) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        val request = ChangePasswordRequest(
            currentPassword = currentPassword,
            newPassword = newPassword
        )

        saveButton.isEnabled = false
        statusText.text = "Изменение пароля..."

        RetrofitClient.profileApi.changePassword("Bearer $token", request)
            .enqueue(object : Callback<MessageResponse> {

                override fun onResponse(
                    call: Call<MessageResponse>,
                    response: Response<MessageResponse>
                ) {
                    saveButton.isEnabled = true

                    if (response.isSuccessful) {

                        android.widget.Toast.makeText(
                            this@ChangePasswordActivity,
                            "Пароль успешно изменён",
                            android.widget.Toast.LENGTH_LONG
                        ).show()

                        finish()

                    } else {
                        statusText.text = when (response.code()) {
                            400 -> "Неверный текущий пароль или новый пароль не подходит"
                            else -> "Ошибка изменения пароля: ${response.code()}"
                        }
                    }
                }

                override fun onFailure(
                    call: Call<MessageResponse>,
                    t: Throwable
                ) {
                    saveButton.isEnabled = true
                    statusText.text = "Ошибка подключения к серверу"
                }
            })
    }
}