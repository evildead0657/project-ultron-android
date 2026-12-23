package com.ultron.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgDark = Color(0xFF0B0D12)
private val SurfaceDark = Color(0xFF131722)
private val AccentRed = Color(0xFFFF3B4F)
private val AccentGreen = Color(0xFF2DD4A0)

data class ByokProfile(val label: String, val provider: String, val key: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        } else ""

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentRed,
                    background = BgDark,
                    surface = SurfaceDark,
                    onBackground = Color(0xFFEEF2F9),
                    onSurface = Color(0xFFEEF2F9)
                )
            ) {
                UltronApp(initialSharedText = sharedText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltronApp(initialSharedText: String) {
    var tab by remember { mutableIntStateOf(0) }
    val messages = remember {
        mutableStateListOf(
            "Ultron Core online. Add up to 10 local BYOK profiles in Keys tab."
        ).apply {
            if (initialSharedText.isNotBlank()) add("Shared to Ultron: $initialSharedText")
        }
    }
    val memories = remember {
        mutableStateListOf(
            "Local-first & BYOK: API keys never leave this device.",
            "Share-to-Ultron intent enabled for Android."
        )
    }
    val profiles = remember { mutableStateListOf<ByokProfile>() }
    var activeProfileIndex by remember { mutableIntStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ULTRON", fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp, fontSize = 16.sp)
                        val active = profiles.getOrNull(activeProfileIndex)
                        Text(
                            text = if (active != null) "${active.label} (${active.provider})" else "Local-First • BYOK",
                            fontSize = 11.sp,
                            color = AccentGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chat") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Psychology, null) }, label = { Text("Memory") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Key, null) }, label = { Text("Keys") })
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(BgDark).padding(padding)) {
            when (tab) {
                0 -> ChatScreen(messages, onSend = { msg ->
                    messages.add("You: $msg")
                    val active = profiles.getOrNull(activeProfileIndex)
                    messages.add(
                        if (active != null) "Ultron (${active.provider}): Queued locally with profile '${active.label}'."
                        else "Ultron: Add a BYOK profile in Keys tab to connect live APIs."
                    )
                })
                1 -> MemoryScreen(memories)
                2 -> KeysScreen(
                    profiles = profiles,
                    activeIndex = activeProfileIndex,
                    onAdd = { label, provider, key ->
                        if (profiles.size < 10) {
                            profiles.add(ByokProfile(label, provider, key))
                            activeProfileIndex = profiles.lastIndex
                        }
                    },
                    onSelect = { activeProfileIndex = it },
                    onRemove = { idx ->
                        profiles.removeAt(idx)
                        if (activeProfileIndex >= profiles.size) activeProfileIndex = profiles.lastIndex
                    }
                )
            }
        }
    }
}

@Composable
fun ChatScreen(messages: List<String>, onSend: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                Surface(color = SurfaceDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(msg, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Give Ultron a goal...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(onClick = { if (input.isNotBlank()) { onSend(input.trim()); input = "" } }) {
                Text("Run")
            }
        }
    }
}

@Composable
fun MemoryScreen(memories: MutableList<String>) {
    var text by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text("Save local memory...") }, modifier = Modifier.weight(1f), singleLine = true)
            Button(onClick = { if (text.isNotBlank()) { memories.add(0, text.trim()); text = "" } }) { Text("Save") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(memories) { m ->
                Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(m, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun KeysScreen(
    profiles: List<ByokProfile>,
    activeIndex: Int,
    onAdd: (String, String, String) -> Unit,
    onSelect: (Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Gemini") }
    var key by remember { mutableStateOf("") }
    val providers = listOf("Gemini", "OpenAI", "Claude", "OpenRouter", "Ollama")

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("10-Profile BYOK Switcher (${profiles.size}/10)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Profile Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            providers.take(3).forEach { p ->
                FilterChip(selected = provider == p, onClick = { provider = p }, label = { Text(p, fontSize = 11.sp) })
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text("API Key (Local Only)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                if (label.isNotBlank() && key.isNotBlank()) {
                    onAdd(label.trim(), provider, key.trim())
                    label = ""; key = ""
                }
            },
            enabled = profiles.size < 10,
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ Add Local Profile") }

        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(profiles.size) { i ->
                val p = profiles[i]
                Surface(color = SurfaceDark, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${p.label} • ${p.provider}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(if (i == activeIndex) "ACTIVE" else "Tap Use to switch", fontSize = 11.sp, color = if (i == activeIndex) AccentGreen else Color.Gray)
                        }
                        TextButton(onClick = { onSelect(i) }) { Text("Use") }
                        IconButton(onClick = { onRemove(i) }) { Icon(Icons.Default.Delete, contentDescription = "Remove") }
                    }
                }
            }
        }
    }
}
