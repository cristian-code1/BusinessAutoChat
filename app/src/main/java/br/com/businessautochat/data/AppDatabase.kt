package br.com.businessautochat.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import br.com.businessautochat.data.dao.*
import br.com.businessautochat.data.entity.*

@Database(
    entities = [
        Client::class,
        Product::class,
        QuickReply::class,
        AttendanceHistory::class,
        ScheduledMessage::class,
        Order::class,
        Opportunity::class,
        OpportunityHistory::class,
        FinanceEntry::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun productDao(): ProductDao
    abstract fun quickReplyDao(): QuickReplyDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun scheduledMessageDao(): ScheduledMessageDao
    abstract fun orderDao(): OrderDao
    abstract fun opportunityDao(): OpportunityDao
    abstract fun opportunityHistoryDao(): OpportunityHistoryDao
    abstract fun financeDao(): FinanceDao

    companion object {
        /** Migra oportunidades legadas sem remover nem alterar os produtos do catálogo. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `opportunities` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `vehicle` TEXT NOT NULL,
                    `modelYear` TEXT NOT NULL,
                    `overdueInstallments` INTEGER NOT NULL,
                    `settlementAmount` REAL NOT NULL,
                    `lender` TEXT NOT NULL,
                    `ownerName` TEXT NOT NULL,
                    `ownerPhone` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `notes` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL
                )""")
                // Apenas registros que correspondem ao formato criado pelo antigo formulário.
                db.execSQL("""INSERT INTO opportunities
                    (id, vehicle, modelYear, overdueInstallments, settlementAmount, lender,
                     ownerName, ownerPhone, status, notes, createdAt, updatedAt)
                    SELECT id,
                           CASE WHEN instr(name, ' — ') > 0 THEN substr(name, 1, instr(name, ' — ') - 1) ELSE name END,
                           CASE WHEN instr(name, ' — ') > 0 THEN substr(name, instr(name, ' — ') + 3) ELSE '' END,
                           stock, price, category,
                           trim(substr(description, length('Proprietário: ') + 1,
                               instr(description, ' | WhatsApp:') - length('Proprietário: ') - 1)),
                           trim(substr(description, instr(description, ' | WhatsApp:') + length(' | WhatsApp:'))),
                           'nova', '', createdAt, updatedAt
                    FROM products
                    WHERE description LIKE 'Proprietário:%| WhatsApp:%'
                      AND instr(description, ' | WhatsApp:') > 0""")
                // Os registros originais continuam em products como cópia de segurança.
            }
        }

        /** Adiciona vínculo opcional com cliente e histórico sem apagar oportunidades existentes. */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE opportunities ADD COLUMN clientId INTEGER")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `opportunity_history` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `opportunityId` INTEGER NOT NULL,
                    `eventType` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL
                )""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_opportunity_history_opportunityId` ON `opportunity_history` (`opportunityId`)")
                db.execSQL("""INSERT INTO opportunity_history (opportunityId, eventType, description, createdAt)
                    SELECT id, 'sistema', 'Oportunidade migrada para o funil comercial.', updatedAt FROM opportunities""")
            }
        }

        /** Cria o módulo financeiro sem alterar dados anteriores. */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `finance_entries` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `type` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `amount` REAL NOT NULL,
                    `status` TEXT NOT NULL,
                    `dueAt` INTEGER,
                    `paidAt` INTEGER,
                    `opportunityId` INTEGER,
                    `clientId` INTEGER,
                    `notes` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL
                )""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_entries_type` ON `finance_entries` (`type`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_entries_status` ON `finance_entries` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_entries_createdAt` ON `finance_entries` (`createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_entries_opportunityId` ON `finance_entries` (`opportunityId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_finance_entries_clientId` ON `finance_entries` (`clientId`)")
            }
        }

        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "business_auto_chat.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                .also { INSTANCE = it }
        }
    }
}
