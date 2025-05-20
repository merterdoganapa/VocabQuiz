package com.mea.feature_main.ui

import android.os.Bundle
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.R
import com.mea.feature_main.databinding.FragmentMyWordsBinding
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
            addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                    val totalItemCount = layoutManager.itemCount

                    if (lastVisibleItem >= totalItemCount - 5) {
                        viewModel.loadMoreWords()
                    }
                }
            })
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