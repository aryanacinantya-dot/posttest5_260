package com.aryana.posttest5


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


// Interface untuk komunikasi kembali ke MainActivity saat post dihapus
// Di PostAdapter.kt


// Interface harus mendefinisikan fungsi yang akan di-override
interface PostDeleteListener {
    // Pastikan nama fungsinya adalah onDeletePost
    fun onDeletePost(post: MainActivity.Post)
}


// ... (Sisa PostAdapter.kt)




class PostAdapter(
    private val postList: List<MainActivity.Post>,
    private val listener: PostDeleteListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {


    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUsername: TextView = itemView.findViewById(R.id.tvPostUsername)
        val tvCaption: TextView = itemView.findViewById(R.id.tvPostCaption)
        val ivPostImage: ImageView = itemView.findViewById(R.id.ivPostImage)
        val ivProfile: ImageView = itemView.findViewById(R.id.ivPostProfile)
        val ivPostMenu: ImageView = itemView.findViewById(R.id.ivPostMenu) // Ikon Titik Tiga
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }


    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val currentPost = postList[position]


        holder.tvUsername.text = currentPost.username
        holder.tvCaption.text = currentPost.caption


        // --- Perbaikan di sini ---
        // Postingan selalu menggunakan URI, baik dari Drawable (dummy) atau Galeri (baru)
        currentPost.imageUri?.let { uri ->
            // Menggunakan URI untuk gambar postingan
            holder.ivPostImage.setImageURI(uri)
        }
        // Tidak perlu lagi blok 'else' dengan placeholder lama karena logika di MainActivity
        // sudah memastikan semua post (dummy atau baru) memiliki URI.


        // Asumsi: Semua Postingan menggunakan gambar profil yang sama untuk kesederhanaan Feed,
        // atau Anda bisa membuat logic untuk profil feed berbeda.
        // Jika Anda ingin semua profil di Feed sama, gunakan salah satu gambar profil Stories:
        holder.ivProfile.setImageResource(R.drawable.profil) // <--- Ganti dengan salah satu drawable profil Anda
        // --------------------------


        // Logika Klik Menu (Titik 3)
        holder.ivPostMenu.setOnClickListener {
            showPopupMenu(holder.ivPostMenu, currentPost)
        }
    }


    private fun showPopupMenu(view: View, post: MainActivity.Post) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.post_menu, popup.menu)


        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_delete -> {
                    listener.onDeletePost(post)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }


    override fun getItemCount() = postList.size
}
