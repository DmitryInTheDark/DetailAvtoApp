package com.example.detailsavtoapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import com.example.detailsavtoapp.api.model.Role
import com.example.detailsavtoapp.data.SessionStorage
import com.example.detailsavtoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        val navController = navHost?.navController ?: return

        binding.bottomNav.setOnItemSelectedListener { item ->
            val role = SessionStorage.loadAuth(this)?.role ?: Role.USER
            val destId = when (item.itemId) {
                R.id.nav_home -> R.id.homeFragment
                R.id.nav_catalog_or_products -> if (role == Role.SHOP) R.id.shopProductsFragment else R.id.catalogFragment
                R.id.nav_cart -> R.id.cartFragment
                R.id.nav_orders -> if (role == Role.SHOP) R.id.shopOrdersFragment else R.id.userOrdersFragment
                R.id.nav_profile -> if (role == Role.SHOP) R.id.shopProfileFragment else R.id.userProfileFragment
                else -> null
            }
            if (destId != null && navController.currentDestination?.id != destId) {
                navController.navigate(destId)
            }
            true
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.splashFragment, R.id.loginFragment, R.id.registerFragment -> {
                    binding.bottomNav.visibility = android.view.View.GONE
                }
                else -> {
                    binding.bottomNav.visibility = android.view.View.VISIBLE
                    val role = SessionStorage.loadAuth(this)?.role ?: Role.USER
                    val menu = binding.bottomNav.menu
                    menu.findItem(R.id.nav_catalog_or_products)?.setTitle(
                        if (role == Role.SHOP) getString(R.string.nav_products) else getString(R.string.nav_catalog)
                    )
                    menu.findItem(R.id.nav_cart)?.isVisible = (role == Role.USER)
                    val selectedId = when (destination.id) {
                        R.id.homeFragment -> R.id.nav_home
                        R.id.catalogFragment, R.id.shopProductsFragment -> R.id.nav_catalog_or_products
                        R.id.cartFragment -> R.id.nav_cart
                        R.id.userOrdersFragment, R.id.shopOrdersFragment -> R.id.nav_orders
                        R.id.userProfileFragment, R.id.shopProfileFragment -> R.id.nav_profile
                        else -> 0
                    }
                    if (selectedId != 0) {
                        binding.bottomNav.selectedItemId = selectedId
                    }
                }
            }
        }
    }
}
