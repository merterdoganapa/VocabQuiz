package com.mea.feature_auth.ui

import android.app.Activity.RESULT_OK
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding>() {

    private val viewModel: LoginViewModel by viewModels()

    companion object {
        fun newInstance(): LoginFragment {
            return LoginFragment()
        }
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentLoginBinding {
        return FragmentLoginBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK) {
            // İzin verildi
            viewModel.onSignInResult(result.data)
        } else {
            // İzin reddedildi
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
//                            binding.progressBar.isVisible = false
                        }

                        is LoginUiState.Loading -> {
//                            binding.progressBar.isVisible = true
//                            binding.loginButton.isEnabled = false
                        }

                        is LoginUiState.Success -> {
//                            binding.progressBar.isVisible = false
//                            binding.loginButton.isEnabled = true
                            (requireActivity() as? AuthListener)?.onLoginSuccess()
                        }

                        is LoginUiState.Error -> {
//                            binding.progressBar.isVisible = false
//                            binding.loginButton.isEnabled = true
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