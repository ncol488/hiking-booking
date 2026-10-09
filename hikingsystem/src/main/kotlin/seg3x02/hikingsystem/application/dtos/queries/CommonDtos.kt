package seg3x02.hikingsystem.application.dtos.queries

data class AddressDto(
    val street: String,
    val city: String,
    val postalCode: String,
    val unitNumber: String? = null,
)

data class EmergencyContactDto(
    val name: String,
    val phone: String,
)
