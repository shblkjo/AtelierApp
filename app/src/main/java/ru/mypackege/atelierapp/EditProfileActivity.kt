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
import ru.mypackege.atelierapp.data.model.auth.ProfileResponse
import ru.mypackege.atelierapp.data.model.auth.ProfileUpdateRequest
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран редактирования профиля текущего пользователя.
 *
 * Загружает личные данные с сервера, валидирует поля
 * и отправляет изменения на обновление профиля.
 */
class EditProfileActivity : AppCompatActivity() {

    private lateinit var lastNameEdit: EditText
    private lateinit var firstNameEdit: EditText
    private lateinit var middleNameEdit: EditText
    private lateinit var emailEdit: EditText
    private lateinit var phoneEdit: EditText
    private lateinit var statusText: TextView
    private lateinit var saveButton: Button

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        tokenManager = TokenManager(this)

        lastNameEdit = findViewById(R.id.editLastName)
        firstNameEdit = findViewById(R.id.editFirstName)
        middleNameEdit = findViewById(R.id.editMiddleName)
        emailEdit = findViewById(R.id.editEmail)
        phoneEdit = findViewById(R.id.editPhone)
        statusText = findViewById(R.id.editProfileStatus)
        saveButton = findViewById(R.id.saveProfileButton)

        loadProfile()

        saveButton.setOnClickListener {
            saveProfile()
        }

        findViewById<Button>(R.id.cancelProfileButton).setOnClickListener {
            finish()
        }
    }

    private fun loadProfile() {

        val token = tokenManager.getValidToken()

        if (token == null) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        statusText.text = "Загрузка данных..."

        RetrofitClient.profileApi.getProfile("Bearer $token")
            .enqueue(object : Callback<ProfileResponse> {

                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        val user = response.body()!!

                        lastNameEdit.setText(user.lastName)
                        firstNameEdit.setText(user.firstName)
                        middleNameEdit.setText(user.middleName ?: "")
                        emailEdit.setText(user.email ?: "")
                        phoneEdit.setText(user.phone ?: "")

                        statusText.text = ""

                    } else {
                        statusText.text = "Ошибка загрузки данных"
                    }
                }

                override fun onFailure(
                    call: Call<ProfileResponse>,
                    t: Throwable
                ) {
                    statusText.text = "Ошибка подключения к серверу"
                }
            })
    }

    private fun saveProfile() {

        val lastName = lastNameEdit.text.toString().trim()
        val firstName = firstNameEdit.text.toString().trim()

        if (lastName.isEmpty() || firstName.isEmpty()) {
            statusText.text = "Заполните фамилию и имя"
            return
        }

        val email = emailEdit.text.toString().trim()

        if (email.isNotEmpty() && !EmailValidator.isValid(email)) {
            statusText.text = "Введите корректный адрес электронной почты"
            return
        }

        val token = tokenManager.getValidToken()

        if (token == null) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        val request = ProfileUpdateRequest(
            lastName = lastName,
            firstName = firstName,
            middleName = middleNameEdit.text.toString().trim().ifEmpty { null },
            email = email.ifEmpty { null },
            phone = phoneEdit.text.toString().trim().ifEmpty { null }
        )

        saveButton.isEnabled = false
        statusText.text = "Сохранение..."

        RetrofitClient.profileApi.updateProfile("Bearer $token", request)
            .enqueue(object : Callback<ProfileResponse> {

                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {
                    saveButton.isEnabled = true

                    if (response.isSuccessful) {
                        statusText.text = "Данные успешно сохранены"

                        android.widget.Toast.makeText(
                            this@EditProfileActivity,
                            "Профиль обновлён",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {
                        statusText.text = when (response.code()) {
                            400 -> "Проверьте правильность введённых данных"
                            409 -> "Этот e-mail уже используется"
                            else -> "Ошибка сохранения: ${response.code()}"
                        }
                    }
                }

                override fun onFailure(
                    call: Call<ProfileResponse>,
                    t: Throwable
                ) {
                    saveButton.isEnabled = true
                    statusText.text = "Ошибка подключения к серверу"
                }
            })
    }
}