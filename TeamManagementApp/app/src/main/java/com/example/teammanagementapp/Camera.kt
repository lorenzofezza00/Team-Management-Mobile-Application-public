package com.example.teammanagementapp

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teammanagementapp.models.PersonModel


@Composable
fun CameraPreviewScreen(vm: ProfileViewModel = viewModel(factory = Factory(LocalContext.current))) {
    val me by vm.me.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val preview = Preview.Builder().build()
    val previewView = remember { PreviewView(context) }
    /*previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    previewView.scaleX = -1f
    preview.setSurfaceProvider(previewView.surfaceProvider)*/
    val cameraxSelector = CameraSelector.Builder().requireLensFacing(vm.lensFacing).build()
    val imageCapture = remember { ImageCapture.Builder().build() }

    /*LaunchedEffect(lensFacing) {
        val cameraProvider = context.getCameraProvider()
        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(lifecycleOwner, cameraxSelector, preview, imageCapture)
        preview.setSurfaceProvider(previewView.surfaceProvider)
    }*/

    LaunchedEffect(vm.lensFacing) {
        val cameraProvider = ProcessCameraProvider.getInstance(context)
        cameraProvider.addListener({
            cameraProvider.get().unbindAll()
            cameraProvider.get().bindToLifecycle(lifecycleOwner, cameraxSelector, preview, imageCapture)
            preview.setSurfaceProvider(previewView.surfaceProvider)
        }, ContextCompat.getMainExecutor(context))
    }

    BoxWithConstraints(contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxSize()
    ) {
        val isScreenWide = maxWidth > maxHeight
        AndroidView({ previewView }, modifier = Modifier.fillMaxSize())

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    0.dp, if (isScreenWide) {
                        16.dp
                    } else {
                        64.dp
                    }
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(imageVector = Icons.Default.FlipCameraAndroid,
                    contentDescription = "Flip Camera",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            vm.flipCamera()
                        },
                    tint = Color.White
            )
            Spacer(modifier = Modifier.width(64.dp))
            Box (modifier = Modifier.clickable {
                captureImage(vm, imageCapture, context, me)
                vm.edit()
            }) {
                CameraButton()
            }
            Spacer(modifier = Modifier.width(64.dp))
            Icon(imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(32.dp)
                    .clickable { vm.edit() },
                tint = Color.White
            )

        }
    }
}

@Composable
fun CameraButton() {
    Canvas(modifier = Modifier.size(48.dp)) {
        val radiusOuter = 24.dp.toPx()
        val radiusInner = 16.dp.toPx()
        val strokeWidth = 6.dp.toPx()

        drawCircle(
                color = Color.White,
                center = Offset(size.width / 2, size.height / 2),
                radius = radiusOuter,
                style = Stroke(width = strokeWidth)
        )

        drawCircle(
                color = Color.White,
                center = Offset(size.width / 2, size.height / 2),
                radius = radiusInner,
                style = Stroke(width = strokeWidth)
        )
    }
}

private fun captureImage(vm: ProfileViewModel, imageCapture: ImageCapture, context: Context, me:PersonModel) {
    val name = "ProfileImage.jpeg"
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TeamManagementApp")
        }
    }
    val metadata = ImageCapture.Metadata()
    metadata.isReversedHorizontal = vm.lensFacing == CameraSelector.LENS_FACING_FRONT
    val outputOptions = ImageCapture.OutputFileOptions
        .Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )
        .setMetadata(metadata)
        .build()
    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                // to display the image just taken
                vm.setImage(outputFileResults.savedUri, me)
                println("Successs")
            }

            override fun onError(exception: ImageCaptureException) {
                println("Failed $exception")
            }

        })

}