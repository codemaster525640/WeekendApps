@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.weekendapps.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weekendapps.android.data.Event
import com.weekendapps.android.ui.theme.*

/* ---------------- Eyebrow: the small mono-ish section marker ---------------- */
@Composable
fun Eyebrow(text: String, color: Color = Mute) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)
}

/* ---------------- Badge ---------------- */
@Composable
fun Badge(text: String, bg: Color, fg: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(7.dp)).background(bg).padding(horizontal = 9.dp, vertical = 4.dp)
    ) { Text(text, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = fg) }
}

@Composable
fun EventBadges(e: Event) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (e.sponsored) Badge("Sponsored", Ink.copy(alpha = .08f), Ink3)
        if (e.sellingFast) Badge("🔥 Selling fast", Hibiscus.copy(alpha = .12f), Hibiscus)
        if (e.isFree) Badge("Free", Pandan.copy(alpha = .14f), Color(0xFF00806B))
        if (e.familyFriendly) Badge("Family", Marigold.copy(alpha = .22f), Color(0xFF8A5A00))
    }
}

/* ---------------- Chip ---------------- */
@Composable
fun WChip(text: String, selected: Boolean = false, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) Ink else Color.White,
        contentColor = if (selected) Color.White else Ink,
        border = BorderStroke(1.dp, if (selected) Ink else Line)
    ) {
        Text(
            text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
        )
    }
}

@Composable
fun ChipRail(items: List<String>, selectedIndex: Int = 0, onSelect: (Int) -> Unit = {}) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Dims.gutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEachIndexed { i, s -> WChip(s, i == selectedIndex) { onSelect(i) } }
    }
}

/* ---------------- Primary button ---------------- */
@Composable
fun WButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Ink,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor)
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun WOutlineButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
}

/* ------------------------------------------------------------------
 * SIGNATURE ELEMENT — the Jom Rail.
 * The whole app answers one question, so the home screen asks it:
 * Fri / Sat / Sun, live countdown, real event count per day.
 * ------------------------------------------------------------------ */
@Composable
fun JomRail(
    countdown: String,
    counts: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val days = listOf("Fri" to "11 Jul", "Sat" to "12 Jul", "Sun" to "13 Jul")
    Column(
        Modifier
            .padding(horizontal = Dims.gutter)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Ink, Ink2)))
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Eyebrow("The weekend rail", Color.White.copy(alpha = .6f))
            Text(countdown, color = Marigold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            days.forEachIndexed { i, (name, date) ->
                val on = i == selected
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) Marigold else Color.White.copy(alpha = .08f))
                        .clickable { onSelect(i) }
                        .padding(horizontal = 9.dp, vertical = 10.dp)
                ) {
                    Text(name, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (on) Ink else Color.White)
                    Text("$date · ${counts[i]}", fontSize = 10.5.sp, fontWeight = FontWeight.Medium,
                        color = if (on) Ink.copy(alpha = .7f) else Color.White.copy(alpha = .6f))
                }
            }
        }
    }
}

/* ---------------- Event photo (gradient stand-in; swap for Coil AsyncImage) ---------------- */
@Composable
fun EventPhoto(photo: String, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    Box(modifier.background(Photos.of(photo)), content = content)
}

/* ---------------- Event card (horizontal rail) ---------------- */
@Composable
fun EventCard(e: Event, saved: Boolean, onToggleSave: () -> Unit, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(246.dp),
        shape = RoundedCornerShape(Dims.radius),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        EventPhoto(e.photo, Modifier.fillMaxWidth().height(150.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (e.sponsored) Badge("Sponsored", Color.White.copy(alpha = .9f), Ink3)
                else if (e.sellingFast) Badge("🔥 Selling fast", Color.White.copy(alpha = .9f), Hibiscus)
                else Spacer(Modifier.width(1.dp))
                SaveHeart(saved, onToggleSave)
            }
        }
        Column(Modifier.padding(13.dp)) {
            Eyebrow("${e.day} · ${e.timeLabel}")
            Spacer(Modifier.height(6.dp))
            Text(e.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(5.dp))
            Text("📍 ${e.venue} · ${e.distanceKm} km", fontSize = 11.5.sp, color = Mute, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(11.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(e.minPrice.formatShort(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = Marigold, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${e.rating} (${e.reviewCount})", fontSize = 11.5.sp, color = Mute)
                }
            }
        }
    }
}

/* ---------------- Event row (vertical list) ---------------- */
@Composable
fun EventRow(e: Event, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dims.radius),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            EventPhoto(e.photo, Modifier.size(76.dp).clip(RoundedCornerShape(13.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Eyebrow("${e.day} · ${e.timeLabel} · ${e.distanceKm} km")
                Spacer(Modifier.height(5.dp))
                Text(e.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(e.venue, fontSize = 11.5.sp, color = Mute, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.minPrice.formatShort(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.Star, null, tint = Marigold, modifier = Modifier.size(12.dp))
                    Text(" ${e.rating}", fontSize = 11.5.sp, color = Mute)
                }
            }
        }
    }
}

@Composable
fun SaveHeart(saved: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = if (saved) Hibiscus else Color.White.copy(alpha = .92f)
    ) {
        Icon(
            if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (saved) "Remove from saved" else "Save event",
            tint = if (saved) Color.White else Ink,
            modifier = Modifier.padding(7.dp).size(16.dp)
        )
    }
}

/* ---------------- Stat tile (organizer + admin) ---------------- */
@Composable
fun StatTile(value: String, label: String, delta: String? = null, up: Boolean = true, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
            Text(label, fontSize = 11.sp, color = Mute)
            if (delta != null) {
                Spacer(Modifier.height(6.dp))
                Text(delta, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (up) Pandan else Hibiscus)
            }
        }
    }
}

/* ---------------- Section header ---------------- */
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Dims.gutter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (action != null)
            Text(action, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Hibiscus,
                modifier = Modifier.clickable(onClick = onAction))
    }
}

@Composable
fun Divider16() { HorizontalDivider(Modifier.padding(vertical = 18.dp), color = Line) }
