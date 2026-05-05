package com.debtos.family

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.debtos.family.ui.nav.DebtsRoute
import com.debtos.family.ui.nav.LoginRoute
import com.debtos.family.ui.screens.DebtsScreen
import com.debtos.family.ui.screens.LoginScreen
import com.debtos.family.ui.theme.DebtOsTheme
import com.debtos.family.ui.viewmodel.DebtsViewModel
import com.debtos.family.ui.viewmodel.LoginViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application.asDebtOsApp()
        setContent {
            DebtOsTheme {
                val nav = rememberNavController()
                val token = app.tokenStore.get()
                val role = app.tokenStore.getRole()
                val startDestination =
                    if (!token.isNullOrBlank() && !role.isNullOrBlank()) DebtsRoute else LoginRoute
                NavHost(navController = nav, startDestination = startDestination) {
                    composable(LoginRoute) {
                        val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(app))
                        LoginScreen(
                            viewModel = vm,
                            onLoggedIn = { nav.navigate(DebtsRoute) { popUpTo(LoginRoute) { inclusive = true } } }
                        )
                    }
                    composable(DebtsRoute) {
                        val vm: DebtsViewModel = viewModel(factory = DebtsViewModel.factory(app))
                        DebtsScreen(
                            viewModel = vm,
                            onLogout = {
                                nav.navigate(LoginRoute) {
                                    popUpTo(DebtsRoute) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
