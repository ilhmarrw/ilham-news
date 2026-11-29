package com.ilhmarrw.news.domain.model

enum class NewsError { NoConnection, InvalidApiKey, RateLimited, ResultsLimitReached, Unknown }

class NewsException(val error: NewsError, cause: Throwable? = null) : Exception(error.name, cause)
