package com.xenfroz.books.infrastructure.driven.postgres

import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.port.BookRepository
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class BookDAO(private val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) : BookRepository {

    override fun save(book: Book) {
        namedParameterJdbcTemplate.update(
            "INSERT INTO book (title, author, reserved) VALUES (:title, :author, :reserved)",
            mapOf(
                "title" to book.title,
                "author" to book.author,
                "reserved" to book.reserved,
            ),
        )
    }

    override fun findAll(): List<Book> {
        return namedParameterJdbcTemplate
            .query("SELECT * FROM book", MapSqlParameterSource()) { rs, _ ->
                Book(
                    title = rs.getString("title"),
                    author = rs.getString("author"),
                    reserved = rs.getBoolean("reserved"),
                )
            }
    }

    override fun reserve(book: Book) {
        namedParameterJdbcTemplate.update(
            "UPDATE book SET reserved = true WHERE title = :title",
            mapOf("title" to book.title),
        )
    }
}
