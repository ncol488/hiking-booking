package seg3x02.hikingsystem.domain.hikerManagement.services

import seg3x02.hikingsystem.application.dtos.queries.AddressDto

fun AddressDto.toProfileAddress(): String {
    val street = unitNumber?.takeIf { it.isNotBlank() }?.let { "$it-$street" } ?: street
    return listOf(street, city, postalCode).filter { it.isNotBlank() }.joinToString(", ")
}
