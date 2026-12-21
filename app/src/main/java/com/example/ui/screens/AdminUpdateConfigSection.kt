package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.api.AppUpdateConfig
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Admin Panel control section for mandatory app updates (Force Update / Download New Version).
 */
@Composable
fun AdminUpdateConfigSection(
    config: AppUpdateConfig,
    isChecking: Boolean,
    lastCheckMessage: String?,
    useSwahili: Boolean,
    onSaveConfig: (AppUpdateConfig) -> Unit,
    onTestRemoteUrl: (String) -> Unit,
    onPreviewForceUpdate: (AppUpdateConfig) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    var remoteUrlInput by remember(config.remoteConfigUrl) { mutableStateOf(config.remoteConfigUrl) }
    var minVersionInput by remember(config.minRequiredVersionCode) { mutableStateOf(config.minRequiredVersionCode.toString()) }
    var latestNameInput by remember(config.latestVersionName) { mutableStateOf(config.latestVersionName) }
    var updateUrlInput by remember(config.updateUrl) { mutableStateOf(config.updateUrl) }
    var messageInput by remember(config.updateMessage) { mutableStateOf(config.updateMessage) }
    var whatsNewInput by remember(config.whatsNew) { mutableStateOf(config.whatsNew) }
    var forceEnabled by remember(config.forceUpdateEnabled) { mutableStateOf(config.forceUpdateEnabled) }
    var copiedNotice by remember { mutableStateOf(false) }

    val draftConfig = AppUpdateConfig(
        remoteConfigUrl = remoteUrlInput.trim(),
        minRequiredVersionCode = minVersionInput.filter { it.isDigit() }.toIntOrNull()?.coerceAtLeast(1) ?: (BuildConfig.VERSION_CODE + 1),
        latestVersionName = latestNameInput.trim().ifEmpty { "${BuildConfig.VERSION_CODE + 1}.0" },
        forceUpdateEnabled = forceEnabled,
        updateUrl = updateUrlInput.trim(),
        updateMessage = messageInput.trim().ifEmpty { config.updateMessage },
        whatsNew = whatsNewInput.trim().ifEmpty { config.whatsNew }
    )

    val jsonTemplate = """
        {
          "min_version_code": ${draftConfig.minRequiredVersionCode},
          "latest_version_name": "${draftConfig.latestVersionName}",
          "force_update": ${draftConfig.forceUpdateEnabled},
          "update_url": "${draftConfig.updateUrl}",
          "message": "${draftConfig.updateMessage.replace("\"", "\\\"")}",
          "whats_new": "${draftConfig.whatsNew.replace("\"", "\\\"")}"
        }
    """.trimIndent()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Main Force Update Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, CinemaGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (useSwahili) "Mfumo wa Toleo Jipya (Force Update)" else "Mandatory App Update Gate",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "App ya sasa: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = if (useSwahili)
                        "Ukiweka URL ya faili la JSON (mfano kwenye GitHub au server yako unlimitedtv.online), ukipandisha min_version_code baada ya kutoa toleo jipya Play Store, watumiaji wote wa toleo la zamani WATAFUNGWA na kuonyeshwa 'Pakua Toleo Jipya' mpaka wasasishe app."
                    else
                        "Host the version.json file below over HTTPS. Whenever you raise min_version_code after a Play Store release, older installs will be locked behind 'Download New Version' until updated.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaDark)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (useSwahili) "Lazimisha Toleo Jipya (Force Update)" else "Enforce Mandatory Update",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = forceEnabled,
                        onCheckedChange = { forceEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CinemaRed
                        )
                    )
                }

                AdminTextField(
                    value = remoteUrlInput,
                    onValueChange = { remoteUrlInput = it },
                    label = if (useSwahili) "Remote JSON URL (https://.../version.json)" else "Remote JSON URL (HTTPS)"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTextField(
                        value = minVersionInput,
                        onValueChange = { minVersionInput = it.filter { c -> c.isDigit() } },
                        label = "Min Version Code",
                        modifier = Modifier.weight(1f)
                    )
                    AdminTextField(
                        value = latestNameInput,
                        onValueChange = { latestNameInput = it },
                        label = "Latest Name (mf. 10.0)",
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminTextField(
                    value = updateUrlInput,
                    onValueChange = { updateUrlInput = it },
                    label = "Play Store / Download URL"
                )

                AdminTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    label = if (useSwahili) "Ujumbe kwa Mtumiaji" else "User Message",
                    maxLines = 2
                )

                AdminTextField(
                    value = whatsNewInput,
                    onValueChange = { whatsNewInput = it },
                    label = if (useSwahili) "Kilichoboreshwa (What's New)" else "What's New",
                    maxLines = 2
                )

                Button(
                    onClick = { onSaveConfig(draftConfig) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_update_config_btn")
                ) {
                    Text(
                        text = if (useSwahili) "Hifadhi Mipangilio ya Toleo" else "Save Update Settings",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onTestRemoteUrl(remoteUrlInput.trim()) },
                        enabled = !isChecking,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_test_update_url_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, null, tint = CinemaGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isChecking) "Inapima..." else (if (useSwahili) "Pima URL" else "Test URL"),
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onPreviewForceUpdate(draftConfig) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_preview_force_update_btn")
                    ) {
                        Icon(Icons.Rounded.Preview, null, tint = CinemaGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (useSwahili) "Hakiki Skrini" else "Preview Gate",
                            color = CinemaGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!lastCheckMessage.isNullOrBlank()) {
                    Text(
                        text = lastCheckMessage,
                        color = if (lastCheckMessage.startsWith("✅")) CinemaGreen else CinemaGold,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Ready-to-host version.json Template Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Code, null, tint = CinemaGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Kiolezo cha version.json",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(jsonTemplate))
                            copiedNotice = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = CinemaGold, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (copiedNotice) "Imenakiliwa!" else "Nakili",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaBlack)
                        .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = jsonTemplate,
                        color = CinemaGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
