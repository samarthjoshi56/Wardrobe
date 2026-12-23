package com.samarthjoshi.wardrobe.recommendation

import com.samarthjoshi.wardrobe.data.WardrobeItem
import android.graphics.Color
import kotlin.math.abs

data class OutfitCandidate(
    val items: List<WardrobeItem>,
    val score: Float,
    val features: FloatArray,
    val explanation: String
)

object WardrobeRecommender {
    val occasions = listOf("Everyday", "Office", "Interview", "Business meeting", "Date", "Wedding", "Party", "Travel", "Gym", "Traditional")

    private enum class Role { TOP, BOTTOM, FOOTWEAR, LAYER, ACCESSORY, OTHER }

    private fun role(item: WardrobeItem): Role {
        val text = "${item.category} ${item.name} ${item.tags}".lowercase()
        return when {
            listOf("shoe", "sneaker", "boot", "sandal", "loafer", "heel", "footwear").any(text::contains) || item.collection.equals("Footwear", true) -> Role.FOOTWEAR
            listOf("trouser", "pant", "jean", "chino", "short", "skirt", "bottom").any(text::contains) -> Role.BOTTOM
            listOf("jacket", "coat", "blazer", "sweater", "hoodie", "cardigan", "layer").any(text::contains) -> Role.LAYER
            listOf("watch", "belt", "bag", "tie", "scarf", "cap", "accessory").any(text::contains) || item.collection.equals("Accessories", true) -> Role.ACCESSORY
            listOf("shirt", "t-shirt", "tshirt", "tee", "polo", "kurta", "top", "blouse", "sweatshirt").any(text::contains) -> Role.TOP
            else -> Role.OTHER
        }
    }

    fun recommend(items: List<WardrobeItem>, occasion: String, rank: (FloatArray) -> Float): List<OutfitCandidate> {
        val active = items.filter { !it.isArchived }
        val tops = active.filter { role(it) == Role.TOP }
        val bottoms = active.filter { role(it) == Role.BOTTOM }
        val footwear = active.filter { role(it) == Role.FOOTWEAR }
        val layers = active.filter { role(it) == Role.LAYER }
        val accessories = active.filter { role(it) == Role.ACCESSORY }
        if (tops.isEmpty() || bottoms.isEmpty()) return emptyList()

        val candidates = ArrayList<OutfitCandidate>()
        for (top in tops.take(24)) for (bottom in bottoms.take(24)) {
            val shoeChoices = if (footwear.isEmpty()) listOf<WardrobeItem?>(null) else footwear.take(12).map { it }
            for (shoe in shoeChoices) {
                val base = listOfNotNull(top, bottom, shoe)
                val layer = layers.firstOrNull { styleCompatible(top, it) && styleCompatible(bottom, it) }
                val accessory = accessories.firstOrNull { styleCompatible(top, it) }
                val outfit = base + listOfNotNull(layer, accessory)
                val features = features(outfit, occasion)
                val score = rank(features)
                val explanation = buildExplanation(top, bottom, shoe, occasion, features)
                candidates += OutfitCandidate(outfit, score, features, explanation)
            }
        }
        return diversify(candidates.sortedByDescending { it.score }).take(6)
    }

    private fun features(items: List<WardrobeItem>, occasion: String): FloatArray {
        val top = items.first()
        val bottom = items.getOrNull(1)
        val shoe = items.firstOrNull { role(it) == Role.FOOTWEAR }
        val colors = items.map { parseColor(it.color) }.filterNotNull()
        val colorScore = if (colors.size < 2) 0.55f else {
            val pairScores = colors.indices.flatMap { i -> (i + 1 until colors.size).map { j -> colorHarmony(colors[i], colors[j]) } }
            pairScores.average().toFloat().coerceIn(0.15f, 1f)
        }
        val styleScore = if (bottom == null) 0.5f else if (styleCompatible(top, bottom)) 0.9f else 0.35f
        val formal = occasionFormality(occasion)
        val outfitFormal = items.map { itemFormality(it) }.average().toFloat()
        val formalityFit = (1f - abs(formal - outfitFormal)).coerceIn(0f, 1f)
        val occasionFit = occasionFit(items, occasion)
        val completeness = (0.45f + (if (shoe != null) 0.25f else 0f) + (if (items.size >= 4) 0.15f else 0f)).coerceIn(0f, 1f)
        val recency = items.map { item ->
            if (item.lastWornAt == null) 1f else {
                val days = ((System.currentTimeMillis() - item.lastWornAt) / 86_400_000L).coerceAtLeast(0)
                (days / 21f).coerceIn(0f, 1f)
            }
        }.average().toFloat()
        val palette = if (colors.size <= 1) 0.7f else if (colors.distinct().size <= 3) 0.9f else 0.45f
        val favorites = items.count { it.isFavorite }.toFloat() / items.size.coerceAtLeast(1)
        return floatArrayOf(colorScore, styleScore, formalityFit, occasionFit, completeness, recency, palette, favorites)
    }

