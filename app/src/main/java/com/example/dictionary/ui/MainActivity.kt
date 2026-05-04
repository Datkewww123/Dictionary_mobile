package com.example.dictionary.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.dictionary.R
import com.example.dictionary.database.DatabaseHelper

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        val editText = findViewById<EditText>(R.id.editTextWord)
        val button = findViewById<Button>(R.id.buttonSearch)
        val result = findViewById<TextView>(R.id.textResult)

        button.setOnClickListener {

            val input = editText.text.toString().trim()

            if (input.isEmpty()) {
                result.text = "Please enter a word"
                return@setOnClickListener
            }

            val exact = db.getExactWord(input)

            if (exact != null) {
                result.text = "Definition:\n$exact"
            } else {
                val suggestions = db.getSuggestions(input)

                if (suggestions.isEmpty()) {
                    result.text = "No result found"
                } else {
                    result.text = "Suggestions:\n" +
                            suggestions.joinToString("\n")
                }
            }
        }
    }
}