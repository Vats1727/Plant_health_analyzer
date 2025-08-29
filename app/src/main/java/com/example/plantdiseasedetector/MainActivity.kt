package com.example.plantdiseasedetector

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var captureButton: Button
    private lateinit var resultText: TextView
    private lateinit var imageCapture: ImageCapture
    private lateinit var tflite: Interpreter
    private val executor = Executors.newSingleThreadExecutor()
    private val imgSize = 150
    private val NUM_CLASSES = 3


    private val classLabels = arrayOf("Healthy", "Powdery", "Rust")
    private val healthStatus = arrayOf("Healthy", "Diseased", "Diseased")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.previewView)
        captureButton = findViewById(R.id.captureButton)
        resultText = findViewById(R.id.resultText)

        tflite = Interpreter(loadModelFile("model.tflite"))

        if (allPermissionsGranted()) startCamera()
        else ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 101)

        captureButton.setOnClickListener {
            captureAndPredict()
        }
    }

    private fun allPermissionsGranted() = arrayOf(Manifest.permission.CAMERA).all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder().build()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) { e.printStackTrace() }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureAndPredict() {
        imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = image.toBitmap()
                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, imgSize, imgSize, true)
                val input = convertBitmapToByteBuffer(scaledBitmap)
                val output = Array(1) { FloatArray(NUM_CLASSES) }
                tflite.run(input, output)

                val maxIndex = output[0].indices.maxByOrNull { output[0][it] } ?: -1
                val predictedClass = classLabels.getOrNull(maxIndex) ?: "Unknown"
                val predictedHealth = healthStatus.getOrNull(maxIndex) ?: "Unknown"

                runOnUiThread {
                    resultText.text = "Prediction: $predictedClass\nHealth: $predictedHealth"
                    Toast.makeText(this@MainActivity,
                        "Prediction: $predictedClass, Health: $predictedHealth",
                        Toast.LENGTH_SHORT).show()
                }
                image.close()
            }
        })
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * imgSize * imgSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        val intValues = IntArray(imgSize * imgSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        for (pixel in intValues) {
            byteBuffer.putFloat(((pixel shr 16 and 0xFF) / 255.0f))
            byteBuffer.putFloat(((pixel shr 8 and 0xFF) / 255.0f))
            byteBuffer.putFloat(((pixel and 0xFF) / 255.0f))
        }
        return byteBuffer
    }

    private fun ImageProxy.toBitmap(): Bitmap {
        val buffer = planes[0].buffer
        buffer.rewind()
        val bytes = ByteArray(buffer.capacity())
        buffer.get(bytes)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun loadModelFile(filename: String): ByteBuffer {
        val fileDescriptor = assets.openFd(filename)
        val inputStream = fileDescriptor.createInputStream()
        val bytes = ByteArray(fileDescriptor.length.toInt())
        inputStream.read(bytes)
        val byteBuffer = ByteBuffer.allocateDirect(bytes.size)
        byteBuffer.order(ByteOrder.nativeOrder())
        byteBuffer.put(bytes)
        byteBuffer.rewind()
        return byteBuffer
    }
}
