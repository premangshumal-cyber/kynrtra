package `in`.kynetra.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import `in`.kynetra.app.domain.model.RecentSearch
import `in`.kynetra.app.databinding.ItemRecentSearchBinding

class RecentSearchAdapter : ListAdapter<RecentSearch, RecentSearchAdapter.ViewHolder>(RecentSearchDiffCallback()) {

    private val onSearchClick: (String) -> Unit
    private val onDeleteClick: (String) -> Unit

    constructor(onSearchClick: (String) -> Unit, onDeleteClick: (String) -> Unit) : super(RecentSearchDiffCallback()) {
        this.onSearchClick = onSearchClick
        this.onDeleteClick = onDeleteClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemRecentSearchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(search: RecentSearch) {
            binding.query = search.query
            binding.onSearchClick = { onSearchClick(search.query) }
            binding.onDeleteClick = { onDeleteClick(search.query) }
            binding.executePendingBindings()
        }
    }
}

class RecentSearchDiffCallback : DiffUtil.ItemCallback<RecentSearch>() {
    override fun areItemsTheSame(oldItem: RecentSearch, newItem: RecentSearch): Boolean = oldItem.query == newItem.query

    override fun areContentsTheSame(oldItem: RecentSearch, newItem: RecentSearch): Boolean = oldItem == newItem
}
