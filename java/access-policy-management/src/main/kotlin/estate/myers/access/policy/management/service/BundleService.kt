package estate.myers.access.policy.management.service

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service

@Service
class BundleService(private val repository: PolicyRepository) {
    /** The service's most recently updated policy, or null if it has none. */
    suspend fun findPolicy(service: String): Policy? = withContext(Dispatchers.IO) {
        repository.findFirstByServiceOrderByUpdatedAtDesc(service)
    }
}
