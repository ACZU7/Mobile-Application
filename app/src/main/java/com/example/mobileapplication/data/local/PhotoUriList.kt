package com.example.mobileapplication.data.local

import java.util.Base64

/**
 * Stores a list of photo URIs in one text column.
 *
 * Each URI is Base64-encoded and the results are joined with new lines, so a
 * character inside a file name can never split one URI into two. An empty list
 * is stored as an empty string.
 */
object PhotoUriList {

    /** Turns [uris] into the text stored in the database. */
    fun encode(uris: List<String>): String =
        uris.joinToString("\n") { Base64.getEncoder().encodeToString(it.toByteArray(Charsets.UTF_8)) }

    /** Turns the stored [text] back into the list of URIs. */
    fun decode(text: String): List<String> =
        if (text.isEmpty()) emptyList()
        else text.split('\n').map { String(Base64.getDecoder().decode(it), Charsets.UTF_8) }
}
