@file:Suppress("UNCHECKED_CAST")

package com.foxitesign.presentation.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File


fun imageToBitmap(pdfFile: File): Bitmap? {
    try {
        val bmOptions: BitmapFactory.Options = BitmapFactory.Options()
        return BitmapFactory.decodeFile(pdfFile.absolutePath, bmOptions)
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
    return null
}

fun compressImage(image: Bitmap, rex: Int): Bitmap? {
    val baos = ByteArrayOutputStream()
    image.compress(Bitmap.CompressFormat.JPEG,
        100,
        baos) //Compression quality, here 100 means no compression, the storage of compressed data to baos
    var options = 90
    while (baos.toByteArray().size / 1024 > rex) {  //Loop if compressed picture is greater than 400kb, than to compression
        baos.reset() //Reset baos is empty baos
        image.compress(Bitmap.CompressFormat.JPEG,
            options,
            baos) //The compression options%, storing the compressed data to the baos
        options -= 10 //Every time reduced by 10
    }
    val isBm =
        ByteArrayInputStream(baos.toByteArray()) //The storage of compressed data in the baos to ByteArrayInputStream
    return BitmapFactory.decodeStream(isBm, null, null)
}

fun convertBitmapBase64String(bitmap: Bitmap): String {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)

    //Base64.encodeBase64String("Your data to encrypt in base64",Base64.NO_WRAP)
    return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

}





