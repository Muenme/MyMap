package com.example.domain.repository

import com.example.domain.model.DomainResult
import com.example.domain.model.ParsedSearch
import com.example.domain.model.SearchText

/** Разбор текста запроса. Реализация в data-слое ходит на `POST /v1/search/parse`. */
interface SearchRepository {
    suspend fun parse(text: SearchText): DomainResult<ParsedSearch>
}
