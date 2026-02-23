package com.example.proyecto_spellwalker

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val manejador = Handler(Looper.getMainLooper())
        val accionDeSalto = Runnable {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
            finish()
        }
        
        manejador.postDelayed(accionDeSalto, 2000)
    }
}
