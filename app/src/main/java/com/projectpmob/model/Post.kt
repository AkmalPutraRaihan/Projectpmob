package com.projectpmob.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val facilities: String = "",
    val imageUri: String = "",
    val imageRes: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) : Parcelable
