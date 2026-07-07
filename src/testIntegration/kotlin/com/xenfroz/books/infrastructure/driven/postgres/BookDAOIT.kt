package com.xenfroz.books.infrastructure.driven.postgres

import com.xenfroz.books.domain.model.Book
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.spring.SpringExtension
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.testcontainers.containers.PostgreSQLContainer

@SpringBootTest
class BookDAOIT(
    @Autowired private val bookDAO: BookDAO,
    @Autowired private val namedParameterJdbcTemplate: NamedParameterJdbcTemplate,
) : FunSpec() {

    init {
        extension(SpringExtension)

        beforeTest {
            namedParameterJdbcTemplate.update("DELETE FROM book", MapSqlParameterSource())
        }

        afterSpec {
            container.stop()
        }

        test("save should insert the book in the database") {
            // Arrange
            val book = Book(title = "Candide", author = "Voltaire")

            // Act
            bookDAO.save(book)

            // Assert
            val stored = namedParameterJdbcTemplate.query(
                "SELECT title, author FROM book",
                MapSqlParameterSource(),
            ) { rs, _ -> Book(rs.getString("title"), rs.getString("author")) }
            stored.shouldContainExactlyInAnyOrder(book)
        }

        test("findAll should return all the books stored in the database") {
            // Arrange
            listOf(
                Book(title = "Candide", author = "Voltaire"),
                Book(title = "Les Misérables", author = "Victor Hugo"),
            ).forEach { book ->
                namedParameterJdbcTemplate.update(
                    "INSERT INTO book (title, author) VALUES (:title, :author)",
                    mapOf("title" to book.title, "author" to book.author),
                )
            }

            // Act
            val books = bookDAO.findAll()

            // Assert
            books.shouldContainExactlyInAnyOrder(
                Book(title = "Candide", author = "Voltaire"),
                Book(title = "Les Misérables", author = "Victor Hugo"),
            )
        }

        test("findAll should return the reservation state of each book") {
            // Arrange
            namedParameterJdbcTemplate.update(
                "INSERT INTO book (title, author, reserved) VALUES (:title, :author, :reserved)",
                mapOf("title" to "Candide", "author" to "Voltaire", "reserved" to true),
            )

            // Act
            val books = bookDAO.findAll()

            // Assert
            books.shouldContainExactlyInAnyOrder(
                Book(title = "Candide", author = "Voltaire", reserved = true),
            )
        }

        test("reserve should mark the book as reserved in the database") {
            // Arrange
            val book = Book(title = "Candide", author = "Voltaire")
            namedParameterJdbcTemplate.update(
                "INSERT INTO book (title, author) VALUES (:title, :author)",
                mapOf("title" to book.title, "author" to book.author),
            )

            // Act
            bookDAO.reserve(book)

            // Assert
            val stored = namedParameterJdbcTemplate.query(
                "SELECT title, author, reserved FROM book",
                MapSqlParameterSource(),
            ) { rs, _ -> Book(rs.getString("title"), rs.getString("author"), rs.getBoolean("reserved")) }
            stored.shouldContainExactlyInAnyOrder(book.copy(reserved = true))
        }

        test("findAll should return an empty list when the database is empty") {
            // Act
            val books = bookDAO.findAll()

            // Assert
            books shouldBe emptyList()
        }
    }

    companion object {
        private val container = PostgreSQLContainer<Nothing>("postgres:13-alpine")

        init {
            container.start()
            System.setProperty("spring.datasource.url", container.jdbcUrl)
            System.setProperty("spring.datasource.username", container.username)
            System.setProperty("spring.datasource.password", container.password)
        }
    }
}
