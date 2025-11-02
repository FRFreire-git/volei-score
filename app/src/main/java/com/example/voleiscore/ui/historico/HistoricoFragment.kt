package com.example.voleiscore.ui.historico

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.example.voleiscore.R
import com.example.voleiscore.databinding.FragmentHistoricoBinding
import com.example.voleiscore.viewmodel.HistoricoViewModel

/**
 * Fragment principal do histórico que gerencia as abas de partidas
 * Exibe partidas em andamento e finalizadas em abas separadas
 */
class HistoricoFragment : Fragment() {
    
    private var _binding: FragmentHistoricoBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HistoricoViewModel by viewModels()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoricoBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewPager()
    }
    
    override fun onResume() {
        super.onResume()
        // Recarrega o histórico sempre que o fragment volta a ser visível
        viewModel.carregarHistorico()
    }
    
    override fun onStart() {
        super.onStart()
        // Força atualização quando o fragment inicia
        viewModel.atualizarDados()
    }
    
    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            // Fragment se tornou visível, força atualização
            viewModel.atualizarDados()
        }
    }
    
    /**
     * Configura o ViewPager com as abas
     */
    private fun setupViewPager() {
        val adapter = HistoricoPagerAdapter(this)
        binding.viewPager.adapter = adapter
        
        // Conecta o TabLayout com o ViewPager
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.partidas_em_andamento)
                1 -> getString(R.string.partidas_finalizadas)
                else -> ""
            }
        }.attach()
    }
    
    /**
     * Fornece acesso ao ViewModel para os fragments filhos
     */
    fun getHistoricoViewModel(): HistoricoViewModel = viewModel
    
    /**
     * Navega para continuar uma partida específica
     */
    fun continuarPartida(partidaId: Long) {
        val action = HistoricoFragmentDirections.actionHistoricoToPartida(partidaId)
        findNavController().navigate(action)
    }
    
    /**
     * Navega para ver os detalhes de uma partida específica
     */
    fun verDetalhesPartida(partidaId: Long) {
        val action = HistoricoFragmentDirections.actionHistoricoToPartida(partidaId)
        findNavController().navigate(action)
    }
    
    /**
     * Força uma atualização imediata dos dados do histórico
     */
    fun forcarAtualizacao() {
        viewModel.atualizarDados()
        
        // Também força atualização nos fragments filhos se existirem
        val pagerAdapter = binding.viewPager.adapter as? HistoricoPagerAdapter
        if (pagerAdapter != null) {
            // Força atualização em ambas as abas
            for (i in 0 until pagerAdapter.itemCount) {
                val fragment = childFragmentManager.findFragmentByTag("f$i") as? ListaPartidasFragment
                fragment?.forcarAtualizacao()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    /**
     * Adapter para o ViewPager que gerencia as abas do histórico
     */
    private class HistoricoPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        
        override fun getItemCount(): Int = 2
        
        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> ListaPartidasFragment.newInstance(ListaPartidasFragment.TIPO_EM_ANDAMENTO)
                1 -> ListaPartidasFragment.newInstance(ListaPartidasFragment.TIPO_FINALIZADAS)
                else -> throw IllegalArgumentException("Invalid position: $position")
            }
        }
    }
}
