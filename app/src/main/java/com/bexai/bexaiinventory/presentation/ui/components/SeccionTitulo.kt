package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme

@Composable
fun SeccionTitulo(texto: String){
    Text(texto, fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.inverseSurface)
}

@Preview(showBackground = true)
@Composable
fun SeccionTituloPreview() {
    BexAInventarioTheme {
        SeccionTitulo(texto = "Resumen de Inventario")
    }
}