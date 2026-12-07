package com.example.petshop.feature.search

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object CameraScanImageHolder {
    var capturedBitmap by mutableStateOf<Bitmap?>(null)
}
