package com.earlixlabs.ebookapp.data.repository

import com.earlixlabs.ebookapp.data.remote.BooksApi
import com.earlixlabs.ebookapp.data.remote.toDomain
import com.earlixlabs.ebookapp.domain.model.Book
import com.earlixlabs.ebookapp.domain.model.BookPage
import com.earlixlabs.ebookapp.domain.repository.BookRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class BookRepositoryImpl(private val api: BooksApi) : BookRepository {

    override suspend fun getBooks(query: String, page: Int, size: Int): Result<BookPage> =
        call { api.getBooks(query, page, size).toDomain() }

    override suspend fun getBook(id: Long): Result<Book> =
        call { api.getBook(id).toDomain() }

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(Exception(if (e.code() == 404) "Not found" else "Server error (${e.code()})"))
    } catch (e: IOException) {
        Result.failure(Exception("No connection. Check your network and try again."))
    } catch (e: Exception) {
        Result.failure(Exception("Something went wrong."))
    }
}
