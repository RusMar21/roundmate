package io.github.rusmar21.roundmate.identity.util

import io.github.rusmar21.roundmate.identity.domain.session.model.Session
import io.github.rusmar21.roundmate.identity.exception.InvalidFieldFormatException
import java.time.Instant

fun String.normalizeAndValidate(): String {
    require(this.trim().isNotBlank()) { throw InvalidFieldFormatException() }
    return this.trim()
}

fun Session.isExpired(now: Instant): Boolean = now >= expiresAt

fun Session.isRevoked(): Boolean = revokedAt != null

fun Session.isActive(now: Instant): Boolean = !isExpired(now) && !isRevoked()
