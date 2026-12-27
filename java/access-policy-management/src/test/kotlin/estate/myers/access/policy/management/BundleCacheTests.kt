package estate.myers.access.policy.management

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.cache.CacheManager
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.request
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@SpringBootTest(properties = ["spring.cache.caffeine.spec=expireAfterWrite=1h"])
@AutoConfigureMockMvc
class BundleCacheTests @Autowired constructor(
    private val mvc: MockMvc,
    private val repository: PolicyRepository,
    private val cacheManager: CacheManager,
) {
    @AfterEach
    fun cleanUp() {
        repository.deleteAll()
        cacheManager.getCache("bundles")!!.clear()
    }

    private fun fetchEtag() = mvc.perform(get("/bundles/orders").with(user("opa"))).andReturn()
        .let { mvc.perform(asyncDispatch(it)).andReturn().response.getHeader("ETag") }

    @Test
    fun `serves the cached bundle until it expires`() {
        val policy = repository.saveAndFlush(Policy("orders", "package authz", "{}"))
        val etag = fetchEtag()

        policy.rego = "package authz\n\ndefault allow := true"
        repository.saveAndFlush(policy)

        assertEquals(etag, fetchEtag())
    }

    @Test
    fun `does not cache unknown services`() {
        assertNull(fetchEtag())
        repository.saveAndFlush(Policy("orders", "package authz", "{}"))

        assertNotNull(fetchEtag())
    }
}
