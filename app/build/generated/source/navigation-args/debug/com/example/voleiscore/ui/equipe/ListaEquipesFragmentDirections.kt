package com.example.voleiscore.ui.equipe

import android.os.Bundle
import androidx.navigation.NavDirections
import com.example.voleiscore.R
import kotlin.Int
import kotlin.Long

public class ListaEquipesFragmentDirections private constructor() {
  private data class ActionEquipesToAddEdit(
    public val equipeId: Long = -1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_equipes_to_add_edit

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("equipeId", this.equipeId)
        return result
      }
  }

  public companion object {
    public fun actionEquipesToAddEdit(equipeId: Long = -1L): NavDirections =
        ActionEquipesToAddEdit(equipeId)
  }
}
