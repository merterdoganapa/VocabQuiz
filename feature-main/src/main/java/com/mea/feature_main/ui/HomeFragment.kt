package com.mea.feature_main.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.R
import com.mea.feature_main.databinding.FragmentHomeBinding
import com.mea.feature_main.ui.adapter.RecommendedWordsAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by viewModels()

    override val bindingVariable: Int
        get() = com.mea.feature_main.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_home
    }

    private lateinit var adapter: RecommendedWordsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        updateProgress()
        observeViewModel()
    }

    override fun setupUI() {
        super.setupUI()
        adapter = RecommendedWordsAdapter()
        binding.rvRecommendedWords.apply {
            adapter = this@HomeFragment.adapter
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.VERTICAL,
                false
            )
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingContainer.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.contentContainer.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.updateUserActivityResponse.observe(viewLifecycleOwner) { userActivity ->
            userActivity?.let {
                binding.weeklyStreakView.setUserActivity(it)
                binding.tvStreakTitle.text = getString(
                    com.mea.core_data.R.string.streak_title,
                    it.streak
                )
            }
        }

        viewModel.recommendedWordsResponse.observe(viewLifecycleOwner) { words ->
            words?.let {
                if (it.isEmpty()) {
                    binding.tvRecommendedTitle.visibility = View.GONE
                    binding.rvRecommendedWords.visibility = View.GONE
                } else {
                    binding.tvRecommendedTitle.visibility = View.VISIBLE
                    binding.rvRecommendedWords.visibility = View.VISIBLE
                    adapter.updateWords(it)
                }
            } ?: run {
                binding.tvRecommendedTitle.visibility = View.GONE
                binding.rvRecommendedWords.visibility = View.GONE
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLearnToday.setOnClickListener {
            (requireActivity() as? MainFeatureActivityListener)
                ?.onLearnButtonClicked()
        }

        binding.btnStartQuiz.setOnClickListener {
            (requireActivity() as? MainFeatureActivityListener)
                ?.onQuizButtonClicked()
        }
    }

    private fun updateProgress() {
        //binding.progressBar.progress = 75 // Example progress
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        @JvmStatic
        fun newInstance() = HomeFragment()
    }

}