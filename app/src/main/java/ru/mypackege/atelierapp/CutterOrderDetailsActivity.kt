
package ru.mypackege.atelierapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.CutterOrder
import ru.mypackege.atelierapp.data.model.CutterStatus
import ru.mypackege.atelierapp.data.remote.RetrofitClient

/**
 * Экран детального просмотра заказа закройщиком.
 *
 * Отображает информацию о заказе, позволяет открыть
 * технологический паспорт и изменить статус заказа.
 */
class CutterOrderDetailsActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager
    private lateinit var statusSpinner: Spinner
    private lateinit var saveStatusButton: Button

    private var orderId: Long = -1
    private var currentStatus: String = "NEW"

    // Все статусы, доступные закройщику
    private val availableStatuses = listOf(
        "IN_PROGRESS",
        "FITTING",
        "READY"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cutter_order_details)

        tokenManager = TokenManager(this)

        orderId = intent.getLongExtra("orderId", -1)

        statusSpinner = findViewById(R.id.cutterStatusSpinner)
        saveStatusButton = findViewById(R.id.cutterSaveStatusButton)

        if (orderId == -1L) {
            Toast.makeText(this, "Заказ не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<Button>(R.id.openPassportButton).setOnClickListener {
            val intent = Intent(this, CutterPassportActivity::class.java)
            intent.putExtra("orderId", orderId)
            startActivity(intent)
        }

        saveStatusButton.setOnClickListener {
            updateStatus()
        }

        setupStatusSpinner()
        loadOrder()
    }

    private fun loadOrder() {

        val token = tokenManager.getValidToken()

        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Необходимо войти", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        RetrofitClient.cutterApi.getOrder(
            "Bearer $token",
            orderId
        ).enqueue(object : Callback<CutterOrder> {

            override fun onResponse(
                call: Call<CutterOrder>,
                response: Response<CutterOrder>
            ) {
                if (response.isSuccessful) {
                    response.body()?.let {
                        showOrder(it)
                    }
                } else {
                    Toast.makeText(
                        this@CutterOrderDetailsActivity,
                        "Не удалось загрузить заказ: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<CutterOrder>, t: Throwable) {
                Toast.makeText(
                    this@CutterOrderDetailsActivity,
                    "Ошибка подключения к серверу",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun showOrder(order: CutterOrder) {

        findViewById<TextView>(R.id.cutterOrderNumberText).text =
            "Заказ №${order.orderNumber}"

        findViewById<TextView>(R.id.cutterOrderCustomerText).text =
            "Клиент: ${order.customerName ?: "Не указан"}"

        val description = when {
            !order.serviceName.isNullOrBlank() ->
                "Услуга: ${order.serviceName}"

            !order.catalogItemTitle.isNullOrBlank() ->
                "Модель: ${order.catalogItemTitle}"

            else -> "Тип заказа не указан"
        }

        findViewById<TextView>(R.id.cutterOrderDescriptionText).text =
            description

        findViewById<TextView>(R.id.cutterOrderStatusText).text =
            "Статус: ${getStatusName(order.status)}"

        findViewById<TextView>(R.id.cutterOrderReadyDateText).text =
            "Срок готовности: ${order.readyDate ?: "Не указан"}"

        currentStatus = order.status

        // Закройщик не может менять уже выданный заказ
        if (currentStatus == "ISSUED") {
            statusSpinner.visibility = View.GONE
            saveStatusButton.visibility = View.GONE
        } else {
            statusSpinner.visibility = View.VISIBLE
            saveStatusButton.visibility = View.VISIBLE

            // Выбираем в списке текущий статус, если он доступен
            val position = availableStatuses.indexOf(currentStatus)

            if (position >= 0) {
                statusSpinner.setSelection(position)
            } else {
                statusSpinner.setSelection(0)
            }
        }
    }

    private fun setupStatusSpinner() {

        val statusNames = availableStatuses.map {
            getStatusName(it)
        }

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusNames
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusSpinner.adapter = spinnerAdapter
    }

    private fun updateStatus() {

        val selectedPosition = statusSpinner.selectedItemPosition

        if (selectedPosition !in availableStatuses.indices) return

        val newStatus = availableStatuses[selectedPosition]

        val token = tokenManager.getValidToken()

        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Необходимо войти", Toast.LENGTH_SHORT).show()
            return
        }

        saveStatusButton.isEnabled = false

        RetrofitClient.cutterApi.updateStatus(
            "Bearer $token",
            orderId,
            CutterStatus(newStatus)
        ).enqueue(object : Callback<CutterOrder> {

            override fun onResponse(
                call: Call<CutterOrder>,
                response: Response<CutterOrder>
            ) {
                saveStatusButton.isEnabled = true

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@CutterOrderDetailsActivity,
                        "Статус заказа изменён",
                        Toast.LENGTH_SHORT
                    ).show()

                    response.body()?.let {
                        showOrder(it)
                    }
                } else {
                    Toast.makeText(
                        this@CutterOrderDetailsActivity,
                        "Не удалось изменить статус: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<CutterOrder>, t: Throwable) {
                saveStatusButton.isEnabled = true

                Toast.makeText(
                    this@CutterOrderDetailsActivity,
                    "Ошибка подключения к серверу",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun getStatusName(status: String): String {
        return when (status) {
            "NEW" -> "Новый"
            "IN_PROGRESS" -> "В работе"
            "FITTING" -> "Примерка"
            "READY" -> "Готов"
            "ISSUED" -> "Выдан"
            "CANCELLED" -> "Отменён"
            else -> status
        }
    }
}
