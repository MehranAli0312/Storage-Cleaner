package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView

@Composable
fun JunkScreen(navController: NavHostController) {

    var isAnimationSizeVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        AppBar(
            text = stringResource(R.string.cleaner),
            mContainerColor = MaterialTheme.colorScheme.primary,
            mTitleColor = Color.White,
            navItem = {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "",
                )
            },
            menuItems = { },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.primary)

        ) {

            JunkStorageIndicator(
                modifier = Modifier.fillMaxWidth(),
                isAnimationSizeVisible = isAnimationSizeVisible
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp)
                            .padding(top = 14.dp),
                    )
                    {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(7.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_red_info),
                                tint = MaterialTheme.colorScheme.error,
                                contentDescription = "Info",
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(
                                text = stringResource(R.string.no_personal_data),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        JunkFilesRow()
                        AddSpacer()

                        TempFilesRow()
                        AddSpacer()

                        CacheFilesRow()
                        AddSpacer()

                        APKFilesRow()
                        AddSpacer()

                        ResidualsFilesRow()
                        AddSpacer()
                    }

                    AnimatedButton(cornerRadius = 12.dp, onClick = { }) {
                        Text(
                            text = stringResource(R.string.clean_button, "179 MB"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }

        }

    }
}

@Composable
private fun JunkStorageIndicator(
    modifier: Modifier = Modifier,
    isAnimationSizeVisible: Boolean,
    junkSize: String = stringResource(R.string.junk_size),
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {

        LottieView(
            animationRes = R.raw.phone_cleaner, modifier = Modifier.size(200.dp)
        )

        if (isAnimationSizeVisible) {
            Column(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row() {
                    Text(
                        text = junkSize,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.surface,
                        ),
                    )
                    Text(
                        text = "GB", style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.surface,
                        ), modifier = Modifier.align(Alignment.Bottom)
                    )
                }
                Text(
                    text = stringResource(R.string.junk_files),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            }
        }
    }
}


@Composable
private fun JunkFilesRow(
    modifier: Modifier = Modifier,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Icon(
            painterResource(R.drawable.ic_delete),
            contentDescription = stringResource(R.string.junk_files),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            maxLines = 1,
            textAlign = TextAlign.Start,
            text = stringResource(R.string.junk_files),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = stringResource(R.string.junk_files_size),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
        )
        RadioButton(selected = true, onClick = {})
    }

}

@Composable
private fun TempFilesRow(
    modifier: Modifier = Modifier,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Icon(
            painterResource(R.drawable.ic_files),
            contentDescription = stringResource(R.string.temporary_files),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            maxLines = 1,
            textAlign = TextAlign.Start,
            text = stringResource(R.string.temporary_files),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = stringResource(R.string.junk_files_size),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
        )
        RadioButton(selected = true, onClick = {})
    }
}

@Composable
private fun CacheFilesRow(
    modifier: Modifier = Modifier,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Icon(
            painterResource(R.drawable.ic_cache_files),
            contentDescription = stringResource(R.string.cache_files),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            maxLines = 1,
            textAlign = TextAlign.Start,
            text = stringResource(R.string.cache_files),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = stringResource(R.string.junk_files_size),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
        )
        RadioButton(selected = true, onClick = {})
    }
}

@Composable
private fun APKFilesRow(
    modifier: Modifier = Modifier,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Icon(
            painterResource(R.drawable.ic_apk_cache),
            contentDescription = stringResource(R.string.apk_cache_files),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            maxLines = 1,
            textAlign = TextAlign.Start,
            text = stringResource(R.string.apk_cache_files),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = stringResource(R.string.junk_files_size),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
        )
        RadioButton(selected = true, onClick = {})
    }
}

@Composable
private fun ResidualsFilesRow(
    modifier: Modifier = Modifier,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Icon(
            painterResource(R.drawable.ic_files),
            contentDescription = stringResource(R.string.residuals_files),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            maxLines = 1,
            textAlign = TextAlign.Start,
            text = stringResource(R.string.residuals_files),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = stringResource(R.string.junk_files_size),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
        )
        RadioButton(selected = true, onClick = {})
    }
}


@Composable
fun AddSpacer() {
    Spacer(Modifier.height(10.dp))
    Spacer(
        Modifier
            .height(0.5.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary)
    )
    Spacer(Modifier.height(10.dp))
}