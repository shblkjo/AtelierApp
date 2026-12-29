
package ru.mypackege.atelierapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.Service
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран списка доступных услуг ателье.
 *
 * Загружает активные услуги с сервера, отображает их
 * и поддерживает повторную попытку при ошибке.
 */
class ServicesActivity : AppCompatActivity() {

    private lateinit var serviceAdapter: ServiceAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var retryButton: Button
    private lateinit var servicesRecyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_services)

        progressBar = findViewById(R.id.servicesProgressBar)
        statusText = findViewById(R.id.servicesStatusText)
        retryButton = findViewById(R.id.servicesRetryButton)
        servicesRecyclerView = findViewById(R.id.servicesRecyclerView)

        serviceAdapter = ServiceAdapter(emptyList())

        servicesRecyclerView.layoutManager = LinearLayoutManager(this)
        servicesRecyclerView.adapter = serviceAdapter

        retryButton.setOnClickListener {
            loadServices()
        }

        loadServices()
    }

    private fun loadServices() {

        progressBar.visibility = View.VISIBLE
        statusText.visibility = View.VISIBLE
        statusText.text = "Загрузка услуг..."
        retryButton.visibility = View.GONE

        val token = TokenManager(this).getValidToken()

        if (token == null) {
            progressBar.visibility = View.GONE
            statusText.text = "Необходимо повторно войти в приложение"
            retryButton.visibility = View.GONE
            return
        }

        RetrofitClient.clientApi.getServices("Bearer $token")
            .enqueue(object : Callback<List<Service>> {

                override fun onResponse(
                    call: Call<List<Service>>,
                    response: Response<List<Service>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {

                        val services = response.body()
                            ?.filter { it.isActive }
                            ?: emptyList()

                        serviceAdapter.updateItems(services)

                        if (services.isEmpty()) {
                            statusText.text = "Активных услуг пока нет"
                            statusText.visibility = View.VISIBLE
                        } else {
                            statusText.visibility = View.GONE
                        }

                    } else {
                        showError(
                            "Ошибка загрузки услуг: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<List<Service>>,
                    t: Throwable
                ) {
                    progressBar.visibility = View.GONE

                    showError(
                        "Не удалось подключиться к серверу. " +
                                "Проверьте подключение и повторите попытку."
                    )
                }
            })
    }

    private fun showError(message: String) {
        statusText.text = message
        statusText.visibility = View.VISIBLE
        retryButton.visibility = View.VISIBLE
    }
}
