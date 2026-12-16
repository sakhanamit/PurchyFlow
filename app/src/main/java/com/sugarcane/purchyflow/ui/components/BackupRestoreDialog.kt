package com.sugarcane.purchyflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sugarcane.purchyflow.ui.i18n.AppLanguage
import com.sugarcane.purchyflow.ui.theme.SugarcaneGreenPrimary
import com.sugarcane.purchyflow.ui.theme.TextPrimary
import com.sugarcane.purchyflow.ui.theme.TextSecondary

@Composable
fun BackupRestoreDialog(
    totalRecordsCount: Int,
    isBusy: Boolean,
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSaveBackup: () -> Unit,
    onShareBackup: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    val isHindi = currentLanguage == AppLanguage.HINDI

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = null,
                        tint = SugarcaneGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "बैकअप और रिस्टोर" else "Backup & Restore",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                }
                IconButton(
                    onClick = { if (!isBusy) onDismiss() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isHindi) {
                        "अपनी सभी पर्चियों, तौल रसीदों और चार्खी/लोकल गुड़ प्रविष्टियों को एक सुरक्षित .json फ़ाइल में सेव करें या पुराने बैकअप से वापस लाएं।"
                    } else {
                        "Save all your tokens, dispatched receipts, and local Charkhi/Jaggery entries into a portable .json file, or restore from an earlier backup."
                    },
                    fontSize = 13.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Summary Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "कुल सुरक्षित रिकॉर्ड" else "STORED RECORDS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = if (isHindi) "$totalRecordsCount प्रविष्टियाँ" else "$totalRecordsCount Records",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = SugarcaneGreenPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                BackupOptionCard(
                    title = if (isHindi) "बैकअप फ़ाइल सेव करें (.json)" else "Save Backup File (.json)",
                    subtitle = if (isHindi) "फ़ोन स्टोरेज या Google Drive में सेव करें" else "Save to Downloads, SD card, or Drive",
                    icon = Icons.Default.Save,
                    accentColor = Color(0xFF15803D),
                    bgColor = Color(0xFFF0FDF4),
                    enabled = !isBusy,
                    onClick = onSaveBackup
                )

                Spacer(modifier = Modifier.height(10.dp))

                BackupOptionCard(
                    title = if (isHindi) "बैकअप शेयर करें" else "Share Backup File",
                    subtitle = if (isHindi) "WhatsApp, Drive या ईमेल पर भेजें" else "Send via WhatsApp, Drive, or Email",
                    icon = Icons.Default.Share,
                    accentColor = Color(0xFF0284C7),
                    bgColor = Color(0xFFF0F9FF),
                    enabled = !isBusy,
                    onClick = onShareBackup
                )

                Spacer(modifier = Modifier.height(10.dp))

                BackupOptionCard(
                    title = if (isHindi) "बैकअप से रिस्टोर करें" else "Restore from Backup",
                    subtitle = if (isHindi) "पुरानी .json फ़ाइल चुनकर डेटा वापस लाएं" else "Pick a .json backup file to merge/restore",
                    icon = Icons.Default.Restore,
                    accentColor = Color(0xFFB45309),
                    bgColor = Color(0xFFFFFBEB),
                    enabled = !isBusy,
                    onClick = onRestoreBackup
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = { if (!isBusy) onDismiss() }) {
                Text(
                    text = if (isHindi) "बंद करें" else "Close",
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White
    )
}

@Composable
private fun BackupOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onClick() },
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
