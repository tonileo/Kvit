package hr.kvit.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["paidByMemberId"],
            // NO_ACTION, ne RESTRICT: provjera na kraju naredbe da kaskadno brisanje grupe prođe
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [Index("groupId"), Index("paidByMemberId")],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val description: String,
    val amountCents: Long,
    val paidByMemberId: Long,
    val date: Long,
)
