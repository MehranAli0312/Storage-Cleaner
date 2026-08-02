package com.example.alldoccompose.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.models.allLanguages
import com.example.alldoccompose.ui.models.resolveDefaultLanguageCode
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.BrandGradient
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.SplashViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun LocalizeScreen(
    navController: NavHostController,
    isFirstSession: Boolean = false,
    languageViewModel: LanguageViewModel = koinViewModel(),
    splashViewModel: SplashViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var selectedLanguage by rememberSaveable {
        mutableStateOf(
            if (isFirstSession) {
                resolveDefaultLanguageCode()
            } else {
                languageViewModel.currentLanguageCode
            }
        )
    }

    val infinite = rememberInfiniteTransition(label = "CleanerCardLux")

    val arrowNudge by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "arrow",
    )


    LaunchedEffect(isFirstSession) {
        val resolvedCode = if (isFirstSession) {
            val systemLanguageCode = resolveDefaultLanguageCode()
            selectedLanguage = systemLanguageCode
            languageViewModel.changeLanguage(systemLanguageCode)
            languageViewModel.applyLanguage(context, systemLanguageCode)
            systemLanguageCode
        } else if (languageViewModel.currentLanguageCode.isNotBlank()) {
            selectedLanguage = languageViewModel.currentLanguageCode
            languageViewModel.currentLanguageCode
        } else {
            selectedLanguage
        }

        val index = allLanguages.indexOfFirst { it.code.equals(resolvedCode, ignoreCase = true) }
        if (index >= 0) {
            listState.scrollToItem(index)
        }
    }

    val applyAndNavigate: () -> Unit = {
        languageViewModel.changeLanguage(selectedLanguage)
        languageViewModel.applyLanguage(context, selectedLanguage)
        if (isFirstSession) {
            splashViewModel.writeSplashStatus()
            goToHome(navController)
        } else {
            navController.popBackStack()
        }
    }

    BackHandler(enabled = true) {
        applyAndNavigate()
    }

    Scaffold(
        topBar = {
            AppBar(
                text = stringResource(R.string.settings_language),
                navItem = if (isFirstSession) {
                    null
                } else {
                    {
                        Icon(
                            modifier = Modifier.bounceClick {
                                navController.popBackStack()
                            },
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                },
                menuItems = {
                    Row(
                        modifier = Modifier
                            .bounceClick {
                                applyAndNavigate()
                            }
                            .clip(RoundedCornerShape(50))
                            .background(brush = BrandGradient.brush, shape = RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.done),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                fontSize = 12.sp,
                            ),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_forward),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .offset(x = arrowNudge.dp),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = allLanguages,
                    key = { language -> language.code },
                ) { language ->
                    val isSelected = language.code.equals(selectedLanguage, ignoreCase = true)

                    LanguageItemCard(
                        flagRes = language.flag,
                        name = language.name,
                        isSelected = isSelected,
                        onClick = { selectedLanguage = language.code },
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageItemCard(
    flagRes: Int,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                AppMainColor.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(flagRes),
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
            )

            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            )

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = AppMainColor,
                    unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                ),
            )
        }
    }
}
