package com.example.proyecto_spellwalker.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.proyecto_spellwalker.R
import com.example.proyecto_spellwalker.databinding.FragmentLoginBinding
import com.example.proyecto_spellwalker.viewmodels.LoginViewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var miViewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        val vistaRaiz = binding.root
        return vistaRaiz
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        miViewModel = ViewModelProvider(this).get(LoginViewModel::class.java)

        val miTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) { }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val usuarioEscrito = binding.etUser.text.toString()
                val passEscrita = binding.etPassword.text.toString()
                miViewModel.validateInput(usuarioEscrito, passEscrita)
            }
            override fun afterTextChanged(s: Editable?) { }
        }

        binding.etUser.addTextChangedListener(miTextWatcher)
        binding.etPassword.addTextChangedListener(miTextWatcher)

        miViewModel.isButtonEnabled.observe(viewLifecycleOwner) { habilitado ->
            if (habilitado == true) {
                binding.btnLogin.isEnabled = true
            } else {
                binding.btnLogin.isEnabled = false
            }
        }

        binding.btnLogin.setOnClickListener {
            val u = binding.etUser.text.toString()
            val p = binding.etPassword.text.toString()
            miViewModel.validateLogin(u, p)
        }

        miViewModel.isLoading.observe(viewLifecycleOwner) { cargando ->
            if (cargando == true) {
                binding.btnLogin.isEnabled = false
            }
        }

        miViewModel.loginResult.observe(viewLifecycleOwner) { resultado ->
            if (resultado == true) {
                findNavController().navigate(R.id.action_loginFragment_to_tabFragment)
            } else {
                val msgError = getString(R.string.login_failed)
                Toast.makeText(requireContext(), msgError, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
