package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.model.CutterOrder
/**
 * Адаптер списка заказов закройщика для RecyclerView.
 *
 * Отображает данные заказа, локализованный статус
 * и обрабатывает нажатие для открытия деталей.
 */
class CutterOrderAdapter(
    private var orders: List<CutterOrder>,
    private val onOpenClick: (CutterOrder) -> Unit
) : RecyclerView.Adapter<CutterOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val orderNumber: TextView =
            itemView.findViewById(R.id.cutterItemOrderNumber)

        val customer: TextView =
            itemView.findViewById(R.id.cutterItemCustomer)

        val description: TextView =
            itemView.findViewById(R.id.cutterItemDescription)

        val readyDate: TextView =
            itemView.findViewById(R.id.cutterItemReadyDate)

        val status: TextView =
            itemView.findViewById(R.id.cutterItemStatus)

        val openButton: Button =
            itemView.findViewById(R.id.cutterItemOpenButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OrderViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cutter_order, parent, false)

        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OrderViewHolder,
        position: Int
    ) {
        val order = orders[position]

        holder.orderNumber.text = "Заказ №${order.orderNumber}"

        holder.customer.text =
            "Клиент: ${order.customerName ?: "Не указан"}"

        holder.description.text = when {
            !order.serviceName.isNullOrBlank() ->
                "Услуга: ${order.serviceName}"

            !order.catalogItemTitle.isNullOrBlank() ->
                "Модель: ${order.catalogItemTitle}"

            else -> "Тип заказа не указан"
        }

        holder.readyDate.text =
            "Срок готовности: ${order.readyDate ?: "Не указан"}"

        holder.status.text =
            "Статус: ${getStatusName(order.status)}"

        holder.openButton.setOnClickListener {
            onOpenClick(order)
        }
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<CutterOrder>) {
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
