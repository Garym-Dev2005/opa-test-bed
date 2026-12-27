package estate.myers.access.policy.management

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@DataJpaTest
class PolicyRepositoryTests @Autowired constructor(
    private val repository: PolicyRepository,
    private val jdbc: JdbcTemplate,
) {
    @Test
    fun `saves policy with empty roles`() {
        val saved = repository.saveAndFlush(Policy(service = "orders", rego = "package authz", roles = "{}"))
        val found = repository.findById(assertNotNull(saved.id)).get()
        assertEquals("orders", found.service)
        assertEquals("package authz", found.rego)
        assertEquals("{}", found.roles.replace(" ", ""))
    }

    @Test
    fun `database defaults apply when columns are omitted`() {
        jdbc.update("insert into policy (id, service, revision) values (random_uuid(), 'orders', random_uuid())")
        val rego = jdbc.queryForObject("select rego from policy", String::class.java)
        val roles = jdbc.queryForObject("select cast(roles as varchar) from policy", String::class.java)
        assertEquals("package authz\n\nimport rego.v1\n\ndefault allow := false\n", rego)
        assertEquals("{}", roles)
    }

    @Test
    fun `saves policy with v7 uuid and timestamps`() {
        val saved = repository.saveAndFlush(
            Policy(service = "orders", rego = "package authz\ndefault allow := false", roles = """{"admin":["read","write"]}"""),
        )
        assertEquals(7, assertNotNull(saved.id).version())
        assertNotNull(saved.createdAt)
        val firstUpdate = assertNotNull(saved.updatedAt)

        val firstRevision = saved.revision
        assertEquals(7, firstRevision.version())

        Thread.sleep(5)
        saved.rego = "package authz\ndefault allow := true"
        val updated = repository.saveAndFlush(saved)
        assertTrue(assertNotNull(updated.updatedAt) > firstUpdate)
        val stored = repository.findById(assertNotNull(updated.id)).get()
        assertNotEquals(firstRevision, stored.revision)
    }
}
