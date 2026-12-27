package estate.myers.access.policy.management

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.request
import java.util.zip.GZIPInputStream
import kotlin.test.assertEquals

@SpringBootTest(properties = ["spring.cache.type=none"])
@AutoConfigureMockMvc
class BundleControllerTests @Autowired constructor(
    private val mvc: MockMvc,
    private val repository: PolicyRepository,
) {
    @AfterEach
    fun cleanUp() = repository.deleteAll()

    private fun fetch(service: String, etag: String? = null) = mvc.perform(
        get("/bundles/{service}", service).with(user("opa"))
            .apply { etag?.let { header("If-None-Match", it) } },
    ).andExpect(request().asyncStarted()).andReturn().let { mvc.perform(asyncDispatch(it)).andReturn().response }

    @Test
    fun `serves the service policy as a gzipped tarball`() {
        repository.saveAndFlush(Policy("orders", "package authz", """{"admin":["read"]}"""))

        val response = fetch("orders")

        assertEquals(200, response.status)
        assertEquals("application/gzip", response.contentType)
        val files = TarArchiveInputStream(GZIPInputStream(response.contentAsByteArray.inputStream())).use { tar ->
            generateSequence { tar.nextEntry }.associate { it.name to tar.readBytes().decodeToString() }
        }
        assertEquals("package authz", files["policy.rego"])
        assertEquals("""{"roles":{"admin":["read"]}}""", files["data.json"])
        assertEquals("""{"revision":${response.getHeader("ETag")}}""", files[".manifest"])
    }

    @Test
    fun `returns 304 until the policy changes`() {
        val policy = repository.saveAndFlush(Policy("orders", "package authz", "{}"))
        val etag = fetch("orders").getHeader("ETag")

        assertEquals(304, fetch("orders", etag).status)

        policy.rego = "package authz\n\ndefault allow := true"
        repository.saveAndFlush(policy)
        assertEquals(200, fetch("orders", etag).status)
    }

    @Test
    fun `returns 404 for an unknown service`() {
        val response = fetch("missing")
        assertEquals(404, response.status)
        assertEquals("application/problem+json", response.contentType)
    }

    @Test
    fun `accepts the configured basic auth credentials`() {
        val result = mvc.perform(get("/bundles/missing").with(httpBasic("opa", "opa-secret"))).andReturn()
        assertEquals(404, mvc.perform(asyncDispatch(result)).andReturn().response.status)
    }

    @Test
    fun `rejects anonymous requests`() {
        assertEquals(401, mvc.perform(get("/bundles/orders")).andReturn().response.status)
    }
}
