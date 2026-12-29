package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.CutterOrder
import ru.mypackege.atelierapp.data.remote.RetrofitClient

/**
 * Экран списка заказов, назначенных закройщику.
 *
 * Загружает заказы при открытии и возврате на экран,
 * а также открывает подробности выбранного заказа.
 */
class CutterOrdersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var adapter: CutterOrderAdapter

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cutter_orders)

        tokenManager = TokenManager(this)

        recyclerView = findViewById(R.id.cutterOrdersRecyclerView)
        progressBar = findViewById(R.id.cutterOrdersProgressBar)
        statusText = findViewById(R.id.cutterOrdersStatusText)

        adapter = CutterOrderAdapter(emptyList()) { order ->
            val intent = Intent(
                this,
                CutterOrderDetailsActivity::class.java
            )

            intent.putExtra("orderId", order.id)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun loadOrders() {

        val token = tokenManager.getValidToken()

        if (token.isNullOrBlank()) {
            statusText.visibility = View.VISIBLE
            statusText.text = "Необходимо войти в приложение"
            return
        }

        progressBar.visibility = View.VISIBLE
        statusText.visibility = View.GONE

        RetrofitClient.cutterApi.getOrders("Bearer $token")
            .enqueue(object : Callback<List<CutterOrder>> {

                override fun onResponse(
                    call: Call<List<CutterOrder>>,
                    response: Response<List<CutterOrder>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {

                        val orders = response.body() ?: emptyList()

                        adapter.updateOrders(orders)

                        if (orders.isEmpty()) {
                            statusText.text =
                                "Заказов, назначенных вам, пока нет"
                            statusText.visibility = View.VISIBLE
                        } else {
                            statusText.visibility = View.GONE
                        }

                    } else {
                        statusText.text =
                            "Ошибка загрузки заказов: ${response.code()}"
                        statusText.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(
                    call: Call<List<CutterOrder>>,
                    t: Throwable
                ) {
                    progressBar.visibility = View.GONE
                    statusText.text =
                        "Не удалось подключиться к серверу"
                    statusText.visibility = View.VISIBLE
                }
            })
    }
}
