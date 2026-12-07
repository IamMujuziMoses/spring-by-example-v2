package com.springbyexample.v2.kotlinclasses

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Test

/**
 * Tests for the Book data class.
 *
 * @author Mujuzi Moses
 */
class BookTest {

    private val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360
    )

    @Test
    fun shouldCreateBook() {
        assertThat(book.title).isEqualTo("Effective Kotlin")
        assertThat(book.author).isEqualTo("Marcin Moskala")
        assertThat(book.pageCount).isEqualTo(360)
    }

    @Test
    fun shouldGenerateBookSummary() {
        assertThat(book.getSummary()).isEqualTo("Effective Kotlin by Marcin Moskala (360 pages)")
    }

    @Test
    fun shouldCompareBooksByTheirProperties() {
        val anotherBook = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

        assertThat(book).isEqualTo(anotherBook).hasSameHashCodeAs(anotherBook)
    }

    @Test
    fun shouldCopyBookWithUpdatedProperties() {
        val updatedBook = book.copy(pageCount = 400)

        assertThat(updatedBook.pageCount).isEqualTo(400)
        assertThat(updatedBook.title).isEqualTo(book.title)
        assertThat(updatedBook.author).isEqualTo(book.author)
        assertThat(updatedBook).isNotEqualTo(book)
    }

    @Test
    fun shouldGenerateReadableStringRepresentation() {
        assertThat(book.toString())
            .isEqualTo("Book(title=Effective Kotlin, author=Marcin Moskala, pageCount=360)")
    }

    @Test
    fun shouldSupportDestructuring() {
        val (title, author, pageCount) = book

        assertThat(title).isEqualTo("Effective Kotlin")
        assertThat(author).isEqualTo("Marcin Moskala")
        assertThat(pageCount).isEqualTo(360)
    }

    @Test
    fun shouldRejectBlankBookTitle() {
        assertThatIllegalArgumentException()
            .isThrownBy { Book(" ", "Marcin Moskala", 360) }
            .withMessage("Book title must not be blank.")
    }

    @Test
    fun shouldRejectBlankBookAuthor() {
        assertThatIllegalArgumentException()
            .isThrownBy { Book("Effective Kotlin", " ", 360) }
            .withMessage("Book author must not be blank.")
    }

    @Test
    fun shouldRejectNonPositivePageCount() {
        assertThatIllegalArgumentException()
            .isThrownBy { Book("Effective Kotlin", "Marcin Moskala", 0) }
            .withMessage("Book page count must be greater than zero.")
    }
}
