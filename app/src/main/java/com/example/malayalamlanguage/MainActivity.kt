package com.example.malayalamlanguage

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import java.util.Locale

data class Word(val malayalam: String, val tamil: String, val english: String, val sound: String)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) tts?.language = Locale("ml", "IN")
        }
        setContent { MalayalamLearningApp { speak(it) } }
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ml_word")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MalayalamLearningApp(onSpeak: (String) -> Unit) {
    var selectedTab by remember { mutableStateOf("Home") }
    var completed by remember { mutableIntStateOf(0) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    var quizChoice by remember { mutableStateOf<Int?>(null) }

    val words = listOf(
        Word("നമസ്കാരം", "வணக்கம்", "Hello", "namaskaram"),
        Word("നന്ദി", "நன்றி", "Thank you", "nandi"),
        Word("വെള്ളം", "தண்ணீர்", "Water", "vellam"),
        Word("സുഖമാണോ?", "நலமாக இருக்கிறீர்களா?", "How are you?", "sukhamaano"),
        Word("അതെ", "ஆம்", "Yes", "athe"),
        Word("ഇല്ല", "இல்லை", "No", "illa")
    )
    val word = words[cardIndex % words.size]
    val bg = Color(0xFFF6F7F2)
    val green = Color(0xFF176B52)

    MaterialTheme(colorScheme = lightColorScheme(primary = green, background = bg)) {
        Scaffold(
            containerColor = bg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("മലയാളം പഠിക്കാം", fontWeight = FontWeight.Bold, fontSize = 21.sp)
                            Text("Learn Malayalam • தமிழ் மூலம்", fontSize = 12.sp, color = Color.Gray)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Lessons", "Quiz", "Progress").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    when (tab) {
                                        "Lessons" -> Icons.Default.MenuBook
                                        "Quiz" -> Icons.Default.Quiz
                                        "Progress" -> Icons.Default.Insights
                                        else -> Icons.Default.Home
                                    }, contentDescription = tab
                                )
                            },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                when (selectedTab) {
                    "Home" -> {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = green), shape = RoundedCornerShape(22.dp)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                    Text("வணக்கம்! Welcome back 👋", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    Text("இன்றைய பாடத்தைத் தொடங்கலாமா?", color = Color.White.copy(alpha = .9f))
                                    Spacer(Modifier.height(16.dp))
                                    Text("Daily goal • 5 minutes", color = Color.White)
                                    LinearProgressIndicator(progress = { (completed / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = Color(0xFFFFD166), trackColor = Color.White.copy(alpha = .25f))
                                }
                            }
                        }
                        item { SectionTitle("Continue learning", "தொடர்ந்து கற்கலாம்") }
                        item { Flashcard(word, showAnswer, onSpeak, { showAnswer = !showAnswer }, { cardIndex = (cardIndex + 1) % words.size; showAnswer = false; completed++ }) }
                        item { SectionTitle("Learning categories", "கற்றல் பிரிவுகள்") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CategoryRow("📚", "Vocabulary", "சொற்கள்", "12 beginner words")
                                CategoryRow("✍️", "Grammar", "இலக்கணம்", "Basic sentence patterns")
                                CategoryRow("💬", "Daily phrases", "தினசரி உரையாடல்", "Useful everyday expressions")
                            }
                        }
                    }
                    "Lessons" -> {
                        item { SectionTitle("Daily lessons", "தினசரி பாடங்கள்") }
                        item { Flashcard(word, showAnswer, onSpeak, { showAnswer = !showAnswer }, { cardIndex = (cardIndex + 1) % words.size; showAnswer = false; completed++ }) }
                        item { Text("Tap “Show Tamil meaning” to reveal the translation.", color = Color.Gray) }
                    }
                    "Quiz" -> {
                        item { SectionTitle("Quick practice", "சிறு பயிற்சி") }
                        item {
                            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("What does “നന്ദി” mean?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    listOf("வணக்கம்", "நன்றி", "தண்ணீர்", "இல்லை").forEachIndexed { index, answer ->
                                        OutlinedButton(onClick = { quizChoice = index }, modifier = Modifier.fillMaxWidth()) {
                                            Text(answer, color = if (quizChoice == index) green else Color.DarkGray)
                                        }
                                    }
                                    if (quizChoice != null) Text(if (quizChoice == 1) "சரியான பதில்! Well done 🎉" else "மீண்டும் முயற்சி செய்யுங்கள்.", color = green, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { quizChoice = null }) { Text("Try again") }
                                }
                            }
                        }
                    }
                    else -> {
                        item { SectionTitle("Your progress", "உங்கள் முன்னேற்றம்") }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("$completed", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = green)
                                    Text("Flashcards reviewed")
                                    LinearProgressIndicator(progress = { (completed / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                                    Text("Keep learning every day to build your streak!", color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, fontSize = 13.sp, color = Color.Gray)
    }
}

@Composable
fun Flashcard(word: Word, showAnswer: Boolean, onSpeak: (String) -> Unit, onReveal: () -> Unit, onNext: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("MALAYALAM WORD", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(word.malayalam, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF176B52))
            Text(word.english, color = Color.Gray)
            FilledTonalButton(onClick = { onSpeak(word.malayalam) }) {
                Icon(Icons.Default.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Listen")
            }
            if (showAnswer) {
                HorizontalDivider()
                Text("தமிழ் அர்த்தம்", color = Color.Gray)
                Text(word.tamil, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onReveal, modifier = Modifier.fillMaxWidth()) { Text(if (showAnswer) "Hide Tamil meaning" else "Show Tamil meaning") }
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("Next flashcard  →") }
        }
    }
}

@Composable
fun CategoryRow(emoji: String, title: String, tamil: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(tamil, color = Color.Gray, fontSize = 13.sp)
                Text(detail, color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}
