package io.github.rusmar21.roundmate.identity.infrastructure.jdbc

import io.github.rusmar21.roundmate.annotations.IntegrationTest
import io.github.rusmar21.roundmate.identity.domain.account.model.Account
import io.github.rusmar21.roundmate.identity.domain.account.model.AccountStatus
import io.github.rusmar21.roundmate.identity.domain.account.model.Email
import io.github.rusmar21.roundmate.identity.domain.account.model.PasswordHash
import io.github.rusmar21.roundmate.identity.domain.account.repository.AccountRepository
import io.github.rusmar21.roundmate.identity.domain.session.model.RefreshTokenHash
import io.github.rusmar21.roundmate.identity.domain.session.model.Session
import io.github.rusmar21.roundmate.identity.domain.session.repository.SessionRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.dao.DataIntegrityViolationException
import java.time.Instant
import java.util.UUID

@IntegrationTest
class JdbcSessionRepositoryTest(
    private val sessionRepository: SessionRepository,
    private val accountRepository: AccountRepository,
) {
    @Test
    fun `save session successfully`() {
        val session = createSession()

        val savedSessionId = sessionRepository.save(session)

        assertThat(savedSessionId).isNotNull()

        assertThat(sessionRepository.findById(savedSessionId)).isNotNull()
    }

    @Test
    fun `fail to save session with duplicate refresh token hash`() {
        val hash = RefreshTokenHash("duplicate-hash")

        sessionRepository.save(createSession(refreshTokenHash = hash))

        assertThrows<DataIntegrityViolationException> {
            sessionRepository.save(createSession(refreshTokenHash = hash))
        }
    }

    @Test
    fun `revoke session successfully`() {
        val sessionId = sessionRepository.save(createSession())
        val revokedAt = Instant.now().plusSeconds(60)
        val session = sessionRepository.findById(sessionId)

        sessionRepository.revokeByAccountIdAndDeviceId(
            accountId = session?.accountId!!,
            deviceId = session.deviceId,
            revokedAt = revokedAt,
        )

        assertThat(sessionRepository.findById(sessionId)?.revokedAt).isEqualTo(revokedAt)
    }

    private fun createSession(
        deviceId: UUID = UUID.randomUUID(),
        refreshTokenHash: RefreshTokenHash =
            RefreshTokenHash(UUID.randomUUID().toString()),
    ): Session {
        val accountId =
            accountRepository.save(
                Account(
                    email = Email("test@mail.ru"),
                    name = "Ivan",
                    surname = "Ivanov",
                    passwordHash = PasswordHash("password"),
                    status = AccountStatus.ACTIVE,
                ),
            )
        return Session(
            accountId = accountId,
            refreshToken = refreshTokenHash,
            deviceId = deviceId,
            expiresAt = Instant.now().plusSeconds(600),
        )
    }
}
