package com.example.ui.animation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

data class XpAnimationItem(
    val id: Long,
    val sourceX: Float,
    val sourceY: Float,
    val currentX: Float,
    val currentY: Float,
    val scale: Float,
    val alpha: Float,
    val amount: Int
)

class FloatingXpManager {
    private val _activeAnimations = MutableStateFlow<List<XpAnimationItem>>(emptyList())
    val activeAnimations: StateFlow<List<XpAnimationItem>> = _activeAnimations.asStateFlow()

    private val idGenerator = AtomicLong(0)

    fun trigger(sourceX: Float, sourceY: Float, amount: Int) {
        val id = idGenerator.incrementAndGet()
        val newItem = XpAnimationItem(
            id = id,
            sourceX = sourceX,
            sourceY = sourceY,
            currentX = sourceX,
            currentY = sourceY,
            scale = 1.0f,
            alpha = 1.0f,
            amount = amount
        )
        _activeAnimations.value = _activeAnimations.value + newItem
    }

    fun updatePosition(id: Long, currentX: Float, currentY: Float, scale: Float, alpha: Float) {
        _activeAnimations.value = _activeAnimations.value.map { item ->
            if (item.id == id) {
                item.copy(
                    currentX = currentX,
                    currentY = currentY,
                    scale = scale,
                    alpha = alpha
                )
            } else {
                item
            }
        }
    }

    fun remove(id: Long) {
        _activeAnimations.value = _activeAnimations.value.filter { it.id != id }
    }

    companion object {
        val instance = FloatingXpManager()
    }
}
