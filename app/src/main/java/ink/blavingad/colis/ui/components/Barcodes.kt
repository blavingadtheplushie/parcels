package ink.blavingad.colis.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private fun mlkitToZxing(f: Int) = when (f) {
    Barcode.FORMAT_DATA_MATRIX -> "DATA_MATRIX"
    Barcode.FORMAT_AZTEC -> "AZTEC"
    Barcode.FORMAT_CODE_128 -> "CODE_128"
    Barcode.FORMAT_CODE_39 -> "CODE_39"
    Barcode.FORMAT_PDF417 -> "PDF_417"
    Barcode.FORMAT_EAN_13 -> "EAN_13"
    else -> "QR_CODE"
}

/** Scanner caméra Google (aucune permission caméra requise). */
fun scanBarcode(ctx: Context, onResult: (value: String, format: String) -> Unit) {
    val opts = GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).enableAutoZoom().build()
    GmsBarcodeScanning.getClient(ctx, opts).startScan()
        .addOnSuccessListener { b -> b.rawValue?.let { onResult(it, mlkitToZxing(b.format)) } }
}

/** Lit un QR / code-barres depuis une image (ex. capture d'écran de l'e-mail du relais). */
suspend fun decodeFromImage(ctx: Context, uri: Uri): Pair<String, String>? = suspendCancellableCoroutine { cont ->
    val img = runCatching { InputImage.fromFilePath(ctx, uri) }.getOrNull() ?: return@suspendCancellableCoroutine cont.resume(null)
    BarcodeScanning.getClient().process(img)
        .addOnSuccessListener { list -> cont.resume(list.firstOrNull { it.rawValue != null }?.let { it.rawValue!! to mlkitToZxing(it.format) }) }
        .addOnFailureListener { cont.resume(null) }
}

/** Génère le code (noir sur blanc pour garantir la lecture par les bornes). */
fun renderBarcode(content: String, format: String?, size: Int = 720): ImageBitmap? = runCatching {
    val f = runCatching { BarcodeFormat.valueOf(format ?: "QR_CODE") }.getOrDefault(BarcodeFormat.QR_CODE)
    val linear = f in setOf(BarcodeFormat.CODE_128, BarcodeFormat.CODE_39, BarcodeFormat.EAN_13)
    val m = MultiFormatWriter().encode(content, f, size, if (linear) size / 3 else size, mapOf(EncodeHintType.MARGIN to 1))
    val px = IntArray(m.width * m.height) { i -> if (m[i % m.width, i / m.width]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
    Bitmap.createBitmap(px, m.width, m.height, Bitmap.Config.ARGB_8888).asImageBitmap()
}.getOrNull()

fun isLinear(format: String?) = format in setOf("CODE_128", "CODE_39", "EAN_13")
