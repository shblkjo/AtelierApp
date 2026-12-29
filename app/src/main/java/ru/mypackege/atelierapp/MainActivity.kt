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
import ru.mypackege.atelierapp.data.model.CatalogItem
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import android.content.Intent
/**
 * Главный экран каталога моделей ателье.
 *
 * Загружает список изделий с сервера, обрабатывает ошибки
 * и предоставляет переход ко входу или регистрации.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var catalogAdapter: CatalogAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var retryButton: Button
    private lateinit var catalogRecyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)
        retryButton = findViewById(R.id.retryButton)
        catalogRecyclerView =
            findViewById(R.id.catalogRecyclerView)

        catalogAdapter = CatalogAdapter(emptyList())

        catalogRecyclerView.layoutManager =
            LinearLayoutManager(this)

        catalogRecyclerView.adapter = catalogAdapter

        retryButton.setOnClickListener {
            loadCatalog()
        }

        loadCatalog()
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerButton = findViewById<Button>(R.id.registerButton)

        loginButton.setOnClickListener {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
        }

        registerButton.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
        val fromClient = intent.getBooleanExtra("fromClient", false)

        if (fromClient) {
            loginButton.visibility = android.view.View.GONE
            registerButton.visibility = android.view.View.GONE
        }
    }

    private fun loadCatalog() {

        progressBar.visibility = View.VISIBLE
        statusText.visibility = View.VISIBLE
        statusText.text = "Загрузка каталога..."
        retryButton.visibility = View.GONE

        RetrofitClient.catalogApi.getCatalog()
            .enqueue(object : Callback<List<CatalogItem>> {

                override fun onResponse(
                    call: Call<List<CatalogItem>>,
                    response: Response<List<CatalogItem>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {

                        val items = response.body() ?: emptyList()

                        catalogAdapter.updateItems(items)

                        if (items.isEmpty()) {
                            statusText.text =
                                "В каталоге пока нет моделей"
                            statusText.visibility = View.VISIBLE
                        } else {
                            statusText.visibility = View.GONE
                        }

                    } else {
                        showError("Ошибка загрузки каталога: ${response.code()}")
                    }
                }

                override fun onFailure(
                    call: Call<List<CatalogItem>>,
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