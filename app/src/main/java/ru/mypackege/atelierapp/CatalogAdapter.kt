package ru.mypackege.atelierapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ru.mypackege.atelierapp.data.model.CatalogItem
/**
 * Адаптер списка моделей каталога для RecyclerView.
 *
 * Отображает изображение, название, описание,
 * характеристики и базовую стоимость изделия.
 */
class CatalogAdapter(
    private var items: List<CatalogItem>
) : RecyclerView.Adapter<CatalogAdapter.CatalogViewHolder>() {

    companion object {
        private const val BASE_URL = "http://127.0.0.1:8080"
    }
    class CatalogViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val image: ImageView =
            view.findViewById(R.id.catalogImage)

        val title: TextView =
            view.findViewById(R.id.catalogTitle)

        val description: TextView =
            view.findViewById(R.id.catalogDescription)

        val characteristics: TextView =
            view.findViewById(R.id.catalogCharacteristics)

        val price: TextView =
            view.findViewById(R.id.catalogPrice)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CatalogViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_catalog, parent, false)

        return CatalogViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: CatalogViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.title.text = item.title
        holder.description.text =
            item.description ?: "Описание отсутствует"

        holder.characteristics.text =
            "Стиль: ${item.style ?: "не указан"}\n" +
                    "Силуэт: ${item.silhouette ?: "не указан"}\n" +
                    "Цвет: ${item.color ?: "не указан"}\n" +
                    "Сезон: ${item.season ?: "не указан"}"

        holder.price.text =
            "Базовая стоимость: ${item.basePrice} руб."


        if (!item.imageUrl.isNullOrBlank()) {
            val fullUrl = if (item.imageUrl.startsWith("http")) {
                item.imageUrl
            } else {
                val path = if (item.imageUrl.startsWith("/")) item.imageUrl else "/${item.imageUrl}"
                "$BASE_URL$path"
            }

            Glide.with(holder.image.context)
                .load(fullUrl)
                .into(holder.image)
        } else {
            holder.image.setImageDrawable(null)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateItems(newItems: List<CatalogItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}