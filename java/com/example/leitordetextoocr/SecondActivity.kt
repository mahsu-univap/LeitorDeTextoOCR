package com.example.leitordetextoocr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import android.content.Intent
import android.provider.MediaStore
import java.util.*

class SecondActivity : AppCompatActivity() {

    private lateinit var capturedImage: ImageView
    private lateinit var btnCapturar: Button
    private lateinit var textoOCR: TextView
    private lateinit var textToSpeech: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        capturedImage = findViewById(R.id.capturedImage)
        btnCapturar = findViewById(R.id.btnCapturar)
        textoOCR = findViewById(R.id.textoOCR)

        // Inicializa TTS
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.language = Locale("pt", "BR")
                // fala instrução inicial
                textToSpeech.speak(
                    "Para tirar uma foto, clique no botão localizado na parte inferior da tela",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    null
                )
            } else {
                Toast.makeText(this, "Erro ao inicializar TextToSpeech", Toast.LENGTH_SHORT).show()
            }
        }

        // Verifica permissão da câmera
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        }

        // Activity Result API para abrir a câmera
        val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as? Bitmap
                if (imageBitmap != null) {
                    capturedImage.setImageBitmap(imageBitmap)
                    processarImagem(imageBitmap)
                } else {
                    Toast.makeText(this, "Erro ao capturar imagem", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Botão para abrir a câmera
        btnCapturar.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
            textToSpeech.speak("Aponte a câmera e clique novamente para capturar a foto", TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    private fun processarImagem(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val texto = visionText.text
                if (texto.isNotBlank()) {
                    textoOCR.text = texto
                    if (::textToSpeech.isInitialized) {
                        textToSpeech.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                } else {
                    textoOCR.text = "Nenhum texto detectado"
                    Toast.makeText(this, "Erro ao detectar texto", Toast.LENGTH_SHORT).show()
                    if (::textToSpeech.isInitialized) {
                        textToSpeech.speak("Nenhum texto detectado", TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                }
            }
            .addOnFailureListener {
                textoOCR.text = "Erro ao reconhecer texto"
                if (::textToSpeech.isInitialized) {
                    textToSpeech.speak("Erro ao reconhecer texto", TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
    }

    override fun onDestroy() {
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        super.onDestroy()
    }
}
