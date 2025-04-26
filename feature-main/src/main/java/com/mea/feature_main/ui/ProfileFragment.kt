package com.mea.feature_main.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.databinding.FragmentProfileBinding

/**
 * A simple [Fragment] subclass.
 * Use the [ProfileFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ProfileFragment : BaseFragment<FragmentProfileBinding, ProfileViewModel>() {

    override val bindingVariable: Int
        get() = com.mea.feature_main.BR.viewModel

    override fun getLayoutRes(): Int {
        return com.mea.feature_main.R.layout.fragment_profile
    }

    override val viewModel: ProfileViewModel by viewModels()

    companion object {
        @JvmStatic
        fun newInstance() = ProfileFragment()
    }
}