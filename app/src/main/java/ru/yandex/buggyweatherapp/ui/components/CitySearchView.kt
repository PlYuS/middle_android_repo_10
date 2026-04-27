package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import ru.yandex.buggyweatherapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchView(
    modifier: Modifier = Modifier,
    onSearchClick: (String) -> Unit,
    onCurrentLocationClick: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }

    OutlinedTextField(
        modifier = modifier,
        value = searchText,
        onValueChange = { searchText = it },
        label = {
            Text(stringResource(R.string.search_city))
        },
        placeholder = {
            Text(stringResource(R.string.search_placeholder))
        },
        leadingIcon = {
            IconButton(
                onClick = {
                    onCurrentLocationClick()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = stringResource(R.string.current_location),
                )
            }
        },
        trailingIcon = {
            IconButton(onClick = {
                onSearchClick(searchText)
                searchText = ""
            }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_city),
                )
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSearchClick(searchText)
            searchText = ""
        })
    )
}