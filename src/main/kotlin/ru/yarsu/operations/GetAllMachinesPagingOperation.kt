package ru.yarsu.operations

import ru.yarsu.data.Machine
import ru.yarsu.data.MachineStorage
import ru.yarsu.utils.paginateAndMap

interface GetAllMachinesPagingOperation {
    fun getAll(
        page: Int = 1,
        count: Int = 10,
    ): Collection<Machine>
}

class GetAllMachinesPagingOperationImpl(
    private val storage: MachineStorage,
) : GetAllMachinesPagingOperation {
    override fun getAll(
        page: Int,
        count: Int,
    ): Collection<Machine> =
        storage
            .getAll()
            .sortedBy{it.id}
            .sortedBy { it.startDateTime }
            .paginateAndMap(page, count) {it}
}
