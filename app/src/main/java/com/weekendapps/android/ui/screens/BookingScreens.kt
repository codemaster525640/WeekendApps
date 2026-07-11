@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.weekendapps.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.weekendapps.android.Route
import com.weekendapps.android.data.EventRepository
import com.weekendapps.android.data.PaymentMethod
import com.weekendapps.android.data.buildOrder
import com.weekendapps.android.nav.WeekendViewModel
import com.weekendapps.android.ui.components.*
import com.weekendapps.android.ui.theme.*
import kotlinx.coroutines.delay

/* ==================== 12. BOOKING ==================== */
@Composable
fun BookingScreen(nav: NavHostController, vm: WeekendViewModel, id: String) {
    val e = remember(id) { EventRepository.byId(id) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val tt = e.ticketTypes.first()
    val order = remember(ui.qty) { buildOrder(e, tt, ui.qty) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 110.dp)) {
            TopBar("Your order", nav)

            Column(Modifier.padding(horizontal = Dims.gutter)) {
                EventRow(e) { }
                Spacer(Modifier.height(18.dp))

                Text("Tickets", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(10.dp))
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Line), elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tt.name, style = MaterialTheme.typography.titleSmall)
                            Text("${tt.remaining} left", color = Mute, fontSize = 11.5.sp)
                        }
                        Stepper(ui.qty, max = minOf(6, tt.remaining)) { vm.setQty(it) }
                    }
                }

                Divider16()
                Text("Attendee", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                var name by remember { mutableStateOf("Nurul Aisyah binti Rahman") }
                var phone by remember { mutableStateOf("+60 12-345 6789") }
                WField("Full name (as per IC)", name) { name = it }
                Spacer(Modifier.height(12.dp))
                WField("Mobile", phone) { phone = it }

                Divider16()
                /* The 10% in-app discount is the wedge. Make it legible, not buried. */
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Pandan.copy(alpha = .09f)),
                    border = BorderStroke(1.dp, Pandan.copy(alpha = .35f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Text("🎁  Book in-app, save 10%", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text("Organizer discount applied automatically. You'll also earn ${order.pointsEarned} Jom Points.",
                            color = Mute, fontSize = 12.5.sp, lineHeight = 19.sp)
                    }
                }

                Divider16()
                PriceLine("${ui.qty} × ${tt.name}", order.subtotal.format())
                PriceLine("In-app discount (10%)", "− ${order.discount.format()}", Pandan)
                PriceLine("Platform fee", order.fee.format())
                Spacer(Modifier.height(11.dp))
                HorizontalDivider(color = Line)
                Spacer(Modifier.height(11.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text(order.total.format(), fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                }
            }
        }

        StickyBar {
            WButton("Continue to payment", color = Hibiscus) {
                vm.startOrder(e)
                nav.navigate(Route.payment(e.id))
            }
        }
    }
}

