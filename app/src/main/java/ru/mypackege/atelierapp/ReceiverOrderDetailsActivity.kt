package ru.mypackege.atelierapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.Order
import ru.mypackege.atelierapp.data.remote.RetrofitClient
/**
 * Экран детального просмотра заказа приёмщиком.
 *
 * Показывает состав, стоимость и статус заказа, а также
 * позволяет выдать готовый заказ клиенту.
 */
class ReceiverOrderDetailsActivity : AppCompatActivity() {

    private lateinit var order: Order
    private lateinit var token: String

    private lateinit var statusText: TextView
    private lateinit var issueButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receiver_order_details)

        val json = intent.getStringExtra("orderJson")

        if (json.isNullOrBlank()) {
            Toast.makeText(this, "Не удалось открыть заказ", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        order = Gson().fromJson(json, Order::class.java)

        token = TokenManager(this).getValidToken() ?: run {
            Toast.makeText(this, "Необходимо войти в аккаунт", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        statusText = findViewById(R.id.detailsStatus)
        issueButton = findViewById(R.id.issueOrderButton)

        showOrderDetails()

        issueButton.setOnClickListener {
            issueOrder()
        }
    }

    private fun showOrderDetails() {

        findViewById<TextView>(R.id.detailsNumber).text =
            "Заказ № ${order.orderNumber}"

        findViewById<TextView>(R.id.detailsCustomer).text =
            "Клиент: ${order.customerName ?: "Не указан"}"

        findViewById<TextView>(R.id.detailsCutter).text =
            "Закройщик: ${order.cutterName ?: "Не назначен"}"

        findViewById<TextView>(R.id.detailsCreatedAt).text =
            "Дата создания: ${order.createdAt}"

        findViewById<TextView>(R.id.detailsReadyDate).text =
            "Дата готовности: ${order.readyDate ?: "Не указана"}"

        val type = when {
            order.serviceName != null ->
                "Услуга: ${order.serviceName}"

            order.catalogItemTitle != null ->
                "Модель: ${order.catalogItemTitle}"

            else -> "Тип заказа не указан"
        }

        findViewById<TextView>(R.id.detailsType).text = type

        statusText.text = "Статус: ${getStatusName(order.status.name)}"

        findViewById<TextView>(R.id.detailsInitialPrice).text =
            "Базовая стоимость: ${order.initialPrice} руб."

        findViewById<TextView>(R.id.detailsMaterialsCost).text =
            "Стоимость материалов: ${order.materialsCost} руб."

        findViewById<TextView>(R.id.detailsWorkCost).text =
            "Стоимость работ: ${order.workCost} руб."

        findViewById<TextView>(R.id.detailsTotalPrice).text =
            "Итого: ${order.totalPrice} руб."

        val notesText = findViewById<TextView>(R.id.detailsNotes)

        if (order.notes.isNullOrBlank()) {
            notesText.visibility = View.GONE
        } else {
            notesText.visibility = View.VISIBLE
            notesText.text = "Примечания: ${order.notes}"
        }

        // Выдать можно только заказ со статусом READY
        issueButton.visibility =
            if (order.status.name == "READY") View.VISIBLE else View.GONE
    }

    private fun issueOrder() {

        issueButton.isEnabled = false

        RetrofitClient.receiverApi
            .issueOrder("Bearer $token", order.id)
            .enqueue(object : Callback<okhttp3.ResponseBody> {

                override fun onResponse(
                    call: Call<okhttp3.ResponseBody>,
                    response: Response<okhttp3.ResponseBody>
                ) {
                    issueButton.isEnabled = true

                    if (response.isSuccessful) {
                        statusText.text = "Статус: Выдан"
                        issueButton.visibility = View.GONE

                        Toast.makeText(
                            this@ReceiverOrderDetailsActivity,
                            "Заказ успешно выдан клиенту",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {
                        Toast.makeText(
                            this@ReceiverOrderDetailsActivity,
                            "Не удалось выдать заказ. Код: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<okhttp3.ResponseBody>,
                    t: Throwable
                ) {
                    issueButton.isEnabled = true

                    Toast.makeText(
                        this@ReceiverOrderDetailsActivity,
                        "Ошибка подключения: ${t.message}",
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
