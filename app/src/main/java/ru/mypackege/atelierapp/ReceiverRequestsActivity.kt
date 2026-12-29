package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран списка заявок клиентов для приёмщика заказов.
 *
 * Загружает заявки с сервера и открывает форму оформления
 * заказа для выбранной заявки.
 */
class ReceiverRequestsActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receiver_requests)

        progressBar = findViewById(R.id.requestsProgressBar)
        statusText = findViewById(R.id.requestsStatusText)
        recyclerView = findViewById(R.id.requestsRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadRequests()
    }

    private fun loadRequests() {
        val tokenManager = TokenManager(this)
        val token = tokenManager.getValidToken()

        if (token == null) {
            statusText.text = "Необходимо войти в аккаунт"
            return
        }

        progressBar.visibility = View.VISIBLE
        statusText.text = ""

        RetrofitClient.receiverApi
            .getRequests("Bearer $token")
            .enqueue(object : retrofit2.Callback<
                    List<ru.mypackege.atelierapp.data.model.ReceiverRequest>> {

                override fun onResponse(
                    call: retrofit2.Call<List<ru.mypackege.atelierapp.data.model.ReceiverRequest>>,
                    response: retrofit2.Response<List<ru.mypackege.atelierapp.data.model.ReceiverRequest>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        val requests = response.body() ?: emptyList()

                        if (requests.isEmpty()) {
                            statusText.text = "Заявок пока нет"
                        } else {
                            statusText.text = ""

                            recyclerView.adapter = ReceiverRequestAdapter(requests) { request ->
                                val intent = Intent(
                                    this@ReceiverRequestsActivity,
                                    ReceiverOrderFormActivity::class.java
                                )

                                intent.putExtra("requestId", request.id)
                                startActivity(intent)
                            }
                        }
                    } else {
                        statusText.text = "Ошибка загрузки заявок: ${response.code()}"
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<List<ru.mypackege.atelierapp.data.model.ReceiverRequest>>,
                    t: Throwable
                ) {
                    progressBar.visibility = View.GONE
                    statusText.text = "Ошибка соединения: ${t.message}"
                }
            })
    }
}
