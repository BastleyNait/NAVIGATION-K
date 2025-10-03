package com.example.navik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.navik.ui.theme.NAVIKTheme
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NAVIKTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        // Pantalla principal
        composable("home") {
            HomeScreen(
                onNavigateToDetail = { user ->
                    // Navegación con objeto User completo
                    navController.navigate("detail/${user.id}/${URLEncoder.encode(user.name, StandardCharsets.UTF_8.toString())}/${URLEncoder.encode(user.email, StandardCharsets.UTF_8.toString())}/${user.age}/${URLEncoder.encode(user.city, StandardCharsets.UTF_8.toString())}")
                },
                onNavigateToSimpleDetail = { title, number ->
                    // Navegación con datos simples
                    navController.navigate("simple_detail/${URLEncoder.encode(title, StandardCharsets.UTF_8.toString())}/$number")
                }
            )
        }

        // Pantalla de detalles con objeto User
        composable("detail/{id}/{name}/{email}/{age}/{city}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
            val name = backStackEntry.arguments?.getString("name")?.let { 
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) 
            } ?: ""
            val email = backStackEntry.arguments?.getString("email")?.let { 
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) 
            } ?: ""
            val age = backStackEntry.arguments?.getString("age")?.toIntOrNull() ?: 0
            val city = backStackEntry.arguments?.getString("city")?.let { 
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) 
            } ?: ""

            val user = User(id, name, email, age, city)

            DetailScreen(
                user = user,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Pantalla de detalles simples
        composable("simple_detail/{title}/{number}") { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title")?.let { 
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) 
            }
            val number = backStackEntry.arguments?.getString("number")?.toIntOrNull()

            SimpleDetailScreen(
                title = title,
                number = number,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}