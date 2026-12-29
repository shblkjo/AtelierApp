package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import ru.mypackege.atelierapp.data.local.TokenManager
/**
 * Главный экран закройщика.
 *
 * Позволяет перейти к списку назначенных заказов
 * или выполнить выход из аккаунта.
 */
class CutterHomeActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cutter_home)

        tokenManager = TokenManager(this)

        val ordersButton = findViewById<Button>(R.id.cutterOrdersButton)
        val logoutButton = findViewById<Button>(R.id.cutterLogoutButton)

        ordersButton.setOnClickListener {
            startActivity(
                Intent(this, CutterOrdersActivity::class.java)
            )
        }

        logoutButton.setOnClickListener {
            tokenManager.logout()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }
}
