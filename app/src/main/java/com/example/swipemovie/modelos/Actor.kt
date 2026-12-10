package com.example.swipemovie.modelos

import com.google.gson.annotations.SerializedName

data class Actor (
    val name: String,
    val character: String,
    @SerializedName("profile_path") val fotoPath: String?
)
