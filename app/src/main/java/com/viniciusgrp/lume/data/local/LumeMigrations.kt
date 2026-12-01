package com.viniciusgrp.lume.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object LumeMigrations {
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE transactions ADD COLUMN installments_count INTEGER NOT NULL DEFAULT 1"
            )
            db.execSQL(
                "ALTER TABLE transactions ADD COLUMN installment_group_id TEXT"
            )
            db.execSQL(
                """
                UPDATE transactions
                SET installments_count = installment_total
                WHERE installment_total IS NOT NULL AND installment_total > 1
                """.trimIndent()
            )
            db.execSQL(
                "ALTER TABLE user_preferences ADD COLUMN biometric_lock INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL("ALTER TABLE captured_notifications ADD COLUMN installment_number INTEGER")
            db.execSQL("ALTER TABLE captured_notifications ADD COLUMN installments_count INTEGER")
            db.execSQL("ALTER TABLE captured_notifications ADD COLUMN installment_per_parcel INTEGER")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `subscriptions` (
                    `id` TEXT NOT NULL,
                    `user_id` TEXT NOT NULL,
                    `household_id` TEXT,
                    `scope` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `merchant` TEXT NOT NULL,
                    `billing_day` INTEGER NOT NULL,
                    `current_amount` TEXT NOT NULL,
                    `previous_amount` TEXT,
                    `category_name` TEXT NOT NULL,
                    `subcategory_name` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `created_at` INTEGER NOT NULL,
                    `updated_at` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `piggy_deposits` (
                    `id` TEXT NOT NULL,
                    `piggy_id` TEXT NOT NULL,
                    `user_id` TEXT NOT NULL,
                    `amount` TEXT NOT NULL,
                    `deposited_at` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }
}
