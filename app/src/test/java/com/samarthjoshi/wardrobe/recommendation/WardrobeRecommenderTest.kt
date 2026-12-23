package com.samarthjoshi.wardrobe.recommendation

import com.samarthjoshi.wardrobe.data.WardrobeItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WardrobeRecommenderTest {
    private fun item(id: String, name: String, category: String, collection: String = "Clothing") =
        WardrobeItem(id=id,name=name,collection=collection,category=category)

    @Test fun generatesOnlyItemsFromTheLocalWardrobe() {
        val wardrobe=listOf(
            item("shirt","Blue shirt","Shirt"),
            item("tee","White T-shirt","T-shirt"),
            item("jeans","Dark jeans","Jeans"),
            item("chinos","Beige chinos","Chinos"),
            item("shoes","Brown loafers","Loafers","Footwear")
        )
        val results=WardrobeRecommender.recommend(wardrobe,"Office") { features -> features.average().toFloat() }
        assertFalse(results.isEmpty())
        assertTrue(results.size<=6)
        results.forEach { result -> result.items.forEach { chosen -> assertTrue(wardrobe.any { it.id==chosen.id }) } }
    }

    @Test fun doesNotInventOutfitsWhenTopOrBottomIsMissing() {
        val wardrobe=listOf(item("shirt","Blue shirt","Shirt"))
        val results=WardrobeRecommender.recommend(wardrobe,"Everyday") { 0.5f }
        assertTrue(results.isEmpty())
    }

    @Test fun returnedOutfitsContainAtLeastTopAndBottom() {
        val wardrobe=listOf(item("shirt","Blue shirt","Shirt"),item("jeans","Dark jeans","Jeans"))
        val results=WardrobeRecommender.recommend(wardrobe,"Everyday") { 0.5f }
        assertFalse(results.isEmpty())
        results.forEach { assertTrue(it.items.size>=2) }
    }
}
