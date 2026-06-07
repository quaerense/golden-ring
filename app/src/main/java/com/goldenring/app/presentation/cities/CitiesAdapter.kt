package com.goldenring.app.presentation.cities

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.goldenring.app.databinding.ItemCityBinding
import com.goldenring.app.domain.model.City
import com.goldenring.app.presentation.Images.setByName

class CitiesAdapter(
    private val onClick: (City) -> Unit,
) : ListAdapter<City, CitiesAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemCityBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(city: City) {
            binding.tvName.text = city.name
            binding.tvMeta.text = "${city.region} · осн. ${city.foundedYear}"
            binding.tvDesc.text = city.description
            binding.imgThumb.setByName(city.imageName)
            binding.root.setOnClickListener { onClick(city) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<City>() {
            override fun areItemsTheSame(o: City, n: City) = o.id == n.id

            override fun areContentsTheSame(o: City, n: City) = o == n
        }
    }
}
