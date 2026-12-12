package io.github.rusmar21.roundmate.identity.infrastructure.jdbc

import io.github.rusmar21.roundmate.identity.domain.account.model.AccountId
import io.github.rusmar21.roundmate.identity.domain.session.model.Session
import io.github.rusmar21.roundmate.identity.domain.session.repository.SessionRepository
import java.time.Instant
import java.util.UUID

class JdbcSessionRepository : SessionRepository {
    override fun save(session: Session): Session {
        TODO("Not yet implemented")
    }

    override fun revokeByAccountIdAndDeviceId(
        accountId: AccountId,
        deviceId: UUID,
        revokedAt: Instant,
    ): Int {
        TODO("Not yet implemented")
    }
}
