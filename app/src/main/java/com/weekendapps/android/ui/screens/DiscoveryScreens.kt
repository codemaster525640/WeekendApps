@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.weekendapps.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.weekendapps.android.Route
import com.weekendapps.android.data.Category
import com.weekendapps.android.data.EventRepository
import com.weekendapps.android.nav.Role
import com.weekendapps.android.nav.WeekendViewModel
import com.weekendapps.android.ui.components.*
import com.weekendapps.android.ui.theme.*

/* ==================== 5. HOME ==================== */
@Composable
fun HomeScreen(nav: NavHostController, vm: WeekendViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val (recs, reason) = remember(ui.interests) { vm.recommendation() }
    val dayEvents = remember(ui.selectedDay) { vm.eventsForSelectedDay() }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 50.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Dims.gutter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("📍 Cheras, Kuala Lumpur")
                    Spacer(Modifier.height(5.dp))
                    Text("Petang, Aisyah 👋", style = MaterialTheme.typography.headlineMedium)
                }
                IconBox(Icons.Filled.Notifications, "Notifications") { nav.navigate(Route.NOTIFICATIONS) }
            }
            Spacer(Modifier.height(18.dp))
        }

        /* ---- SIGNATURE: the Jom Rail ---- */
        item {
            JomRail(
                countdown = vm.countdown,
                counts = vm.dayCounts,
                selected = ui.selectedDay,
                onSelect = vm::selectDay
            )
            Spacer(Modifier.height(18.dp))
        }

        item {
            FakeSearchBar(Modifier.padding(horizontal = Dims.gutter)) { nav.navigate(Route.SEARCH) }
            Spacer(Modifier.height(16.dp))
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dims.gutter),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Category.entries.take(7)) { c ->
                    WChip("${c.emoji} ${c.label}") { nav.navigate(Route.category(c.name)) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        item {
            val day = listOf("Friday", "Saturday", "Sunday")[ui.selectedDay]
            SectionHeader("$day, near you", "See all") { nav.navigate(Route.NEARBY) }
            Spacer(Modifier.height(4.dp))
            Text("Within 15 km of Cheras", Modifier.padding(horizontal = Dims.gutter), color = Mute, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dims.gutter),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(dayEvents, key = { it.id }) { e ->
                    EventCard(e, e.id in ui.saved, { vm.toggleSave(e.id) }) { nav.navigate(Route.detail(e.id)) }
                }
            }
            Spacer(Modifier.height(26.dp))
        }

        /* ---- AI recommendation. Always ships a reason. ---- */
        item {
            Card(
                Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    Modifier.background(Brush.linearGradient(listOf(Ink, Ink2))).padding(16.dp)
                ) {
                    Eyebrow("✨ Picked for you", Marigold)
                    Spacer(Modifier.height(9.dp))
                    Text(reason, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                    Spacer(Modifier.height(13.dp))
                    Button(
                        onClick = { nav.navigate(Route.detail(recs.first().id)) },
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = Ink),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) { Text("Show me", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(26.dp))
        }

        item { SectionHeader("Free this weekend"); Spacer(Modifier.height(12.dp)) }
        items(EventRepository.free(), key = { it.id }) { e ->
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp)) {
                EventRow(e) { nav.navigate(Route.detail(e.id)) }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            SectionHeader("Trending in KL")
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dims.gutter),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(EventRepository.trending().take(4), key = { it.id }) { e ->
                    EventCard(e, e.id in ui.saved, { vm.toggleSave(e.id) }) { nav.navigate(Route.detail(e.id)) }
                }
            }
        }
    }
}

/* ==================== 6. NEARBY ==================== */
@Composable
fun NearbyScreen(nav: NavHostController, vm: WeekendViewModel) {
    var filter by remember { mutableIntStateOf(0) }
    val near = EventRepository.nearby()
    val close = near.filter { it.distanceKm < 5 }
    val far = near.filter { it.distanceKm >= 5 }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 50.dp, bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = Dims.gutter), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Nearby", style = MaterialTheme.typography.headlineMedium)
                    Text("${near.size} events within 15 km · Cheras", color = Mute, fontSize = 13.sp)
                }
                OutlinedButton(onClick = { nav.navigate(Route.MAP) }, shape = RoundedCornerShape(11.dp)) {
                    Text("🗺️ Map", fontSize = 13.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(14.dp))
            ChipRail(
                listOf("Distance", "This weekend", "Under RM50", "Free", "Family friendly", "Top rated"),
                filter
            ) { filter = it }
            Spacer(Modifier.height(18.dp))
        }

        item { Box(Modifier.padding(horizontal = Dims.gutter)) { Eyebrow("Under 5 km") }; Spacer(Modifier.height(11.dp)) }
        items(close, key = { it.id }) { e ->
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp)) { EventRow(e) { nav.navigate(Route.detail(e.id)) } }
        }
        item { Spacer(Modifier.height(16.dp)); Box(Modifier.padding(horizontal = Dims.gutter)) { Eyebrow("5 – 15 km") }; Spacer(Modifier.height(11.dp)) }
        items(far, key = { it.id }) { e ->
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp)) { EventRow(e) { nav.navigate(Route.detail(e.id)) } }
        }
    }
}

