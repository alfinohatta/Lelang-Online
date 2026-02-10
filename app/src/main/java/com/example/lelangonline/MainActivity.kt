package com.example.lelangonline

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.lelangonline.ui.activity.AdminDashboardActivity
import com.example.lelangonline.ui.activity.AuctionListActivity
import com.example.lelangonline.ui.activity.LoginActivity
import com.example.lelangonline.util.SessionManager

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
        } else {
            val role = sessionManager.getUserRole()
            val intent = if (role == SessionManager.ROLE_ADMIN || role == SessionManager.ROLE_PETUGAS) {
                Intent(this, AdminDashboardActivity::class.java)
            } else {
                Intent(this, AuctionListActivity::class.java)
            }
            startActivity(intent)
        }
        finish()
    }
}
