package com.example.mobileapplication.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [PhotoUriList], which stores repair photos in one database column. */
class PhotoUriListTest {

    @Test
    fun emptyList_isStoredAsEmptyText() {
        assertEquals("", PhotoUriList.encode(emptyList()))
        assertEquals(emptyList<String>(), PhotoUriList.decode(""))
    }

    @Test
    fun uris_withSeparatorsAndNonLatinNames_roundTrip() {
        val uris = listOf("file:///a b.jpg", "file:///line\nbreak.jpg", "file:///صورة.jpg")
        assertEquals(uris, PhotoUriList.decode(PhotoUriList.encode(uris)))
    }
}
