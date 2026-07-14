package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.AppButton
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.models.WidgetItem
import com.example.alldoccompose.ui.models.widgetItems
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.InactiveInput
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.widget.WidgetPinHelper
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddWidgetsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val junkCleanerViewModel: JunkCleanerViewModel = koinViewModel()
    val junkUiState by junkCleanerViewModel.uiState.collectAsStateWithLifecycle()
    val phoneCleanerSizeText = junkUiState.totalSelectedSizeBytes.formatStorageSize()
    val addedWidgets = remember { mutableStateMapOf<String, Boolean>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (WidgetPinHelper.isPhoneCleanerWidgetPinned(context)) {
            addedWidgets["phone_cleaner"] = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.settings_add_widgets),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(widgetItems) { item ->
                val actionSize = if (item.id == "phone_cleaner") {
                    phoneCleanerSizeText
                } else {
                    item.actionSize
                }

                WidgetCard(
                    item = item,
                    actionSize = actionSize,
                    isAdded = addedWidgets[item.id] == true,
                    onActionClick = {},
                    onAddWidgetClick = {
                        when (item.id) {
                            "phone_cleaner" -> {
                                scope.launch {
                                    when (
                                        WidgetPinHelper.handlePhoneCleanerWidgetPin(
                                            context = context,
                                            junkSizeBytes = junkUiState.totalSelectedSizeBytes,
                                        )
                                    ) {
                                        WidgetPinHelper.PinResult.PinRequested,
                                        WidgetPinHelper.PinResult.AlreadyPinned,
                                        -> addedWidgets[item.id] = true

                                        WidgetPinHelper.PinResult.NotSupported -> Unit
                                    }
                                }
                            }
                            else -> addedWidgets[item.id] = true
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun WidgetCard(
    item: WidgetItem,
    actionSize: String,
    isAdded: Boolean,
    onActionClick: () -> Unit,
    onAddWidgetClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WidgetIcon(item = item)

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(item.titleRes),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(item.descriptionRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                AppButton(
                    text = stringResource(item.actionRes, actionSize),
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 12.dp,
                    verticalPadding = 12.dp,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        AddWidgetButton(
            isAdded = isAdded,
            onClick = onAddWidgetClick,
        )
    }
}

@Composable
private fun WidgetIcon(item: WidgetItem) {
    if (item.iconBackgroundColor != null) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(item.iconBackgroundColor)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(item.iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    } else {
        Image(
            painter = painterResource(item.iconRes),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
        )
    }
}

@Composable
private fun AddWidgetButton(
    isAdded: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (isAdded) InactiveInput else AppMainColor
    val textColor = if (isAdded) InactiveInput else AppMainColor

    Box(
        modifier = Modifier
            .wrapContentSize()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .then(
                if (!isAdded) {
                    Modifier.bounceClick(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.widget_add_to_widgets),
            style = MaterialTheme.typography.labelLarge.copy(
                color = textColor,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}
