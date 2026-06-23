package com.example.alldoccompose.ui.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    text: String,
    modifier: Modifier = Modifier,
    navItem: (@Composable () -> Unit)? = null,
    menuItems: (@Composable () -> Unit)? = null
) {

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        title = {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 18.sp),
                modifier = modifier

            )
        },
        navigationIcon = {
            if (navItem != null) {
                Row {
                    Spacer(modifier = Modifier.width(16.dp))
                    navItem()
                }
            }
        },
        actions = {
            if (menuItems != null) {
                Row {
                    menuItems()
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        })
}