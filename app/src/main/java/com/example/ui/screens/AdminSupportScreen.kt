package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LocalAppLanguage
import com.example.data.LocalAppStrings
import com.example.data.PhotoSource
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.PhotoSourceImage

private const val ADMIN_PHONE_LOCAL = "01334033367"
private const val ADMIN_PHONE_INTL = "8801334033367"
private const val ADMIN_PHONE_DISPLAY = "+880 1334-033367"

private val WhatsAppDeep = Color(0xFF0A3D2E)
private val WhatsAppMid = Color(0xFF146644)
private val WhatsAppAccent = Color(0xFF25D366)
private val GoldTrim = Color(0xFFE7C168)

private data class QuickMessageTopic(
    val title: String,
    val subtitle: String,
    val prefillMessage: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun AdminSupportScreen(
    onOpenLanguagePicker: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    val quickTopics = listOf(
        QuickMessageTopic(
            title = strings.topic1Title,
            subtitle = strings.topic1Sub,
            prefillMessage = "Hello! I would like to request a custom frame design in PhotoCat.",
            icon = Icons.Rounded.DesignServices,
            tag = "topic_custom_frame"
        ),
        QuickMessageTopic(
            title = strings.topic2Title,
            subtitle = strings.topic2Sub,
            prefillMessage = "Hello! I would like custom logo and branding setup for my PhotoCat frames.",
            icon = Icons.Rounded.AutoAwesome,
            tag = "topic_branding"
        ),
        QuickMessageTopic(
            title = strings.topic3Title,
            subtitle = strings.topic3Sub,
            prefillMessage = "Hello! I have a question or feedback about PhotoCat.",
            icon = Icons.Rounded.ReportProblem,
            tag = "topic_feedback"
        )
    )

    val pulseTransition = rememberInfiniteTransition(label = "online_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Language Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.adminTitle,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.adminSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LanguageChipButton(
                    currentLanguage = currentLanguage,
                    onClick = onOpenLanguagePicker
                )
            }

            // Unique Emerald & Gold Hero Support Card with User's Photo Logo
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_hero_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(WhatsAppDeep, WhatsAppMid, Color(0xFF0E4F36))
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val arcColor = GoldTrim.copy(alpha = 0.14f)
                        val dotColor = Color.White.copy(alpha = 0.07f)
                        listOf(0.42f, 0.62f, 0.84f).forEach { frac ->
                            val d = size.width * frac
                            drawArc(
                                color = arcColor,
                                startAngle = 150f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(size.width - d * 0.65f, -d * 0.45f),
                                size = Size(d, d),
                                style = Stroke(width = 2.5f)
                            )
                        }
                        var y = 24f
                        while (y < size.height) {
                            var x = 24f
                            while (x < size.width * 0.55f) {
                                drawCircle(dotColor, radius = 2.2f, center = Offset(x, y))
                                x += 26f
                            }
                            y += 26f
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, WhatsAppAccent.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .alpha(pulseAlpha)
                                        .background(WhatsAppAccent, CircleShape)
                                )
                                Text(
                                    text = strings.adminOnlineBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }

                        // Double Gold-Rimmed User Photo Admin Logo
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .border(2.5.dp, GoldTrim, CircleShape)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            PhotoSourceImage(
                                source = PhotoSource.DrawableResSource(R.drawable.img_admin_avatar),
                                contentDescription = strings.adminTeamName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = strings.adminTeamName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Admin",
                                    tint = GoldTrim,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = strings.adminHeroDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Featured WhatsApp Number Pill
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Black.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, GoldTrim.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    copyAdminNumber(context)
                                    onShowMessage(strings.numberCopiedMsg)
                                }
                                .testTag("admin_number_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = strings.adminWhatsappLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldTrim
                                    )
                                    Text(
                                        text = ADMIN_PHONE_DISPLAY,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            letterSpacing = 0.6.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = strings.adminCopy,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                openWhatsApp(
                                    context = context,
                                    message = "Hello! I am reaching out from the PhotoCat app.",
                                    errorMsg = strings.whatsappErrorMsg,
                                    onError = onShowMessage
                                )
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppAccent,
                                contentColor = Color(0xFF062917)
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_whatsapp_button")
                        ) {
                            Icon(Icons.Rounded.Chat, null, Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.adminOpenWhatsapp,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openDialer(context, strings.dialerErrorMsg, onShowMessage)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_call_button")
                            ) {
                                Icon(Icons.Rounded.Call, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.adminCall)
                            }

                            OutlinedButton(
                                onClick = {
                                    copyAdminNumber(context)
                                    onShowMessage(strings.numberCopiedMsg)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_copy_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.adminCopy)
                            }
                        }
                    }
                }
            }

            // Quick App Language Selector Card
            Surface(
                onClick = onOpenLanguagePicker,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_language_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = strings.languageLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.chooseLanguageTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = AppLanguage.entries.joinToString(" • ") { it.nativeName },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = currentLanguage.shortBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Quick Topic Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.adminQuickTopics,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                quickTopics.forEach { topic ->
                    Surface(
                        onClick = {
                            openWhatsApp(context, topic.prefillMessage, strings.whatsappErrorMsg, onShowMessage)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(topic.tag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = topic.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = topic.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = strings.adminOpenWhatsapp,
                                tint = WhatsAppMid,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Availability Strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.adminHoursTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.adminHoursSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun openWhatsApp(
    context: Context,
    message: String,
    errorMsg: String,
    onError: (String) -> Unit
) {
    runCatching {
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$ADMIN_PHONE_INTL?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError(errorMsg)
    }
}

private fun openDialer(
    context: Context,
    errorMsg: String,
    onError: (String) -> Unit
) {
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$ADMIN_PHONE_INTL")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError(errorMsg)
    }
}

private fun copyAdminNumber(context: Context) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Admin WhatsApp", ADMIN_PHONE_LOCAL)
    clipboard.setPrimaryClip(clip)
}
