package com.bexai.bexaiinventory.presentation.ui.components

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraXPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.core.ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun CameraPreview(
    flashActivo: Boolean = false,
    onFlashDisponible: (Boolean) -> Unit = {},
    onCodigoEscaneado: (String) -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    // Guardamos la cámara una vez vinculada para poder controlar el flash
    var camera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(camera, flashActivo) {
        camera?.let {
            if (it.cameraInfo.hasFlashUnit()) {
                it.cameraControl.enableTorch(flashActivo)
            }
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                // 1. Configurar la previsualización del video
                val preview = CameraXPreview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                // 2. Configuración agresiva de ML Kit para todos los formatos (QR, EAN-13, DataMatrix)
                val options = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                    .build()
                val barcodeScanner = BarcodeScanning.getClient(options)

                // 3. Estrategia de análisis rápido
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build().also { analysis ->
                        analysis.setAnalyzer(
                            ContextCompat.getMainExecutor(ctx),
                            MlKitAnalyzer(
                                listOf(barcodeScanner),
                                COORDINATE_SYSTEM_ORIGINAL,
                                ContextCompat.getMainExecutor(ctx)
                            ) { result ->
                                val barcodeResults = result.getValue(barcodeScanner)
                                val primerCodigo = barcodeResults?.firstOrNull()?.rawValue

                                if (!primerCodigo.isNullOrEmpty()) {
                                    onCodigoEscaneado(primerCodigo)
                                }
                            }
                        )
                    }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    // 4. Vincular Preview + ImageAnalysis a la cámara y guardar la referencia
                    val boundCamera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    camera = boundCamera
                    onFlashDisponible(boundCamera.cameraInfo.hasFlashUnit())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}

@Preview(showBackground = true)
@Composable
fun CameraPreviewPlaceholderPreview() {
    BexAInventarioTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text("Vista previa de cámara (Simulación)", color = Color.White)
        }
    }
}