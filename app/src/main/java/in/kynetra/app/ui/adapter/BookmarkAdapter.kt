package `in`.kynetra.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.databinding.ItemBookmarkBinding

class BookmarkAdapter : ListAdapter<Bookmark, BookmarkAdapter.BookmarkViewHolder>(BookmarkDiffCallback()) {

    private val onBookmarkClick: (Bookmark) -> Unit

    constructor(onBookmarkClick: (Bookmark) -> Unit) : super(BookmarkDiffCallback()) {
        this.onBookmarkClick = onBookmarkClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookmarkViewHolder {
        val binding = ItemBookmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookmarkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookmarkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookmarkViewHolder(private val binding: ItemBookmarkBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bookmark: Bookmark) {
            binding.bookmark = bookmark
            binding.onBookmarkClick = { onBookmarkClick(bookmark) }
            binding.executePendingBindings()
        }
    }
}

class BookmarkDiffCallback : DiffUtil.ItemCallback<Bookmark>() {
    override fun areItemsTheSame(oldItem: Bookmark, newItem: Bookmark): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Bookmark, newItem: Bookmark): Boolean = oldItem == newItem
}
