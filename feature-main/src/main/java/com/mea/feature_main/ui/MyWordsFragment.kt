package com.mea.feature_main.ui

import android.os.Bundle
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.R
import com.mea.feature_main.databinding.FragmentMyWordsBinding
import com.mea.feature_main.ui.adapter.WordAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyWordsFragment : BaseFragment<FragmentMyWordsBinding, MyWordsViewModel>() {

    override val bindingVariable: Int
        get() = com.mea.feature_main.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_my_words
    }

    override val viewModel: MyWordsViewModel by viewModels()

    private val wordAdapter = WordAdapter()

    companion object {
        @JvmStatic
        fun newInstance() = MyWordsFragment()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        binding.rvWords.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = wordAdapter
        }
    }

    private fun setupSearchBar() {
        binding.searchBar.addTextChangedListener { text ->
            viewModel.searchWords(text?.toString() ?: "")
        }
    }

    private fun observeViewModel() {
        viewModel.words.observe(viewLifecycleOwner) { words ->
            wordAdapter.submitList(words)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
} 