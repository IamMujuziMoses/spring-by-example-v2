package com.springbyexample.v2.kotlinclasses

/**
 * Represents a book using a Kotlin data class.
 *
 * @author Mujuzi Moses
 */
data class Book(val title: String, val author: String, val pageCount: Int) {

    init {
        require(title.isNotBlank()) {
            "Book title must not be blank."
        }

        require(author.isNotBlank()) {
            "Book author must not be blank."
        }

        require(pageCount > 0) {
            "Book page count must be greater than zero."
        }
    }

    fun getSummary(): String {
        return "$title by $author ($pageCount pages)"
    }
}
