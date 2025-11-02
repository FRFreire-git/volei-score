package com.example.voleiscore.ui.partida

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.Long
import kotlin.jvm.JvmStatic

public data class PartidaFragmentArgs(
  public val partidaId: Long = -1L,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putLong("partidaId", this.partidaId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("partidaId", this.partidaId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): PartidaFragmentArgs {
      bundle.setClassLoader(PartidaFragmentArgs::class.java.classLoader)
      val __partidaId : Long
      if (bundle.containsKey("partidaId")) {
        __partidaId = bundle.getLong("partidaId")
      } else {
        __partidaId = -1L
      }
      return PartidaFragmentArgs(__partidaId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): PartidaFragmentArgs {
      val __partidaId : Long?
      if (savedStateHandle.contains("partidaId")) {
        __partidaId = savedStateHandle["partidaId"]
        if (__partidaId == null) {
          throw IllegalArgumentException("Argument \"partidaId\" of type long does not support null values")
        }
      } else {
        __partidaId = -1L
      }
      return PartidaFragmentArgs(__partidaId)
    }
  }
}
