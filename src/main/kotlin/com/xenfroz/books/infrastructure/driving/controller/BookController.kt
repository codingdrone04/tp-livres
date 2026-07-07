package com.xenfroz.books.infrastructure.driving.controller

import com.xenfroz.books.domain.exception.BookAlreadyReservedException
import com.xenfroz.books.domain.exception.BookNotFoundException
import com.xenfroz.books.domain.usecase.BookUseCase
import com.xenfroz.books.infrastructure.driving.controller.dto.BookDTO
import com.xenfroz.books.infrastructure.driving.controller.dto.toDto
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/books")
class BookController(private val bookUseCase: BookUseCase) {

    @GetMapping
    fun listBooks(): List<BookDTO> {
        return bookUseCase.listBooks().map { it.toDto() }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createBook(@RequestBody bookDTO: BookDTO) {
        bookUseCase.addBook(bookDTO.toDomain())
    }

    @PostMapping("/{title}/reserve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun reserveBook(@PathVariable("title") title: String) {
        bookUseCase.reserveBook(title)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(exception: IllegalArgumentException): ResponseEntity<String> {
        return ResponseEntity.badRequest().body(exception.message)
    }

    @ExceptionHandler(BookNotFoundException::class)
    fun handleBookNotFound(exception: BookNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.message)
    }

    @ExceptionHandler(BookAlreadyReservedException::class)
    fun handleBookAlreadyReserved(exception: BookAlreadyReservedException): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.message)
    }
}
