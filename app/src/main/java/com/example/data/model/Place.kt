package com.example.data.model

import androidx.annotation.DrawableRes

data class Place(
    val id: Long,
    val name: String,
    val location: String,
    val type: String, // e.g. "ภูเขา", "ทะเล", "วัด", "ธรรมชาติ"
    val imageUrl: String? = null,
    @DrawableRes val drawableRes: Int? = null,
    val description: String,
    val isCustom: Boolean = false
)
