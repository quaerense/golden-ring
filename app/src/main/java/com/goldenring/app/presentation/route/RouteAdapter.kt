package com.goldenring.app.presentation.route

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.goldenring.app.databinding.ItemRouteAttractionBinding
import com.goldenring.app.databinding.ItemRouteDayBinding
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.RouteDay
import com.goldenring.app.presentation.Images.setByName

/** Строка списка маршрута: заголовок дня либо достопримечательность. */
sealed interface RouteRow {
    data class DayHeader(val day: RouteDay) : RouteRow

    data class Item(val attraction: Attraction) : RouteRow
}

class RouteAdapter(
    private val onClick: (Attraction) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<RouteRow> = emptyList()

    fun submit(days: List<RouteDay>) {
        rows = buildList {
            days.forEach { day ->
                add(RouteRow.DayHeader(day))
                day.attractions.forEach { add(RouteRow.Item(it)) }
            }
        }
        notifyDataSetChanged()
    }

    inner class HeaderVH(val binding: ItemRouteDayBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(day: RouteDay) {
            binding.tvDay.text = "День ${day.dayNumber}: ${day.cityName}"
            binding.tvDuration.text = "≈ ${day.durationMin / 60} ч ${day.durationMin % 60} мин · мест: ${day.attractions.size}"
            binding.tvList.visibility = View.GONE
        }
    }

    inner class ItemVH(val binding: ItemRouteAttractionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(a: Attraction) {
            binding.tvName.text = a.name
            binding.tvMeta.text = "${a.category.title} · ~${a.visitDurationMin} мин"
            binding.imgThumb.setByName(a.imageName)
            binding.root.setOnClickListener { onClick(a) }
        }
    }

    override fun getItemViewType(position: Int): Int =
        if (rows[position] is RouteRow.DayHeader) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderVH(ItemRouteDayBinding.inflate(inflater, parent, false))
        } else {
            ItemVH(ItemRouteAttractionBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is RouteRow.DayHeader -> (holder as HeaderVH).bind(row.day)
            is RouteRow.Item -> (holder as ItemVH).bind(row.attraction)
        }
    }

    override fun getItemCount(): Int = rows.size

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }
}
