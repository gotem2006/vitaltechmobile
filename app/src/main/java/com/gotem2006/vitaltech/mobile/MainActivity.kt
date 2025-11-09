package com.gotem2006.vitaltech.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gotem2006.vitaltech.core.designsystem.MarketTheme
import com.gotem2006.vitaltech.feature.cart.CartScreen
import com.gotem2006.vitaltech.feature.catalog.CatalogScreen
import com.gotem2006.vitaltech.core.api.VitalApi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VitalApi.init(applicationContext)
        setContent {
            MarketTheme {
                Surface { AppNav() }
            }
        }
    }
}

object Routes {
    const val CATALOG = "catalog"
    const val CART = "cart"
}

@Composable
private fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.CATALOG) {
        composable(Routes.CATALOG) {
            CatalogScreen(
                onOpenProduct = { /* nav.navigate("product/$it") */ },
                onOpenCart = { nav.navigate(Routes.CART) }
            )
        }
        composable(Routes.CART) {
            CartScreen(
                onBack = { nav.popBackStack() }
            )
        }
    }
}
