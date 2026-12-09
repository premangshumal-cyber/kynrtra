package `in`.kynetra.app.ui.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkBuilder
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch
import `in`.kynetra.app.R
import `in`.kynetra.app.databinding.FragmentHomeBinding
import `in`.kynetra.app.ui.adapter.NoticeAdapter
import `in`.kynetra.app.ui.viewmodel.NoticeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private val viewModel: NoticeViewModel by viewModels()
    private val args: HomeFragmentArgs by navArgs()

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: NoticeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navController: NavController = findNavController()

        adapter = NoticeAdapter(
            onNoticeClick = { notice ->
                viewModel.selectNotice(notice)
                NavDeepLinkBuilder(requireContext())
                    .setGraph(R.navigation.nav_graph)
                    .setDestination(R.id.noticeDetailFragment)
                    .setArgument("noticeId", notice.id)
                    .createBackStack()
                    .navigate(navController)
            },
            onBookmarkClick = { notice ->
                viewModel.toggleBookmark(notice)
            }
        )

        binding.noticesList.adapter = adapter
        binding.noticesList.layoutManager = LinearLayoutManager(requireContext())

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.notices)
            binding.swipeRefresh.isRefreshing = state.isRefreshing
            if (state.error != null) {
                // Could show Snackbar here
            }
        }

        lifecycleScope.launch {
            val kind = args.kind
            viewModel.setFilter(kind = kind, query = "", region = "", subject = "", archive = false)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
