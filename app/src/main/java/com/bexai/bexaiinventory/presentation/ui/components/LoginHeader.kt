package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import com.bexai.bexaiinventory.presentation.ui.theme.NaranjaIntenso
import com.bexai.bexaiinventory.presentation.ui.theme.fonditoSplash
import com.bexai.bexaiinventory.presentation.ui.theme.muchoTexto

@Composable
fun LoginHeader(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(fonditoSplash)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "BEXAI",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = muchoTexto
            )
            Text(
                text = "SISTEMA DE INVENTARIO",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NaranjaIntenso,
                letterSpacing = 2.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginHeaderPreview() {
    BexAInventarioTheme {
        LoginHeader()
    }
}