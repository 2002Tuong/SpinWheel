package com.example.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

fun Activity.share(data: Any) {
    val uri = data as? Uri
    val intent = Intent(Intent.ACTION_SEND)
    if (uri == null) {
        intent.type = "text/plain"
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.putExtra(Intent.EXTRA_TEXT, data as String)
    } else {
        intent.type = "image/*"
        intent.putExtra(Intent.EXTRA_STREAM, uri)
    }

    val chooser = Intent.createChooser(intent, "Share via")
    startActivity(chooser)
}

fun Context.saveBitmapToAppExternal(bitmap: Bitmap, fileName: String = "shared_image.png"): Uri {
    val imagesDir = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "shared")
    if (!imagesDir.exists()) imagesDir.mkdirs()

    val imageFile = File(imagesDir, fileName)
    FileOutputStream(imageFile).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)
}