/* ==================== 7. SEARCH ==================== */
@Composable
fun SearchScreen(nav: NavHostController) {
    var q by remember { mutableStateOf("") }
    val trending = listOf("Bon Odori 2026" to 212, "Free events this Sunday" to 180,
        "Batik workshop" to 140, "Night market Cheras" to 96, "Live music Bangsar" to 74)
    val results = remember(q) {
        if (q.isBlank()) emptyList()
        else EventRepository.all().filter {
            it.title.contains(q, true) || it.venue.contains(q, true) || it.category.label.contains(q, true)
        }
    }

    Column(Modifier.fillMaxSize().padding(top = 50.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Dims.gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackBox { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = q, onValueChange = { q = it },
                placeholder = { Text("Try 'pasar malam' or 'indie'", color = Mute, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Mute, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(13.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ink, unfocusedBorderColor = Line,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
                )
            )
        }
        Spacer(Modifier.height(18.dp))

        if (q.isNotBlank()) {
            LazyColumn(contentPadding = PaddingValues(horizontal = Dims.gutter)) {
                item {
                    Eyebrow("${results.size} result${if (results.size == 1) "" else "s"}")
                    Spacer(Modifier.height(11.dp))
                }
                items(results, key = { it.id }) { e ->
                    Box(Modifier.padding(vertical = 5.dp)) { EventRow(e) { nav.navigate(Route.detail(e.id)) } }
                }
                if (results.isEmpty()) item {
                    // Empty state as invitation, not apology.
                    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 28.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("No events match \"$q\"", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Try a category, a neighbourhood, or an organizer name.", color = Mute, fontSize = 13.sp)
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = Dims.gutter, vertical = 4.dp)) {
                item {
                    Eyebrow("Trending searches in KL")
                    Spacer(Modifier.height(6.dp))
                }
                items(trending) { (label, pct) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { q = label }.padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${trending.indexOfFirst { it.first == label } + 1}", color = Mute,
                            fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                        Text(label, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("↑ $pct%", color = Pandan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = Line)
                }
                item {
                    Spacer(Modifier.height(22.dp))
                    Eyebrow("Browse all categories")
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Category.entries.forEach { c ->
                            Card(
                                onClick = { nav.navigate(Route.category(c.name)) },
                                Modifier.width(100.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Line),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Column(Modifier.padding(vertical = 13.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(c.emoji, fontSize = 20.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(c.label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
    }
}

/* ==================== 8. CATEGORY ==================== */
@Composable
fun CategoryScreen(nav: NavHostController, vm: WeekendViewModel, catName: String) {
    val cat = runCatching { Category.valueOf(catName) }.getOrDefault(Category.FOOD)
    val list = EventRepository.byCategory(cat).ifEmpty { EventRepository.nearby() }
    var sort by remember { mutableIntStateOf(0) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(190.dp).background(Photos.of(cat.photo))) {
                Box(Modifier.padding(top = 50.dp, start = Dims.gutter)) { BackBox(white = true) { nav.popBackStack() } }
                Column(Modifier.align(Alignment.BottomStart).padding(Dims.gutter)) {
                    Eyebrow("Category", Color.White.copy(alpha = .8f))
                    Spacer(Modifier.height(5.dp))
                    Text(cat.label, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("${list.size} events this weekend", color = Color.White.copy(alpha = .9f),
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(16.dp))
            ChipRail(listOf("Popular", "Nearest", "Cheapest", "Free", "Halal certified"), sort) { sort = it }
            Spacer(Modifier.height(16.dp))
        }
        items(list, key = { it.id }) { e ->
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp)) { EventRow(e) { nav.navigate(Route.detail(e.id)) } }
        }
    }
}

/* ==================== 9. EVENT DETAIL ==================== */
@Composable
fun EventDetailScreen(nav: NavHostController, vm: WeekendViewModel, id: String) {
    val e = remember(id) { EventRepository.byId(id) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val saved = e.id in ui.saved

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 110.dp)) {

            Box(Modifier.fillMaxWidth().height(300.dp).background(Photos.of(e.photo))) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 50.dp, start = Dims.gutter, end = Dims.gutter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BackBox(white = true) { nav.popBackStack() }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconBox(Icons.Filled.Share, "Share") { }
                        SaveHeart(saved) { vm.toggleSave(e.id) }
                    }
                }
            }

            Column(Modifier.padding(horizontal = Dims.gutter).padding(top = 20.dp)) {
                EventBadges(e)
                Spacer(Modifier.height(12.dp))
                Text(e.title, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(11.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = Marigold, modifier = Modifier.size(15.dp))
                    Text(" ${e.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("  ${e.reviewCount} reviews", color = Mute, fontSize = 13.sp)
                }

                Spacer(Modifier.height(18.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Photos.of(e.photo)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${e.organizer}${if (e.organizerVerified) " ✅" else ""}",
                                style = MaterialTheme.typography.titleSmall)
                            Text("Verified organizer · 24 events hosted", color = Mute, fontSize = 11.5.sp)
                        }
                        OutlinedButton(onClick = {}, shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                            Text("Follow", fontSize = 12.5.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Divider16()
                InfoRow("📅", "${e.day} · ${e.timeLabel}", "${e.dateLabel} · GMT+8")
                Spacer(Modifier.height(14.dp))
                InfoRow("📍", e.venue, "${e.distanceKm} km away")

                Spacer(Modifier.height(14.dp))
                MapPlaceholder(Modifier.fillMaxWidth().height(130.dp)) { nav.navigate(Route.MAP) }

                Divider16()
                Text("About", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text(e.description, color = Mute, fontSize = 13.5.sp, lineHeight = 21.sp)

                Divider16()
                Text("Tickets", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                e.ticketTypes.forEachIndexed { i, tt ->
                    Card(
                        Modifier.fillMaxWidth().padding(bottom = 9.dp),
                        shape = RoundedCornerShape(Dims.radius),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(if (i == 0) 2.dp else 1.dp, if (i == 0) Ink else Line),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tt.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (tt.remaining > 500) "Plenty available" else "${tt.remaining} left",
                                    color = if (tt.remaining in 1..40) Hibiscus else Mute, fontSize = 11.5.sp
                                )
                            }
                            Text(tt.price.format(), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    }
                }

                Divider16()
                Text("Reviews", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).clip(CircleShape).background(Photos.Outdoor))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Farhan I.", style = MaterialTheme.typography.titleSmall, fontSize = 13.sp)
                                Text("Attended May 2026 · ★★★★★", color = Mute, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Sound was clean and the crowd knew every word. Parking at Jalan Sultan is the move — RM6 flat after 6.",
                            color = Mute, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }
            }
        }

        /* Sticky purchase bar — price is always visible next to the CTA. */
        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = Color.White, shadowElevation = 16.dp
        ) {
            Row(
                Modifier.padding(horizontal = Dims.gutter, vertical = 14.dp).padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(e.minPrice.format(), fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text(if (e.isFree) "Open entry" else "${e.remaining} left", color = Mute, fontSize = 11.sp)
                }
                Spacer(Modifier.width(16.dp))
                WButton("Get tickets", color = Hibiscus, modifier = Modifier.weight(1f)) {
                    vm.startOrder(e)
                    nav.navigate(Route.booking(e.id))
                }
            }
        }
    }
}

/* ==================== 10. MAP ==================== */
@Composable
fun MapScreen(nav: NavHostController) {
    val pins = EventRepository.nearby()
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFDFE8E1), Color(0xFFC6D4CB))))) {

        // Placeholder canvas. Swap for com.google.maps.android:maps-compose GoogleMap()
        // and drop the pins in as MarkerComposable — the price-pill UI stays identical.
        Column(Modifier.fillMaxWidth().padding(top = 50.dp, start = Dims.gutter, end = Dims.gutter)) {
            FakeSearchBar(text = "Search this area") { nav.popBackStack() }
        }

        // Price pills, not generic pins: you read this map by cost. Free reads green.
        val offsets = listOf(
            160.dp to 40.dp, 300.dp to 190.dp, 400.dp to 70.dp, 480.dp to 230.dp, 250.dp to 260.dp
        )
        pins.take(5).forEachIndexed { i, e ->
            val (y, x) = offsets[i]
            Surface(
                onClick = { nav.navigate(Route.detail(e.id)) },
                modifier = Modifier.offset(x = x, y = y),
                shape = RoundedCornerShape(11.dp),
                color = if (e.isFree) Pandan else Ink,
                shadowElevation = 8.dp
            ) {
                Text(
                    e.minPrice.formatShort(),
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp
                )
            }
        }

        LazyRow(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
            contentPadding = PaddingValues(horizontal = Dims.gutter),
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            items(pins.take(4), key = { it.id }) { e ->
                Box(Modifier.width(280.dp)) { EventRow(e) { nav.navigate(Route.detail(e.id)) } }
            }
        }
    }
}

/* ==================== shared bits ==================== */
@Composable
fun IconBox(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(11.dp), color = Color.White,
        border = BorderStroke(1.dp, Line)) {
        Icon(icon, desc, Modifier.padding(10.dp).size(18.dp), tint = Ink)
    }
}

@Composable
fun BackBox(white: Boolean = false, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(11.dp),
        color = if (white) Color.White.copy(alpha = .92f) else Color.White,
        border = BorderStroke(1.dp, Line)) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", Modifier.padding(10.dp).size(18.dp), tint = Ink)
    }
}

@Composable
fun FakeSearchBar(modifier: Modifier = Modifier, text: String = "Search events, places, organizers", onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(13.dp), color = Color.White, border = BorderStroke(1.dp, Line)
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Search, null, tint = Mute, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(9.dp))
            Text(text, color = Mute, fontSize = 14.sp)
        }
    }
}

@Composable
fun InfoRow(emoji: String, title: String, sub: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Cream2), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(sub, color = Mute, fontSize = 12.5.sp)
        }
    }
}

@Composable
fun MapPlaceholder(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier, shape = RoundedCornerShape(Dims.radius),
        color = Color(0xFFD5E0D8)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("📍  Open in Maps", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
        }
    }
}
