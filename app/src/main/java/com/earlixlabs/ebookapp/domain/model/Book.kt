package com.earlixlabs.ebookapp.domain.model

data class Book(
    val id: Long,
    val title: String,
    val author: String,
    val language: String,
    val description: String?,
    val coverUrl: String?,
)

data class BookPage(
    val items: List<Book>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
) {
    val hasMore: Boolean get() = (page + 1).toLong() * size < totalItems
}
