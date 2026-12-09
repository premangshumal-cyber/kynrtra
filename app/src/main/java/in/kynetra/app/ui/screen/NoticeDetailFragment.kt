package `in`.kynetra.app.ui.screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavDeepLinkBuilder
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import kotlinx.coroutines.launch
import `in`.kynetra.app.R
import `in`.kynetra.app.databinding.FragmentNoticeDetailBinding
import `in`.kynetra.app.ui.viewmodel.NoticeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoticeDetailFragment : Fragment() {

    private val viewModel: NoticeViewModel by viewModels()
    private val args: NoticeDetailFragmentArgs by navArgs()

    private var _binding: FragmentNoticeDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoticeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navController = findNavController()

        binding.toolbar.setNavigationOnClickListener {
            navController.popBackStack()
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            state.selectedNotice?.let { notice ->
                binding.notice = notice
                binding.toolbar.title = notice.title
            }
            if (state.error != null) {
                // Could show error message
            }
        }

        lifecycleScope.launch {
            viewModel.loadDetail(args.noticeId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
