package com.example.data

import kotlinx.coroutines.flow.Flow

class MessageRepository(private val dao: MockMessageDao) {
    val allMessages: Flow<List<MockMessage>> = dao.observeAll()

    suspend fun insert(message: MockMessage): Long = dao.insert(message)

    suspend fun update(message: MockMessage) = dao.update(message)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            val samples = listOf(
                MockMessage(
                    recipientPhone = "01700000001",
                    companyName = "MyCompany",
                    messageBody = "স্বাগতম! এটি একটি লোকাল ডেমো এসএমএস প্রিভিউ। আপনার ডিজাইন ও উপস্থাপনার জন্য কাস্টম বার্তা তৈরি করুন।",
                    categoryKey = MessageCategory.NOTICE.key,
                    createdAtMillis = now - 12 * 60 * 1000L,
                ),
                MockMessage(
                    recipientPhone = "01700000002",
                    companyName = "DemoShop",
                    messageBody = "আপনার নমুনা অর্ডার #DS-2048 সফলভাবে নিশ্চিত হয়েছে। আনুমানিক ডেলিভারি সময়: আগামীকাল বিকাল ৫টা।",
                    categoryKey = MessageCategory.ORDER.key,
                    createdAtMillis = now - 54 * 60 * 1000L,
                ),
                MockMessage(
                    recipientPhone = "01700000003",
                    companyName = "EventHub",
                    messageBody = "ডেমো পাস কোড: 482910 (শুধুমাত্র ইউআই টেস্ট ও প্রিভিউ করার জন্য জেনারেটেড নমুনা কোড)।",
                    categoryKey = MessageCategory.OTP_DEMO.key,
                    createdAtMillis = now - 3 * 60 * 60 * 1000L,
                ),
            )
            samples.forEach { dao.insert(it) }
        }
    }
}
