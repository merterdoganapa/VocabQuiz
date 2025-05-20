package com.mea.feature_main.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.mea.core_data.base.BaseFragment
import com.mea.feature_main.R
import com.mea.feature_main.databinding.FragmentProfileBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * A simple [Fragment] subclass.
 * Use the [ProfileFragment.newInstance] factory method to
 * create an instance of this fragment.
 */

@AndroidEntryPoint
class ProfileFragment : BaseFragment<FragmentProfileBinding, ProfileViewModel>() {

    override val bindingVariable: Int
        get() = com.mea.feature_main.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_profile
    }

    override val viewModel: ProfileViewModel by viewModels()

    companion object {
        @JvmStatic
        fun newInstance() = ProfileFragment()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            logoutButton.setOnClickListener {
                (requireActivity() as? MainFeatureActivityListener)
                    ?.onLogoutButtonClicked()
            }
            
            myWordsButton.setOnClickListener {
                navigateToMyWords()
            }
        }
    }

    private fun navigateToMyWords() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.flFragment, MyWordsFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    private fun observeViewModel() {
        viewModel.userData.observe(viewLifecycleOwner) { userData ->
            userData?.let {
                Glide.with(requireContext())
                    .load(it.profilePictureUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(binding.ivProfile)
            }
        }
    }

}