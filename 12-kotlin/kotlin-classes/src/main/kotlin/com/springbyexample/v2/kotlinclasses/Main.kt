package com.springbyexample.v2.kotlinclasses

/**
 * Entry point for the Kotlin Classes and Data Classes example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    // Ordinary class
    val member = LibraryMember("Moses")

    member.borrowBook()
    member.borrowBook()

    println(member.getSummary())

    member.returnBook()

    println(member.getSummary())

    // Data class
    val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

    println(book.getSummary())

    // Generated toString()
    println("Book details: $book")

    // Generated copy()
    val updatedBook = book.copy(pageCount = 400)

    println("Updated book: $updatedBook")

    // Generated equals()
    val anotherBook = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

    println("Books are equal: ${book == anotherBook}")

    // Generated componentN() functions
    val (title, author, pageCount) = book

    println("Title: $title")
    println("Author: $author")
    println("Page count: $pageCount")
}
