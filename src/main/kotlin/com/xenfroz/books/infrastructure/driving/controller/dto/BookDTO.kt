package com.xenfroz.books.infrastructure.driving.controller.dto

import com.xenfroz.books.domain.model.Book

data class BookDTO(val title: String, val author: String) {
    fun toDomain(): Book {
        return Book(title = title, author = author)
    }
}

fun Book.toDto(): BookDTO {
    return BookDTO(title = title, author = author)
}
