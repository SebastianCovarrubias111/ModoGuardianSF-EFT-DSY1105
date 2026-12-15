package cl.duoc.modoguardian.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Recurso nativo 1: CÁMARA. Crea un archivo temporal seguro (FileProvider) donde la cámara guarda la foto. */
object CameraUtils {
    fun crearUriFoto(context: Context): Uri {
        val dir = File(context.cacheDir, "fotos").apply { mkdirs() }
        val archivo = File.createTempFile("entrega_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }
}
