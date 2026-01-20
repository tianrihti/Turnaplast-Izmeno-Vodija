package com.example.turnaplast_izmeno_vodija.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.turnaplast_izmeno_vodija.MyApplication
import com.example.turnaplast_izmeno_vodija.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.example.turnaplast_izmeno_vodija.data.AppDatabase
import com.example.turnaplast_izmeno_vodija.entities.UserEntity
import kotlinx.coroutines.launch
import com.example.turnaplast_izmeno_vodija.SecurityUtils

class SignUpActivity : AppCompatActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.sign_up)

        database = (application as MyApplication).database

        val usernameTextInputLayout: TextInputLayout = findViewById(R.id.usernameTextInputSingUp)
        val passwordTextInputLayout: TextInputLayout = findViewById(R.id.passwordTextInputSignUp)
        val confirmPasswordTextInputLayout: TextInputLayout =  findViewById(R.id.passwordTextInputSignUp2)

        val usernameEditText: TextInputEditText = (usernameTextInputLayout.editText as TextInputEditText?)!!
        val passwordEditText: TextInputEditText = (passwordTextInputLayout.editText as TextInputEditText?)!!
        val confirmPasswordEditText: TextInputEditText = (confirmPasswordTextInputLayout.editText as TextInputEditText?)!!

        val signUpButton: Button = findViewById(R.id.registracija_v_login)

        signUpButton.setOnClickListener{
            val username = usernameEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if(username.isNotEmpty() && password.isNotEmpty() && confirmPassword.isNotEmpty() && password == confirmPassword){
                lifecycleScope.launch {
                    val userDao = database.userDao()

                    val user2: UserEntity? = userDao.getUserUsername(username)

                    if(user2 == null){
                        val salt = SecurityUtils.generateSalt()
                        val hashedPassword = SecurityUtils.hashPassword(password,salt)

                        val user = UserEntity(username = username, password = hashedPassword, salt = salt)

                        userDao.insert(user)

                        showToast("Usepesno ste se registrirali")

                        val intent = Intent(this@SignUpActivity, LoginActivity::class.java)
                        startActivity(intent)
                    }
                    else{
                        showToast("Usernmae ze obstaja")
                    }
                }
            }
            else{
                when {
                    username.isEmpty() -> showToast("Username je prazen")
                    password.isEmpty() -> showToast("Password je prazen")
                    confirmPassword.isEmpty() -> showToast("Confirm password je prazen")
                    password != confirmPassword -> showToast("Passwords se ne ujemata")
                }
            }
        }

    }
    private fun showToast(message: String) {
        Toast.makeText(this@SignUpActivity, message, Toast.LENGTH_SHORT).show()
    }
}