    private fun parseColor(value: String): Int? {
        val v=value.trim().lowercase()
        if(v.isBlank()) return null
        val named=mapOf("black" to "#202020","white" to "#f5f5f5","navy" to "#23395b","blue" to "#3478b8","light blue" to "#8bbde0","red" to "#c94b4b","green" to "#43865b","olive" to "#777744","beige" to "#d6c3a1","cream" to "#eee2c5","brown" to "#80543b","grey" to "#888888","gray" to "#888888","charcoal" to "#454545","pink" to "#d98ca5","purple" to "#8056a0","yellow" to "#e0c34f")
        val hex=if(v.startsWith("#")) v else named[v] ?: return null
        return runCatching { Color.parseColor(hex) }.getOrNull()
    }

    private fun colorHarmony(a: Int, b: Int): Float {
        val hsvA=FloatArray(3); val hsvB=FloatArray(3)
        Color.colorToHSV(a,hsvA); Color.colorToHSV(b,hsvB)
        val neutralA=hsvA[1]<0.18f; val neutralB=hsvB[1]<0.18f
        if(neutralA || neutralB) return 0.88f
        val delta= kotlin.math.min(abs(hsvA[0]-hsvB[0]),360f-abs(hsvA[0]-hsvB[0]))
        val hueScore=when {
            delta<18f -> 0.72f
            delta<55f -> 0.9f
            delta<105f -> 0.78f
            delta<165f -> 0.68f
            else -> 0.92f
        }
        val saturationPenalty=if(hsvA[1]>0.85f && hsvB[1]>0.85f) 0.88f else 1f
        return hueScore*saturationPenalty
    }

    private fun occasionFit(items: List<WardrobeItem>, occasion: String): Float {
        val text = items.joinToString(" ") { "${it.category} ${it.tags} ${it.description}" }.lowercase()
        val keywords = when (occasion) {
            "Office", "Business meeting", "Interview" -> listOf("formal", "office", "shirt", "trouser", "blazer", "loafer")
            "Wedding", "Traditional" -> listOf("kurta", "traditional", "ethnic", "formal", "sherwani")
            "Gym" -> listOf("gym", "sport", "active", "training", "track")
            "Travel" -> listOf("casual", "comfort", "sneaker", "cotton", "jean")
            "Party", "Date" -> listOf("smart", "casual", "party", "dress", "shirt")
            else -> listOf("casual", "everyday", "cotton", "jean", "tee", "shirt")
        }
        val matches = keywords.count { text.contains(it) }
        return (0.45f + matches * 0.09f).coerceAtMost(0.95f)
    }

    private fun itemFormality(item: WardrobeItem): Float {
        val text = "${item.category} ${item.tags} ${item.description}".lowercase()
        return when {
            listOf("formal", "blazer", "suit", "trouser", "dress shirt").any(text::contains) -> 0.9f
            listOf("smart casual", "chino", "polo").any(text::contains) -> 0.65f
            listOf("gym", "sport", "track").any(text::contains) -> 0.25f
            else -> 0.5f
        }
    }

    private fun occasionFormality(occasion: String): Float = when (occasion) {
        "Interview", "Business meeting", "Wedding" -> 0.9f
        "Office", "Date", "Party", "Traditional" -> 0.65f
        "Gym" -> 0.2f
        "Travel", "Everyday" -> 0.4f
        else -> 0.5f
    }

    private fun styleCompatible(a: WardrobeItem, b: WardrobeItem): Boolean {
        val formalA = itemFormality(a)
        val formalB = itemFormality(b)
        return abs(formalA - formalB) < 0.55f
    }

    private fun buildExplanation(top: WardrobeItem, bottom: WardrobeItem, shoe: WardrobeItem?, occasion: String, features: FloatArray): String {
        val reasons = mutableListOf<String>()
        if (features[0] >= 0.7f) reasons += "The colours are easy to coordinate"
        if (features[1] >= 0.6f) reasons += "The styles are compatible"
        if (features[2] >= 0.6f) reasons += "The formality suits $occasion"
        if (shoe != null) reasons += "Footwear completes the combination"
        if (reasons.isEmpty()) reasons += "A practical combination from your wardrobe"
        return reasons.take(2).joinToString(". ") + "."
    }

    private fun diversify(sorted: List<OutfitCandidate>): List<OutfitCandidate> {
        val selected = mutableListOf<OutfitCandidate>()
        for (candidate in sorted) {
            val ids = candidate.items.map { it.id }.toSet()
            val overlaps = selected.any { prior ->
                val priorIds = prior.items.map { it.id }.toSet()
                val intersection = ids.intersect(priorIds).size
                intersection.toFloat() / ids.union(priorIds).size.coerceAtLeast(1) > 0.65f
            }
            if (!overlaps) selected += candidate
            if (selected.size == 6) break
        }
        return selected
    }
}
