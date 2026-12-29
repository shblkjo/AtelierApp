package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import ru.mypackege.atelierapp.data.local.TokenManager
/**
 * Главный экран клиента ателье.
 *
 * Предоставляет переход к профилю, каталогу моделей,
 * услугам, оформлению заявки, списку заказов и выходу.
 */
class ClientHomeActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client_home)

        tokenManager = TokenManager(this)

        // Мой профиль
        findViewById<Button>(R.id.clientProfileButton).setOnClickListener {
            startActivity(
                Intent(this, ProfileActivity::class.java)
            )
        }

        // Выйти
        findViewById<Button>(R.id.clientLogoutButton).setOnClickListener {

            tokenManager.logout()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }

        // Каталог моделей
        findViewById<Button>(R.id.clientCatalogButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("fromClient", true)
            startActivity(intent)
        }

        // Услуги ателье
        findViewById<Button>(R.id.clientServicesButton).setOnClickListener {
            startActivity(
                Intent(this, ServicesActivity::class.java)
            )
        }

        // Оформить заявку
        findViewById<Button>(R.id.createRequestButton).setOnClickListener {
            startActivity(
                Intent(this, RequestFormActivity::class.java)
            )
        }

        // Мои заказы
        findViewById<Button>(R.id.clientOrdersButton).setOnClickListener {
            startActivity(
                Intent(this, ClientOrdersActivity::class.java)
            )
        }
    }
}