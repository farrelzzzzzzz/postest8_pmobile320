package com.farrel.post8_320


data class Book(
    var id: String? = null,          // ← wajib var
    var title: String? = null,
    var desc: String? = null,
    var releaseDate: String? = null,
    var isChecked: Boolean = false
)

