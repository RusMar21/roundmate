package io.github.rusmar21.roundmate.identity.domain.session.repository

import io.github.rusmar21.roundmate.identity.domain.account.model.AccountId
import io.github.rusmar21.roundmate.identity.domain.session.model.Session
import io.github.rusmar21.roundmate.identity.domain.session.model.SessionId
import java.time.Instant
import java.util.UUID

interface SessionRepository {
    fun save(session: Session): SessionId

    fun revokeByAccountIdAndDeviceId(
        accountId: AccountId,
        deviceId: UUID,
        revokedAt: Instant,
    ): Int

    fun findById(id: SessionId): Session?
}
