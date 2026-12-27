package estate.myers.access.policy.management.repository

import estate.myers.access.policy.management.entity.Policy
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PolicyRepository : JpaRepository<Policy, UUID> {
    fun findFirstByServiceOrderByUpdatedAtDesc(service: String): Policy?
}
