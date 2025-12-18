package com.surya.parfum

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.google.firebase.auth.FirebaseAuth
import com.surya.parfum.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // ===== CEK ADMIN =====
        val currentUser = auth.currentUser
        if (
            currentUser != null &&
            currentUser.email.equals("admin@suryaparfum.com", ignoreCase = true)
        ) {
            goToAdminDashboard()
            return
        }

        // ===== LOAD FRAGMENT PRODUK =====
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProductListFragment())
                .commit()
        }

        // ===== MENU TOOLBAR =====
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {

                R.id.action_cart -> {
                    if (auth.currentUser != null) {
                        startActivity(Intent(this, CartActivity::class.java))
                    } else {
                        Toast.makeText(
                            this,
                            "Silakan login untuk melihat keranjang",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                    true
                }

                R.id.action_profile -> {
                    if (auth.currentUser != null) {
                        showPopupMenu()
                    } else {
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
                    true
                }

                // ===== MENU KOMPLAIN (INI YANG KAMU MAU) =====
                R.id.action_complain -> {
                    startActivity(
                        Intent(this, PengajuanKomplainActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }
    }

    // ===== POPUP PROFILE =====
    private fun showPopupMenu() {
        val anchorView = findViewById<View>(R.id.action_profile)

        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.profile_popup_menu, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {

                R.id.action_popup_history -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                    true
                }

                R.id.action_popup_logout -> {
                    auth.signOut()
                    Toast.makeText(this, "Anda telah logout", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }

                else -> false
            }
        }

        popup.show()
    }

    // ===== REDIRECT ADMIN =====
    private fun goToAdminDashboard() {
        val intent = Intent(this, AdminHomeActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
