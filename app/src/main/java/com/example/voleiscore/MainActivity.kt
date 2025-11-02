package com.example.voleiscore

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.voleiscore.databinding.ActivityMainBinding

/**
 * MainActivity principal do aplicativo Vôlei Score
 * Gerencia a navegação entre os fragments usando Navigation Component
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Instala a splash screen antes de qualquer coisa
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigation()
    }
    
    /**
     * Configura a navegação com o BottomNavigationView
     */
    private fun setupNavigation() {
        // Obtém o NavController do NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Conecta o BottomNavigationView com o NavController
        binding.bottomNavigation.setupWithNavController(navController)
        
        // Adiciona listener personalizado para depuração
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_historico -> {
                    // Força navegação para o histórico
                    if (navController.currentDestination?.id != R.id.nav_historico) {
                        navController.navigate(R.id.nav_historico)
                    }
                    true
                }
                else -> {
                    // Usa o comportamento padrão para outros itens
                    navController.navigate(item.itemId)
                    true
                }
            }
        }
        
        // Configura a toolbar
        setSupportActionBar(binding.toolbar)
        
        // Atualiza o título da toolbar baseado no destino atual
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbar.title = when(destination.id) {
                R.id.nav_equipes -> getString(R.string.titulo_equipes)
                R.id.nav_partida -> getString(R.string.titulo_partida)
                R.id.nav_historico -> {
                    // Quando navegar para o histórico, força atualização após um delay
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        val currentFragment = navHostFragment.navController.currentDestination
                        if (currentFragment?.id == R.id.nav_historico) {
                            // Força atualização do histórico
                            val historicoFragment = supportFragmentManager
                                .findFragmentById(R.id.nav_host_fragment)
                                ?.childFragmentManager
                                ?.fragments
                                ?.firstOrNull { it is com.example.voleiscore.ui.historico.HistoricoFragment }
                                as? com.example.voleiscore.ui.historico.HistoricoFragment
                            historicoFragment?.forcarAtualizacao()
                        }
                    }, 300)
                    getString(R.string.titulo_historico)
                }
                R.id.addEditEquipeFragment -> getString(R.string.adicionar_equipe)
                R.id.selecionarEquipesFragment -> getString(R.string.iniciar_partida)
                else -> getString(R.string.app_name)
            }
        }
    }
}
