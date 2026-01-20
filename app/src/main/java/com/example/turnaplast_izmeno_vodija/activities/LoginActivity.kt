package com.example.turnaplast_izmeno_vodija.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.Toast
import com.example.turnaplast_izmeno_vodija.R
import androidx.lifecycle.lifecycleScope
import com.example.turnaplast_izmeno_vodija.data.AppDatabase
import com.example.turnaplast_izmeno_vodija.entities.UserEntity
import kotlinx.coroutines.launch
import com.example.turnaplast_izmeno_vodija.MyApplication
import com.example.turnaplast_izmeno_vodija.SecurityUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.example.turnaplast_izmeno_vodija.SharedPreferencesUtil

class LoginActivity : AppCompatActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.login)

        database = (application as MyApplication).database

        val usernameTextInputLayout: TextInputLayout = findViewById(R.id.usernameTextInput)
        val passwordTextInputLayout: TextInputLayout = findViewById(R.id.passwordTextInput)

        val usernameEditText: TextInputEditText = (usernameTextInputLayout.editText as TextInputEditText?)!!
        val passwordEditText: TextInputEditText = (passwordTextInputLayout.editText as TextInputEditText?)!!

        val signUpButton: Button = findViewById(R.id.registracija)
        val logInButton: Button = findViewById(R.id.prijava)

        logInButton.setOnClickListener{
            val username = usernameEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (username.isNotEmpty() && password.isNotEmpty()){
                lifecycleScope.launch {
                    val userDao = database.userDao()
                    val user: UserEntity? = userDao.getUserUsername(username)

                    if (user != null){
                        val isPasswordValid = SecurityUtils.verifyPassword(password,user.password,user.salt)
                        if (isPasswordValid) {
                            SharedPreferencesUtil.saveCurrentUser(this@LoginActivity, username)

                            if (username == "admin"){
                                val intent = Intent(this@LoginActivity, AdminActivity::class.java)
                                startActivity(intent)
                            }
                            else {
                                showToast("Usepesno ste se prijavili")
                                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                                startActivity(intent)
                            }
                        }
                        else{
                            showToast("Geslo ali username se ne ujemata!")
                        }
                    }
                    else{
                        showToast("Geslo ali username se ne ujemata!")
                    }
                }
            }
            else{
                when{
                    username.isEmpty() -> showToast("Username je prazen")
                    password.isEmpty() -> showToast("Password je prazen")
                }
            }
        }

        signUpButton.setOnClickListener{
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

    }
    private fun showToast(message: String) {
        Toast.makeText(this@LoginActivity, message, Toast.LENGTH_SHORT).show()
    }
}