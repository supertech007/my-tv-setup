package com.mytvsetup.launcher.content

import org.junit.Assert.*
import org.junit.Test

class PlayableTest {
    private fun title(vararg services: String) = Title("t", Kind.MOVIE, "T", 2020, 8.0, emptyList(), "", emptyList(),
        null, null, services.map { Offer(it, listOf("hi"), "https://x/$it") }, null)

    @Test fun onlyServicesWithAnInstalledAppArePlayable() {
        assertEquals(listOf("jhs", "snl"), playableServices(setOf("in.startv.hotstar", "com.sonyliv", "com.other")))
        assertEquals(emptyList<String>(), playableServices(emptySet()))
    }

    @Test fun anUninstalledAppsTitleHasNoOfferAndASecondServiceTakesOver() {
        val both = title("prv", "jhs")
        assertEquals("jhs", playableOffer(both, setOf("hi"), listOf("jhs"))?.service)
        assertNull(playableOffer(title("prv"), setOf("hi"), listOf("jhs", "snl")))
    }

    @Test fun rankingDropsTitlesNoInstalledAppCanPlay() {
        val ranked = rank(listOf(title("prv").copy(id = "a"), title("jhs").copy(id = "b")), Filters(), false,
            Taste(emptyMap()), emptySet(), GenreCatalog.fromJson("{}"), services = listOf("jhs"))
        assertEquals(listOf("b"), ranked.map { it.id })
    }
}
