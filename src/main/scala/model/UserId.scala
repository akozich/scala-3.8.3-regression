package model

import java.util.UUID

type UserId = UUID

object UserId {
  def apply(userId: String): UserId = UUID.fromString(userId)
  def randomUserId(): UserId = UUID.randomUUID()
}
