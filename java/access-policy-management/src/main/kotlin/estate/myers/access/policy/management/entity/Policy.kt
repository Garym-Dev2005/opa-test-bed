package estate.myers.access.policy.management.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.UpdateTimestamp
import org.hibernate.annotations.UuidGenerator
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "policies")
class Policy(
    @Column(nullable = false, columnDefinition = "clob")
    var rego: String = DENY_ALL_REGO,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    var roles: String = "{}",
) {
    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null

    companion object {
        const val DENY_ALL_REGO = "package authz\n\nimport rego.v1\n\ndefault allow := false\n"
    }
}
