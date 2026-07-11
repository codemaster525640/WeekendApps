@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.weekendapps.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.weekendapps.android.R
import com.weekendapps.android.Route
import com.weekendapps.android.data.Category
import com.weekendapps.android.ui.components.*
import com.weekendapps.android.ui.theme.*
import kotlinx.coroutines.delay

/* ---------------- 1. SPLASH ---------------- */
@Composable
fun SplashScreen(nav: NavHostController) {
    LaunchedEffect(Unit) {
        delay(timeMillis = 1400)                      // real cold-start target: < 1.2s to first paint
        nav.navigate(Route.ONBOARD) { popUpTo(Route.SPLASH) { inclusive = true } }
    }
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Ink, Ink2, Ink))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🏮", fontSize = 52.sp)
            Spacer(Modifier.height(18.dp))
            Text("Weekend", style = MaterialTheme.typography.displayLarge, color = Color.White, fontSize = 40.sp)
            Text("Apps", style = MaterialTheme.typography.displayLarge, color = Marigold, fontSize = 40.sp)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.tagline), color = Color(0xFFB4AAC9), fontSize = 14.sp, textAlign = TextAlign.Center)
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(40.dp)) {
            Eyebrow("Loading events near Kuala Lumpur", Color(0xFF6C6285))
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(9.dp)),
                color = Marigold,
                trackColor = Color.White.copy(alpha = .12f)
            )
        }
    }
}

/* ---------------- 2. ONBOARDING ---------------- */
@Composable
fun OnboardingScreen(nav: NavHostController) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Box(
            Modifier.weight(1f).padding(16.dp).clip(RoundedCornerShape(26.dp))
                .background(Photos.Food)
        ) {
            Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                Badge("Live now · 3.2 km away", Ink.copy(alpha = .85f), Color.White)
                Spacer(Modifier.height(10.dp))
                Text("Pasar Malam Taman Connaught",
                    style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }
        Column(Modifier.padding(horizontal = 26.dp).padding(bottom = 34.dp)) {
            Eyebrow("01 — Discover", Marigold)
            Spacer(Modifier.height(10.dp))
            Text("Everything happening near you, this weekend.",
                style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Spacer(Modifier.height(12.dp))
            Text("Pasar malam, gigs, hikes, workshops. Sorted by how far you're willing to drive.",
                color = Color(0xFFA79DBE), fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.width(26.dp).height(4.dp).clip(RoundedCornerShape(9.dp)).background(Marigold))
                Box(Modifier.width(8.dp).height(4.dp).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = .2f)))
                Box(Modifier.width(8.dp).height(4.dp).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = .2f)))
            }
            Spacer(Modifier.height(22.dp))
            WButton(stringResource(R.string.get_started), color = Marigold, contentColor = Ink) { nav.navigate(Route.LOGIN) }
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.skip), color = Color(0xFF8C82A6), fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().clickable { nav.navigate(Route.LOGIN) }.padding(12.dp),
                textAlign = TextAlign.Center)
        }
    }
}

/* ---------------- 3. LOGIN ---------------- */
@Composable
fun LoginScreen(nav: NavHostController) {
    var phone by remember { mutableStateOf("+60 12-345 6789") }
    var pass by remember { mutableStateOf("weekendjom") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Dims.gutter).padding(top = 60.dp)
    ) {
        Text("🏮", fontSize = 34.sp)
        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.welcome_back), style = MaterialTheme.typography.headlineLarge, fontSize = 30.sp)
        Spacer(Modifier.height(8.dp))
        Text("Your weekend is 2 days away.", color = Mute, fontSize = 13.sp)

        Spacer(Modifier.height(28.dp))
        WField(stringResource(R.string.phone_or_email), phone) { phone = it }
        Spacer(Modifier.height(14.dp))
        WField(stringResource(R.string.password), pass, isPassword = true) { pass = it }

        Spacer(Modifier.height(9.dp))
        Text("Reset password", color = Hibiscus, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.End).clickable { })

        Spacer(Modifier.height(18.dp))
        WButton(stringResource(R.string.log_in)) {
            nav.navigate(Route.HOME) { popUpTo(Route.LOGIN) { inclusive = true } }
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = Line)
            Text("  or  ", color = Mute, fontSize = 11.sp)
            HorizontalDivider(Modifier.weight(1f), color = Line)
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("Google", "Apple", "Facebook").forEach {
                OutlinedButton(
                    onClick = { nav.navigate(Route.HOME) { popUpTo(Route.LOGIN) { inclusive = true } } },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(it, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink) }
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("New here? ", color = Mute, fontSize = 13.sp)
            Text(stringResource(R.string.create_account), fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.clickable { nav.navigate(Route.REGISTER) })
        }
        Spacer(Modifier.height(40.dp))
    }
}

/* ---------------- 4. REGISTER ---------------- */
@Composable
fun RegisterScreen(nav: NavHostController) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf(Category.FOOD, Category.CONCERTS, Category.OUTDOOR) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Dims.gutter).padding(top = 50.dp)
    ) {
        Text(stringResource(R.string.create_account), style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Takes 30 seconds. We only ask for what we need.", color = Mute, fontSize = 13.sp)

        Spacer(Modifier.height(22.dp))
        WField("Full name", name, placeholder = "Nurul Aisyah binti Rahman") { name = it }
        Spacer(Modifier.height(13.dp))
        WField("Mobile number", phone, placeholder = "+60 ...") { phone = it }
        Spacer(Modifier.height(13.dp))
        WField("Password", pass, isPassword = true, placeholder = "8+ characters") { pass = it }

        Divider16()
        Eyebrow("Pick 3+ interests — this seeds your recommendations")
        Spacer(Modifier.height(11.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Category.entries.take(9).forEach { c ->
                val on = c in picked
                Surface(
                    onClick = { if (on) picked.remove(c) else picked.add(c) },
                    shape = RoundedCornerShape(50),
                    color = if (on) Marigold else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (on) Marigold else Line)
                ) {
                    Text("${c.emoji} ${c.label}", Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        WButton(stringResource(R.string.create_account), enabled = picked.size >= 3) {
            nav.navigate(Route.HOME) { popUpTo(Route.LOGIN) { inclusive = true } }
        }
        Spacer(Modifier.height(12.dp))
        Text("By continuing you agree to our Terms and PDPA-compliant Privacy Notice.",
            color = Mute, fontSize = 11.5.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(40.dp))
    }
}

/* ---------------- shared field ---------------- */
@Composable
fun WField(
    label: String,
    value: String,
    isPassword: Boolean = false,
    placeholder: String = "",
    onChange: (String) -> Unit
) {
    Column {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink3,
            modifier = Modifier.padding(bottom = 7.dp, start = 2.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder, color = Mute, fontSize = 14.sp) },
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink, unfocusedBorderColor = Line,
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
            )
        )
    }
}
