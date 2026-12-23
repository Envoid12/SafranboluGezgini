package com.example.safranbolugezgini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF29251F)
private val Paper = Color(0xFFF7F3EA)
private val Green = Color(0xFF667A55)
private val Gold = Color(0xFFC69B50)
private val Muted = Color(0xFF827B70)

data class Place(val name: String, val category: String, val description: String, val emoji: String)

private val places = listOf(
    Place("Cinci Hanı", "Tarihî yapı", "Safranbolu'nun simge yapılarından biri olan tarihî hanı keşfet.", "🏛️"),
    Place("Safranbolu Evleri", "Mimari", "Geleneksel Osmanlı dönemi evleri ve dar sokakları gez.", "🏘️"),
    Place("Tokatlı Kanyonu", "Doğa", "Doğayla iç içe manzaraların keyfini çıkar.", "🌿"),
    Place("Hıdırlık Tepesi", "Manzara", "Safranbolu'yu panoramik olarak seyret.", "⛰️")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SafranboluApp() }
    }
}

@Composable
fun SafranboluApp() {
    var tab by remember { mutableStateOf("Keşfet") }
    var selected by remember { mutableStateOf<Place?>(null) }
    val favorites = remember { mutableStateListOf<String>() }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Green, secondary = Gold, background = Paper, surface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Paper) {
            Scaffold(
                containerColor = Paper,
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        listOf(
                            Triple("Keşfet", Icons.Default.Explore, "Keşfet"),
                            Triple("Favoriler", Icons.Default.Favorite, "Favoriler"),
                            Triple("Profil", Icons.Default.Person, "Profil")
                        ).forEach { (label, icon, route) ->
                            NavigationBarItem(
                                selected = tab == route,
                                onClick = { selected = null; tab = route },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.padding(padding).fillMaxSize()) {
                    if (selected != null) {
                        DetailScreen(selected!!, favorites.contains(selected!!.name),
                            onBack = { selected = null },
                            onFavorite = {
                                if (favorites.contains(selected!!.name)) favorites.remove(selected!!.name)
                                else favorites.add(selected!!.name)
                            })
                    } else when (tab) {
                        "Keşfet" -> ExploreScreen(onSelect = { selected = it })
                        "Favoriler" -> FavoritesScreen(
                            favorites.mapNotNull { name -> places.find { it.name == name } },
                            onSelect = { selected = it }
                        )
                        else -> ProfileScreen(favorites.size)
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(onSelect: (Place) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("SAFRANBOLU GEZGİNİ", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("Şehrin güzelliklerini\nkeşfet.", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp)
            Spacer(Modifier.height(8.dp))
            Text("Tarih, kültür ve doğa bir arada.", color = Muted, fontSize = 15.sp)
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFFE5DDCA), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏘️", fontSize = 42.sp)
                    Text("UNESCO Dünya Mirası", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text("Safranbolu • Karabük", color = Muted, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Keşfedilecek yerler", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        items(places) { place -> PlaceCard(place, onClick = { onSelect(place) }) }
    }
}

@Composable
fun PlaceCard(place: Place, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp))
            .clickable { onClick() }.padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(66.dp).background(Color(0xFFECE5D7), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
            Text(place.emoji, fontSize = 30.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(place.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(place.category, color = Green, fontSize = 12.sp)
            Text(place.description, color = Muted, fontSize = 12.sp, maxLines = 2)
        }
        trailing?.invoke()
    }
}

@Composable
fun FavoritesScreen(items: List<Place>, onSelect: (Place) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Favori yerler", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Kaydettiğin yerler burada.", color = Muted)
        Spacer(Modifier.height(18.dp))
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FavoriteBorder, null, tint = Green, modifier = Modifier.size(42.dp))
                    Text("Henüz favori eklemedin.", color = Muted)
                }
            }
        } else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { PlaceCard(it, onClick = { onSelect(it) }) }
        }
    }
}

@Composable
fun DetailScreen(place: Place, isFavorite: Boolean, onBack: () -> Unit, onFavorite: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("‹  Geri", color = Green, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onBack() }.padding(vertical = 8.dp))
        Box(Modifier.fillMaxWidth().height(230.dp).background(Color(0xFFE5DDCA), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Text(place.emoji, fontSize = 76.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text(place.category.uppercase(), color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(place.name, color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(place.description, color = Muted, fontSize = 16.sp, lineHeight = 24.sp)
        Spacer(Modifier.height(22.dp))
        Button(onClick = onFavorite, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Green), shape = RoundedCornerShape(14.dp)) {
            Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null)
            Spacer(Modifier.width(8.dp))
            Text(if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle")
        }
    }
}

@Composable
fun ProfileScreen(favoriteCount: Int) {
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(22.dp))
        Box(Modifier.size(94.dp).background(Color(0xFFE5DDCA), CircleShape), contentAlignment = Alignment.Center) {
            Text("👤", fontSize = 42.sp)
        }
        Spacer(Modifier.height(14.dp))
        Text("Safranbolu Gezgini", color = Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text("Misafir Kullanıcı", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Safranbolu'yu keşfetmeye hazır!", color = Muted)
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("0", "Gezilen yer")
            StatCard("$favoriteCount", "Favori")
            StatCard("0", "Yorum")
        }
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Profil özeti", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text("Safranbolu'nun tarihî ve doğal güzelliklerini keşfet. Beğendiğin yerleri favorilerine ekleyerek kendi gezi listeni oluştur.", color = Muted, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
fun StatCard(value: String, label: String) {
    Column(Modifier.width(100.dp).background(Color.White, RoundedCornerShape(16.dp)).padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 11.sp)
    }
}
