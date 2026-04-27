package ru.yandex.buggyweatherapp.domain.usecase

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GetDateTimeStringFromTimestampUseCase {

    operator fun invoke(timestamp: Long): String {
        val date = Date(timestamp * 1000)
        val sdf = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.getDefault())

        return sdf.format(date)
    }
}