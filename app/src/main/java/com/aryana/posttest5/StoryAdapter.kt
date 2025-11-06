package com.aryana.posttest5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView

class StoryAdapter(private val storyList: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    class StoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProfile: ShapeableImageView = itemView.findViewById(R.id.ivStoryProfile)
        val tvUsername: TextView = itemView.findViewById(R.id.tvStoryUsername)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_story, parent, false)
        return StoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        val currentStory = storyList[position]

        holder.tvUsername.text = currentStory.username
        // Menggunakan resource ID untuk gambar profil
        holder.ivProfile.setImageResource(currentStory.profileImageResId)
    }

    override fun getItemCount() = storyList.size
}