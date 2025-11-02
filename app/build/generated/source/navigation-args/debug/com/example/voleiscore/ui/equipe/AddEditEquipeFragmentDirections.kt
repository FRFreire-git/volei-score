package com.example.voleiscore.ui.equipe

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.example.voleiscore.R

public class AddEditEquipeFragmentDirections private constructor() {
  public companion object {
    public fun actionAddEditToEquipes(): NavDirections =
        ActionOnlyNavDirections(R.id.action_add_edit_to_equipes)
  }
}
