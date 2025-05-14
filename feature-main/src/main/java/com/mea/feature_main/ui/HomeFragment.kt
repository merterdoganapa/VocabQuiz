package com.mea.feature_main.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.R
import com.mea.feature_main.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by viewModels()

    override val bindingVariable: Int
        get() = com.mea.feature_main.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_home
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        updateProgress()
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.updateUserActivityResponse.observe(viewLifecycleOwner) { userActivity ->
            userActivity?.let {
                binding.weeklyStreakView.setUserActivity(it)
                binding.tvStreakTitle.text = getString(
                    R.string.streak_title,
                    it.streak
                )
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

        binding.cardWord1.setOnClickListener {
            // Navigate to word details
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