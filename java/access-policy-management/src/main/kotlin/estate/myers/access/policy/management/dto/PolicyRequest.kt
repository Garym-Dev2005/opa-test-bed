package estate.myers.access.policy.management.dto

import tools.jackson.databind.node.ObjectNode

class PolicyRequest(
    val rego: String,
    val roles: ObjectNode,
)
