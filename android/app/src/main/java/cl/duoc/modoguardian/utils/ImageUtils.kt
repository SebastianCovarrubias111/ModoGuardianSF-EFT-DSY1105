package cl.duoc.modoguardian.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max

/** Reduce y comprime la foto antes de enviarla al backend (base64 JPEG). */
object ImageUtils {

    fun uriABase64(context: Context, uri: Uri, ladoMaximo: Int = 1024, calidad: Int = 70): String? = try {
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
        var escala = 1
        while (max(opciones.outWidth, opciones.outHeight) / (escala * 2) >= ladoMaximo) escala *= 2
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = escala })
        }
        bitmap?.let {
            val salida = ByteArrayOutputStream()
            it.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
        }
    } catch (e: Exception) {
        null
    }

    fun base64ABitmap(base64: String?): Bitmap? = try {
        base64?.let { Base64.decode(it, Base64.DEFAULT) }?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    } catch (e: Exception) {
        null
    }
}
