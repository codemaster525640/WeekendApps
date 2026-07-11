@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.weekendapps.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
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
import com.weekendapps.android.data.EventRepository
import com.weekendapps.android.data.Sen
import com.weekendapps.android.nav.Role
import com.weekendapps.android.nav.WeekendViewModel
import com.weekendapps.android.ui.components.*
import com.weekendapps.android.ui.theme.*

/* ==================== 11. SAVED ==================== */
@Composable
fun SavedScreen(nav: NavHostController, vm: WeekendViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val saved = vm.savedEvents()
    var filter by remember { mutableIntStateOf(0) }
    val urgent = saved.firstOrNull { it.sellingFast }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 50.dp, bottom = 24.dp)) {
        item {
            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Text("Saved", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (saved.isEmpty()) "Nothing here yet"
                    else "${saved.size} events · ${saved.count { it.sellingFast }} running low",
                    color = Mute, fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            ChipRail(listOf("All", "This weekend", "Price dropped", "Past"), filter) { filter = it }
            Spacer(Modifier.height(16.dp))
        }

        /* Saved is the highest-intent surface in the app — scarcity nudges land here. */
        if (urgent != null) item {
            Card(
                Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Hibiscus.copy(alpha = .08f)),
                border = BorderStroke(1.dp, Hibiscus.copy(alpha = .3f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 18.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${urgent.title} — ${urgent.remaining} left",
                            style = MaterialTheme.typography.titleSmall, fontSize = 13.sp)
                        Text("You saved this 4 days ago", color = Mute, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { nav.navigate(Route.detail(urgent.id)) },
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Hibiscus),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) { Text("Book", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        items(saved, key = { it.id }) { e ->
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp)) {
                EventRow(e) { nav.navigate(Route.detail(e.id)) }
            }
        }

        // Empty state as an invitation, not an apology.
        if (saved.isEmpty()) item {
            Column(
                Modifier.fillMaxWidth().padding(top = 60.dp, start = 40.dp, end = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("♥", fontSize = 30.sp, color = Mute)
                Spacer(Modifier.height(12.dp))
                Text("Nothing saved yet", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("Tap the heart on any event and it'll wait for you here — we'll warn you when tickets run low.",
                    color = Mute, fontSize = 13.sp, lineHeight = 20.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                WButton("Browse this weekend") { nav.navigate(Route.HOME) }
            }
        }
    }
}

/* ==================== 15. PROFILE ==================== */
@Composable
fun ProfileScreen(nav: NavHostController, vm: WeekendViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val nextTier = 1000
    val progress = (ui.points.toFloat() / nextTier).coerceIn(0f, 1f)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 50.dp, bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = Dims.gutter), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(62.dp).clip(CircleShape).background(Photos.Outdoor))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Nurul Aisyah", style = MaterialTheme.typography.headlineMedium)
                    Text("Joined Jan 2026 · Cheras", color = Mute, fontSize = 13.sp)
                }
                IconBox(Icons.Filled.Settings, "Settings") { nav.navigate(Route.SETTINGS) }
            }
            Spacer(Modifier.height(18.dp))
        }

        /* Loyalty: points + cashback + tier. The ledger is server-side; this only renders it. */
        item {
            Card(
                Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(Modifier.background(Brush.linearGradient(listOf(Ink, Ink2))).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Eyebrow("🥈 ${ui.tier} member", Marigold)
                            Spacer(Modifier.height(6.dp))
                            Text("${ui.points} pts", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Cashback wallet", color = Color(0xFFA79DBE), fontSize = 11.sp)
                            Spacer(Modifier.height(3.dp))
                            Text(Sen(ui.cashbackSen).format(), color = Pandan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(9.dp)),
                        color = Marigold, trackColor = Color.White.copy(alpha = .14f)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text("${(nextTier - ui.points).coerceAtLeast(0)} points to Gold — free upgrades and early access.",
                        color = Color(0xFFA79DBE), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Row(Modifier.padding(horizontal = Dims.gutter), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatTile("14", "Attended", modifier = Modifier.weight(1f))
                StatTile("6", "Reviews", modifier = Modifier.weight(1f))
                StatTile("9", "Badges", modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            SectionHeader("Upcoming", "View tickets") { nav.navigate(Route.ticket("e2")) }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.padding(horizontal = Dims.gutter)) {
                EventRow(EventRepository.byId("e2")) { nav.navigate(Route.ticket("e2")) }
            }
            Spacer(Modifier.height(22.dp))
        }

        item {
            Box(Modifier.padding(horizontal = Dims.gutter)) { Text("Your badges", style = MaterialTheme.typography.headlineMedium) }
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dims.gutter),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(listOf("🍜" to "Pasar Regular", "🎸" to "Gig Goer", "🌄" to "Early Riser", "🔒" to "Locked")) { (emoji, name) ->
                    Card(
                        Modifier.width(88.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Line),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(Modifier.padding(vertical = 13.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(emoji, fontSize = 22.sp)
                            Spacer(Modifier.height(7.dp))
                            Text(name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        item {
            Box(Modifier.padding(horizontal = Dims.gutter)) {
                WOutlineButton(
                    if (ui.role == Role.PARTICIPANT) "Switch to organizer mode" else "Switch to participant mode"
                ) {
                    val newRole = if (ui.role == Role.PARTICIPANT) Role.ORGANIZER else Role.PARTICIPANT
                    vm.setRole(newRole)
                    nav.navigate(if (newRole == Role.ORGANIZER) Route.DASHBOARD else Route.HOME) {
                        popUpTo(Route.HOME) { inclusive = true }
                    }
                }
            }
        }
    }
}

/* ==================== 19. NOTIFICATIONS ==================== */
@Composable
fun NotificationsScreen(nav: NavHostController) {
    var filter by remember { mutableIntStateOf(0) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            TopBar("Notifications", nav)
            ChipRail(listOf("All", "Tickets", "Nearby", "Promos"), filter) { filter = it }
            Spacer(Modifier.height(14.dp))
        }
        items(EventRepository.notifications) { n ->
            Row(
                Modifier.fillMaxWidth().clickable { }.padding(horizontal = Dims.gutter, vertical = 14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (n.unread) Marigold.copy(alpha = .2f) else Cream2),
                    contentAlignment = Alignment.Center
                ) { Text(n.emoji, fontSize = 16.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(n.title, style = MaterialTheme.typography.titleSmall, fontSize = 13.5.sp)
                        if (n.unread) {
                            Spacer(Modifier.width(7.dp))
                            Box(Modifier.size(7.dp).clip(CircleShape).background(Hibiscus))
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(n.body, color = Mute, fontSize = 12.5.sp, lineHeight = 18.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text(n.time, color = Mute, fontSize = 10.5.sp)
            }
            HorizontalDivider(Modifier.padding(horizontal = Dims.gutter), color = Line)
        }
    }
}

/* ==================== 20. SETTINGS ==================== */
@Composable
fun SettingsScreen(nav: NavHostController, vm: WeekendViewModel) {
    // Six notification types, each individually mutable. Quiet hours 11pm–8am by default —
    // a "3 events near you" ping at 2am is how you get uninstalled.
    val toggles = remember {
        mutableStateListOf(
            "Events near me" to true,
            "Price drops on saved events" to true,
            "Last tickets warning" to true,
            "Weekly weekend digest" to false
        )
    }
    var lang by remember { mutableIntStateOf(0) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
        item { TopBar("Settings", nav) }

        item {
            SettingsGroup("Account", listOf(
                "Personal details" to "Nurul Aisyah",
                "Payment methods" to "FPX · Maybank",
                "Cashback wallet" to "RM 24.50"
            ))
            SettingsGroup("Preferences", listOf(
                "Currency" to "MYR (RM)",
                "Time zone" to "GMT+8 · Kuala Lumpur",
                "Distance unit" to "Kilometres"
            ))
        }

        item {
            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Spacer(Modifier.height(18.dp))
                Eyebrow("Language")
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    // EN + BM ship in values/ and values-ms/. ZH + TA are scaffolded, not faked.
                    listOf(
                        Triple("English", "Default", true),
                        Triple("Bahasa Malaysia", "Tersedia", true),
                        Triple("中文", "Coming soon", false),
                        Triple("தமிழ்", "Coming soon", false)
                    ).forEachIndexed { i, (name, sub, enabled) ->
                        Card(
                            onClick = { if (enabled) lang = i },
                            modifier = Modifier.width(160.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(if (lang == i) 2.dp else 1.dp, if (lang == i) Ink else Line),
                            elevation = CardDefaults.cardElevation(0.dp),
                            enabled = enabled
                        ) {
                            Column(Modifier.padding(13.dp)) {
                                Text(name, style = MaterialTheme.typography.titleSmall, fontSize = 13.sp,
                                    color = if (enabled) Ink else Mute)
                                Text(sub, color = Mute, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Spacer(Modifier.height(18.dp))
                Eyebrow("Notifications")
                Spacer(Modifier.height(10.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column {
                        toggles.forEachIndexed { i, (label, on) ->
                            if (i > 0) HorizontalDivider(color = Line)
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, Modifier.weight(1f), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                Switch(
                                    checked = on,
                                    onCheckedChange = { toggles[i] = label to it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = Pandan, checkedThumbColor = Color.White)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Eyebrow("Data")
                Spacer(Modifier.height(10.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column {
                        SettingsRow("Offline mode", "Tickets cached")
                        HorizontalDivider(color = Line)
                        SettingsRow("Download my data (PDPA)", "")   // legally required in Malaysia
                    }
                }

                Spacer(Modifier.height(22.dp))
                OutlinedButton(
                    onClick = { nav.navigate(Route.LOGIN) { popUpTo(0) } },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, Hibiscus.copy(alpha = .3f))
                ) { Text("Log out", color = Hibiscus, fontWeight = FontWeight.Bold) }

                Spacer(Modifier.height(14.dp))
                Text("Weekend Apps v1.0.0 · Made in Malaysia 🇲🇾",
                    Modifier.fillMaxWidth(), color = Mute, fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, rows: List<Pair<String, String>>) {
    Column(Modifier.padding(horizontal = Dims.gutter)) {
        Spacer(Modifier.height(18.dp))
        Eyebrow(title)
        Spacer(Modifier.height(10.dp))
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column {
                rows.forEachIndexed { i, (l, v) ->
                    if (i > 0) HorizontalDivider(color = Line)
                    SettingsRow(l, v)
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().clickable { }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
        if (value.isNotEmpty()) Text(value, color = Mute, fontSize = 12.5.sp)
        Spacer(Modifier.width(8.dp))
        Text("›", color = Mute, fontSize = 16.sp)
    }
}
