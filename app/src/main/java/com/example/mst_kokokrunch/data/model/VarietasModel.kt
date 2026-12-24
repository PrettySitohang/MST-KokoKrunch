package com.example.mst_kokokrunch.data.model

import com.google.gson.annotations.SerializedName

data class VarietasModel(
    val id: Long = 0,
    @SerializedName("nama_varietas")
    val namaVarietas: String = "",
    val deskripsi: String = ""
)