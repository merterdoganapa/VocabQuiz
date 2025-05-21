package com.mea.feature_flashcards.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mea.core_data.base.BaseFragment
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.databinding.FragmentFlashcardsResultBinding
import com.mea.feature_flashcards.ui.adapter.WordReviewAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FlashcardsResultFragment : BaseFragment<FragmentFlashcardsResultBinding, FlashcardsViewModel>() {

    companion object {
        fun newInstance() = FlashcardsResultFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_flashcards.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_flashcards_result
    }

    // Share ViewModel with FlashcardsFragment
    override val viewModel: FlashcardsViewModel by activityViewModels()

    private lateinit var wordReviewAdapter: WordReviewAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        wordReviewAdapter = WordReviewAdapter()
        binding.rvWordsReview.apply {
            adapter = wordReviewAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            requireActivity().finish()
        }
    }

    private fun observeViewModel() {
        viewModel.userResponses.observe(viewLifecycleOwner) { responses ->
            val totalWords = responses.size
            val knownWords = responses.count { it.response == Response.Know }
            
            binding.tvScore.text = getString(
                R.string.flashcards_score_text,
                knownWords,
                totalWords
            )

            wordReviewAdapter.submitList(responses)
        }
    }
} 