package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.model.Order

/**
 * Адаптер списка заказов клиента для RecyclerView.
 *
 * Выводит название модели или услуги, статус, срок готовности
 * и итоговую стоимость.
 */
class ClientOrderAdapter(
    private var orders: List<Order>
) : RecyclerView.Adapter<ClientOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.itemOrderNumber)
        val status: TextView = view.findViewById(R.id.itemOrderStatus)
        val readyDate: TextView = view.findViewById(R.id.itemOrderReadyDate)
        val price: TextView = view.findViewById(R.id.itemOrderPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)

        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        val orderTitle = when {
            !order.catalogItemTitle.isNullOrBlank() -> order.catalogItemTitle
            !order.serviceName.isNullOrBlank() -> order.serviceName
            else -> "Заказ № ${order.orderNumber}"
        }

        holder.number.text = orderTitle
        holder.status.text = "Статус: ${getStatusName(order.status.name)}"
        holder.readyDate.text = "Срок готовности: ${order.readyDate ?: "Не указан"}"
        holder.price.text = "Стоимость: ${order.totalPrice} руб."
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}