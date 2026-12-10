package com.wangzan101.mika.special.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.MikaType

/**
 * Özel Mod is a separate workspace that composes existing Mika capabilities.
 * It does not replace the normal chat or start background work on its own.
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
    val colors = MikaTheme.colors
    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxSize()
            .background(colors.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("MIKA WORKSPACE", style = MikaType.Hint, color = colors.ink2)
                Spacer(Modifier.height(4.dp))
                Text("Özel Mod", style = MikaType.Title, color = colors.ink)
            }
            Text(
                "Kapat",
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                style = MikaType.Body,
                color = colors.ink,
            )
        }
        Text(
            "Normal Mika ayrı kalır. Burada öğrenme, bilgi, planlama ve ses araçlarını tek yerde topluyoruz.",
            style = MikaType.Body,
            color = colors.ink2,
        )
        WorkspaceCard(
            title = "Mika'ya öğret",
            description = "Bir işi adım adım göster; Mika bunu tekrar kullanılabilir bir beceriye dönüştürsün.",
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
            description = "Görevlerini, devam eden işleri ve sonraki adımlarını düzenle.",
            action = "Planları aç",
            onClick = onOpenPlans,
        )
        WorkspaceCard(
            title = "Dil ve konuşma",
            description = "Konuşma tanıma ve ses modellerini yönet; dil çalışmaları için altyapıyı hazırla.",
            action = "Ses ayarlarını aç",
            onClick = onOpenSpeech,
        )
        Text(
            "Bu alan mevcut Mika özelliklerini kullanır. Haber akışı, özel dil öğretmeni ve otomatik kişisel planlayıcı sonraki geliştirme aşamalarında eklenecek.",
            style = MikaType.Hint,
            color = colors.ink2,
        )
        Text(
            "Normal sohbete dön",
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.fill)
                .clickable(role = Role.Button, onClick = onOpenChat)
                .padding(16.dp),
            style = MikaType.Body,
            color = colors.ink,
        )
    }
}

@Composable
private fun WorkspaceCard(
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit,
) {
    val colors = MikaTheme.colors
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.fill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(title, style = MikaType.BodyStrong, color = colors.ink)
        Text(description, style = MikaType.Body, color = colors.ink2)
        Text(action, style = MikaType.Hint, color = colors.ink)
    }
}
