package estate.myers.access.policy.management.controller

import estate.myers.access.policy.management.bundle.OpaBundle
import estate.myers.access.policy.management.dto.BundleDto
import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.exception.NotFoundException
import estate.myers.access.policy.management.service.BundleService
import org.springframework.cache.annotation.Cacheable
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.json.JsonMapper

/** Implements the OPA bundle service API, polled by agents with `resource: bundles/<service>`. */
@RestController
class BundleController(
    private val bundleService: BundleService,
    private val jsonMapper: JsonMapper,
) {
    // Spring answers 304 when the request's If-None-Match equals the ETag.
    @GetMapping("/bundles/{service}", produces = ["application/gzip"])
    @Cacheable("bundles", key = "#service")
    suspend fun bundle(@PathVariable service: String): ResponseEntity<ByteArray> {
        val policy = bundleService.findPolicy(service) ?: throw NotFoundException("/bundles/{service}", service)
        val bundle = toBundleDto(policy)

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/gzip"))
            .eTag("\"${bundle.revision}\"")
            .body(bundle.content)
    }

    private fun toBundleDto(policy: Policy): BundleDto {
        val data = jsonMapper.createObjectNode().set("roles", jsonMapper.readTree(policy.roles))
        val revision = policy.revision.toString()
        val bundle = OpaBundle(revision, policy.rego, jsonMapper.writeValueAsString(data))

        return BundleDto(revision, bundle.toTarGz())
    }
}
