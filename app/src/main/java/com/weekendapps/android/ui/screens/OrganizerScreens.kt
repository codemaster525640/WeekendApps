@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.weekendapps.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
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
import androidx.navigation.NavHostController
import com.weekendapps.android.Route
import com.weekendapps.android.data.Category
import com.weekendapps.android.ui.components.*
import com.weekendapps.android.ui.theme.*

private data class OrgEvent(val title: String, val photo: String, val status: String, val sub: String, val revenue: String, val live: Boolean)

/* ==================== 16. ORGANIZER DASHBOARD ==================== */
@Composable
fun OrganizerDashboardScreen(nav: NavHostController) {
    val myEvents = listOf(
        OrgEvent("Rentak Ruang: Indie Night", "music", "Live", "412 / 450 sold", "RM26,780", true),
        OrgEvent("Rentak Ruang: Akustik", "craft", "In review", "Awaiting admin approval", "—", false),
        OrgEvent("Ruang Open Mic", "tech", "Live", "88 / 120 sold", "RM2,640", true)
    )

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 50.dp, bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = Dims.gutter), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("Organizer")
                    Spacer(Modifier.height(5.dp))
                    Text("Ruang Live ✅", style = MaterialTheme.typography.headlineMedium)
                }
                IconBox(Icons.Filled.Notifications, "Notifications") { nav.navigate(Route.NOTIFICATIONS) }
            }
            Spacer(Modifier.height(16.dp))
        }

        /* One number above the fold: money this weekend. Everything else is secondary. */
        item {
            Card(
                Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(Modifier.background(Brush.linearGradient(listOf(Ink, Ink2))).padding(16.dp)) {
                    Eyebrow("Revenue · this weekend", Marigold)
                    Spacer(Modifier.height(6.dp))
                    Text("RM 26,780", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("↑ 18.4% WoW", color = Pandan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("412 tickets", color = Color(0xFFA79DBE), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Button(
                            onClick = { nav.navigate(Route.CREATE) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Marigold, contentColor = Ink)
                        ) { Text("Create event", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { nav.navigate(Route.ANALYTICS) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = .18f))
                        ) { Text("Analytics", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("18.2k", "Event views", "↑ 12.1%", true, Modifier.weight(1f))
                    StatTile("6.4%", "Conversion", "↑ 0.8pp", true, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("3.1%", "Click-through", "↓ 0.2pp", false, Modifier.weight(1f))
                    StatTile("4.9", "Avg rating", "↑ 0.1", true, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(22.dp))
            SectionHeader("Your events")
            Spacer(Modifier.height(12.dp))
        }

        items(myEvents) { ev ->
            Card(
                onClick = { nav.navigate(Route.ANALYTICS) },
                modifier = Modifier.padding(horizontal = Dims.gutter, vertical = 5.dp).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(76.dp).clip(RoundedCornerShape(13.dp)).background(Photos.of(ev.photo)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Badge(
                            "● ${ev.status}",
                            if (ev.live) Pandan.copy(alpha = .14f) else Marigold.copy(alpha = .2f),
                            if (ev.live) Color(0xFF00806B) else Color(0xFF8A5A00)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(ev.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(ev.sub, color = Mute, fontSize = 11.5.sp)
                    }
                    Text(ev.revenue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        /* Ad platform: featured placement, homepage banners, sponsored listings. */
        item {
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
                shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Marigold.copy(alpha = .15f)),
                border = BorderStroke(1.dp, Marigold.copy(alpha = .45f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Eyebrow("Promote", Color(0xFF8A5A00))
                    Spacer(Modifier.height(7.dp))
                    Text("Homepage banner is open this Thursday", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(5.dp))
                    Text("Organizers who boosted last week sold 2.4× more tickets. From RM180/day.",
                        color = Mute, fontSize = 12.5.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(11.dp))
                    WButton("Buy placement") { }
                }
            }
        }
    }
}

/* ==================== 17. CREATE EVENT ==================== */
@Composable
fun CreateEventScreen(nav: NavHostController) {
    var title by remember { mutableStateOf("Rentak Ruang: Akustik") }
    var desc by remember { mutableStateOf("Four acoustic acts in the courtyard. Halal food trucks till midnight.") }
    var venue by remember { mutableStateOf("REXKL, Jalan Sultan, KL") }
    var date by remember { mutableStateOf("19 Jul 2026") }
    var time by remember { mutableStateOf("8:30 PM") }
    var ticketName by remember { mutableStateOf("Early Bird") }
    var price by remember { mutableStateOf("65") }
    var qty by remember { mutableStateOf("450") }
    var cat by remember { mutableIntStateOf(1) }
    var familyFriendly by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(submitted) {
        if (submitted) {
            snackbar.showSnackbar("Submitted — admin review usually takes about 4 hours")
            submitted = false
        }
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { _ ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 50.dp, start = Dims.gutter, end = Dims.gutter, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackBox { nav.popBackStack() }
                    Spacer(Modifier.width(12.dp))
                    Text("Create event", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                    Eyebrow("Step 2 of 4")
                }

                Column(Modifier.padding(horizontal = Dims.gutter)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(4) { i ->
                            Box(
                                Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(9.dp))
                                    .background(if (i < 2) Ink else Line)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))

                    Eyebrow("Cover image")
                    Spacer(Modifier.height(11.dp))
                    Box(
                        Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(Dims.radius))
                            .background(Photos.Craft),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📷", fontSize = 22.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Replace cover", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Divider16()
                    WField("Event name", title) { title = it }

                    Spacer(Modifier.height(14.dp))
                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink3)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Category.entries.take(6).forEachIndexed { i, c ->
                            WChip("${c.emoji} ${c.label}", i == cat) { cat = i }
                        }
                    }

                    Spacer(Modifier.height(15.dp))
                    Text("Description", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink3)
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = desc, onValueChange = { desc = it },
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink, unfocusedBorderColor = Line,
                            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
                        )
                    )
                    Spacer(Modifier.height(9.dp))
                    WOutlineButton("✨ Improve with AI") { }

                    Divider16()
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) { WField("Date", date) { date = it } }
                        Box(Modifier.weight(1f)) { WField("Start time", time) { time = it } }
                    }
                    Spacer(Modifier.height(13.dp))
                    WField("Venue", venue) { venue = it }
                    Spacer(Modifier.height(9.dp))
                    MapPlaceholder(Modifier.fillMaxWidth().height(96.dp)) { }

                    Divider16()
                    Text("Ticket types", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(11.dp))
                    Card(
                        Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Box(Modifier.weight(1.4f)) { WField("Name", ticketName) { ticketName = it } }
                                Box(Modifier.weight(1f)) { WField("Price (RM)", price) { price = it } }
                                Box(Modifier.weight(1f)) { WField("Qty", qty) { qty = it } }
                            }
                            Spacer(Modifier.height(8.dp))
                            // Inventory is a first-class field — the DB refuses to oversell.
                            Text("Inventory is enforced server-side. Overselling is impossible.",
                                color = Mute, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    WOutlineButton("＋ Add another ticket type") { }

                    Divider16()
                    Card(
                        Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Family friendly", style = MaterialTheme.typography.titleSmall, fontSize = 13.5.sp)
                                Text("Shows in the Family filter", color = Mute, fontSize = 11.5.sp)
                            }
                            Switch(
                                checked = familyFriendly, onCheckedChange = { familyFriendly = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = Pandan, checkedThumbColor = Color.White)
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) { WOutlineButton("Save draft") { } }
                        Box(Modifier.weight(1f)) {
                            WButton("Submit for review", color = Hibiscus) { submitted = true }
                        }
                    }
                }
            }
        }
    }
}

/* ==================== 18. ANALYTICS ==================== */
@Composable
fun AnalyticsScreen(nav: NavHostController) {
    var range by remember { mutableIntStateOf(0) }
    val week = listOf(42, 58, 49, 71, 64, 88, 96)   // Thu–Sun is where the money is
    val funnel = listOf(
        Triple("Impressions", "18,204", 1.0f),
        Triple("Event page views", "5,921", 0.33f),
        Triple("Checkout started", "812", 0.045f),
        Triple("Paid", "412", 0.023f)
    )

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
        item {
            TopBar("Analytics", nav)
            ChipRail(listOf("30 days", "7 days", "All time"), range) { range = it }
            Spacer(Modifier.height(16.dp))
        }

        item {
            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Eyebrow("Ticket revenue")
                        Spacer(Modifier.height(6.dp))
                        Text("RM 26,780", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        Text("↑ 18.4% vs previous 30 days", color = Pandan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                        Spacer(Modifier.height(20.dp))
                        Row(
                            Modifier.fillMaxWidth().height(110.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            week.forEachIndexed { i, h ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier.fillMaxWidth().fillMaxHeight(h / 100f)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(if (i >= 5) Marigold else Ink)   // weekend bars glow
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(listOf("M", "T", "W", "T", "F", "S", "S")[i], fontSize = 9.sp, color = Mute)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("18.2k", "Event views", "↑ 12.1%", true, Modifier.weight(1f))
                    StatTile("412", "Bookings", "↑ 8.6%", true, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("6.4%", "Conversion", "↑ 0.8pp", true, Modifier.weight(1f))
                    StatTile("27%", "Repeat buyers", "↓ 1.2pp", false, Modifier.weight(1f))
                }

                Spacer(Modifier.height(22.dp))
                Text("Funnel", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                // Organizers need the leak, not a vanity chart.
                Text("Where you're losing people.", color = Mute, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        funnel.forEach { (label, value, frac) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(9.dp)),
                                color = Ink, trackColor = Cream2
                            )
                            Spacer(Modifier.height(13.dp))
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text("Where they came from", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        listOf(
                            Triple("Weekend Apps home rail", "48%", Marigold),
                            Triple("Search", "26%", Ink),
                            Triple("Sponsored placement", "17%", Hibiscus),
                            Triple("Shared links", "9%", Pandan)
                        ).forEach { (label, pct, color) ->
                            Row(Modifier.fillMaxWidth().padding(bottom = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(color))
                                Spacer(Modifier.width(11.dp))
                                Text(label, Modifier.weight(1f), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Text(pct, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
