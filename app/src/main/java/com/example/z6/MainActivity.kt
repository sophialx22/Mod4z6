package com.example.z6
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var etSeconds: EditText
    private lateinit var btnStart: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        etSeconds = findViewById(R.id.etSeconds)
        btnStart = findViewById(R.id.btnStart)
        btnStart.setOnClickListener {
            startTimer()
        }
    }
    private fun startTimer() {
        val inputText = etSeconds.text.toString()

        if (inputText.isEmpty()) {
            Toast.makeText(this, "Введите количество секунд", Toast.LENGTH_SHORT).show()
            return
        }
        val seconds = inputText.toIntOrNull()
        val intent = Intent(this, OneTimeTimerService::class.java)
        intent.putExtra("seconds", seconds)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "Таймер запущен на $seconds секунд", Toast.LENGTH_LONG).show()
        etSeconds.text.clear()
    }
}