/* ==================== 13. PAYMENT ==================== */
@Composable
fun PaymentScreen(nav: NavHostController, vm: WeekendViewModel, id: String) {
    val e = remember(id) { EventRepository.byId(id) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val order = ui.order ?: buildOrder(e, e.ticketTypes.first(), ui.qty)
    var paying by remember { mutableStateOf(false) }

    // Simulates the FPX round-trip. In production the *webhook* — never the client —
    // flips the order to `paid` and issues the ticket.
    LaunchedEffect(paying) {
        if (paying) {
            delay(1300)
            vm.confirmPayment()
            nav.navigate(Route.ticket(e.id)) { popUpTo(Route.HOME) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 110.dp)) {
            TopBar("Payment", nav)

            Column(Modifier.padding(horizontal = Dims.gutter)) {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(Modifier.background(Brush.linearGradient(listOf(Ink, Ink2))).padding(16.dp)) {
                        Eyebrow("Paying now", Color.White.copy(alpha = .6f))
                        Spacer(Modifier.height(6.dp))
                        Text(order.total.format(), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${order.qty} tickets · ${e.title}", color = Color(0xFFA79DBE), fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))
                Eyebrow("Pay with")
                Spacer(Modifier.height(10.dp))

                // FPX first: it clears the majority of Malaysian online checkout volume.
                PaymentMethod.entries.forEach { m ->
                    val on = m == ui.payment
                    Card(
                        onClick = { vm.setPayment(m) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
                        shape = RoundedCornerShape(Dims.radius),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(if (on) 2.dp else 1.dp, if (on) Ink else Line),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(Cream2),
                                contentAlignment = Alignment.Center) { Text(m.emoji, fontSize = 17.sp) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(m.label, style = MaterialTheme.typography.titleSmall)
                                Text(m.sub, color = Mute, fontSize = 11.5.sp)
                            }
                            RadioButton(selected = on, onClick = { vm.setPayment(m) },
                                colors = RadioButtonDefaults.colors(selectedColor = Ink))
                        }
                    }
                }

                Divider16()
                Text("🔒 Secured by Razer Merchant Services. We never store your card.",
                    color = Mute, fontSize = 11.5.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }
        }

        StickyBar {
            WButton(
                if (paying) "Redirecting to ${ui.payment.label}…" else "Pay ${order.total.format()}",
                color = Hibiscus, enabled = !paying
            ) { paying = true }
        }
    }
}

/* ==================== 14. TICKET ==================== */
@Composable
fun TicketScreen(nav: NavHostController, vm: WeekendViewModel, id: String) {
    val e = remember(id) { EventRepository.byId(id) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val order = ui.order

    Column(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Ink, Ink2)))
            .verticalScroll(rememberScrollState()).padding(top = 60.dp, bottom = 30.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(Pandan), contentAlignment = Alignment.Center) {
                Text("✓", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text("You're going!", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text("Ticket sent to +60 12-345 6789", color = Color(0xFFA79DBE), fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))
        Card(
            Modifier.padding(horizontal = Dims.gutter).fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(Modifier.fillMaxWidth().height(110.dp).background(Photos.of(e.photo)))
            Column(Modifier.padding(18.dp)) {
                Eyebrow("${e.day} · ${e.dateLabel}")
                Spacer(Modifier.height(7.dp))
                Text(e.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(5.dp))
                Text(e.venue, color = Mute, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Doors"); Spacer(Modifier.height(4.dp))
                        Text(e.timeLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Tickets"); Spacer(Modifier.height(4.dp))
                        Text("${order?.qty ?: 1} × ${e.ticketTypes.first().name}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = Line)

            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // Offline-first: this QR is an HMAC the door scanner verifies locally.
                // No signal needed in a basement venue.
                QrBlock()
                Spacer(Modifier.height(12.dp))
                Text(order?.code ?: "WA-8F2K-91QX", fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(4.dp))
                Text("Show this at the door. Works offline.", color = Mute, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(Modifier.padding(horizontal = Dims.gutter)) {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(Dims.radius),
                colors = CardDefaults.cardColors(containerColor = Marigold.copy(alpha = .16f)),
                border = BorderStroke(1.dp, Marigold.copy(alpha = .4f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("+${order?.pointsEarned ?: 0} Jom Points earned 🏆",
                        color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Text("${(1000 - ui.points).coerceAtLeast(0)} more points to reach Gold.",
                        color = Color(0xFFD9D0EA), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            WButton("Back to home", color = Marigold, contentColor = Ink) {
                nav.navigate(Route.HOME) { popUpTo(Route.HOME) { inclusive = true } }
            }
        }
    }
}

/* ==================== shared ==================== */
@Composable
fun TopBar(title: String, nav: NavHostController) {
    Row(
        Modifier.fillMaxWidth().padding(top = 50.dp, start = Dims.gutter, end = Dims.gutter, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackBox { nav.popBackStack() }
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun StickyBar(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = Color.White, shadowElevation = 16.dp
        ) {
            Box(Modifier.padding(horizontal = Dims.gutter, vertical = 14.dp).padding(bottom = 8.dp)) { content() }
        }
    }
}

@Composable
fun PriceLine(label: String, value: String, color: Color = Ink) {
    Row(Modifier.fillMaxWidth().padding(bottom = 9.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Mute, fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = color)
    }
}

@Composable
fun Stepper(qty: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = { onChange(qty - 1) }, shape = RoundedCornerShape(9.dp),
            color = Color.White, border = BorderStroke(1.dp, Line), enabled = qty > 1) {
            Text("−", Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 18.sp, color = Ink)
        }
        Text("$qty", Modifier.width(34.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Surface(onClick = { onChange(qty + 1) }, shape = RoundedCornerShape(9.dp),
            color = Ink, enabled = qty < max) {
            Text("+", Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 18.sp, color = Color.White)
        }
    }
}

/** Deterministic block-QR stand-in. Swap for ZXing BarcodeEncoder on the signed payload. */
@Composable
fun QrBlock() {
    val size = 13
    Column(
        Modifier.size(140.dp).clip(RoundedCornerShape(8.dp)).background(Color.White)
    ) {
        for (r in 0 until size) {
            Row(Modifier.weight(1f)) {
                for (c in 0 until size) {
                    val on = ((r * 31 + c * 17 + r * c) % 5) < 2 ||
                            (r < 3 && c < 3) || (r < 3 && c > size - 4) || (r > size - 4 && c < 3)
                    Box(Modifier.weight(1f).fillMaxHeight().background(if (on) Ink else Color.White))
                }
            }
        }
    }
}
