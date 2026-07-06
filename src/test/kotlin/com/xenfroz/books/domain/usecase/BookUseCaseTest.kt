package com.xenfroz.books.domain.usecase

import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.port.BookRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify

class BookUseCaseTest : FunSpec({

    val bookRepository = mockk<BookRepository>()
    val bookUseCase = BookUseCase(bookRepository)

    beforeTest {
        clearMocks(bookRepository)
    }

    test("add a book should store it in the repository") {
        // Arrange
        val book = Book(title = "Candide", author = "Voltaire")
        justRun { bookRepository.save(book) }

        // Act
        bookUseCase.addBook(book)

        // Assert
        verify(exactly = 1) { bookRepository.save(book) }
    }

    test("list books should return all books sorted alphabetically by title") {
        // Arrange
        val lesMiserables = Book(title = "Les Misérables", author = "Victor Hugo")
        val candide = Book(title = "Candide", author = "Voltaire")
        val germinal = Book(title = "Germinal", author = "Émile Zola")
        every { bookRepository.findAll() } returns listOf(lesMiserables, candide, germinal)

        // Act
        val books = bookUseCase.listBooks()

        // Assert
        books.shouldContainExactly(candide, germinal, lesMiserables)
    }

    test("list books should return an empty list when the repository is empty") {
        // Arrange
        every { bookRepository.findAll() } returns emptyList()

        // Act
        val books = bookUseCase.listBooks()

        // Assert
        books shouldBe emptyList()
    }
})
