package com.xenfroz.books.domain.usecase

import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.port.BookRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeSortedBy
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.az
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.mockk.every
import io.mockk.mockk

private val bookArb = arbitrary {
    val title = Arb.string(1..30, Codepoint.az()).bind()
    val author = Arb.string(1..30, Codepoint.az()).bind()
    val reserved = Arb.boolean().bind()
    Book(title, author, reserved)
}

class BookUseCasePropertyTest : FunSpec({

    test("the returned list should contain all the stored books") {
        checkAll(Arb.list(bookArb, 0..50)) { storedBooks ->
            // Arrange
            val bookRepository = mockk<BookRepository>()
            every { bookRepository.findAll() } returns storedBooks
            val bookUseCase = BookUseCase(bookRepository)

            // Act
            val books = bookUseCase.listBooks()

            // Assert
            books.shouldContainExactlyInAnyOrder(storedBooks)
        }
    }

    test("the returned list should always be sorted alphabetically by title") {
        checkAll(Arb.list(bookArb, 0..50)) { storedBooks ->
            // Arrange
            val bookRepository = mockk<BookRepository>()
            every { bookRepository.findAll() } returns storedBooks
            val bookUseCase = BookUseCase(bookRepository)

            // Act
            val books = bookUseCase.listBooks()

            // Assert
            books.shouldBeSortedBy { it.title }
        }
    }

    test("listing books should preserve the reserved flag of every book") {
        checkAll(Arb.list(bookArb, 0..50)) { storedBooks ->
            // Arrange
            val bookRepository = mockk<BookRepository>()
            every { bookRepository.findAll() } returns storedBooks
            val bookUseCase = BookUseCase(bookRepository)

            // Act
            val books = bookUseCase.listBooks()

            // Assert
            books.count { it.reserved } shouldBe storedBooks.count { it.reserved }
        }
    }

    test("listing books should never change the number of stored books") {
        checkAll(Arb.list(bookArb, 0..50)) { storedBooks ->
            // Arrange
            val bookRepository = mockk<BookRepository>()
            every { bookRepository.findAll() } returns storedBooks
            val bookUseCase = BookUseCase(bookRepository)

            // Act
            val books = bookUseCase.listBooks()

            // Assert
            books.size shouldBe storedBooks.size
        }
    }
})
