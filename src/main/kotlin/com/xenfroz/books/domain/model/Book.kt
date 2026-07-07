package com.xenfroz.books.domain.model

data class Book(val title: String, val author: String, val reserved: Boolean = false) {
    init {
        require(title.isNotBlank()) { "Book title must not be blank" }
        require(author.isNotBlank()) { "Book author must not be blank" }
    }
}
