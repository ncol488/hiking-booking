package seg3x02.hikingsystem.domain.hikerManagement.services

import seg3x02.hikingsystem.application.dtos.queries.AddressDto

fun AddressDto.toProfileAddress(): String {
    val street = unitNumber?.takeIf { it.isNotBlank() }?.let { "$it-$street" } ?: street
    return listOf(street, city, postalCode).filter { it.isNotBlank() }.joinToString(", ")
}

fun String.toAddressDto(): AddressDto {
    val parts = split(",").map { it.trim() }
    return when (parts.size) {
        4 -> AddressDto(street = parts[0], unitNumber = parts[1], city = parts[2], postalCode = parts[3])
        3 -> AddressDto(street = parts[0], city = parts[1], postalCode = parts[2])
        else -> AddressDto(street = this, city = "", postalCode = "")
    }
}
