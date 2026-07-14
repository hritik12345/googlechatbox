package com.example.googlechatbox

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var mainLayout: ConstraintLayout
    private lateinit var inputLayout: View
    private lateinit var welcomeText: View
    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var queryEditText: EditText
    private lateinit var sendButton: Button
    private lateinit var progressBar: ProgressBar
    
    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var isFirstQuery = true

    // TODO: Securely manage your API Key. Do not hardcode it in production.
    private val apiKey = "AIzaSyDSK_LcQEdmMCSQ94y6r7CMD0R20JyfkgY"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        setupViews()
        setupRecyclerView()
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sendButton.setOnClickListener {
            val query = queryEditText.text.toString().trim()
            if (validateInput(query)) {
                sendMessage(query)
            }
        }
    }

    private fun setupViews() {
        mainLayout = findViewById(R.id.main)
        inputLayout = findViewById(R.id.inputLayout)
        welcomeText = findViewById(R.id.welcomeText)
        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        queryEditText = findViewById(R.id.queryEditText)
        sendButton = findViewById(R.id.sendButton)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(messages)
        chatRecyclerView.adapter = adapter
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun validateInput(query: String): Boolean {
        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a question", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun sendMessage(query: String) {
        if (isFirstQuery) {
            moveInputToBottom()
            isFirstQuery = false
        }

        // Add user message to UI
        messages.add(ChatMessage(query, true))
        adapter.notifyItemInserted(messages.size - 1)
        chatRecyclerView.scrollToPosition(messages.size - 1)
        queryEditText.text.clear()

        progressBar.visibility = View.VISIBLE
        sendButton.isEnabled = false

        val model = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey.trim()
        )

        lifecycleScope.launch {
            try {
                val response = model.generateContent(query)
                val aiResponse = response.text ?: "No response from AI"
                
                messages.add(ChatMessage(aiResponse, false))
                adapter.notifyItemInserted(messages.size - 1)
                chatRecyclerView.scrollToPosition(messages.size - 1)
            } catch (e: Exception) {
                Log.e("ChatBot", "Error: ${e.message}")
                Toast.makeText(this@MainActivity, "AI Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
                sendButton.isEnabled = true
            }
        }
    }

    private fun moveInputToBottom() {
        val constraintSet = ConstraintSet()
        constraintSet.clone(mainLayout)
        
        // Remove the top constraint to parent that centers it
        constraintSet.clear(R.id.inputLayout, ConstraintSet.TOP)
        
        // Ensure bottom constraint to parent is still there
        constraintSet.connect(R.id.inputLayout, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
        
        // Hide welcome text
        welcomeText.visibility = View.GONE
        
        // Apply with animation
        androidx.transition.TransitionManager.beginDelayedTransition(mainLayout)
        constraintSet.applyTo(mainLayout)
        
        // Show chat history
        chatRecyclerView.visibility = View.VISIBLE
    }
}