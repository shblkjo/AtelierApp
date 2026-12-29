package ru.mypackege.atelierapp

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.Order
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import ru.mypackege.atelierapp.ClientOrderAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Экран списка заказов авторизованного клиента.
 *
 * Загружает заказы с сервера и отображает их статус,
 * срок готовности и стоимость.
 */
class ClientOrdersActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var ordersRecyclerView: RecyclerView
    private lateinit var adapter: ClientOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client_orders)

        progressBar = findViewById(R.id.ordersProgressBar)
        statusText = findViewById(R.id.ordersStatusText)
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView)

        adapter = ClientOrderAdapter(emptyList())

        ordersRecyclerView.layoutManager = LinearLayoutManager(this)
        ordersRecyclerView.adapter = adapter

        loadOrders()
    }

    private fun loadOrders() {
        val tokenManager = TokenManager(this)
        val token = tokenManager.getValidToken()
        if (token.isNullOrEmpty()) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        progressBar.visibility = View.VISIBLE
        statusText.visibility = View.GONE

        RetrofitClient.clientApi.getMyOrders("Bearer $token")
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
                            statusText.text = "У вас пока нет заказов"
                            statusText.visibility = View.VISIBLE
                        } else {
                            statusText.visibility = View.GONE
                        }
                    } else {
                        statusText.text = "Не удалось загрузить заказы"
                        statusText.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<List<Order>>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    statusText.text = "Ошибка подключения к серверу"
                    statusText.visibility = View.VISIBLE
                }
            })
    }
}