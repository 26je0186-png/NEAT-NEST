package com.example.neatnestviews

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_profile) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ProfileFragment())
                    .commit()
            } else {
                supportFragmentManager.findFragmentById(R.id.fragmentContainer)?.let {
                    supportFragmentManager.beginTransaction().remove(it).commit()
                }
            }
            true
        }
    }
}