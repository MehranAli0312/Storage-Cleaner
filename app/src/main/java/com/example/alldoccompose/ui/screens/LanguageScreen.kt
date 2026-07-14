package com.example.alldoccompose.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.CardBlock
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.models.allLanguages
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.LanguageViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun LocalizeScreen(
    navController: NavHostController,
    languageViewModel: LanguageViewModel = koinViewModel(),
) {

    val context = LocalContext.current

// Get the current language code
    val currentLanguageCode = languageViewModel.currentLanguageCode
    val selectedLanguage = rememberSaveable { mutableStateOf(currentLanguageCode) }

    BackHandler(true) {
        navController.popBackStack()
    }


    Scaffold(topBar = {
        AppBar(text = "Language", navItem = {
            Icon(
                modifier = Modifier.bounceClick {
                    navController.popBackStack()
                },
                painter = painterResource(id = R.drawable.ic_back),
                contentDescription = "",
                tint = MaterialTheme.colorScheme.surface

            )
        }, menuItems = {
            Box(
                modifier = Modifier
                    .background(AppMainColor, RoundedCornerShape(15.dp))
                    .bounceClick {
                        languageViewModel.changeLanguage(context, selectedLanguage.value)
                        navController.popBackStack()
                    }
                    .padding(vertical = 5.dp, horizontal = 15.dp)) {
                Text(
                    text = stringResource(R.string.done),
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                )
            }
        })
    }, content = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(allLanguages) { language ->
                    CardBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize()
                            .padding(15.dp)
                            .bounceClick {
                                selectedLanguage.value = language.code
                            }) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(language.flag),
                                contentDescription = "${language.name} Flag",
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .size(40.dp)
                            )

                            // Language Name
                            Text(
                                text = language.name,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 10.dp)
                            )

                            if (language.code == selectedLanguage.value) {
                                Image(
                                    painter = painterResource(R.drawable.ic_selected_language), ""
                                )
                            }

                        }
                    }
                }
            }
        }
    })
}