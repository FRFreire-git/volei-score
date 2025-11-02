package com.example.voleiscore.ui.partida

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.example.voleiscore.R

public class PartidaFragmentDirections private constructor() {
  public companion object {
    public fun actionPartidaToSelecionarEquipes(): NavDirections =
        ActionOnlyNavDirections(R.id.action_partida_to_selecionar_equipes)
  }
}
