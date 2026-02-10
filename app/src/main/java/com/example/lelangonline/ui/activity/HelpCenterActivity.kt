package com.example.lelangonline.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.lelangonline.databinding.ActivityHelpCenterBinding

class HelpCenterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpCenterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpCenterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarHelp)
        binding.toolbarHelp.setNavigationOnClickListener { finish() }

        binding.btnChatSupport.setOnClickListener {
            // Placeholder for chat support
        }

        binding.btnWhatsappSupport.setOnClickListener {
            val url = "https://api.whatsapp.com/send?phone=628123456789"
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        }
    }
}
