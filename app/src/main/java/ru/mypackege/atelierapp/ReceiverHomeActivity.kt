package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import ru.mypackege.atelierapp.data.local.TokenManager
/**
 * Главный экран приёмщика заказов.
 *
 * Предоставляет доступ к заявкам клиентов, списку заказов,
 * форме оформления заказа и выходу из аккаунта.
 */
class ReceiverHomeActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receiver_home)

        tokenManager = TokenManager(this)

        // Просмотр заявок клиентов
        findViewById<Button>(R.id.receiverRequestsButton).setOnClickListener {
            startActivity(Intent(this, ReceiverRequestsActivity::class.java))
        }

        // Просмотр всех заказов
        findViewById<Button>(R.id.receiverOrdersButton).setOnClickListener {
            startActivity(Intent(this, ReceiverOrdersActivity::class.java))
        }

        // Оформление нового заказа
        findViewById<Button>(R.id.createOrderButton).setOnClickListener {
            startActivity(Intent(this, ReceiverOrderFormActivity::class.java))
        }

        // Выход из аккаунта
        findViewById<Button>(R.id.receiverLogoutButton).setOnClickListener {
            tokenManager.logout()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }
}