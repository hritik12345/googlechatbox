package com.example.googlechatbox

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userMessageText: TextView = view.findViewById(R.id.userMessageText)
        val aiMessageText: TextView = view.findViewById(R.id.aiMessageText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chatMessage = messages[position]
        if (chatMessage.isUser) {
            holder.userMessageText.visibility = View.VISIBLE
            holder.aiMessageText.visibility = View.GONE
            holder.userMessageText.text = chatMessage.message
        } else {
            holder.userMessageText.visibility = View.GONE
            holder.aiMessageText.visibility = View.VISIBLE
            holder.aiMessageText.text = chatMessage.message
        }
    }

    override fun getItemCount() = messages.size
}