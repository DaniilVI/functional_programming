package ru.yarsu.operations

import java.util.UUID

interface CheckUUIDOperation {
    fun checkIdInCollection(f: (UUID) -> Boolean): (UUID) -> Boolean
}

class CheckUUIDOperationImpl : CheckUUIDOperation {
    override fun checkIdInCollection(f: (UUID) -> Boolean): (UUID) -> Boolean {
        return { id -> f(id) }
    }
}
