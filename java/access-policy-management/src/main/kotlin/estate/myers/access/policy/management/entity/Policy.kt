package estate.myers.access.policy.management.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.UpdateTimestamp
import org.hibernate.annotations.UuidGenerator
import org.hibernate.id.uuid.UuidVersion7Strategy
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "policy")
class Policy(
    @Column(nullable = false, columnDefinition = "clob")
    var service: String,

    @Column(nullable = false, columnDefinition = "clob")
    var rego: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    var roles: String,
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

    /** OPA bundle revision, replaced on construction and every update made through JPA. */
    @Column(nullable = false)
    var revision: UUID = nextRevision()
        protected set

    @PreUpdate
    fun newRevision() {
        revision = nextRevision()
    }

    private fun nextRevision(): UUID = UuidVersion7Strategy.INSTANCE.generateUuid(null)
}
