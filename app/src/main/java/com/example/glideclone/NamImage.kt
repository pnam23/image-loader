package com.example.glideclone

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.example.imageloader.core.NamImage
import com.example.imageloader.transformation.CircleCropTransformation
import com.example.imageloader.transformation.RoundedCornersTransformation
import java.util.Date

@Composable
fun NamImageDemo(modifier: Modifier = Modifier) {
//    val imageUrl = "https://upload.wikimedia.org/wikipedia/commons/f/ff/Pizigani_1367_Chart_10MB.jpg"
//    val imageUrl = "https://learnandsupport.getolympus.com/sites/default/files/styles/hero_large/public/2023-05/20230331-_3310123-edit-ftsmithphotos.jpg?itok=M4h9TNHW"
val imageUrl = "https://svs.gsfc.nasa.gov/vis/a020000/a020200/a020255/frames/3840x2160_16x9_60p/Shot48/Shot48Frames/Shot48.00001.png"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        NamImage(
            model = imageUrl,
            modifier = modifier,
            placeholder = painterResource(R.drawable.ic_loading),
            error = painterResource(R.drawable.ic_error),
            transformations = listOf(
//                CircleCropTransformation()
                RoundedCornersTransformation(32f)
            ),
            contentDescription = "My image",
        )

    }
}