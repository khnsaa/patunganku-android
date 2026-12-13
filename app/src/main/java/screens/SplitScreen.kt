package com.patunganku.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.components.MemberRow
import com.patunganku.app.utils.*

@Composable
fun SplitScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    var memberName by remember { mutableStateOf("") }

    val members = remember {
        mutableStateListOf(
            "Devi (Kamu)",
            "Alya",
            "Nadia",
            "Rizky"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackButton(onClick = onBack)

            Text(
                text = "Split",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Siapa saja yang ikut?",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Tambahkan nama teman yang ikut patungan.",
            fontSize = 12.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Nama anggota",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = memberName,
            onValueChange = { memberName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Masukkan nama teman",
                    fontSize = 12.sp,
                    color = TextGray
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                val name = memberName.trim()

                if (
                    name.isNotEmpty() &&
                    members.none {
                        it.equals(name, ignoreCase = true)
                    }
                ) {
                    members.add(name)
                    memberName = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LightPink,
                contentColor = Maroon
            )
        ) {
            Text(
                text = "＋ Tambah Anggota",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Daftar anggota (${members.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(13.dp))

        members.forEachIndexed { index, member ->
            MemberRow(
                name = member,
                onRemove = {
                    if (index != 0) {
                        members.removeAt(index)
                    }
                }
            )

            Spacer(modifier = Modifier.height(9.dp))
        }

        Spacer(modifier = Modifier.height(45.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White
            ),
            enabled = members.isNotEmpty()
        ) {
            Text(
                text = "Pilih Menu Setiap Anggota",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
