package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.model.ReceiverRequest
/**
 * Адаптер списка заявок клиентов для RecyclerView.
 *
 * Выводит данные заявки, управляет доступностью кнопки
 * оформления и передаёт выбранную заявку в обработчик.
 */
class ReceiverRequestAdapter(
    private val requests: List<ReceiverRequest>,
    private val onOpenClick: (ReceiverRequest) -> Unit
) : RecyclerView.Adapter<ReceiverRequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val customer: TextView = view.findViewById(R.id.requestCustomerText)
        val type: TextView = view.findViewById(R.id.requestTypeText)
        val wishes: TextView = view.findViewById(R.id.requestWishesText)
        val price: TextView = view.findViewById(R.id.requestPriceText)
        val status: TextView = view.findViewById(R.id.requestStatusText)
        val date: TextView = view.findViewById(R.id.requestDateText)
        val openButton: Button = view.findViewById(R.id.openRequestButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receiver_request, parent, false)

        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requests[position]

        holder.customer.text = "Клиент: ${request.customerName ?: "Не указан"}"

        holder.type.text = when {
            request.serviceName != null ->
                "Услуга: ${request.serviceName}"

            request.catalogItemTitle != null ->
                "Модель: ${request.catalogItemTitle}"

            else -> "Тип заказа не указан"
        }

        holder.wishes.text = "Пожелания: ${request.wishes ?: "Нет"}"

        holder.price.text = "Предварительная стоимость: " +
                (request.estimatedPrice?.let { "$it" } ?: "Не указана")

        holder.status.text = "Статус: ${request.status}"
        holder.date.text = "Дата: ${request.createdAt ?: "Не указана"}"

        if (request.status == "NEW") {
            holder.openButton.isEnabled = true
            holder.openButton.text = "Оформить заказ"
            holder.openButton.setOnClickListener {
                onOpenClick(request)
            }
        } else {
            holder.openButton.isEnabled = false
            holder.openButton.setOnClickListener(null)

            holder.openButton.text = when (request.status) {
                "PROCESSED" -> "Заказ оформлен"
                "CANCELLED" -> "Заявка отменена"
                else -> request.status
            }
        }
    }

    override fun getItemCount(): Int = requests.size
}
