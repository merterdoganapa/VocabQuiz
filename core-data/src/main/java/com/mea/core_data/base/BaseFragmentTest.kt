package com.mea.core_data.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment

abstract class BaseFragmentTest<Binding : ViewDataBinding, VM : BaseViewModel> : Fragment() {

    protected lateinit var binding: Binding
    protected abstract val viewModel: VM

    abstract val bindingVariable: Int

    @LayoutRes
    protected abstract fun getLayoutRes(): Int

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, getLayoutRes(), container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.setVariable(bindingVariable, viewModel)
        return binding.root
    }
}