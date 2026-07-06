package com.xenfroz.books.domain.usecase

import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.port.BookRepository

class BookUseCase(private val bookRepository: BookRepository) {

    fun addBook(book: Book) {
        bookRepository.save(book)
    }

    fun listBooks(): List<Book> {
        return bookRepository.findAll().sortedBy { it.title }
    }
}
