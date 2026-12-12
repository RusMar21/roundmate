package io.github.rusmar21.roundmate.identity.domain.session.model

import io.github.rusmar21.roundmate.identity.domain.account.model.AccountId
import java.time.Instant
import java.util.UUID

data class Session(
    val id: SessionId? = null,
    val accountId: AccountId,
    val refreshToken: RefreshTokenHash,
    val deviceId: UUID,
    val createdAt: Instant,
    val expiresAt: Instant,
    val revokedAt: Instant?,
)
