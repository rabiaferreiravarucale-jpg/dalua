package com.dalua

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val botao = Button(this)
        botao.text = "V  Da Lua"
        botao.textSize = 24f
        botao.setTextColor(Color.BLACK)
        botao.setBackgroundColor(Color.parseColor("#FFD700"))
        botao.setOnClickListener {
            val link = Uri.parse("https://www.facebook.com/SUA_PAGINA")
            startActivity(Intent(Intent.ACTION_VIEW, link))
        }

        val layout = LinearLayout(this)
        layout.gravity = Gravity.CENTER
        layout.addView(botao)
        setContentView(layout)
    }
}
