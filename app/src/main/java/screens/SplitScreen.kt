package com.patunganku.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.Participant
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*

@Composable
fun SplitScreen(
    participants: List<Participant>,
    activeUserName: String = "Diah",
    onAddParticipant: (String) -> Unit,
    onRemoveParticipant: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    val normalizedCurrentUser = activeUserName.trim().ifBlank { "Diah" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackButton(onClick = onBack)
            Text(
                text = "Split",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Siapa saja yang ikut?",
            fontFamily = AnthropicSansFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tambahkan nama teman yang ikut patungan satu per satu.",
            fontFamily = AnthropicSansFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "NAMA ANGGOTA",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Contoh: $normalizedCurrentUser, Alya, Nadia...",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.5.sp,
                    color = TextGray
                )
            },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                color = TextDark
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val raw = nameInput.trim()
                if (raw.isNotEmpty()) {
                    val formattedName = if (raw.equals(normalizedCurrentUser, ignoreCase = true)) {
                        "$normalizedCurrentUser (Kamu)"
                    } else {
                        raw
                    }
                    onAddParticipant(formattedName)
                    nameInput = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LightPink.copy(alpha = 0.75f),
                contentColor = Maroon
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = "+ Tambah Anggota",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar anggota",
                fontFamily = AnthropicSansFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                color = TextDark
            )
            Text(
                text = "${participants.size} orang",
                fontFamily = AnthropicSansFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextGray
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (participants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF8FA)),
                border = BorderStroke(1.dp, BorderPink)
            ) {
                Text(
                    text = "Belum ada anggota. Ketik nama lalu tekan + Tambah Anggota.",
                    modifier = Modifier.padding(16.dp),
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = TextGray
                )
            }
        } else {
            participants.forEach { member ->
                val displayName = if (
                    member.name.equals(normalizedCurrentUser, ignoreCase = true)
                ) {
                    "$normalizedCurrentUser (Kamu)"
                } else {
                    member.name
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderPink)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(LightPink.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayName.firstOrNull()?.uppercase() ?: "?",
                                fontFamily = AnthropicSansFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Maroon
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = displayName,
                            modifier = Modifier.weight(1f),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(Color(0xFFFDF6F8), CircleShape)
                                .clickable { onRemoveParticipant(member.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "×",
                                fontFamily = AnthropicSansFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextGray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onContinue,
            enabled = participants.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White,
                disabledContainerColor = Maroon.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.75f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = "Lanjut ke Metode Bagi",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}