package dev.appoutlet.umami.domain

fun <T> SearchResponse.Companion.fixture(
    data: List<T> = emptyList(),
    count: Long = data.size.toLong(),
    page: Int = 1,
    pageSize: Int = 10,
    orderBy: String? = "createdAt",
): SearchResponse<T> = SearchResponse(
    data = data,
    count = count,
    page = page,
    pageSize = pageSize,
    orderBy = orderBy,
)
