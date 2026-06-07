package com.goldenring.app.presentation.citydetail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.goldenring.app.databinding.ItemCityHeaderBinding
import com.goldenring.app.presentation.Images.setByName

/** Шапка экрана города: фото + название + описание + примерное время. */
class CityHeaderAdapter : RecyclerView.Adapter<CityHeaderAdapter.VH>() {

    private var state: CityDetailState = CityDetailState()
    private var visible = false

    fun update(newState: CityDetailState) {
        state = newState
        val shouldShow = newState.city != null
        if (shouldShow && !visible) {
            visible = true
            notifyItemInserted(0)
        } else if (visible) {
            notifyItemChanged(0)
        }
    }

    inner class VH(val binding: ItemCityHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind() {
            val city = state.city ?: return
            binding.imgHeader.setByName(city.imageName)
            binding.tvName.text = city.name
            binding.tvMeta.text = "${city.region} · основан в ${city.foundedYear}"
            val mins = state.recommendedMinutes
            binding.tvTime.text = "Рекомендуем на осмотр: ~${mins / 60} ч ${mins % 60} мин"
            binding.tvDesc.text = city.description
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCityHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind()

    override fun getItemCount(): Int = if (visible) 1 else 0
}
