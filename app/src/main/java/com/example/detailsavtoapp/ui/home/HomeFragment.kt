package com.example.detailsavtoapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.detailsavtoapp.R
import com.example.detailsavtoapp.api.AuthTokenHolder
import com.example.detailsavtoapp.api.model.Role
import com.example.detailsavtoapp.data.SessionStorage
import com.example.detailsavtoapp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val auth = SessionStorage.loadAuth(requireContext())
        if (auth == null || !AuthTokenHolder.isLoggedIn()) {
            // Сессия потеряна — отправляем на экран логина
            findNavController().navigate(R.id.loginFragment)
            return
        }

        binding.tvGreeting.text = getString(R.string.home_greeting, auth.name)
        binding.tvRole.text = when (auth.role) {
            Role.USER -> getString(R.string.home_role_user)
            Role.SHOP -> getString(R.string.home_role_shop)
        }

        if (auth.role == Role.USER) {
            binding.btnPrimary.text = getString(R.string.home_user_catalog)
            binding.btnSecondary.text = getString(R.string.home_user_orders)
            binding.btnProfile.text = getString(R.string.home_user_profile)

            binding.btnPrimary.setOnClickListener {
                findNavController().navigate(R.id.catalogFragment)
            }
            binding.btnSecondary.setOnClickListener {
                findNavController().navigate(R.id.userOrdersFragment)
            }
            binding.btnProfile.setOnClickListener {
                findNavController().navigate(R.id.userProfileFragment)
            }
        } else {
            binding.btnPrimary.text = getString(R.string.home_shop_orders)
            binding.btnSecondary.text = getString(R.string.home_shop_products)
            binding.btnProfile.text = getString(R.string.home_shop_profile)

            binding.btnPrimary.setOnClickListener {
                findNavController().navigate(R.id.shopOrdersFragment)
            }
            binding.btnSecondary.setOnClickListener {
                findNavController().navigate(R.id.shopProductsFragment)
            }
            binding.btnProfile.setOnClickListener {
                findNavController().navigate(R.id.shopProfileFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

