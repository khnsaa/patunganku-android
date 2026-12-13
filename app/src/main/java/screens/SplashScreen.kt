package com.patunganku.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.R
import com.patunganku.app.utils.Maroon
import com.patunganku.app.utils.TextGray

@Composable
fun SplashScreen(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F2F6))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.patunganku_logo),
            contentDescription = "Logo PatunganKu",
            modifier = Modifier.size(130.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PatunganKu",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Maroon
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Split bills, stay friends.",
            fontSize = 13.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(70.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "NEXT",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "© PatunganKu",
            fontSize = 10.sp,
            color = TextGray
        )
    }
}
