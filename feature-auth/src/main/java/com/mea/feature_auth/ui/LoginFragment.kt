package com.mea.feature_auth.ui

import android.app.Activity.RESULT_OK
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mea.core_data.base.BaseFragment
import com.mea.feature_auth.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ARG_IS_LOGOUT = "isLogout"

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding, LoginViewModel>() {

    companion object {
        fun newInstance(isLogout : Boolean) = LoginFragment().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_IS_LOGOUT, isLogout)
            }
        }
    }

    override val bindingVariable: Int
        get() = com.mea.feature_auth.BR.viewModel

    override fun getLayoutRes(): Int {
        return com.mea.feature_auth.R.layout.fragment_login
    }

    override val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val isLogout = it.getBoolean(ARG_IS_LOGOUT, false)
            if (isLogout) {
                viewModel.signOut()
            } else {
                viewModel.checkExistingSession()
            }
        }
    }

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK) {
            viewModel.onSignInResult(result.data)
        } else {
            println("Sign-in failed")
        }

    }


    private fun setupListeners() {
        binding.btnGoogleSignIn.setOnClickListener {
            viewModel.onGoogleSignInClick(signInLauncher)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is LoginUiState.Initial -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnGoogleSignIn.visibility = View.VISIBLE
                            binding.root.isClickable = true
                        }

                        is LoginUiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.btnGoogleSignIn.visibility = View.GONE
                            binding.root.isClickable = false
                        }

                        is LoginUiState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnGoogleSignIn.visibility = View.VISIBLE
                            binding.root.isClickable = true
                            (requireActivity() as? AuthListener)?.onLoginSuccess()
                        }

                        is LoginUiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnGoogleSignIn.visibility = View.VISIBLE
                            binding.root.isClickable = true
                            Toast.makeText(
                                requireContext(),
                                state.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {}
                    }
                }
            }
        }
    }
}