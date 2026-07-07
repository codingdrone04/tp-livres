package com.xenfroz.books.domain.model

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BookTest : FunSpec({

    test("create a book with a title and an author") {
        // Arrange & Act
        val book = Book(title = "Les Misérables", author = "Victor Hugo")

        // Assert
        book.title shouldBe "Les Misérables"
        book.author shouldBe "Victor Hugo"
    }

    test("a new book should not be reserved by default") {
        // Arrange & Act
        val book = Book(title = "Les Misérables", author = "Victor Hugo")

        // Assert
        book.reserved shouldBe false
    }

    test("create a book with an empty title should throw an error") {
        // Arrange & Act & Assert
        shouldThrow<IllegalArgumentException> {
            Book(title = "", author = "Victor Hugo")
        }
    }

    test("create a book with a blank title should throw an error") {
        shouldThrow<IllegalArgumentException> {
            Book(title = "   ", author = "Victor Hugo")
        }
    }

    test("create a book with an empty author should throw an error") {
        shouldThrow<IllegalArgumentException> {
            Book(title = "Les Misérables", author = "")
        }
    }

    test("create a book with a blank author should throw an error") {
        shouldThrow<IllegalArgumentException> {
            Book(title = "Les Misérables", author = "   ")
        }
    }
})
