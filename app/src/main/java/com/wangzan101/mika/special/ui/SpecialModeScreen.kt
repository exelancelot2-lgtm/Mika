package com.wangzan101.mika.special.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.ui.theme.MikaType
import java.util.Locale

private const val ENTRY_GREETING = "Özel Mod'a giriş yapılıyor efendim."

/**
 * A separate workspace for Mika's learning and planning tools.
 * The animated star field is drawn locally; it uses no network, image assets or heavy blur effects.
 */
@Composable
fun SpecialModeScreen(
    onBack: () -> Unit,
    onOpenTeach: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSpeech: () -> Unit,
    onOpenChat: () -> Unit,
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)
    var greetingSpeaking by remember { mutableStateOf(false) }
    SpecialModeGreeting(context) { greetingSpeaking = it }

    Box(Modifier.fillMaxSize().background(Color(0xFF070B1A))) {
        NebulaBackdrop()
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("MIKA // DEEP SPACE", style = MikaType.Hint, color = Color(0xFF9BAAD0))
                    Spacer(Modifier.height(5.dp))
                    Text("Özel Mod", style = MikaType.Title, color = Color(0xFFF2F5FF))
                }
                Text(
                    "Kapat",
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                        .background(Color(0x332C477A))
                        .clickable(role = Role.Button, onClick = onBack)
                        .padding(horizontal = 15.dp, vertical = 11.dp),
                    style = MikaType.Body,
                    color = Color(0xFFE7ECFF),
                )
            }

            EntryPanel(speaking = greetingSpeaking)

            Text(
                "Komuta merkezi hazır. Nereden başlayalım efendim?",
                style = MikaType.Body,
                color = Color(0xFFD5DDF4),
            )

            WorkspaceCard(
                title = "Mika'ya öğret",
                description = "Yeni beceriler öğret; adımları kaydet ve tekrar kullanılabilir hale getir.",
                action = "Öğretme alanını aç",
                onClick = onOpenTeach,
            )
            WorkspaceCard(
                title = "Hafıza ve öğrenme",
                description = "Kaydedilmiş bilgileri ve Mika'nın öğrendiklerini gözden geçir.",
                action = "Hafızayı aç",
                onClick = onOpenMemory,
            )
            WorkspaceCard(
                title = "Gelecek planları",
                description = "Hedeflerini kilometre taşlarına ve uygulanabilir görevlere dönüştür.",
                action = "Planları aç",
                onClick = onOpenPlans,
            )
            WorkspaceCard(
                title = "Dil ve konuşma",
                description = "Konuşma tanıma ve ses modellerini yönet; dil çalışma alanına geç.",
                action = "Ses ayarlarını aç",
                onClick = onOpenSpeech,
            )
            Text(
                "Haber merkezi ve kişisel dil öğretmeni sonraki geliştirme aşamasında. Şimdilik mevcut Mika araçları kullanılıyor.",
                style = MikaType.Hint,
                color = Color(0xFF9BAAD0),
            )
            Text(
                "Normal Mika'ya dön",
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0x332C477A))
                    .clickable(role = Role.Button, onClick = onOpenChat)
                    .padding(16.dp),
                style = MikaType.Body,
                color = Color(0xFFE7ECFF),
            )
        }
    }
}

@Composable
private fun SpecialModeGreeting(context: Context, onSpeakingChange: (Boolean) -> Unit) {
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        val tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.let { ready ->
                    val language = ready.setLanguage(Locale("tr", "TR"))
                    if (language != TextToSpeech.LANG_MISSING_DATA &&
                        language != TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        ready.speak(ENTRY_GREETING, TextToSpeech.QUEUE_FLUSH, null, "mika-special-mode-entry")
                    }
                }
            }
        }
        engine = tts
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { onSpeakingChange(true) }
            override fun onDone(utteranceId: String?) { onSpeakingChange(false) }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { onSpeakingChange(false) }
            override fun onError(utteranceId: String?, errorCode: Int) { onSpeakingChange(false) }
        })
        onDispose {
            onSpeakingChange(false)
            engine?.stop()
            engine?.shutdown()
            engine = null
        }
    }
}

