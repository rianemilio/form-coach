package dev.formcoach.app.pose

import android.content.Context
import dev.formcoach.domain.perf.ModelTier

/** Remembers a downgrade so slow devices start on the right model next time. */
class ModelTierStore(context: Context) {
    private val prefs = context.getSharedPreferences("pose", Context.MODE_PRIVATE)

    fun load(): ModelTier =
        prefs.getString(KEY, null)?.let(ModelTier::valueOf) ?: ModelTier.FULL

    fun save(tier: ModelTier) {
        prefs.edit().putString(KEY, tier.name).apply()
    }

    private companion object {
        const val KEY = "model_tier"
    }
}
