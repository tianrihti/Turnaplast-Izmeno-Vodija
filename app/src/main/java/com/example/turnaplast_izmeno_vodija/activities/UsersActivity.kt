package com.example.turnaplast_izmeno_vodija.activities

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.turnaplast_izmeno_vodija.R
import com.example.turnaplast_izmeno_vodija.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Intent

class UsersActivity : AppCompatActivity() {
    private lateinit var userListLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.users)

        val userListLayout = findViewById<LinearLayout>(R.id.userListLayout)
        val userDao = AppDatabase.getDatabase(this).userDao()

        lifecycleScope.launch {
            val users = withContext(Dispatchers.IO) {
                userDao.getAllUsers()
            }

            users.forEach { user ->
                val userText = Button(this@UsersActivity).apply {
                    text = user.username
                }

                userText.setOnClickListener {
                    lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            userDao.deleteUserById(user.id)
                        }

                        recreate()
                    }
                }

                userListLayout.addView(userText)
            }
        }

        val nazajButton: Button = findViewById(R.id.nazaj)
        nazajButton.setOnClickListener {
            val intent = Intent(this@UsersActivity, AdminActivity::class.java)
            startActivity(intent)
        }
    }
}
