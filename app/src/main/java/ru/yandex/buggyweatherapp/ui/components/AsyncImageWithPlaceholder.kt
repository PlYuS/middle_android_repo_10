package ru.yandex.buggyweatherapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import ru.yandex.buggyweatherapp.R

@Composable
fun AsyncImageWithPlaceholder(
    modifier: Modifier = Modifier,
    model: Any?,
    @DrawableRes placeholderId: Int = R.drawable.ic_thermostat,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    colorFilter: ColorFilter? = null,
) {
    AsyncImage(
        modifier = modifier,
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        placeholder = painterResource(placeholderId),
        error = painterResource(placeholderId),
        colorFilter = colorFilter,
    )
}