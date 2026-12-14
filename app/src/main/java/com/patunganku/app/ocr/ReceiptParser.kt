package com.patunganku.app.ocr

import com.google.mlkit.vision.text.Text
import com.patunganku.app.domain.model.BillItem
import java.util.UUID
import kotlin.math.abs

object ReceiptParser {

    private data class LineBox(
        val text: String,
        val left: Int,
        val centerY: Int,
        val height: Int
    )

    // Kata kunci utuh (word-boundary) untuk menyaring header, ringkasan, dan pembayaran
    private val ignoredWordRegex = Regex(
        """\b(subtotal|sub\s*total|grand\s*total|total|tagihan|jumlah|pajak|tax|ppn|pb1|pb\s*1|service|servis|layanan|diskon|discount|disc|voucher|pembulatan|rounding|tunai|cash|bayar|payment|kembali|kembalian|change|qris|debit|credit|kartu|card|bca|mandiri|bri|bni|gopay|ovo|dana|shopeepay|npwp|telp|phone|kasir|cashier|meja|table|tanggal|date|waktu|time|wifi|password|invoice|struk|receipt|order|no)\b""",
        RegexOption.IGNORE_CASE
    )

    // Mencocokkan harga di ujung kanan baris (mendukung Rp, spasi setelah titik, ,-, .00, *, T)
    private val trailingPriceRegex = Regex(
        """(?:Rp\.?|IDR)?\s*(\d{1,3}(?:[.,]\s*\d{3})+|\d{4,7})(?:[.,]\d{2}|,-)?\s*[*#A-Za-z()]{0,4}\s*$""",
        RegexOption.IGNORE_CASE
    )

    // Menghapus pola kuantitas & harga satuan di tengah baris (contoh: "2 x 16.000", "1 @ 32.000", "2x")
    private val qtyAndUnitPriceRegex = Regex(
        """(?:\d+\s*[xX@]\s*(?:Rp\.?\s*)?\d{1,3}(?:[.,]\s*\d{3})+|\d+\s*[xX@]\s*\d+|@\s*(?:Rp\.?\s*)?\d{1,3}(?:[.,]\s*\d{3})+|\b\d+\s*(?:pcs|porsi|cup|btl|gl)\b)""",
        RegexOption.IGNORE_CASE
    )

    fun parseFromVisionText(visionText: Text): List<BillItem> {
        val reconstructedRows = reconstructRowsByPosition(visionText)
        val parsedItems = mutableListOf<BillItem>()
        var pendingItemName: String? = null

        for (rawLine in reconstructedRows) {
            val line = rawLine.trim()
            if (line.length < 2) continue

            // Lewati baris header/subtotal/pajak/pembayaran
            if (isIgnoredLine(line)) {
                pendingItemName = null
                continue
            }

            val normalizedForPrice = normalizeOcrDigitsInPriceTail(line)
            val priceMatch = trailingPriceRegex.find(normalizedForPrice)

            if (priceMatch != null) {
                val rawPriceDigits = priceMatch.groupValues[1]
                    .replace(".", "")
                    .replace(",", "")
                    .replace(" ", "")

                val priceValue = rawPriceDigits.toDoubleOrNull()
                if (priceValue == null || priceValue < 500.0 || priceValue > 50_000_000.0) {
                    pendingItemName = null
                    continue
                }

                // Ambil bagian kiri sebelum harga total di ujung kanan
                val leftPart = normalizedForPrice.substring(0, priceMatch.range.first)
                val cleanedName = leftPart
                    .replace(qtyAndUnitPriceRegex, " ")
                    .replace(Regex("""^\d+\s*[xX]?\s+"""), "")
                    .replace(Regex("""\s+"""), " ")
                    .trim(' ', '-', ':', '.', '*', 'x', 'X')

                val letterCount = cleanedName.count { it.isLetter() }

                if (letterCount >= 2) {
                    // Format 1 baris: "Nasi Goreng Spesial   32.000"
                    parsedItems.add(
                        BillItem(
                            id = UUID.randomUUID().toString(),
                            name = cleanedName,
                            price = priceValue
                        )
                    )
                    pendingItemName = null
                } else if (!pendingItemName.isNullOrBlank()) {
                    // Format 2 baris: Baris atas nama menu, baris bawah "1 x 32.000   32.000"
                    parsedItems.add(
                        BillItem(
                            id = UUID.randomUUID().toString(),
                            name = pendingItemName,
                            price = priceValue
                        )
                    )
                    pendingItemName = null
                }
            } else {
                // Baris tanpa harga: simpan sebagai kandidat nama menu jika layak
                val candidateName = line
                    .replace(Regex("""^\d+\s*[xX]?\s+"""), "")
                    .replace(Regex("""\s+"""), " ")
                    .trim(' ', '-', ':', '.', '*')

                val letterCount = candidateName.count { it.isLetter() }
                val digitCount = candidateName.count { it.isDigit() }

                // Kandidat nama menu harus didominasi huruf (bukan kode transaksi/tanggal/alamat)
                if (letterCount >= 3 && letterCount > digitCount && !looksLikeAddressOrMeta(candidateName)) {
                    pendingItemName = candidateName
                } else {
                    pendingItemName = null
                }
            }
        }

        return parsedItems
    }

