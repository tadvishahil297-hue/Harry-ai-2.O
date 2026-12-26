package com.harryai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.harryai.app.ui.components.HarryControls
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val Dark = Color(0xFF14101F)
private val Surface = Color(0xFF1E1830)
private val Lavender = Color(0xFFB9A3F5)
private val Purple = Color(0xFF6C4FD1)
private val Muted = Color(0xFFA89FC2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HarryTheme { HarryApp() } }
    }
}

@Composable
private fun HarryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Dark, surface = Surface, primary = Lavender,
            secondary = Purple, onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun HarryApp() {
    var page by remember { mutableStateOf("login") }
    var prompt by remember { mutableStateOf("") }
    var darkMode by remember { mutableStateOf(true) }
    var voiceStatus by remember { mutableStateOf("Ready when you are") }
    var messages by remember { mutableStateOf(listOf("Hello Shahil! I'm Harry. How can I help?")) }

    Surface(Modifier.fillMaxSize(), color = if (darkMode) Dark else Color(0xFFF4F0FF)) {
        when (page) {
            "login" -> LoginScreen(
                onContinue = { page = "home" },
                onGuest = { page = "home" }
            )
            "home" -> HomeScreen(
                onAssistant = { page = "assistant" },
                onChat = { page = "chat" },
                onSettings = { page = "settings" },
                onRecording = { page = "recording" }
            )
            "assistant" -> AssistantScreen(
                status = voiceStatus,
                onBack = { page = "home" },
                onStart = { voiceStatus = "Voice activation needs microphone and speech-engine setup." }
            )
            "chat" -> ChatScreen(
                prompt = prompt,
                onPrompt = { prompt = it },
                messages = messages,
                onSend = {
                    if (prompt.isNotBlank()) {
                        messages = messages + "You: $prompt"
                        prompt = ""
                    }
                },
                onBack = { page = "home" }
            )
            "settings" -> SettingsScreen(
                darkMode = darkMode,
                onDarkMode = { darkMode = it },
                onBack = { page = "home" }
            )
            else -> RecordingScreen(onBack = { page = "home" })
        }
    }
}

@Composable
private fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxSize().background(Dark).padding(horizontal = 22.dp, vertical = 26.dp),
        content = content
    )
}

@Composable
private fun Heading(title: String, subtitle: String? = null) {
    Text(title, fontSize = 29.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    if (subtitle != null) {
        Spacer(Modifier.height(7.dp))
        Text(subtitle, color = Muted, fontSize = 15.sp)
    }
}

@Composable
private fun CardItem(title: String, detail: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Surface).clickable(onClick = onClick).padding(18.dp)
    ) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Text(detail, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Purple, contentColor = Color.White)
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun LoginScreen(onContinue: () -> Unit, onGuest: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Dark).padding(26.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(82.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Lavender, Purple))),
            contentAlignment = Alignment.Center
        ) { Text("H", fontSize = 42.sp, color = Dark, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(26.dp))
        Heading("HARRY AI 2.0", "Your personal AI companion")
        Spacer(Modifier.height(36.dp))
        PrimaryButton("Enter HARRY", onContinue)
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onGuest, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Continue as guest", color = Lavender)
        }
        Spacer(Modifier.height(42.dp))
        Text("Design by Shahil", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun HomeScreen(
    onAssistant: () -> Unit, onChat: () -> Unit, onSettings: () -> Unit, onRecording: () -> Unit
) {
    Page {
        Text("HARRY AI 2.0", color = Lavender, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Heading("Hi, Shahil", "What would you like to do today?")
        Spacer(Modifier.height(26.dp))
        CardItem("Talk to Harry", "Open your voice assistant", onAssistant)
        Spacer(Modifier.height(13.dp))
        CardItem("Create & Chat", "Chat interface and image prompt workspace", onChat)
        Spacer(Modifier.height(13.dp))
        CardItem("Live recording", "Recording screen preview", onRecording)
        Spacer(Modifier.height(13.dp))
        CardItem("Settings", "Voice, language and appearance preferences", onSettings)
        Spacer(Modifier.weight(1f))
        Text("Design by Shahil", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun AssistantScreen(status: String, onBack: () -> Unit, onStart: () -> Unit) {
    Page(Modifier) {
        TextButton(onClick = onBack) { Text("‹  Back", color = Lavender) }
        Spacer(Modifier.weight(1f))
        val transition = rememberInfiniteTransition(label = "glow")
        val scale by transition.animateFloat(
            0.92f, 1.08f,
            infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "pulse"
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(174.dp * scale).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Lavender, Purple, Surface)))
            )
        }
        Spacer(Modifier.height(32.dp))
        Text("HARRY", color = Color.White, fontSize = 27.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(8.dp))
        Text(status, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(26.dp))
        PrimaryButton("Activate voice setup", onStart)
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ChatScreen(
    prompt: String, onPrompt: (String) -> Unit, messages: List<String>,
    onSend: () -> Unit, onBack: () -> Unit
) {
    Page {
        TextButton(onClick = onBack) { Text("‹  Back", color = Lavender) }
        Heading("Create & Chat", "Talk with HARRY or describe an image")
        Spacer(Modifier.height(18.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages.size) { i ->
                CardItem(messages[i], "", onClick = {})
            }
        }
        OutlinedTextField(
            value = prompt, onValueChange = onPrompt,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Type a message or image prompt…", color = Muted) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Lavender, unfocusedBorderColor = Surface,
                focusedTextColor = Color.White, unfocusedTextColor = Color.White
            )
        )
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Send", onSend)
    }
}

@Composable
private fun SettingsScreen(darkMode: Boolean, onDarkMode: (Boolean) -> Unit, onBack: () -> Unit) {
    Page {
        TextButton(onClick = onBack) { Text("‹  Back", color = Lavender) }
        Heading("Settings", "Make HARRY work your way")
        Spacer(Modifier.height(20.dp))
        CardItem("Voice", "Voice selection will be connected in a later integration.", onClick = {})
        Spacer(Modifier.height(12.dp))
        CardItem("Language", "Language preferences — coming next.", onClick = {})
        Spacer(Modifier.height(12.dp))
        CardItem("Speech speed", "Speech speed control — coming next.", onClick = {})
        Spacer(Modifier.height(12.dp))
        CardItem("Default voice assistant", "Android assistant integration requires additional setup.", onClick = {})
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Dark mode", color = Color.White)
            Switch(checked = darkMode, onCheckedChange = onDarkMode)
        }
    }
}

@Composable
private fun RecordingScreen(onBack: () -> Unit) {
    Page {
        TextButton(onClick = onBack) { Text("‹  Back", color = Lavender) }
        Spacer(Modifier.weight(1f))
        val transition = rememberInfiniteTransition(label = "recording")
        val alpha by transition.animateFloat(
            0.35f, 1f,
            infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "bars"
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            repeat(7) { index ->
                Box(
                    Modifier.padding(horizontal = 4.dp).width(7.dp)
                        .height((28 + (index % 4) * 17).dp).clip(CircleShape)
                        .background(Lavender.copy(alpha = alpha))
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Recording screen preview", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("Microphone engine is not connected yet.", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.weight(1f))
    }
}
