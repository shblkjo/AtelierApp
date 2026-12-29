
package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.mypackege.atelierapp.data.model.Service
/**
 * Адаптер списка услуг ателье для RecyclerView.
 *
 * Выводит название, описание и стоимость каждой услуги.
 */
class ServiceAdapter(
    private var items: List<Service>
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

    class ServiceViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val name: TextView =
            view.findViewById(R.id.serviceName)

        val description: TextView =
            view.findViewById(R.id.serviceDescription)

        val price: TextView =
            view.findViewById(R.id.servicePrice)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ServiceViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service, parent, false)

        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ServiceViewHolder,
        position: Int
    ) {
        val service = items[position]

        holder.name.text = service.name

        holder.description.text =
            service.description ?: "Описание отсутствует"

        holder.price.text =
            "Стоимость: ${service.price} руб."
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateItems(newItems: List<Service>) {
        items = newItems
        notifyDataSetChanged()
    }
}
