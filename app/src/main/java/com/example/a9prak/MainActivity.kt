package com.example.a9prak

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.w3c.dom.Text

class MainActivity : AppCompatActivity() {

    private val CYRILLIC_ALPHABET_SIZE = 32
    private var isEncryptMode = true

    private lateinit var processButton: Button
    private lateinit var input: EditText
    private lateinit var keyInput: EditText
    private lateinit var output: TextView

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            R.id.menu_encrypt -> {
                isEncryptMode = true
                processButton.text = "Выполнить (Шифрование)"

                input.text.clear()
                keyInput.text.clear()
                output.text = ""

                Toast.makeText(this, "Режим: Шифрование", Toast.LENGTH_SHORT).show()
                return true
            }

            R.id.menu_decrypt ->{
                isEncryptMode = false
                processButton.text = "Выполнить (Дешифрование)"

                Toast.makeText(this, "Режим: Дешифрование", Toast.LENGTH_SHORT).show()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    private fun encryptDecrypt(text: String, key: Int): String{
        val result = StringBuilder()
        val N = CYRILLIC_ALPHABET_SIZE
        val safeKey = (key % N + N) % N
        for (char in text){
            when {
                char.isLowerCase() && char.code >= 'а'.code && char.code <= 'я'.code ->{
                    val baseCode = 'а'.code
                    val initialPosition = char.code - baseCode
                    val shiftedPosition = (initialPosition + safeKey) % N
                    result.append((baseCode + shiftedPosition).toChar())
                }
                char.isUpperCase() && char.code >= 'А'.code && char.code <= 'Я'.code ->{
                    val baseCode = 'А'.code
                    val initialPosition = char.code - baseCode
                    val shiftedPosition = (initialPosition + safeKey) % N
                    result.append((baseCode + shiftedPosition).toChar())
                }
                else ->{
                    result.append(char)
                }
            }
        }
        return result.toString()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        processButton = findViewById(R.id.button_process)
        input = findViewById(R.id.editText_input)
        keyInput = findViewById(R.id.editText_key)
        output = findViewById(R.id.textView_output)

        processButton.setOnClickListener {
            val key = keyInput.text.toString().toIntOrNull()
            val textToProcess = input.text.toString()

            if (key == null) {
                Toast.makeText(this, "Ошибка: Введите ключ(целое число)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val resultText: String
            val operationName: String

            if(isEncryptMode){
                resultText = encryptDecrypt(textToProcess, key)
                operationName = "Шифрование"
            } else{
                resultText = encryptDecrypt(textToProcess, -key)
                operationName = "Дешифрование"
            }

            output.text = resultText
            Toast.makeText(this, "$operationName Завершено успешно!", Toast.LENGTH_SHORT).show()
        }
    }
}