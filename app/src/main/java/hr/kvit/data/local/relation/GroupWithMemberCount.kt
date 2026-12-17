package hr.kvit.data.local.relation

data class GroupWithMemberCount(
    val id: Long,
    val name: String,
    val currency: String,
    val memberCount: Int,
)
