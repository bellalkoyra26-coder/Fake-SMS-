package com.example.data

data class SmsTemplate(
    val id: String,
    val title: String,
    val companyName: String,
    val samplePhone: String,
    val body: String,
    val category: MessageCategory,
)

object SampleTemplates {
    val items: List<SmsTemplate> = listOf(
        SmsTemplate(
            id = "tpl_order",
            title = "অর্ডার কনফার্মেশন",
            companyName = "DemoShop",
            samplePhone = "01700000010",
            body = "আপনার নমুনা অর্ডার #1042 গ্রহণ করা হয়েছে। প্যাকেজিং সম্পন্ন হলে আপনাকে আবার জানানো হবে।",
            category = MessageCategory.ORDER,
        ),
        SmsTemplate(
            id = "tpl_delivery",
            title = "ডেলিভারি আপডেট",
            companyName = "QuickParcel",
            samplePhone = "01700000021",
            body = "আপনার ডেমো পার্সেলটি আজ দুপুর ২টার মধ্যে নির্ধারিত ঠিকানায় পৌঁছানোর জন্য প্রস্তুত রয়েছে।",
            category = MessageCategory.ORDER,
        ),
        SmsTemplate(
            id = "tpl_otp",
            title = "ওটিপি ইউআই ডেমো",
            companyName = "MyAppDemo",
            samplePhone = "01700000032",
            body = "আপনার ডেমো ভেরিফিকেশন কোড হলো 739154। এটি শুধুমাত্র লোকাল প্রিভিউ টেস্টের জন্য।",
            category = MessageCategory.OTP_DEMO,
        ),
        SmsTemplate(
            id = "tpl_offer",
            title = "মৌসুমি ছাড়",
            companyName = "BookCorner",
            samplePhone = "01700000045",
            body = "সপ্তাহান্তের বিশেষ অফার! নমুনা কুপন DEMO20 ব্যবহার করে নির্বাচিত বইয়ে ২০% ছাড় উপভোগ করুন।",
            category = MessageCategory.OFFER,
        ),
        SmsTemplate(
            id = "tpl_notice",
            title = "ইভেন্ট রিমাইন্ডার",
            companyName = "EventHub",
            samplePhone = "01700000058",
            body = "রিমাইন্ডার: আগামীকাল সকাল ১০টায় আপনার ডিজাইন ওয়ার্কশপ সেশন শুরু হবে। সময়মতো উপস্থিত থাকুন।",
            category = MessageCategory.NOTICE,
        ),
        SmsTemplate(
            id = "tpl_welcome",
            title = "স্বাগত বার্তা",
            companyName = "MyCompany",
            samplePhone = "01700000069",
            body = "স্বাগতম! MyCompany-তে যুক্ত হওয়ার জন্য ধন্যবাদ। এটি একটি লোকাল ডেমো এসএমএস প্রিভিউ।",
            category = MessageCategory.NOTICE,
        ),
    )
}
