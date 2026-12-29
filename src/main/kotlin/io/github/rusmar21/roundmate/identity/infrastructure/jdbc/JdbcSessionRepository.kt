package io.github.rusmar21.roundmate.identity.infrastructure.jdbc

import io.github.rusmar21.roundmate.identity.domain.account.model.AccountId
import io.github.rusmar21.roundmate.identity.domain.session.model.RefreshTokenHash
import io.github.rusmar21.roundmate.identity.domain.session.model.Session
import io.github.rusmar21.roundmate.identity.domain.session.model.SessionId
import io.github.rusmar21.roundmate.identity.domain.session.repository.SessionRepository
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

@Repository
class JdbcSessionRepository(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
) : SessionRepository {
    override fun save(session: Session): SessionId {
        val id =
            jdbcTemplate.queryForObject(
                """
                INSERT INTO identity.session (account_id, refresh_token_hash, device_id, expires_at) 
                VALUES (:accountId, :refreshTokenHash, :deviceId, :expiresAt)
                RETURNING id
                """.trimIndent(),
                MapSqlParameterSource()
                    .addValue("accountId", session.accountId.value)
                    .addValue("refreshTokenHash", session.refreshToken.value)
                    .addValue("deviceId", session.deviceId)
                    .addValue("expiresAt", Timestamp.from(session.expiresAt))
                    .addValue("revokeAt", session.revokedAt?.let(Timestamp::from)),
                Long::class.java,
            )
        return SessionId(requireNotNull(id))
    }

    override fun revokeByAccountIdAndDeviceId(
        accountId: AccountId,
        deviceId: UUID,
        revokedAt: Instant,
    ): Int =
        jdbcTemplate.update(
            """
            UPDATE identity.session 
            SET revoked_at = :revokedAt
            WHERE account_id = :accountId
            and device_id = :deviceId
            and revoked_at IS NULL
            """.trimIndent(),
            MapSqlParameterSource()
                .addValue("accountId", accountId.value)
                .addValue("revokedAt", Timestamp.from(revokedAt))
                .addValue("deviceId", deviceId),
        )

    override fun findById(id: SessionId): Session? =
        jdbcTemplate
            .query(
                """
                SELECT id, account_id, refresh_token_hash, device_id, expires_at, revoked_at 
                FROM identity.session WHERE id = :id
                """.trimIndent(),
                mapOf("id" to id.value),
                sessionRowMapper,
            ).firstOrNull()

    private val sessionRowMapper =
        RowMapper { rs, _ ->
            Session(
                id = SessionId(rs.getLong("id")),
                accountId = AccountId(rs.getLong("account_id")),
                refreshToken = RefreshTokenHash(rs.getString("refresh_token_hash")),
                deviceId = rs.getObject("device_id", UUID::class.java),
                expiresAt = rs.getTimestamp("expires_at").toInstant(),
                revokedAt = rs.getTimestamp("revoked_at")?.toInstant(),
            )
        }
}
