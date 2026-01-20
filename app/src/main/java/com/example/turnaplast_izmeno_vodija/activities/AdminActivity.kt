package com.example.turnaplast_izmeno_vodija.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.turnaplast_izmeno_vodija.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray
import android.widget.ArrayAdapter


class AdminActivity : AppCompatActivity() {
    private lateinit var spinnerStroja: Spinner
    private lateinit var spinnerPodpis: Spinner
    private lateinit var editTextNewItemStroja: EditText
    private lateinit var editTextNewItemPodpis: EditText
    private lateinit var spinnerVzrok: Spinner
    private lateinit var editTextNewItemVzrok: EditText
    private var focusedEditText: EditText? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.admin)

        editTextNewItemStroja = findViewById(R.id.edit_text_stroj)
        spinnerStroja = findViewById(R.id.spinner_stroja)

        editTextNewItemPodpis = findViewById(R.id.edit_text_podpis)
        spinnerPodpis = findViewById(R.id.spinner_podpis)

        editTextNewItemVzrok = findViewById(R.id.edit_text_vzrok)
        spinnerVzrok = findViewById(R.id.spinner_vzrok)

        editTextNewItemStroja .setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) focusedEditText = editTextNewItemStroja
        }

        editTextNewItemPodpis.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) focusedEditText = editTextNewItemPodpis
        }

        editTextNewItemVzrok.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) focusedEditText = editTextNewItemVzrok
        }

        updateSpinner("spinnerStrojaItems", spinnerStroja)
        updateSpinner("spinnerPodpisItems", spinnerPodpis)
        updateSpinner("spinnerVzrokItems", spinnerVzrok)

        val bottomNavigationAdminView = findViewById<BottomNavigationView>(R.id.bottom_navigation_admin)

        bottomNavigationAdminView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.action_users -> {
                    val intent = Intent(this@AdminActivity, UsersActivity::class.java)
                    startActivity(intent)
                    true
                }

                R.id.action_delete -> {
                    val itemToDelete = focusedEditText?.text.toString()
                    if (itemToDelete.isNotBlank()) {
                        when (focusedEditText) {
                            editTextNewItemStroja -> deleteItemFromSpinner(itemToDelete, "spinnerStrojaItems", spinnerStroja)
                            editTextNewItemPodpis -> deleteItemFromSpinner(itemToDelete,"spinnerPodpisItems", spinnerPodpis)
                            editTextNewItemVzrok -> deleteItemFromSpinner(itemToDelete,"spinnerVzrokItems", spinnerVzrok)
                        }
                        focusedEditText?.text?.clear()
                        Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Please enter an item to delete", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                R.id.action_add -> {
                    val newItem = focusedEditText?.text.toString()
                    if (newItem.isNotBlank()) {
                        when (focusedEditText) {
                            editTextNewItemStroja -> addItemToSpinner(newItem, "spinnerStrojaItems", spinnerStroja)
                            editTextNewItemPodpis -> addItemToSpinner(newItem,"spinnerPodpisItems", spinnerPodpis)
                            editTextNewItemVzrok -> addItemToSpinner(newItem,"spinnerVzrokItems", spinnerVzrok)
                        }
                        focusedEditText?.text?.clear()
                        Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Please enter an item", Toast.LENGTH_SHORT).show()
                    }
                    true
                }

                R.id.action_log_out -> {
                    val intent = Intent(this@AdminActivity, LoginActivity::class.java)
                    startActivity(intent)
                    true
                }

                else -> false
            }
        }
    }

    private fun updateSpinner(spinnerKey: String, spinner: Spinner) {
        val items = getSpinnerItems(this, spinnerKey)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun modifySpinnerItems(action: String, item: String, spinnerKey: String) {
        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val jsonArrayString = sharedPreferences.getString(spinnerKey, "[]")
        val jsonArray = JSONArray(jsonArrayString)

        val itemsList = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            itemsList.add(jsonArray.getString(i))
        }

        when (action) {
            "add" -> {
                if (itemsList.contains(item)) {
                    Toast.makeText(this, "Item already exists", Toast.LENGTH_SHORT).show()
                    return
                }

                itemsList.add(item)
                itemsList.sortBy { it.toIntOrNull() ?: Int.MAX_VALUE }
            }

            "delete" -> {
                if (!itemsList.contains(item)) {
                    Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
                    return
                }

                itemsList.remove(item)
            }
        }

        val updatedJsonArray = JSONArray(itemsList)
        editor.putString(spinnerKey, updatedJsonArray.toString())
        editor.apply()

        Toast.makeText(this, "Item $action", Toast.LENGTH_SHORT).show()
    }

    private fun addItemToSpinner(item: String, spinnerKey: String, spinner: Spinner) {
        modifySpinnerItems("add", item, spinnerKey)
        updateSpinner(spinnerKey, spinner)
    }

    private fun deleteItemFromSpinner(item: String, spinnerKey: String, spinner: Spinner) {
        modifySpinnerItems("delete", item, spinnerKey)
        updateSpinner(spinnerKey, spinner)
    }

    private fun getSpinnerItems(context: Context, key: String): Array<String> {
        val sharedPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val jsonArrayString = sharedPreferences.getString(key, "[]")
        val jsonArray = JSONArray(jsonArrayString)
        val items = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            items.add(jsonArray.getString(i))
        }
        return items.sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }.toTypedArray()
    }
}