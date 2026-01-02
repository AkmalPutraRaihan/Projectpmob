package com.projectpmob.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Story(
    val name: String,
    val imageRes: Int
) : Parcelable
