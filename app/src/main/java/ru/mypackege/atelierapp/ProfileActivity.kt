package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.auth.ProfileResponse
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран просмотра профиля авторизованного пользователя.
 *
 * Отображает контактные данные и открывает экраны
 * редактирования профиля или смены пароля.
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var usernameText: TextView
    private lateinit var nameText: TextView
    private lateinit var emailText: TextView
    private lateinit var phoneText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tokenManager = TokenManager(this)

        progressBar = findViewById(R.id.profileProgressBar)
        statusText = findViewById(R.id.profileStatusText)
        usernameText = findViewById(R.id.profileUsername)
        nameText = findViewById(R.id.profileName)
        emailText = findViewById(R.id.profileEmail)
        phoneText = findViewById(R.id.profilePhone)

        findViewById<Button>(R.id.editProfileButton).setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        findViewById<Button>(R.id.changePasswordButton).setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        findViewById<Button>(R.id.profileBackButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {

        val token = tokenManager.getValidToken()

        if (token == null) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        progressBar.visibility = View.VISIBLE
        statusText.text = "Загрузка профиля..."

        RetrofitClient.profileApi.getProfile("Bearer $token")
            .enqueue(object : Callback<ProfileResponse> {

                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body() != null) {
                        showProfile(response.body()!!)
                        statusText.text = ""
                    } else {
                        statusText.text =
                            "Не удалось загрузить профиль: ${response.code()}"
                    }
                }

                override fun onFailure(
                    call: Call<ProfileResponse>,
                    t: Throwable
                ) {
                    progressBar.visibility = View.GONE
                    statusText.text = "Ошибка подключения к серверу"
                }
            })
    }

    private fun showProfile(user: ProfileResponse) {

        usernameText.text = "Логин: ${user.username}"

        nameText.text = "ФИО: ${user.lastName} ${user.firstName}" +
                (user.middleName?.let { " $it" } ?: "")

        emailText.text = "E-mail: ${user.email ?: "Не указан"}"
        phoneText.text = "Телефон: ${user.phone ?: "Не указан"}"
    }
}