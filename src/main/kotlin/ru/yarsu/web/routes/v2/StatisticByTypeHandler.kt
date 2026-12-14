package ru.yarsu.web.routes.v2

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ArrayNode
import com.fasterxml.jackson.databind.node.JsonNodeFactory
import org.http4k.core.HttpHandler
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.with
import ru.yarsu.Lens.jsonBodyLens
import ru.yarsu.data.Machine
import ru.yarsu.data.Type
import ru.yarsu.operations.FilterMachineByTypeOperationImpl

class StatisticByTypeHandler(
    private val jsonFactory: JsonNodeFactory,
    private val filter: FilterMachineByTypeOperationImpl,
) : HttpHandler {
    override fun invoke(request: Request): Response =
        Response(OK).with(
            jsonBodyLens of correct(filter),
        )

    private fun correct(filter: FilterMachineByTypeOperationImpl): JsonNode =
        Type.entries
            .sortedBy { it.russianName }
            .mapNotNull { type ->
                val machineList = filter.get(type)
                if (machineList.isEmpty()) return@mapNotNull null

                val machineServiceableList = machineList.filter { it.condition }
                jsonFactory.objectNode().apply {
                    put("Type", type.russianName)
                    put("Count", machineList.size)
                    put("CountServiceable", machineServiceableList.size)
                    set<ArrayNode>("CapacityStatistic", buildCapacityArray(machineServiceableList))
                }
            }
            .fold(jsonFactory.arrayNode()) { acc, node -> acc.add(node) }

    private fun buildCapacityArray(serviceableList: List<Machine>): ArrayNode =
        serviceableList
            .groupBy { it.capacity }
            .toSortedMap()
            .map { (capacity, machines) ->
                val avgPrice = machines.sumOf { it.price }.toDouble() / machines.size
                jsonFactory.objectNode().apply {
                    put("Capacity", capacity)
                    put("CountServiceable", machines.size)
                    put("Price", avgPrice)
                }
            }
            .fold(jsonFactory.arrayNode()) { acc, node -> acc.add(node) }

}
