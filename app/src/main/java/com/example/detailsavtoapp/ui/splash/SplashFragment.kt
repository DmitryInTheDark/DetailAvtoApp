package com.example.detailsavtoapp.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.detailsavtoapp.R
import com.example.detailsavtoapp.data.SessionStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (savedInstanceState != null) return

        viewLifecycleOwner.lifecycleScope.launch {
            // Небольшая задержка для красивого появления
            delay(3000)
            val auth = SessionStorage.loadAuth(requireContext())
            val navController = findNavController()
            if (auth != null) {
                navController.navigate(R.id.action_splash_to_home)
            } else {
                navController.navigate(R.id.action_splash_to_login)
            }
        }
    }
}

