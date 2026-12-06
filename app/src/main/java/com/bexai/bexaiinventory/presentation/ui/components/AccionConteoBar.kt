package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme

@Composable
fun AccionesConteoBar(
    textoConfirmar: String,
    onConfirmar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    confirmarHabilitado: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrimaryButton(
            text = textoConfirmar,
            onClick = onConfirmar,
            enabled = confirmarHabilitado,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al inicio")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AccionesConteoBarPreview() {
    BexAInventarioTheme {
        AccionesConteoBar(
            textoConfirmar = "Confirmar Conteo (15 productos)",
            onConfirmar = {},
            onVolver = {}
        )
    }
}