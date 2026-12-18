package com.earlixlabs.ebookapp.domain.usecase

import com.earlixlabs.ebookapp.domain.model.Book
import com.earlixlabs.ebookapp.domain.model.BookPage
import com.earlixlabs.ebookapp.domain.repository.BookRepository

class GetBooksUseCase(private val repository: BookRepository) {
    suspend operator fun invoke(query: String, page: Int, size: Int = 20): Result<BookPage> =
        repository.getBooks(query.trim(), page, size)
}

class GetBookUseCase(private val repository: BookRepository) {
    suspend operator fun invoke(id: Long): Result<Book> = repository.getBook(id)
}
