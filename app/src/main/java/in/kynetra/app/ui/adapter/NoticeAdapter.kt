package `in`.kynetra.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.databinding.ItemNoticeBinding

class NoticeAdapter : ListAdapter<Notice, NoticeAdapter.NoticeViewHolder>(NoticeDiffCallback()) {

    private val onNoticeClick: (Notice) -> Unit
    private val onBookmarkClick: (Notice) -> Unit

    constructor(onNoticeClick: (Notice) -> Unit, onBookmarkClick: (Notice) -> Unit) : super(NoticeDiffCallback()) {
        this.onNoticeClick = onNoticeClick
        this.onBookmarkClick = onBookmarkClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticeViewHolder {
        val binding = ItemNoticeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoticeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoticeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoticeViewHolder(private val binding: ItemNoticeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(notice: Notice) {
            binding.notice = notice
            binding.onNoticeClick = { onNoticeClick(notice) }
            binding.onBookmarkClick = { onBookmarkClick(notice) }
            binding.executePendingBindings()
        }
    }
}

class NoticeDiffCallback : DiffUtil.ItemCallback<Notice>() {
    override fun areItemsTheSame(oldItem: Notice, newItem: Notice): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Notice, newItem: Notice): Boolean = oldItem == newItem
}
