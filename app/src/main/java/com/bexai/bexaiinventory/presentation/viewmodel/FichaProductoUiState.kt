package com.bexai.bexaiinventory.presentation.viewmodel

import com.bexai.bexaiinventory.domain.model.Producto

data class FichaProductoUiState(
    val producto: Producto? = null,
    val cargando: Boolean = true
)