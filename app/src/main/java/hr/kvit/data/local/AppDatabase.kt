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
    version = 3,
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE `paid_transfers_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`groupId` INTEGER NOT NULL, `fromMemberId` INTEGER NOT NULL, `toMemberId` INTEGER NOT NULL, " +
                        "`amountCents` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`groupId`) REFERENCES `groups`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `paid_transfers_new` (`id`, `groupId`, `fromMemberId`, `toMemberId`, `amountCents`, `createdAt`) " +
                        "SELECT `id`, `groupId`, `fromMemberId`, `toMemberId`, `amountCents`, " +
                        "CAST(strftime('%s','now') AS INTEGER) * 1000 FROM `paid_transfers`"
                )
                db.execSQL("DROP TABLE `paid_transfers`")
                db.execSQL("ALTER TABLE `paid_transfers_new` RENAME TO `paid_transfers`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_paid_transfers_groupId` ON `paid_transfers` (`groupId`)")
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
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