    private fun isIgnoredLine(line: String): Boolean {
        if (ignoredWordRegex.containsMatchIn(line)) return true
        // Lewati garis pemisah seperti "--------" atau "========"
        val nonSymbolCount = line.count { it.isLetterOrDigit() }
        return nonSymbolCount < 2
    }

    private fun looksLikeAddressOrMeta(text: String): Boolean {
        val lower = text.lowercase()
        return lower.startsWith("jl.") ||
                lower.startsWith("jl ") ||
                lower.startsWith("jalan ") ||
                lower.contains("instagram") ||
                lower.contains("www.") ||
                lower.contains(".com") ||
                lower.contains(".id")
    }

    /**
     * Memperbaiki salah baca OCR pada angka harga di bagian kanan (misal 'O' terbaca sebagai '0')
     */
    private fun normalizeOcrDigitsInPriceTail(line: String): String {
        val splitIndex = (line.length - 16).coerceAtLeast(0)
        val prefix = line.substring(0, splitIndex)
        val tail = line.substring(splitIndex)
            .replace(Regex("""(?<=\d)[Oo]"""), "0")
            .replace(Regex("""[Oo](?=\d)"""), "0")
        return prefix + tail
    }

    /**
     * Mengelompokkan teks ML Kit berdasarkan posisi vertikal (centerY) lalu mengurutkan
     * dari kiri ke kanan dengan toleransi kemiringan struk.
     */
    private fun reconstructRowsByPosition(visionText: Text): List<String> {
        val allLines = visionText.textBlocks
            .flatMap { it.lines }
            .mapNotNull { line ->
                val box = line.boundingBox ?: return@mapNotNull null
                LineBox(
                    text = line.text.trim(),
                    left = box.left,
                    centerY = box.centerY(),
                    height = box.height().coerceAtLeast(14)
                )
            }
            .sortedBy { it.centerY }

        if (allLines.isEmpty()) {
            return visionText.text.lines()
        }

        val rows = mutableListOf<MutableList<LineBox>>()

        for (line in allLines) {
            val matchingRow = rows.lastOrNull()?.let { currentRow ->
                val avgY = currentRow.map { it.centerY }.average()
                val avgHeight = currentRow.map { it.height }.average()
                val tolerance = maxOf(18.0, avgHeight * 0.85)
                if (abs(line.centerY - avgY) <= tolerance) currentRow else null
            }

            if (matchingRow != null) {
                matchingRow.add(line)
            } else {
                rows.add(mutableListOf(line))
            }
        }

        return rows.map { row ->
            row.sortedBy { it.left }.joinToString(" ") { it.text }
        }
    }
}