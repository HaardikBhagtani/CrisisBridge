package com.haardik.crisisbridge

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.haardik.crisisbridge.navigation.CrisisNavGraph

@Composable
fun CrisisBridgeApp() {
    val navController = rememberNavController()

    Surface(
        color = MaterialTheme.colorScheme.background
    ) {
        CrisisNavGraph(navController = navController)
    }
}
