package com.patunganku.app.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.patunganku.app.domain.model.BillItem

object ReceiptOcrProcessor {

    fun processReceiptUri(
        context: Context,
        imageUri: Uri,
        onSuccess: (items: List<BillItem>, rawText: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        val inputImage = try {
            InputImage.fromFilePath(context, imageUri)
        } catch (e: Exception) {
            onError("Gagal memuat gambar struk: ${e.localizedMessage ?: "File tidak valid"}")
            return
        }

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val extractedItems = ReceiptParser.parseFromVisionText(visionText)
                onSuccess(extractedItems, visionText.text)
            }
            .addOnFailureListener { exception ->
                onError("Gagal membaca teks struk: ${exception.localizedMessage ?: "Terjadi kesalahan OCR"}")
            }
            .addOnCompleteListener {
                recognizer.close()
            }
    }
}