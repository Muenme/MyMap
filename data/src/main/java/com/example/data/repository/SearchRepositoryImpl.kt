package com.example.data.repository

import com.example.data.mapper.toDomain
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.dto.ParseRequest
import com.example.data.remote.safeCall
import com.example.domain.model.DomainResult
import com.example.domain.model.ParsedSearch
import com.example.domain.model.SearchText
import com.example.domain.repository.SearchRepository

class SearchRepositoryImpl(
    private val api: ComfortMapApi,
) : SearchRepository {
    override suspend fun parse(text: SearchText): DomainResult<ParsedSearch> =
        safeCall { api.parse(ParseRequest(text = text.value)).toDomain() }
}
