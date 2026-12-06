package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme

@Composable
fun EstadoStockBadge(
    stockTienda: Int,
    stockMinimo: Int,
    modifier: Modifier = Modifier
) {
    val isQuiebre = stockTienda == 0
    val isCritico = stockTienda in 1..stockMinimo

    Surface(
        modifier = modifier,
        color = when {
            isQuiebre -> Color(0xFFFEE2E2)
            isCritico -> Color(0xFFFFEDD5)
            else -> Color(0xFFDCFCE7)
        },
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = when {
                isQuiebre -> "Quiebre"
                isCritico -> "Stock Crítico"
                else -> "OK"
            },
            color = when {
                isQuiebre -> Color(0xFF991B1B)
                isCritico -> Color(0xFF9A3412)
                else -> Color(0xFF166534)
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EstadoStockBadgePreview() {
    BexAInventarioTheme {
        EstadoStockBadge(stockTienda = 3, stockMinimo = 5)
    }
}