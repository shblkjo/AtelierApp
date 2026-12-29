package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.model.Order
/**
 * Адаптер списка заказов приёмщика для RecyclerView.
 *
 * Отображает участников, тип, стоимость, статус и примечания
 * заказа, а также обрабатывает переход к деталям.
 */
class ReceiverOrderAdapter(
    private var orders: List<Order>,
    private val onDetailsClick: (Order) -> Unit
) : RecyclerView.Adapter<ReceiverOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.orderNumberText)
        val customer: TextView = view.findViewById(R.id.orderCustomerText)
        val cutter: TextView = view.findViewById(R.id.orderCutterText)
        val type: TextView = view.findViewById(R.id.orderTypeText)
        val price: TextView = view.findViewById(R.id.orderPriceText)
        val readyDate: TextView = view.findViewById(R.id.orderReadyDateText)
        val status: TextView = view.findViewById(R.id.orderStatusText)
        val notes: TextView = view.findViewById(R.id.orderNotesText)
        val detailsButton: Button = view.findViewById(R.id.orderDetailsButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receiver_order, parent, false)

        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OrderViewHolder,
        position: Int
    ) {
        val order = orders[position]

        holder.number.text = "Заказ № ${order.orderNumber}"
        holder.customer.text = "Клиент: ${order.customerName ?: "Не указан"}"
        holder.cutter.text = "Закройщик: ${order.cutterName ?: "Не назначен"}"

        holder.type.text = when {
            order.serviceName != null ->
                "Услуга: ${order.serviceName}"

            order.catalogItemTitle != null ->
                "Модель: ${order.catalogItemTitle}"

            else -> "Тип заказа не указан"
        }

        holder.price.text = "Стоимость: ${order.totalPrice} руб."

        holder.readyDate.text =
            "Дата готовности: ${order.readyDate ?: "Не указана"}"

        holder.status.text = "Статус: ${getStatusName(order.status.name)}"

        if (order.notes.isNullOrBlank()) {
            holder.notes.visibility = View.GONE
        } else {
            holder.notes.visibility = View.VISIBLE
            holder.notes.text = "Примечания: ${order.notes}"
        }

        holder.detailsButton.setOnClickListener {
            onDetailsClick(order)
        }
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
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
