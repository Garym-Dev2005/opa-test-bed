package estate.myers.access.policy.management.controller

import estate.myers.access.policy.management.dto.PolicyDto
import estate.myers.access.policy.management.dto.PolicyRequest
import estate.myers.access.policy.management.dto.toPolicyDto
import estate.myers.access.policy.management.exception.NotFoundException
import estate.myers.access.policy.management.service.PolicyService
import org.springframework.cache.annotation.CacheEvict
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.json.JsonMapper

@RestController
class PolicyController(
    private val policyService: PolicyService,
    private val jsonMapper: JsonMapper,
) {
    // Evicting makes the next poll see the change instead of waiting for the cache to expire.
    @CacheEvict("bundles", key = "#service")
    @PutMapping("/policies/{service}")
    suspend fun put(
        @PathVariable service: String,
        @RequestBody request: PolicyRequest,
    ): PolicyDto {
        val roles = jsonMapper.writeValueAsString(request.roles)
        val policy = policyService.updatePolicy(service, request.rego, roles)
            ?: throw NotFoundException("/policies/{service}", service)
        return policy.toPolicyDto()
    }
}
