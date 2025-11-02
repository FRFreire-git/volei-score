package com.example.voleiscore.ui.partida

import android.os.Bundle
import androidx.navigation.NavDirections
import com.example.voleiscore.R
import kotlin.Int
import kotlin.Long

public class SelecionarEquipesFragmentDirections private constructor() {
  private data class ActionSelecionarToPartida(
    public val partidaId: Long = -1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_selecionar_to_partida

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("partidaId", this.partidaId)
        return result
      }
  }

  public companion object {
    public fun actionSelecionarToPartida(partidaId: Long = -1L): NavDirections =
        ActionSelecionarToPartida(partidaId)
  }
}
