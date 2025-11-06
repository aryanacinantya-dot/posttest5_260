package com.aryana.posttest5

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

// Interface untuk komunikasi kembali ke MainActivity saat post dihapus

class MainActivity : AppCompatActivity(), PostDeleteListener {

    // ... (Deklarasi variabel tetap sama)
    private lateinit var postsRecyclerView: RecyclerView
    private lateinit var storiesRecyclerView: RecyclerView
    private lateinit var fabAddPost: FloatingActionButton
    private lateinit var postAdapter: PostAdapter

    // Data Model Post dan List
    data class Post(
        val id: Long,
        val username: String,
        val caption: String,
        val imageUri: Uri?)
    private val postList = mutableListOf<Post>()
    private var postIdCounter: Long = 1L
    private fun getUriFromDrawable(resourceId: Int): Uri {
        return Uri.parse("android.resource://" + packageName + "/" + resourceId)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        postsRecyclerView = findViewById(R.id.postsRecyclerView)
        storiesRecyclerView = findViewById(R.id.storiesRecyclerView)
        fabAddPost = findViewById(R.id.fabAddPost)

        loadDummyData()
        setupStoriesRecyclerView()
        setupPostsRecyclerView()

        fabAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }


    private fun loadDummyData() {
        // Asumsi R.drawable.post_image_1, 2, 3 sudah ada di drawable
        postList.add(
            Post(postIdCounter++, "intan_dwi", "Liburan ke pantai 🌊",
                getUriFromDrawable(R.drawable.post1))
        )
        postList.add(
            Post(postIdCounter++, "minda_04", "Hari yang menyenangkan! ☀️",
                getUriFromDrawable(R.drawable.post2))
        )
        postList.add(
            Post(postIdCounter++, "rubi_community", "Edukasi anak SD 💚",
                getUriFromDrawable(R.drawable.post3))
        )
    }

    private fun getDummyStoryUsers(): List<Story> {
        // Asumsi R.drawable.profile_user_anda, 1, 2, ... sudah ada di drawable
        return listOf(
            Story("Anda", R.drawable.profil),
            Story("user_satu", R.drawable.profil1),
            Story("user_dua", R.drawable.profil2),
            Story("user_tiga", R.drawable.profil3),
            Story("user_empat", R.drawable.profil4),
            Story("user_lima", R.drawable.profil5),
            Story("user_enam", R.drawable.profil6)
        )
    }

    private fun setupStoriesRecyclerView() {
        val storyList = getDummyStoryUsers()
        storiesRecyclerView.adapter = StoryAdapter(storyList)
        storiesRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun setupPostsRecyclerView() {
        postAdapter = PostAdapter(postList, this)
        postsRecyclerView.adapter = postAdapter
        postsRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        postsRecyclerView.isNestedScrollingEnabled = false
    }

    // --- Implementasi Delete Post (dari PostDeleteListener) ---

    override fun onDeletePost(post: Post) {
        val position = postList.indexOfFirst { it.id == post.id }
        if (position != -1) {
            postList.removeAt(position)
            postAdapter.notifyItemRemoved(position)
            Toast.makeText(this, "Postingan dihapus: ${post.username}", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Dialog Tambah Post Baru (Logika sama) ---

    private var selectedImageUri: Uri? = null
    private lateinit var dialogPreviewImage: ImageView

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            dialogPreviewImage.setImageURI(it)
            dialogPreviewImage.visibility = ImageView.VISIBLE
        }
    }

    private fun showAddPostDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_post)

        val etUsername = dialog.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialog.findViewById<EditText>(R.id.etCaption)
        val tvAddImage = dialog.findViewById<TextView>(R.id.tvAddImage)
        dialogPreviewImage = dialog.findViewById(R.id.ivPreviewImage)
        val btnSimpan = dialog.findViewById<Button>(R.id.btnSimpanPost)

        selectedImageUri = null
        dialogPreviewImage.visibility = ImageView.GONE

        tvAddImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Mohon lengkapi username, caption, dan gambar", Toast.LENGTH_SHORT).show()
            } else {
                val newPost = Post(postIdCounter++, username, caption, selectedImageUri)
                postList.add(0, newPost)
                postAdapter.notifyItemInserted(0)
                postsRecyclerView.scrollToPosition(0)

                Toast.makeText(this, "Post berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}