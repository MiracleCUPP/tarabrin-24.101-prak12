package com.example.pz12moviecatalog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { MaterialTheme { CatalogApp() } }
 }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CatalogApp() {
 val nav = rememberNavController()
 val favorites = remember { mutableStateListOf<Int>() }
 var query by rememberSaveable { mutableStateOf("") }
 var byYear by rememberSaveable { mutableStateOf(false) }
 NavHost(nav, startDestination = "home") {
  composable("home") {
   Scaffold(topBar = { TopAppBar(title = { Text("Каталог фильмов") }, actions = { TextButton(onClick = { nav.navigate("favorites") }) { Text("Избранное") } }) }) { padding ->
    Column(Modifier.padding(padding).padding(16.dp)) {
     OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Поиск") }, singleLine = true)
     TextButton(onClick = { byYear = !byYear }) { Text(if(byYear) "Сортировка: год" else "Сортировка: название") }
     val filtered = movies.filter { it.title.contains(query, ignoreCase = true) }
     MovieList(if(byYear) filtered.sortedByDescending { it.year } else filtered.sortedBy { it.title }, favorites) { nav.navigate("detail/$it") }
    }
   }
  }
  composable("favorites") {
   Scaffold(topBar = { TopAppBar(title = { Text("Избранное") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Назад") } }) }) { padding ->
    Column(Modifier.padding(padding).padding(16.dp)) { MovieList(movies.filter { it.id in favorites }, favorites) { nav.navigate("detail/$it") } }
   }
  }
  composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
   val movie = movies.firstOrNull { it.id == entry.arguments?.getInt("id") } ?: return@composable
   Scaffold(topBar = { TopAppBar(title = { Text("О фильме") }, navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Назад") } }) }) { padding ->
    Column(Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
     Text(movie.title, style = MaterialTheme.typography.headlineMedium)
     Text("${movie.year} • ${movie.genre}")
     Text(movie.description)
     Button(onClick = { if(movie.id in favorites) favorites.remove(movie.id) else favorites.add(movie.id) }) { Text(if(movie.id in favorites) "Убрать из избранного" else "В избранное") }
    }
   }
  }
 }
}
@Composable fun MovieList(list: List<Movie>, favorites: List<Int>, onClick: (Int) -> Unit) {
 if(list.isEmpty()) Text("Список пуст")
 LazyColumn(state = rememberLazyListState(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
  items(list, key = { it.id }) { movie ->
   Card(Modifier.fillMaxWidth().clickable { onClick(movie.id) }) {
    Column(Modifier.padding(16.dp)) {
     Text(movie.title + if(movie.id in favorites) "  ♥" else "", style = MaterialTheme.typography.titleLarge)
     Text("${movie.year} • ${movie.genre}")
    }
   }
  }
 }
}
