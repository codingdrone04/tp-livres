package com.xenfroz.books.domain.port

import com.xenfroz.books.domain.model.Book

interface BookRepository {
    fun save(book: Book)
    fun findAll(): List<Book>
    fun reserve(book: Book)
}
