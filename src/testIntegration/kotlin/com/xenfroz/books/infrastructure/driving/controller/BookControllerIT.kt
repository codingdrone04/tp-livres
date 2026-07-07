package com.xenfroz.books.infrastructure.driving.controller

import com.ninjasquad.springmockk.MockkBean
import com.xenfroz.books.domain.exception.BookAlreadyReservedException
import com.xenfroz.books.domain.exception.BookNotFoundException
import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.usecase.BookUseCase
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import io.mockk.justRun
import io.mockk.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@WebMvcTest(BookController::class)
class BookControllerIT(
    @MockkBean private val bookUseCase: BookUseCase,
    @Autowired private val mockMvc: MockMvc,
) : FunSpec() {

    init {
        extension(SpringExtension)

        test("GET /books should return the list of books") {
            // Arrange
            every { bookUseCase.listBooks() } returns listOf(
                Book(title = "Candide", author = "Voltaire"),
                Book(title = "Les Misérables", author = "Victor Hugo", reserved = true),
            )

            // Act & Assert
            mockMvc.get("/books")
                .andExpect {
                    status { isOk() }
                    content { contentType(MediaType.APPLICATION_JSON) }
                    content {
                        json(
                            """
                            [
                                {
                                    "title": "Candide",
                                    "author": "Voltaire",
                                    "reserved": false
                                },
                                {
                                    "title": "Les Misérables",
                                    "author": "Victor Hugo",
                                    "reserved": true
                                }
                            ]
                            """.trimIndent()
                        )
                    }
                }
        }

        test("POST /books should create a book and return 201") {
            // Arrange
            val expectedBook = Book(title = "Candide", author = "Voltaire")
            justRun { bookUseCase.addBook(expectedBook) }

            // Act & Assert
            mockMvc.post("/books") {
                contentType = MediaType.APPLICATION_JSON
                content = """
                    {
                        "title": "Candide",
                        "author": "Voltaire"
                    }
                """.trimIndent()
            }.andExpect {
                status { isCreated() }
            }

            verify(exactly = 1) { bookUseCase.addBook(expectedBook) }
        }

        test("POST /books with an invalid payload should return 400") {
            // Act & Assert
            mockMvc.post("/books") {
                contentType = MediaType.APPLICATION_JSON
                content = """
                    {
                        "title": "Candide"
                    }
                """.trimIndent()
            }.andExpect {
                status { isBadRequest() }
            }

            verify(exactly = 0) { bookUseCase.addBook(any()) }
        }

        test("POST /books/{title}/reserve should reserve the book and return 204") {
            // Arrange
            justRun { bookUseCase.reserveBook("Candide") }

            // Act & Assert
            mockMvc.post("/books/{title}/reserve", "Candide")
                .andExpect {
                    status { isNoContent() }
                }

            verify(exactly = 1) { bookUseCase.reserveBook("Candide") }
        }

        test("POST /books/{title}/reserve should return 404 when the book does not exist") {
            // Arrange
            every { bookUseCase.reserveBook("Unknown") } throws BookNotFoundException("Unknown")

            // Act & Assert
            mockMvc.post("/books/{title}/reserve", "Unknown")
                .andExpect {
                    status { isNotFound() }
                }
        }

        test("POST /books/{title}/reserve should return 409 when the book is already reserved") {
            // Arrange
            every { bookUseCase.reserveBook("Candide") } throws BookAlreadyReservedException("Candide")

            // Act & Assert
            mockMvc.post("/books/{title}/reserve", "Candide")
                .andExpect {
                    status { isConflict() }
                }
        }

        test("POST /books should return 400 when the domain rejects the book") {
            // Arrange
            every { bookUseCase.addBook(any()) } throws IllegalArgumentException("Book title must not be blank")

            // Act & Assert
            mockMvc.post("/books") {
                contentType = MediaType.APPLICATION_JSON
                content = """
                    {
                        "title": " ",
                        "author": "Voltaire"
                    }
                """.trimIndent()
            }.andExpect {
                status { isBadRequest() }
            }
        }
    }
}
