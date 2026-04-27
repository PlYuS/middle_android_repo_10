package ru.yandex.buggyweatherapp.domain.usecase

import javax.inject.Inject

class GetIconUrlFromCodeUseCase @Inject constructor() {

    operator fun invoke(iconCode: String): String {
        return "https://openweathermap.org/img/wn/$iconCode@2x.png"
    }
}