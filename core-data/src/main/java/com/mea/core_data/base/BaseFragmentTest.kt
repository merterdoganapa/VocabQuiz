package com.mea.core_data.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment

abstract class BaseFragmentTest<VDB : ViewDataBinding> : Fragment() {
    private var _binding: VDB? = null
    protected val binding get() = _binding!!

    abstract fun getViewDataBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): VDB

    abstract fun getBindingVariable(): Int

    abstract fun getViewModel(): BaseViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = getViewDataBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding!!.setVariable(getBindingVariable(), getViewModel())
        setupUI()
        observeData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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