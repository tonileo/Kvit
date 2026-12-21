package hr.kvit.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import hr.kvit.data.local.dao.ExpenseDao
import hr.kvit.data.local.dao.GroupDao
import hr.kvit.data.local.dao.MemberDao
import hr.kvit.data.local.dao.PaidTransferDao
import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.ExpenseShareEntity
import hr.kvit.data.local.entity.GroupEntity
import hr.kvit.data.local.entity.MemberEntity
import hr.kvit.data.local.entity.PaidTransferEntity

@Database(
    entities = [
        GroupEntity::class,
        MemberEntity::class,
        ExpenseEntity::class,
        ExpenseShareEntity::class,
        PaidTransferEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun memberDao(): MemberDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun paidTransferDao(): PaidTransferDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `paid_transfers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`groupId` INTEGER NOT NULL, `fromMemberId` INTEGER NOT NULL, `toMemberId` INTEGER NOT NULL, " +
                        "`amountCents` INTEGER NOT NULL, FOREIGN KEY(`groupId`) REFERENCES `groups`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_paid_transfers_groupId` ON `paid_transfers` (`groupId`)")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_paid_transfers_groupId_fromMemberId_toMemberId_amountCents` " +
                        "ON `paid_transfers` (`groupId`, `fromMemberId`, `toMemberId`, `amountCents`)"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kvit.db",
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
