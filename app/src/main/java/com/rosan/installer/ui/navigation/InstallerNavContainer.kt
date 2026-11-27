// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.rosan.installer.domain.settings.model.preferences.ThemeState
import com.rosan.installer.ui.page.main.settings.SettingsSharedViewModel
import com.rosan.installer.ui.page.main.settings.config.apply.ApplyPage
import com.rosan.installer.ui.page.main.settings.config.edit.EditPage
import com.rosan.installer.ui.page.main.settings.home.installer.DefaultInstallerPage
import com.rosan.installer.ui.page.main.settings.home.priv.PrivPage
import com.rosan.installer.ui.page.main.settings.preferred.about.AboutPage
import com.rosan.installer.ui.page.main.settings.preferred.about.OpenSourceLicensePage
import com.rosan.installer.ui.page.main.settings.preferred.installer.InstallerGlobalSettingsPage
import com.rosan.installer.ui.page.main.settings.preferred.installer.authorizer.AuthorizerCustPage
import com.rosan.installer.ui.page.main.settings.preferred.installer.dialog.DialogSettingsPage
import com.rosan.installer.ui.page.main.settings.preferred.installer.notification.NotificationSettingsPage
import com.rosan.installer.ui.page.main.settings.preferred.lab.LabPage
import com.rosan.installer.ui.page.main.settings.preferred.network.NetworkPage
import com.rosan.installer.ui.page.main.settings.preferred.theme.ThemeSettingsPage
import com.rosan.installer.ui.page.main.settings.preferred.uninstaller.UninstallerGlobalSettingsPage
import org.koin.androidx.compose.koinViewModel

@Composable
fun InstallerNavContainer(uiState: ThemeState) {
    val sharedViewModel: SettingsSharedViewModel = koinViewModel(
        viewModelStoreOwner = LocalActivity.current as ComponentActivity,
    )

    val backStack = remember { mutableStateListOf<Route>(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    val useBlur = false

    BackHandler(enabled = backStack.size > 1) {
        navigator.pop()
    }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
    ) {
        val currentRoute = backStack.lastOrNull() ?: Route.Main
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "InstallerNavContainer",
        ) { route ->
            when (route) {
                is Route.Main -> Material3MainPageWrapper(uiState, sharedViewModel)

                is Route.EditConfig -> EditPage(
                    id = if (route.id != -1L) route.id else null,
                    useBlur = useBlur,
                )

                is Route.ApplyConfig -> ApplyPage(route.id, useBlur)

                is Route.About -> AboutPage(useBlur)

                is Route.OpenSourceLicense -> OpenSourceLicensePage(useBlur)

                is Route.Theme -> ThemeSettingsPage()

                is Route.Network -> NetworkPage(useBlur)

                is Route.InstallerGlobal -> InstallerGlobalSettingsPage(useBlur)

                is Route.AuthorizerCust -> AuthorizerCustPage(useBlur)

                is Route.DialogSettings -> DialogSettingsPage(useBlur)

                is Route.NotificationSettings -> NotificationSettingsPage(useBlur)

                is Route.UninstallerGlobal -> UninstallerGlobalSettingsPage(useBlur)

                is Route.Lab -> LabPage(useBlur)

                is Route.DefaultInstaller -> DefaultInstallerPage(useBlur)

                is Route.Priv -> PrivPage(useBlur)
            }
        }
    }
}
