package com.example.taxiseguro.componentes

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.exifinterface.media.ExifInterface

private val cacheFotosNormales = LruCache<Int, ImageBitmap>(60)
private val cacheFotosHorizontales = LruCache<Int, ImageBitmap>(60)

/**
 * Carga un recurso drawable corrigiendo su orientación EXIF natural.
 * Si [forzarHorizontal] es true y la imagen resultante es vertical (alto > ancho), la rota 90°.
 */
@SuppressLint("ResourceType")
private fun cargarBitmapProcesado(
    context: Context,
    @DrawableRes resId: Int,
    forzarHorizontal: Boolean
): ImageBitmap = runCatching {
    val orientacion = context.resources.openRawResource(resId).use { stream ->
        runCatching {
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    }

    val original = BitmapFactory.decodeResource(context.resources, resId)
        ?: return@runCatching ImageBitmap(1, 1)

    val gradosExif = when (orientacion) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

    val corregido = rotarBitmapSiNecesario(original, gradosExif)
    val finalBitmap = if (forzarHorizontal && corregido.height > corregido.width) {
        rotarBitmapSiNecesario(corregido, 90f)
    } else {
        corregido
    }

    finalBitmap.asImageBitmap()
}.getOrDefault(ImageBitmap(1, 1))

private fun rotarBitmapSiNecesario(source: Bitmap, grados: Float): Bitmap {
    if (grados == 0f) return source
    val matrix = Matrix().apply { postRotate(grados) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}

fun cargarBitmapNormalExif(context: Context, @DrawableRes resId: Int): ImageBitmap =
    cacheFotosNormales.get(resId) ?: cargarBitmapProcesado(context, resId, forzarHorizontal = false)
        .also { cacheFotosNormales.put(resId, it) }

fun cargarBitmapHorizontal(context: Context, @DrawableRes resId: Int): ImageBitmap =
    cacheFotosHorizontales.get(resId) ?: cargarBitmapProcesado(context, resId, forzarHorizontal = true)
        .also { cacheFotosHorizontales.put(resId, it) }

@Composable
fun rememberFotoNormalExif(@DrawableRes resId: Int): ImageBitmap {
    val context = LocalContext.current
    return remember(resId) { cargarBitmapNormalExif(context, resId) }
}

@Composable
fun rememberFotoHorizontal(@DrawableRes resId: Int): ImageBitmap {
    val context = LocalContext.current
    return remember(resId) { cargarBitmapHorizontal(context, resId) }
}
