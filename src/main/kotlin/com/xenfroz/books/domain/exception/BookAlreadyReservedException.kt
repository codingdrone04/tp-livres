package com.xenfroz.books.domain.exception

class BookAlreadyReservedException(title: String) : RuntimeException("Book with title <$title> is already reserved")
