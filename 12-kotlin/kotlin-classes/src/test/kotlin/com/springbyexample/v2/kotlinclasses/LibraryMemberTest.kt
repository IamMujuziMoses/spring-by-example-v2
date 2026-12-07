package com.springbyexample.v2.kotlinclasses

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Test

/**
 * Tests for the LibraryMember class.
 *
 * @author Mujuzi Moses
 */
class LibraryMemberTest {

    @Test
    fun shouldCreateLibraryMember() {
        val member = LibraryMember("Moses")

        assertThat(member.name).isEqualTo("Moses")
        assertThat(member.booksBorrowed).isZero()
    }

    @Test
    fun shouldInitializeBorrowedBookCount() {
        val member = LibraryMember("Moses", 2)

        assertThat(member.booksBorrowed).isEqualTo(2)
    }

    @Test
    fun shouldBorrowBook() {
        val member = LibraryMember("Moses")

        member.borrowBook()

        assertThat(member.booksBorrowed).isEqualTo(1)
    }

    @Test
    fun shouldReturnBook() {
        val member = LibraryMember("Moses", 2)

        member.returnBook()

        assertThat(member.booksBorrowed).isEqualTo(1)
    }

    @Test
    fun shouldGenerateMemberSummary() {
        val member = LibraryMember("Moses", 2)

        assertThat(member.getSummary())
            .isEqualTo("Moses has borrowed 2 book(s).")
    }

    @Test
    fun shouldRejectBlankMemberName() {
        assertThatIllegalArgumentException()
            .isThrownBy { LibraryMember(" ") }
            .withMessage("Member name must not be blank.")
    }

    @Test
    fun shouldRejectNegativeInitialBookCount() {
        assertThatIllegalArgumentException()
            .isThrownBy { LibraryMember("Moses", -1) }
            .withMessage("Initial borrowed book count cannot be negative.")
    }

    @Test
    fun shouldPreventReturningBookWhenNoneAreBorrowed() {
        val member = LibraryMember("Moses")

        assertThatIllegalStateException()
            .isThrownBy { member.returnBook() }
            .withMessage("No borrowed books to return.")
    }
}
