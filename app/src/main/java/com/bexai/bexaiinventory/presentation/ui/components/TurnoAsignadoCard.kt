package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme

@Composable
fun TurnoAsignadoCard(
    turno: Turno,
    seleccionado: Boolean,
    modifier: Modifier = Modifier
) {
    val colorAcento = if (seleccionado) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier.alpha(if (seleccionado) 1f else 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = if (seleccionado) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        } else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),

    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                    Icon(
                        imageVector = if (turno == Turno.MANANA) Icons.Default.WbSunny
                        else Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = colorAcento,
                        modifier = Modifier.size(20.dp)
                    )


                if (seleccionado) {
                    EtiquetaChip("TU TURNO")
                } else {
                    Text(
                        text = "No asignado",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(text = turno.titulo, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                text = turno.horario,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colorAcento
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TurnoAsignadoCardPreview() {
    BexAInventarioTheme {
        TurnoAsignadoCard(
            turno = Turno.MANANA,
            seleccionado = true
        )
    }
}