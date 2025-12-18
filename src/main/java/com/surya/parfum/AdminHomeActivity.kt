package com.surya.parfum

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.surya.parfum.databinding.ActivityAdminHomeBinding

class AdminHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminHomeBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBar)

        auth = FirebaseAuth.getInstance()

        if (savedInstanceState == null) {
            loadFragment(AdminDashboardFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_admin_dashboard -> {
                    loadFragment(AdminDashboardFragment())
                    true
                }
                R.id.nav_admin_orders -> {
                    loadFragment(AdminOrdersParentFragment())
                    true
                }
                else -> false
            }
        }
    }

    // ===== MENU TOOLBAR =====
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)

        // Sembunyikan keranjang di admin
        menu?.findItem(R.id.action_cart)?.isVisible = false

        return true
    }

    // ===== HANDLE KLIK MENU =====
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            // ⭐ TAMBAHAN INI (INTI MASALAH KAMU)
            R.id.action_complain -> {
                startActivity(
                    Intent(this, AdminKomplainActivity::class.java)
                )
                true
            }

            R.id.action_profile -> {
                showPopupMenu()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.admin_fragment_container, fragment)
            .commit()
    }

    private fun showPopupMenu() {
        val anchorView = findViewById<View>(R.id.action_profile)
        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.profile_popup_menu, popup.menu)

        popup.menu.findItem(R.id.action_popup_history)?.isVisible = false

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_popup_logout -> {
                    auth.signOut()
                    Toast.makeText(this, "Admin telah logout", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}
