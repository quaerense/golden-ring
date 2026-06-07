package com.goldenring.app.presentation

import android.content.Context
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.goldenring.app.R

/**
 * Подстановка изображения по имени ресурса
 */
object Images {
    fun resolve(context: Context, imageName: String): Int {
        if (imageName.isBlank()) return R.drawable.ic_placeholder
        val id = context.resources.getIdentifier(imageName, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.ic_placeholder
    }

    fun ImageView.setByName(imageName: String) {
        Glide.with(context)
            .load(resolve(context, imageName))
            .placeholder(R.drawable.ic_placeholder) // опционально
            .error(R.drawable.ic_placeholder)       // опционально
            .into(this)
    }
}
