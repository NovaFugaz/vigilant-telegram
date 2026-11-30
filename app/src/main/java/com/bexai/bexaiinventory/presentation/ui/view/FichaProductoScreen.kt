package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.presentation.ui.components.EstadoStockBadge
import com.bexai.bexaiinventory.presentation.ui.components.FichaDato
import com.bexai.bexaiinventory.presentation.ui.components.FichaSeccionCard
import com.bexai.bexaiinventory.presentation.ui.components.PrimaryButton
import com.bexai.bexaiinventory.presentation.viewmodel.FichaProductoViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FichaProductoScreen(
    onVolver: () -> Unit,
    viewModel: FichaProductoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val producto = uiState.producto

    when {
        uiState.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        producto == null -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No se encontró el producto.")
            Spacer(Modifier.height(12.dp))
            PrimaryButton(text = "Volver", onClick = onVolver)
        }

        else -> FichaContenido(producto = producto, onVolver = onVolver)
    }
}

@Composable
private fun FichaContenido(
    producto: Producto,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Volver
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Volver al catálogo", fontSize = 14.sp)
        }

        // Encabezado
        FichaSeccionCard(titulo = "Producto") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(producto.sku, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                EstadoStockBadge(producto.stockTienda, producto.stockMinimo)
            }
            Text(producto.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(producto.descripcion, fontSize = 13.sp, color = Color.Gray)
        }

        // Stock
        FichaSeccionCard(titulo = "Stock") {
            FichaDato("Disponible", "${producto.stockTienda} ${producto.unidadMedida.codigo}")
            FichaDato("Stock mínimo", "${producto.stockMinimo} ${producto.unidadMedida.codigo}")
            FichaDato("Unidad de medida", producto.unidadMedida.nombreUnidad)
        }

        // Ubicación (dónde está)
        FichaSeccionCard(titulo = "Ubicación") {
            FichaDato("Zona", producto.Ubicacion.zona)
            FichaDato("Pasillo", producto.Ubicacion.pasillo)
            FichaDato("Estante", producto.Ubicacion.estante)
            FichaDato("Nivel", producto.Ubicacion.nivel)
        }

        // Identificación
        FichaSeccionCard(titulo = "Identificación") {
            FichaDato("SKU", producto.sku)
            FichaDato("EAN-13", producto.ean13)
            FichaDato("Valor unitario", formatearPeso(producto.valor))
        }
    }
}

private fun formatearPeso(valor: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
        .apply { maximumFractionDigits = 0 }
        .format(valor)