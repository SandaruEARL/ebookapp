package com.earlixlabs.ebookapp.domain.repository

import com.earlixlabs.ebookapp.domain.model.Book
import com.earlixlabs.ebookapp.domain.model.BookPage

interface BookRepository {
    suspend fun getBooks(query: String, page: Int, size: Int): Result<BookPage>
    suspend fun getBook(id: Long): Result<Book>
}
