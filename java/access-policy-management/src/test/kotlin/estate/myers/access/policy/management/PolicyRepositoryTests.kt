package estate.myers.access.policy.management

import estate.myers.access.policy.management.entity.Policy
import estate.myers.access.policy.management.repository.PolicyRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@DataJpaTest
class PolicyRepositoryTests @Autowired constructor(
    private val repository: PolicyRepository,
    private val jdbc: JdbcTemplate,
) {
    @Test
    fun `new policy defaults to deny all with empty roles`() {
        val saved = repository.saveAndFlush(Policy())
        val found = repository.findById(assertNotNull(saved.id)).get()
        assertEquals(Policy.DENY_ALL_REGO, found.rego)
        assertEquals("{}", found.roles.replace(" ", ""))
    }

    @Test
    fun `database defaults apply when columns are omitted`() {
        jdbc.update("insert into policies (id) values (random_uuid())")
        val rego = jdbc.queryForObject("select rego from policies", String::class.java)
        val roles = jdbc.queryForObject("select cast(roles as varchar) from policies", String::class.java)
        assertEquals(Policy.DENY_ALL_REGO, rego)
        assertEquals("{}", roles)
    }

    @Test
    fun `saves policy with v7 uuid and timestamps`() {
        val saved = repository.saveAndFlush(
            Policy(rego = "package authz\ndefault allow := false", roles = """{"admin":["read","write"]}"""),
        )
        assertEquals(7, assertNotNull(saved.id).version())
        assertNotNull(saved.createdAt)
        val firstUpdate = assertNotNull(saved.updatedAt)

        Thread.sleep(5)
        saved.rego = "package authz\ndefault allow := true"
        val updated = repository.saveAndFlush(saved)
        assertTrue(assertNotNull(updated.updatedAt) > firstUpdate)
    }
}
