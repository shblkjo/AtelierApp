package ru.mypackege.atelierapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.CatalogItem
import ru.mypackege.atelierapp.data.model.Service
import ru.mypackege.atelierapp.data.model.orderrequest.CreateOrderRequest
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
/**
 * Экран оформления заявки клиента на пошив или ремонт.
 *
 * Позволяет выбрать услугу или модель каталога, рассчитать
 * примерную стоимость и отправить заявку на сервер.
 */
class RequestFormActivity : AppCompatActivity() {

    private lateinit var serviceSpinner: Spinner
    private lateinit var catalogItemSpinner: Spinner
    private lateinit var wishesEditText: EditText
    private lateinit var estimatedPriceText: TextView
    private lateinit var calculatePriceButton: Button
    private lateinit var sendRequestButton: Button

    private var services: List<Service> = emptyList()
    private var catalogItems: List<CatalogItem> = emptyList()

    private var selectedService: Service? = null
    private var selectedCatalogItem: CatalogItem? = null

    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_form)

        serviceSpinner = findViewById(R.id.serviceSpinner)
        catalogItemSpinner = findViewById(R.id.catalogItemSpinner)
        wishesEditText = findViewById(R.id.wishesEditText)
        estimatedPriceText = findViewById(R.id.estimatedPriceText)
        calculatePriceButton = findViewById(R.id.calculatePriceButton)
        sendRequestButton = findViewById(R.id.sendRequestButton)

        val tokenManager = TokenManager(this)
        token = tokenManager.getValidToken() ?: ""

        if (token.isEmpty()) {
            Toast.makeText(this, "Необходимо войти в аккаунт", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadServices()
        loadCatalog()

        calculatePriceButton.setOnClickListener {
            calculatePrice()
        }

        sendRequestButton.setOnClickListener {
            sendRequest()
        }
    }

    private fun loadServices() {
        RetrofitClient.clientApi.getServices("Bearer $token")
            .enqueue(object : Callback<List<Service>> {

                override fun onResponse(
                    call: Call<List<Service>>,
                    response: Response<List<Service>>
                ) {
                    if (response.isSuccessful) {
                        services = response.body() ?: emptyList()
                        setupServiceSpinner()
                    } else {
                        Toast.makeText(
                            this@RequestFormActivity,
                            "Не удалось загрузить услуги",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<Service>>, t: Throwable) {
                    Toast.makeText(
                        this@RequestFormActivity,
                        "Ошибка соединения: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun loadCatalog() {
        RetrofitClient.catalogApi.getCatalog()
            .enqueue(object : Callback<List<CatalogItem>> {

                override fun onResponse(
                    call: Call<List<CatalogItem>>,
                    response: Response<List<CatalogItem>>
                ) {
                    if (response.isSuccessful) {
                        catalogItems = response.body()
                            ?.filter { !it.isArchived }
                            ?: emptyList()

                        setupCatalogSpinner()
                    } else {
                        Toast.makeText(
                            this@RequestFormActivity,
                            "Не удалось загрузить каталог",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<CatalogItem>>, t: Throwable) {
                    Toast.makeText(
                        this@RequestFormActivity,
                        "Ошибка загрузки каталога: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun setupServiceSpinner() {
        val names = mutableListOf("Не выбрано")

        services.forEach {
            names.add("${it.name} — ${it.price} руб.")
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            names
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        serviceSpinner.adapter = adapter

        serviceSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedService = null
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedService = if (position == 0) {
                        null
                    } else {
                        selectedCatalogItem = null
                        catalogItemSpinner.setSelection(0)
                        services[position - 1]
                    }
                }
            }
    }

    private fun setupCatalogSpinner() {
        val names = mutableListOf("Не выбрано")

        catalogItems.forEach {
            names.add("${it.title} — ${it.basePrice} руб.")
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            names
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        catalogItemSpinner.adapter = adapter

        catalogItemSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedCatalogItem = null
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedCatalogItem = if (position == 0) {
                        null
                    } else {
                        selectedService = null
                        serviceSpinner.setSelection(0)
                        catalogItems[position - 1]
                    }
                }
            }
    }

    private fun calculatePrice() {
        val price = when {
            selectedService != null -> selectedService!!.price
            selectedCatalogItem != null -> selectedCatalogItem!!.basePrice
            else -> null
        }

        if (price == null) {
            estimatedPriceText.text = "Выберите услугу или модель"
        } else {
            estimatedPriceText.text = "Предварительная стоимость: $price руб."
        }
    }

    private fun sendRequest() {
        if (selectedService == null && selectedCatalogItem == null) {
            Toast.makeText(
                this,
                "Выберите услугу или модель",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val request = CreateOrderRequest(
            serviceId = selectedService?.id,
            catalogItemId = selectedCatalogItem?.id,
            wishes = wishesEditText.text.toString().trim()
        )

        sendRequestButton.isEnabled = false

        RetrofitClient.clientApi.createRequest("Bearer $token", request)
            .enqueue(object : Callback<okhttp3.ResponseBody> {

                override fun onResponse(
                    call: Call<okhttp3.ResponseBody>,
                    response: Response<okhttp3.ResponseBody>
                ) {
                    sendRequestButton.isEnabled = true

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@RequestFormActivity,
                            "Заявка успешно отправлена!",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    } else {
                        Toast.makeText(
                            this@RequestFormActivity,
                            "Не удалось отправить заявку. Код: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<okhttp3.ResponseBody>,
                    t: Throwable
                ) {
                    sendRequestButton.isEnabled = true

                    Toast.makeText(
                        this@RequestFormActivity,
                        "Ошибка соединения: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}