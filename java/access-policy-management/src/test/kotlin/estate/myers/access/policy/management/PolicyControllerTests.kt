package estate.myers.access.policy.management

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@SpringBootTest
@AutoConfigureMockMvc
class PolicyControllerTests @Autowired constructor(
    private val mvc: MockMvc,
    private val repository: PolicyRepository,
) {
    @AfterEach
    fun cleanUp() = repository.deleteAll()

    private fun send(request: MockHttpServletRequestBuilder) =
        mvc.perform(request.with(httpBasic("opa", "opa-secret"))).andReturn().let {
            if (it.request.isAsyncStarted) mvc.perform(asyncDispatch(it)).andReturn().response else it.response
        }

    private fun putPolicy(body: String) =
        send(put("/policies/billing").contentType(MediaType.APPLICATION_JSON).content(body))

    @Test
    fun `updates a policy and evicts the cached bundle`() {
        repository.saveAndFlush(Policy("billing", "package authz", "{}"))
        val etag = send(get("/bundles/billing")).getHeader("ETag")

        assertEquals(200, putPolicy("""{"rego":"package authz\n\ndefault allow := true","roles":{}}""").status)

        assertEquals(1, repository.count())
        assertNotEquals(etag, send(get("/bundles/billing")).getHeader("ETag"))
    }

    @Test
    fun `does not create a missing policy`() {
        val response = putPolicy("""{"rego":"package authz","roles":{}}""")
        assertEquals(404, response.status)
        assertEquals("application/problem+json", response.contentType)
        assertContains(response.contentAsString, "No resource found at /policies/billing")
        assertEquals(0, repository.count())
    }

    @Test
    fun `rejects a body without rego or with non-object roles`() {
        assertEquals(400, putPolicy("""{"roles":{}}""").status)
        assertEquals(400, putPolicy("""{"rego":"package authz","roles":[]}""").status)
        assertEquals(0, repository.count())
    }

    @Test
    fun `explains why a body was rejected`() {
        val malformed = putPolicy("""{"rego":"package authz","roles":{""")
        assertEquals(400, malformed.status)
        assertContains(malformed.contentAsString, "Request body is not valid JSON")

        val wrongType = putPolicy("""{"rego":"package authz","roles":"{}"}""")
        assertEquals(400, wrongType.status)
        assertContains(wrongType.contentAsString, "an object")
    }
}
