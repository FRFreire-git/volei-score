package com.example.voleiscore.ui.equipe

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.Long
import kotlin.jvm.JvmStatic

public data class AddEditEquipeFragmentArgs(
  public val equipeId: Long = -1L,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putLong("equipeId", this.equipeId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("equipeId", this.equipeId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): AddEditEquipeFragmentArgs {
      bundle.setClassLoader(AddEditEquipeFragmentArgs::class.java.classLoader)
      val __equipeId : Long
      if (bundle.containsKey("equipeId")) {
        __equipeId = bundle.getLong("equipeId")
      } else {
        __equipeId = -1L
      }
      return AddEditEquipeFragmentArgs(__equipeId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): AddEditEquipeFragmentArgs {
      val __equipeId : Long?
      if (savedStateHandle.contains("equipeId")) {
        __equipeId = savedStateHandle["equipeId"]
        if (__equipeId == null) {
          throw IllegalArgumentException("Argument \"equipeId\" of type long does not support null values")
        }
      } else {
        __equipeId = -1L
      }
      return AddEditEquipeFragmentArgs(__equipeId)
    }
  }
}
