package `in`.kynetra.app.ui.screen

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewLifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import `in`.kynetra.app.R
import `in`.kynetra.app.databinding.FragmentSearchBinding
import `in`.kynetra.app.ui.adapter.RecentSearchAdapter
import `in`.kynetra.app.ui.viewmodel.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels()

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RecentSearchAdapter
    private var debounceJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RecentSearchAdapter(
            onSearchClick = { query ->
                binding.searchInput.setText(query)
            },
            onDeleteClick = { query ->
                // Remove from recent searches - handled by ViewModel
            }
        )

        binding.recentSearchesList.adapter = adapter
        binding.recentSearchesList.layoutManager = LinearLayoutManager(requireContext())

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                debounceJob?.cancel()
                debounceJob = viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
                    kotlinx.coroutines.delay(300L)
                    val query = s?.toString() ?: ""
                    if (query.isNotBlank()) {
                        viewModel.saveSearch(query.trim())
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.recentSearches)
            binding.emptyState.isVisible = state.recentSearches.isEmpty() && !state.isLoading
            binding.searchInput.error = if (state.error != null) state.error else null
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loadRecentSearches()
        }
    }

    override fun onDestroyView() {
        debounceJob?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
