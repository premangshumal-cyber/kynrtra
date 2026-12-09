package `in`.kynetra.app.ui.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import `in`.kynetra.app.R
import `in`.kynetra.app.databinding.FragmentBookmarksBinding
import `in`.kynetra.app.ui.adapter.BookmarkAdapter
import `in`.kynetra.app.ui.viewmodel.BookmarkViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BookmarksFragment : Fragment() {

    private val viewModel: BookmarkViewModel by viewModels()

    private var _binding: FragmentBookmarksBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BookmarkAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BookmarkAdapter(
            onBookmarkClick = { bookmark ->
                // Navigate to detail
            }
        )

        binding.bookmarksList.adapter = adapter
        binding.bookmarksList.layoutManager = LinearLayoutManager(requireContext())

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.bookmarks)
            binding.emptyState.isVisible = state.bookmarks.isEmpty() && !state.isLoading
        }

        lifecycleScope.launch {
            viewModel.loadBookmarks()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
