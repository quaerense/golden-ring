package com.goldenring.app.presentation.citydetail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.goldenring.app.databinding.ItemAttractionBinding
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.presentation.Images.setByName

/** Список достопримечательностей: клик по карточке открывает экран подробностей. */
class AttractionAdapter(
    private val onClick: (Attraction) -> Unit,
) : ListAdapter<Attraction, AttractionAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemAttractionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(a: Attraction) {
            binding.tvName.text = a.name
            val fav = if (a.isFavorite) " · ★ в избранном" else ""
            binding.tvMeta.text = "${a.category.title} · ★ ${a.rating} · ~${a.visitDurationMin} мин$fav"
            binding.tvDesc.text = a.description
            binding.imgThumb.setByName(a.imageName)
            binding.root.setOnClickListener { onClick(a) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemAttractionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Attraction>() {
            override fun areItemsTheSame(o: Attraction, n: Attraction) = o.id == n.id

            override fun areContentsTheSame(o: Attraction, n: Attraction) = o == n
        }
    }
}
