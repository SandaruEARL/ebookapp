package com.earlixlabs.ebookapp.data.remote

import com.earlixlabs.ebookapp.domain.model.Book
import com.earlixlabs.ebookapp.domain.model.BookPage

data class BookDto(
    val id: Long,
    val title: String,
    val author: String,
    val language: String,
    val description: String?,
    val coverUrl: String?,
)

data class BookPageDto(
    val items: List<BookDto>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
)

fun BookDto.toDomain() = Book(id, title, author, language, description, coverUrl)

fun BookPageDto.toDomain() = BookPage(items.map { it.toDomain() }, page, size, totalItems)

data class DownloadDto(val url: String)
