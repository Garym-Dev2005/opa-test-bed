package estate.myers.access.policy.management.dto

import estate.myers.access.policy.management.entity.Policy
import java.util.UUID

class PolicyDto(
    val service: String,
    val rego: String,
    val roles: String,
    val revision: UUID,
)

fun Policy.toPolicyDto() = PolicyDto(
    service = service,
    rego = rego,
    roles = roles,
    revision = revision,
)
