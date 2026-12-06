package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

// "2026-11-24T18:00:00+00:00" -> "24/11/2026"
fun fechaCompleta(iso: String?): String {
    if (iso == null || iso.length < 10) return "-"
    val partes = iso.substring(0, 10).split("-")
    if (partes.size != 3) return "-"
    return partes[2] + "/" + partes[1] + "/" + partes[0]
}

// "2026-11-24T18:00:00+00:00" -> "11/2026"
fun mesYAnio(iso: String?): String {
    if (iso == null || iso.length < 10) return "-"
    val partes = iso.substring(0, 10).split("-")
    if (partes.size != 3) return "-"
    return partes[1] + "/" + partes[0]
}