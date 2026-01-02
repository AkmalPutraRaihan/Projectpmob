package com.projectpmob

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.projectpmob.databinding.ItemPostBinding
import com.projectpmob.model.Post

class PostAdapter(private val posts: MutableList<Post>) :
    RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    var onEditClick: ((Post, Int) -> Unit)? = null
    var onDeleteClick: ((Int) -> Unit)? = null
    var onPostClick: ((Post) -> Unit)? = null

    inner class PostViewHolder(val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.tvUsername.text = post.name
            binding.tvCaption.text = post.description
            binding.tvTgl.text = post.facilities

            // Gambar utama - Ditambahkan try-catch untuk menangani SecurityException pada URI galeri
            if (post.imageUri.isNotEmpty()) {
                try {
                    val uri = Uri.parse(post.imageUri)
                    binding.ivPost.setImageURI(uri)
                } catch (e: SecurityException) {
                    // Jika tidak ada izin akses URI (biasanya setelah restart app), tampilkan placeholder
                    binding.ivPost.setImageResource(android.R.drawable.ic_menu_report_image)
                }
            } else {
                binding.ivPost.setImageResource(android.R.drawable.ic_menu_report_image)
            }

            // Foto profil user
            binding.ivProfile.setImageResource(post.imageRes)

            itemView.setOnClickListener {
                onPostClick?.invoke(post)
            }

            binding.ivMenu.setOnClickListener {
                val popup = PopupMenu(itemView.context, it)
                popup.menuInflater.inflate(R.menu.menu_post, popup.menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.menu_edit -> {
                            onEditClick?.invoke(post, adapterPosition)
                            true
                        }
                        R.id.menu_delete -> {
                            onDeleteClick?.invoke(adapterPosition)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.bind(post)
    }

    override fun getItemCount(): Int = posts.size
}
