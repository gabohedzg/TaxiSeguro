package com.example.taxiseguro.componentes

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cacheFotosNormales = LruCache<Int, ImageBitmap>(60)
private val cacheFotosHorizontales = LruCache<Int, ImageBitmap>(60)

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

// AHORA SON ASÍNCRONAS Y DEVUELVEN NULL MIENTRAS CARGAN
@Composable
fun rememberFotoNormalExif(@DrawableRes resId: Int): ImageBitmap? {
    val context = LocalContext.current
    val state = produceState<ImageBitmap?>(initialValue = null, resId) {
        value = withContext(Dispatchers.IO) {
            cargarBitmapNormalExif(context, resId)
        }
    }
    return state.value
}

@Composable
fun rememberFotoHorizontal(@DrawableRes resId: Int): ImageBitmap? {
    val context = LocalContext.current
    val state = produceState<ImageBitmap?>(initialValue = null, resId) {
        value = withContext(Dispatchers.IO) {
            cargarBitmapHorizontal(context, resId)
        }
    }
    return state.value
}