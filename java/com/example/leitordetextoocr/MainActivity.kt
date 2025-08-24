package com.example.leitordetextoocr

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import java.util.*

class MainActivity : AppCompatActivity() {

    private var textToSpeech: TextToSpeech? = null
    private val splashTime: Long = 7000 // tempo do splash: 7 segundos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale("pt", "BR"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Idioma não suportado, apenas abre próxima activity
                    abrirSegundaActivity()
                } else {
                    // Fala a mensagem
                    textToSpeech?.speak(
                        "Bem vindo ao aplicativo de OCR, leitura de texto por fotos",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "ttsSplash"
                    )

                    // Garante abrir a segunda activity após o tempo do splash
                    Handler(Looper.getMainLooper()).postDelayed({
                        abrirSegundaActivity()
                    }, splashTime)
                }
            } else {
                // TTS falhou, abre segunda activity
                abrirSegundaActivity()
            }
        }
    }

    private fun abrirSegundaActivity() {
        val intent = Intent(this@MainActivity, SecondActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
