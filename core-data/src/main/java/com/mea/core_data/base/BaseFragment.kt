package com.mea.core_data.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment

abstract class BaseFragment<Binding : ViewDataBinding, VM : BaseViewModel> : Fragment() {

    private var _binding: Binding? = null
    protected val binding get() = _binding!!
    protected abstract val viewModel: VM

    abstract val bindingVariable: Int

    @LayoutRes
    protected abstract fun getLayoutRes(): Int

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(inflater, getLayoutRes(), container, false)
        _binding!!.lifecycleOwner = viewLifecycleOwner
        _binding!!.setVariable(bindingVariable, viewModel)
        return _binding!!.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
    }

    /**
     * Override this method to setup UI components
     */
    protected open fun setupUI() {
        // Optional implementation in child classes
    }

    /**
     * Override this method to observe LiveData or Flow
     */
    protected open fun observeData() {
        // Optional implementation in child classes
    }
}