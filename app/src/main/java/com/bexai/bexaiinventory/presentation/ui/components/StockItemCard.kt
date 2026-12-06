package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.domain.model.Ubicacion
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme

@Composable
fun StockItemCard(
    producto: Producto,
    onItemClick: () -> Unit = {}
) {
    // Solo lo necesitamos para decidir el texto del botón.
    val isQuiebre = producto.stockTienda == 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onItemClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = producto.sku,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                // Badge reutilizable (antes era un Surface escrito acá mismo)
                EstadoStockBadge(
                    stockTienda = producto.stockTienda,
                    stockMinimo = producto.stockMinimo
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = producto.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = producto.descripcion, fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                Modifier,
                DividerDefaults.Thickness,
                color = Color.LightGray.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Ubicación Rack", fontSize = 10.sp, color = Color.Gray)
                    Text("Pasillo ${producto.Ubicacion.pasillo}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Column {
                    Text("Disponibilidad", fontSize = 10.sp, color = Color.Gray)
                    Text("${producto.stockTienda} / Mín. ${producto.stockMinimo} ${producto.unidadMedida.codigo}.", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                PrimaryButton(
                    text = if (isQuiebre) "Reposición" else "Ver Ficha",
                    onClick = onItemClick,
                    compact = true
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StockItemCardPreview() {
    val sampleProducto = Producto(
        sku = "SKU-001",
        ean13 = "7791234567890",
        nombre = "Harina Granel 1kg",
        descripcion = "Harina de trigo premium 1kg",
        stockTienda = 20,
        stockMinimo = 5,
        unidadMedida = UnidadMedida.Unidades,
        valor = 1200L,
        Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
    )
    BexAInventarioTheme {
        StockItemCard(
            producto = sampleProducto,
            onItemClick = {}
        )
    }
}