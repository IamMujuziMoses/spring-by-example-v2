package com.springbyexample.v2.kotlinclasses

/**
 * Represents a library member.
 *
 * @author Mujuzi Moses
 */
class LibraryMember(val name: String, initialBooksBorrowed: Int = 0) {

    var booksBorrowed: Int = initialBooksBorrowed
        private set

    init {
        require(name.isNotBlank()) {
            "Member name must not be blank."
        }

        require(initialBooksBorrowed >= 0) {
            "Initial borrowed book count cannot be negative."
        }
    }

    fun borrowBook() {
        booksBorrowed++
    }

    fun returnBook() {
        check(booksBorrowed > 0) {
            "No borrowed books to return."
        }

        booksBorrowed--
    }

    fun getSummary(): String {
        return "$name has borrowed $booksBorrowed book(s)."
    }
}
