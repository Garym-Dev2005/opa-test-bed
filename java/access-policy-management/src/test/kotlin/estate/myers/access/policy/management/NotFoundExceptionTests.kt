package estate.myers.access.policy.management

import estate.myers.access.policy.management.exception.NotFoundException
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NotFoundExceptionTests {
    @Test
    fun `builds an encoded path from the template and variables`() {
        assertEquals("/policies/my%20service?v=1", NotFoundException("/policies/{service}?v={v}", "my service", 1).path)
    }

    @Test
    fun `rejects a template that is not an absolute path`() {
        listOf("", "policies", "http://host/policies", "//host/policies", "/a#b").forEach {
            assertFailsWith<IllegalArgumentException>(it) { NotFoundException(it) }
        }
    }

    @Test
    fun `rejects the wrong number of uri variables`() {
        assertFailsWith<IllegalArgumentException> { NotFoundException("/policies/{service}") }
        assertFailsWith<IllegalArgumentException> { NotFoundException("/policies", "orders") }
    }
}
