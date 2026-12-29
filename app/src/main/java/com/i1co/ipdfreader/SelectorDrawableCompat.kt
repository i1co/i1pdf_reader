package com.i1co.ipdfreader

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable

/**
 * Small helper for pressed states on the dark reader toolbar.
 */
object SelectorDrawableCompat {
    fun ripple(baseColor: Int): Drawable =
        RippleDrawable(
            ColorStateList.valueOf(Color.argb(48, 255, 255, 255)),
            ColorDrawable(baseColor),
            null
        )
}
