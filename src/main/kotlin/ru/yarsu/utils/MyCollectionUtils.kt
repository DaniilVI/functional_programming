package ru.yarsu.utils

fun <T, R> Iterable<T>.paginateAndMap(
    page: Int,
    count: Int,
    transform: (T) -> R,
): List<R> = this
    .filterIndexed { index, _ -> index >= (page - 1) * count && index < page * count }
    .map(transform)
