package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.GeminiVoicePreset
import com.example.audio.LocalSoundEffects
import com.example.audio.SfxType
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderSettings
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.fontFamilyForStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSettingsSheet(
    settings: ReaderSettings,
    onDismiss: () -> Unit,
    onSelectFont: (ReaderFontStyle) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onTtsPitchChange: (Float) -> Unit,
    onTtsVoiceChange: (String) -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalGolpoColors.current
    val sfx = LocalSoundEffects.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "সেটিংস ও বাংলা ফন্ট",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // 1. Global Bengali Font Picker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.FontDownload, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(22.dp))
                Text("বাংলা ফন্ট পরিবর্তন করুন (পুরো অ্যাপে প্রযোজ্য)", style = MaterialTheme.typography.titleMedium)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReaderFontStyle.entries.forEach { style ->
                    val selected = settings.fontStyle == style
                    val previewFont = fontFamilyForStyle(style)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                sfx?.play(SfxType.TAP)
                                onSelectFont(style)
                            }
                            .testTag("settings_font_${style.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) extras.amberChip else extras.softSurface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) OrangeDeep else extras.cardBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = style.labelBn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = previewFont,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    StatusBadge(text = style.tagBn, isPositive = selected)
                                }
                                Text(
                                    text = style.sampleText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = previewFont,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "নির্বাচিত",
                                    tint = OrangeDeep,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = extras.cardBorder)

            // 2. Touch Sound Effects & Haptics
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(22.dp))
                Text("টাচ সাউন্ড এফেক্ট (SFX)", style = MaterialTheme.typography.titleMedium)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extras.softSurface,
                border = BorderStroke(1.dp, extras.cardBorder),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = OrangeDeep)
                            Text("বাটন ও পাতা উল্টানোর শব্দ", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = settings.sfxEnabled,
                            onCheckedChange = {
                                onToggleSfx(it)
                                if (it) sfx?.play(SfxType.CHIME)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = OrangeDeep),
                            modifier = Modifier.testTag("toggle_sfx"),
                        )
                    }
                    HorizontalDivider(color = extras.cardBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = OrangeDeep)
                            Text("মৃদু ভাইব্রেশন (হ্যাপটিক)", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = {
                                onToggleHaptics(it)
                                if (it) sfx?.play(SfxType.POP)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = OrangeDeep),
                            modifier = Modifier.testTag("toggle_haptics"),
                        )
                    }
                }
            }

            HorizontalDivider(color = extras.cardBorder)

            // 3. Gemini AI Studio Narrator Voices & TTS Tuning
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(22.dp))
                Text("স্টুডিও বর্ণনাকারী কণ্ঠ (Gemini TTS)", style = MaterialTheme.typography.titleMedium)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GeminiVoicePreset.entries.forEach { preset ->
                    val selected = settings.ttsVoiceId == preset.id || (settings.ttsVoiceId.isBlank() && preset == GeminiVoicePreset.ENZO)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                sfx?.play(SfxType.TAP)
                                onTtsVoiceChange(preset.id)
                            }
                            .testTag("settings_voice_${preset.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) extras.amberChip else extras.softSurface,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) OrangeDeep else extras.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.labelBn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(preset.descriptionBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "নির্বাচিত", tint = OrangeDeep, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("পাঠের গতি", style = MaterialTheme.typography.labelLarge)
                    Text("${String.format(Locale.US, "%.2f", settings.ttsRate)}x", style = MaterialTheme.typography.labelMedium, color = OrangeDeep)
                }
                Slider(
                    value = settings.ttsRate,
                    onValueChange = onTtsRateChange,
                    valueRange = 0.65f..1.35f,
                    colors = SliderDefaults.colors(thumbColor = OrangeDeep, activeTrackColor = OrangeDeep),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("কণ্ঠের সুর (Pitch)", style = MaterialTheme.typography.labelLarge)
                    Text("${String.format(Locale.US, "%.2f", settings.ttsPitch)}x", style = MaterialTheme.typography.labelMedium, color = OrangeDeep)
                }
                Slider(
                    value = settings.ttsPitch,
                    onValueChange = onTtsPitchChange,
                    valueRange = 0.80f..1.25f,
                    colors = SliderDefaults.colors(thumbColor = OrangeDeep, activeTrackColor = OrangeDeep),
                )
            }

            OutlinedButton(
                onClick = {
                    sfx?.play(SfxType.TAP)
                    runCatching {
                        context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure {
                        Toast.makeText(context, "ফোনের সেটিংস থেকে Google বাংলা ভয়েস ডাউনলোড করুন।", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, OrangeDeep),
            ) {
                Icon(Icons.Rounded.SettingsVoice, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ফোনের বাংলা HD ভয়েস প্যাক সেটিংস", color = OrangeDeep)
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
