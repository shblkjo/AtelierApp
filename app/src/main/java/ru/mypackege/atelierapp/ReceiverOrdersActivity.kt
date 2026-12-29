package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.Order
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран списка всех заказов для приёмщика.
 *
 * Загружает заказы при возврате на экран и открывает
 * детальное окно выбранного заказа.
 */
class ReceiverOrdersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var adapter: ReceiverOrderAdapter

    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receiver_orders)

        recyclerView = findViewById(R.id.receiverOrdersRecyclerView)
        statusText = findViewById(R.id.receiverOrdersStatusText)
        progressBar = findViewById(R.id.receiverOrdersProgressBar)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ReceiverOrderAdapter(emptyList()) { order ->
            val intent = Intent(this, ReceiverOrderDetailsActivity::class.java)
            intent.putExtra("orderJson", Gson().toJson(order))
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        token = TokenManager(this).getValidToken() ?: run {
            Toast.makeText(
                this,
                "Необходимо войти в аккаунт",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }
    }

    override fun onResume() {
        super.onResume()

        if (token.isNotBlank()) {
            loadOrders()
        }
    }

    private fun loadOrders() {
        progressBar.visibility = View.VISIBLE
        statusText.text = "Загрузка заказов..."

        RetrofitClient.receiverApi.getOrders("Bearer $token")
            .enqueue(object : Callback<List<Order>> {

                override fun onResponse(
                    call: Call<List<Order>>,
                    response: Response<List<Order>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        val orders = response.body() ?: emptyList()

                        adapter.updateOrders(orders)

                        if (orders.isEmpty()) {
                            statusText.visibility = View.VISIBLE
                            statusText.text = "Заказов пока нет"
                        } else {
                            statusText.visibility = View.GONE
                        }

                    } else {
                        statusText.visibility = View.VISIBLE
                        statusText.text =
                            "Не удалось загрузить заказы: ${response.code()}"

                        Toast.makeText(
                            this@ReceiverOrdersActivity,
                            "Ошибка загрузки заказов",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<Order>>,
                    t: Throwable
                ) {
                    progressBar.visibility = View.GONE
                    statusText.visibility = View.VISIBLE
                    statusText.text = "Не удалось подключиться к серверу"

                    Toast.makeText(
                        this@ReceiverOrdersActivity,
                        "Ошибка: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}