@Composable
private fun EntryPanel(speaking: Boolean) {
    val transition = rememberInfiniteTransition(label = "mika-nebula")
    val drift by transition.animateFloat(
        initialValue = -0.12f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(8_500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nebula-drift",
    )
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xCC15264D), Color(0xAA20204A), Color(0xAA102D3D)),
                ),
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text("BAĞLANTI KURULDU", style = MikaType.Hint, color = Color(0xFF9DE5E0))
        Text("Özel Mod'a giriş yapılıyor efendim.", style = MikaType.BodyStrong, color = Color(0xFFF3F6FF))
        VoiceOrb(speaking = speaking)
        Text(
            "Bilgi • keşif • öğrenme • gelecek",
            style = MikaType.Hint,
            color = Color(0xFFB7C7EA),
        )
        Canvas(Modifier.fillMaxWidth().height(74.dp)) {
            val width = size.width
            val height = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x887E83FF), Color(0x227E83FF), Color.Transparent),
                    center = Offset(width * (0.2f + drift * 0.55f), height * 0.5f),
                    radius = height * 1.15f,
                ),
                radius = height * 1.15f,
                center = Offset(width * (0.2f + drift * 0.55f), height * 0.5f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x6672E2D5), Color.Transparent),
                    center = Offset(width * (0.82f - drift * 0.24f), height * 0.55f),
                    radius = height * 0.82f,
                ),
                radius = height * 0.82f,
                center = Offset(width * (0.82f - drift * 0.24f), height * 0.55f),
            )
        }
    }
}

@Composable
private fun VoiceOrb(speaking: Boolean) {
    val transition = rememberInfiniteTransition(label = "mika-voice-orb")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = if (speaking) 1.14f else 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (speaking) 260 else 1_700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "voice-pulse",
    )
    Box(Modifier.fillMaxWidth().height(126.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val base = 34.dp.toPx() * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x887E83FF), Color(0x447E83FF), Color.Transparent),
                    center = Offset(cx, cy), radius = base * 2.05f,
                ),
                radius = base * 2.05f, center = Offset(cx, cy),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFE6F4FF), Color(0xFF7B8DFF), Color(0xFF45D9CB), Color(0x663C4DB8)),
                    center = Offset(cx - base * 0.22f, cy - base * 0.24f), radius = base * 1.22f,
                ),
                radius = base * pulse, center = Offset(cx, cy),
            )
            drawCircle(Color(0x99FFFFFF), radius = base * 0.24f, center = Offset(cx - base * 0.30f, cy - base * 0.34f))
        }
    }
}

@Composable
private fun NebulaBackdrop() {
    val transition = rememberInfiniteTransition(label = "mika-space")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(15_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "space-drift",
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF070B1A))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x553E4B9A), Color(0x1A273D72), Color.Transparent),
                center = Offset(w * (0.18f + drift * 0.12f), h * 0.2f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * (0.18f + drift * 0.12f), h * 0.2f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x443B9B9A), Color(0x142B6470), Color.Transparent),
                center = Offset(w * (0.9f - drift * 0.16f), h * 0.58f),
                radius = w * 0.66f,
            ),
            radius = w * 0.66f,
            center = Offset(w * (0.9f - drift * 0.16f), h * 0.58f),
        )
        val stars = listOf(
            0.08f to 0.09f, 0.22f to 0.17f, 0.39f to 0.07f, 0.61f to 0.12f,
            0.82f to 0.08f, 0.94f to 0.23f, 0.13f to 0.39f, 0.33f to 0.31f,
            0.53f to 0.27f, 0.73f to 0.36f, 0.89f to 0.46f, 0.06f to 0.62f,
            0.27f to 0.56f, 0.47f to 0.68f, 0.68f to 0.59f, 0.91f to 0.72f,
            0.16f to 0.84f, 0.38f to 0.91f, 0.59f to 0.84f, 0.79f to 0.92f,
        )
        stars.forEachIndexed { index, point ->
            val pulse = if ((index % 3) == 0) 0.85f else 0.45f
            drawCircle(
                color = Color(0xFFDDE8FF).copy(alpha = pulse),
                radius = if (index % 4 == 0) 2.1.dp.toPx() else 1.15.dp.toPx(),
                center = Offset(w * point.first, h * point.second),
            )
        }
    }
}

@Composable
private fun WorkspaceCard(
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xB51A2A4D), Color(0x99303A60), Color(0x99172F3D)),
                ),
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(title, style = MikaType.BodyStrong, color = Color(0xFFF0F4FF))
        Text(description, style = MikaType.Body, color = Color(0xFFBCC9E4))
        Text(action, style = MikaType.Hint, color = Color(0xFF9DE5E0))
    }
}
