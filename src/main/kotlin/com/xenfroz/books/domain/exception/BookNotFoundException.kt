package com.xenfroz.books.domain.exception

class BookNotFoundException(title: String) : RuntimeException("Book with title <$title> does not exist")
