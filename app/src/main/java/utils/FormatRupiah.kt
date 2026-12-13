
package com.patunganku.app.utils

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(nominal: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    formatter.minimumFractionDigits = 0

    return "Rp ${formatter.format(nominal)}"
}
