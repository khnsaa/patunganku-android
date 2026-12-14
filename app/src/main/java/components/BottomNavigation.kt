package com.patunganku.app.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.utils.Maroon
import com.patunganku.app.utils.TextGray

@Composable
fun BottomNavigation(
    selectedTab: String = "Home",
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onCreateClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(62.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem(
                icon = "⌂",
                title = "Home",
                selected = selectedTab == "Home",
                onClick = onHomeClick
            )
            NavigationItem(
                icon = "◷",
                title = "Riwayat",
                selected = selectedTab == "Riwayat",
                onClick = onHistoryClick
            )
            NavigationItem(
                icon = "+",
                title = "Buat",
                selected = selectedTab == "Buat",
                onClick = onCreateClick
            )
            NavigationItem(
                icon = "♙",
                title = "Profil",
                selected = selectedTab == "Profil",
                onClick = onProfileClick
            )
        }
    }
}

@Composable
fun NavigationItem(
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    val color = if (selected) Maroon else TextGray

    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = title,
            fontSize = 9.sp,
            color = color,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}