package com.example.dictionary.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(private val context: Context) :
    SQLiteOpenHelper(context, "dictionary.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE words (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                word TEXT NOT NULL,
                definition TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)

        // 🔥 QUAN TRỌNG NHẤT
        loadDataFromFile(db)
    }

    private fun loadDataFromFile(db: SQLiteDatabase) {
        try {
            val inputStream = context.assets.open("dictionary.txt")
            val reader = inputStream.bufferedReader()

            reader.use {
                it.forEachLine { line ->
                    val parts = line.split('|')

                    if (parts.size == 2) {
                        val word = parts[0].trim()
                        val definition = parts[1].trim()

                        db.execSQL(
                            "INSERT INTO words(word, definition) VALUES (?, ?)",
                            arrayOf(word, definition)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS words")
        onCreate(db)
    }

    fun getExactWord(word: String): String? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT definition FROM words WHERE LOWER(word) = LOWER(?)",
            arrayOf(word)
        )

        return if (cursor.moveToFirst()) {
            cursor.getString(0)
        } else null
    }

    fun getSuggestions(input: String): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT word FROM words WHERE word LIKE ?",
            arrayOf("%$input%")
        )

        while (cursor.moveToNext()) {
            list.add(cursor.getString(0))
        }

        return list
    }
}