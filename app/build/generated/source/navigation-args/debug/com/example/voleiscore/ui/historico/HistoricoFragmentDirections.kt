package com.example.voleiscore.ui.historico

import android.os.Bundle
import androidx.navigation.NavDirections
import com.example.voleiscore.R
import kotlin.Int
import kotlin.Long

public class HistoricoFragmentDirections private constructor() {
  private data class ActionHistoricoToPartida(
    public val partidaId: Long = -1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_historico_to_partida

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("partidaId", this.partidaId)
        return result
      }
  }

  public companion object {
    public fun actionHistoricoToPartida(partidaId: Long = -1L): NavDirections =
        ActionHistoricoToPartida(partidaId)
  }
}
