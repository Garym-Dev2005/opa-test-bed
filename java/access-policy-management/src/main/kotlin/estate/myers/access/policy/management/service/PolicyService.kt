package estate.myers.access.policy.management.service

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service

@Service
class PolicyService(private val repository: PolicyRepository) {
    /** Updates the policy being served for the service, or returns null if it has none. */
    suspend fun updatePolicy(service: String, rego: String, roles: String): Policy? = withContext(Dispatchers.IO) {
        repository.findFirstByServiceOrderByUpdatedAtDesc(service)?.let {
            it.rego = rego
            it.roles = roles
            repository.save(it)
        }
    }
}
