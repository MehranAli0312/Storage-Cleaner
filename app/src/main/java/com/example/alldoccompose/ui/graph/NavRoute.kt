package com.example.alldoccompose.ui.graph

private object Routes {

    const val SPLASH_SCREEN = "SPLASH_SCREEN"
    const val BATTERY_INFO_SCREEN = "BATTERY_INFO_SCREEN"
    const val JUNK_SCREEN = "JUNK_SCREEN"
    const val DASH_BOARD_SCREEN = "DASH_BOARD_SCREEN"
    const val EXIT_SCREEN = "EXIT_SCREEN"

    const val AI_ART = "AI_ART"
    const val INSPIRATION = "INSPIRATION"
    const val MY_CREATION = "MY_CREATION"
    const val GENERATION_SCREEN = "GENERATION_SCREEN"
    const val SAVE_SCREEN = "SAVE_SCREEN"

    const val LANGUAGE_SCREEN = "LANGUAGE_SCREEN"
    const val FIRST_TIME_LANGUAGE_SCREEN = "FIRST_TIME_LANGUAGE_SCREEN"
    const val SETTING_SCREEN = "SETTING_SCREEN"

    const val HOME_SCREEN = "HOME_SCREEN"
    const val RECENT_SCREEN = "RECENT_SCREEN"
    const val BOOKMARK_SCREEN = "BOOKMARK_SCREEN"
    const val UPGRADE_SCREEN = "UPGRADE_SCREEN"
}

sealed class NavRoute(val route: String) {
    data object SplashScreenRoute : NavRoute(Routes.SPLASH_SCREEN)
    data object BatteryInfoScreenRoute : NavRoute(Routes.BATTERY_INFO_SCREEN)
    data object JunkScreenRoute : NavRoute(Routes.JUNK_SCREEN)
    data object DashboardScreenRoute : NavRoute(Routes.DASH_BOARD_SCREEN)
    data object ExitScreenRoute : NavRoute(Routes.EXIT_SCREEN)

    data object SettingScreenRoute : NavRoute(Routes.SETTING_SCREEN)

    data object HomeScreenRoute : NavRoute(Routes.HOME_SCREEN)
    data object ToolsScreenRoute : NavRoute(Routes.RECENT_SCREEN)

    data object LanguageScreenRoute : NavRoute(Routes.LANGUAGE_SCREEN)
    data object UpgradeScreenRoute : NavRoute(Routes.UPGRADE_SCREEN)

}