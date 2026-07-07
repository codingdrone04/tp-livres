package com.xenfroz.books.domain.usecase

import com.xenfroz.books.domain.exception.BookAlreadyReservedException
import com.xenfroz.books.domain.exception.BookNotFoundException
import com.xenfroz.books.domain.model.Book
import com.xenfroz.books.domain.port.BookRepository

class BookUseCase(private val bookRepository: BookRepository) {

    fun addBook(book: Book) {
        bookRepository.save(book)
    }

    fun listBooks(): List<Book> {
        return bookRepository.findAll().sortedBy { it.title }
    }

    fun reserveBook(title: String) {
        val book = bookRepository.findAll().firstOrNull { it.title == title }
            ?: throw BookNotFoundException(title)
        if (book.reserved) {
            throw BookAlreadyReservedException(title)
        }
        bookRepository.reserve(book)
    }
}
