package com.leafvibe.leafvoyage
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
private data class Place(val name:String,val region:String,val description:String)
private val places=listOf(Place("Paris","France","Patrimoine, musées, quartiers et transports."),Place("Strasbourg","France","Centre historique, cathédrale et institutions européennes."),Place("Rome","Italie","Histoire antique, places et patrimoine architectural."),Place("Lisbonne","Portugal","Collines, tramways, quartiers historiques et littoral."),Place("Kyoto","Japon","Temples, jardins et patrimoine culturel."),Place("Reykjavik","Islande","Porte d'entrée vers les paysages volcaniques islandais."),Place("Marrakech","Maroc","Médina, artisanat, jardins et architecture."),Place("New York","États-Unis","Quartiers, musées, parcs et skyline."))
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{VoyageHome()}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun VoyageHome(){var q by remember{mutableStateOf("")};var region by remember{mutableStateOf("Toutes")};var chosen by remember{mutableStateOf<Place?>(null)};var tab by remember{mutableStateOf("Destinations")};val context=androidx.compose.ui.platform.LocalContext.current;val prefs=remember{context.getSharedPreferences("leaf_voyage",0)};var fav by remember{mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet()?: emptySet())};var tripNotes by remember{mutableStateOf(prefs.getString("trip_notes","")?: "")};var travelChecklist by remember{mutableStateOf(prefs.getStringSet("checklist", emptySet())?.toSet()?: emptySet())};val filtered=places.filter{(region=="Toutes"||it.region==region)&&(it.name.contains(q,true)||it.description.contains(q,true))}
MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF3B806D))){Scaffold(topBar={TopAppBar(title={Column { Text("LeafVoyage"); Text("Carnet de découvertes", style=MaterialTheme.typography.labelSmall) }})}){p->LazyColumn(Modifier.fillMaxSize().padding(p).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
item{Text("Prépare tes prochaines découvertes",style=MaterialTheme.typography.headlineSmall);Text("Explore des destinations, garde tes idées et construis tes futurs itinéraires.")}
item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Destinations","Favoris","Carnet").forEach{FilterChip(selected=tab==it,onClick={tab=it},label={Text(it)})}}}
if(tab=="Carnet"){item{Column(verticalArrangement=Arrangement.spacedBy(10.dp)){Text("Mon carnet de voyage",style=MaterialTheme.typography.titleLarge);Text("Tes destinations favorites et tes notes de préparation sont conservées sur cet appareil.");if(fav.isEmpty())Text("Ajoute des destinations aux favoris pour les retrouver ici.") else fav.forEach{Text("• $it")};Text("Liste de préparation",style=MaterialTheme.typography.titleMedium);listOf("Vérifier les documents de voyage","Réserver le transport","Prévoir l’hébergement","Préparer les bagages","Vérifier la météo","Prévoir un budget").forEach{task->Row { Checkbox(checked=travelChecklist.contains(task),onCheckedChange={checked->val next=if(checked)travelChecklist+task else travelChecklist-task;travelChecklist=next;prefs.edit().putStringSet("checklist",next).apply()});Text(task,Modifier.padding(top=12.dp))}};OutlinedTextField(value=tripNotes,onValueChange={tripNotes=it},modifier=Modifier.fillMaxWidth(),label={Text("Notes, idées et préparation")},minLines=4);Button(onClick={prefs.edit().putString("trip_notes",tripNotes).apply()}){Text("Enregistrer mes notes")}}}}
else{item{OutlinedTextField(q,{q=it},Modifier.fillMaxWidth(),label={Text("Rechercher une destination")},singleLine=true)};item{androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){items(listOf("Toutes")+places.map{it.region}.distinct()){r->FilterChip(selected=region==r,onClick={region=r},label={Text(if(r=="Toutes")"Toutes les destinations" else r)})}}}
val shown=if(tab=="Favoris")filtered.filter{fav.contains(it.name)}else filtered
items(shown){place->ElevatedCard(onClick={chosen=place},modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp)){Column(Modifier.weight(1f)){Text(place.name,style=MaterialTheme.typography.titleMedium);Text(place.region,style=MaterialTheme.typography.labelMedium);Text(place.description)};TextButton(onClick={fav=if(fav.contains(place.name))fav-place.name else fav+place.name;prefs.edit().putStringSet("favorites",fav).apply()}){Text(if(fav.contains(place.name))"★" else "☆")}}}}
}
chosen?.let{place->item{ElevatedCard{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(place.name,style=MaterialTheme.typography.titleLarge);Text(place.region);Text(place.description);Text("À enrichir : carte, lieux à visiter, durée conseillée, budget, saison, transports, notes personnelles et itinéraire.");OutlinedButton(onClick={chosen=null}){Text("Retour aux destinations")}}}}}
}}}}
