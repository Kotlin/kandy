@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package org.jetbrains.kotlinx.kandy.letsplot.layers.builders.aes

import org.jetbrains.kotlinx.kandy.dsl.internal.BindingHandler
import org.jetbrains.kotlinx.kandy.dsl.internal.LayerBuilder
import org.jetbrains.kotlinx.kandy.dsl.internal.bindingHandler
import org.jetbrains.kotlinx.kandy.ir.aes.Aes
import org.jetbrains.kotlinx.kandy.ir.bindings.NonPositionalSetting
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.subcontext.SubContext

/**
 * Interface for managing the aesthetic properties in [LayerBuilder].
 */
public interface WithAes

@PublishedApi
internal val WithAes.bindingHandler: BindingHandler
    get() = if (this is SubContext) {
        bindingHandler
    } else (this as LayerBuilder).bindingHandler

/**
 * Returns the value of the [non-positional setting][NonPositionalSetting] stored for [aes],
 * or `null` if no such setting has been made.
 *
 * Used by the getters of the `With...` property setters, so that reading a property
 * returns the value that was assigned to it.
 *
 * @param aes the aesthetic attribute whose setting value is requested.
 * @return the stored setting value cast to [T], or `null` if the aes has no non-positional setting.
 */
@PublishedApi
@Suppress("UNCHECKED_CAST")
internal fun <T> WithAes.nonPositionalSettingValue(aes: Aes): T? =
    (bindingHandler.bindingCollector.settings[aes] as? NonPositionalSetting<*>)?.value as T?
