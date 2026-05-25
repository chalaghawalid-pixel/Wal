package com.example.ui.game

data class SpaceSkin(
    val id: Int,
    val nameAr: String,
    val cost: Int,
    val primaryColor: Long,   // ARGB Hex
    val secondaryColor: Long, // ARGB Hex
    val descriptionAr: String,
    val techStatsAr: String
)

object SkinsCatalog {
    val skinsList = listOf(
        SpaceSkin(
            id = 0,
            nameAr = "سيف الكوزموس (الافتراضية)",
            cost = 0,
            primaryColor = 0xFF00E5FF,   // High-voltage electric cyan
            secondaryColor = 0xFFECEFF1, // Stellar space silver
            descriptionAr = "المركبة الهجومية القياسية لأسطول جالاكسي الفضائي للمبتدئين.",
            techStatsAr = "السرعة: متوازنة | الدرع: قياسي"
        ),
        SpaceSkin(
            id = 1,
            nameAr = "حارس الإعصار الكوني",
            cost = 150,
            primaryColor = 0xFFFFD600,   // Nuclear sun yellow
            secondaryColor = 0xFFFF6D00, // Magnetic orange glow
            descriptionAr = "مركبة مدرعة ثقيلة، ملقبة بـ دمر النيازك، مصممة بأجنحة متباينة لمقاومة الصدمات.",
            techStatsAr = "السرعة: ثقيلة | الدرع: معزز +20%"
        ),
        SpaceSkin(
            id = 2,
            nameAr = "مدافع العنقاء المتوهج",
            cost = 300,
            primaryColor = 0xFFFF1744,   // Nebula crimson rose
            secondaryColor = 0xFFFF8A80, // Infra-red energy shields
            descriptionAr = "تصميم متناسق بمحركات هيدروجينية وتوربو نفاث لقتال حامي الوطيس.",
            techStatsAr = "السرعة: فائقة | الدرع: تكتيكي"
        ),
        SpaceSkin(
            id = 3,
            nameAr = "شبح الشفق القطبي (الأورورا)",
            cost = 500,
            primaryColor = 0xFF00E676,   // Neon radioactive green
            secondaryColor = 0xFFD500F9, // Pulsar electromagnetic violet
            descriptionAr = "المركبة النخبوية الأسرع والأكثر غموضاً بطلاء مركب لامتصاص إشارات الرادار المعادية.",
            techStatsAr = "السرعة: خارقة الصمت | الدرع: متقدم"
        )
    )

    fun getSkinById(id: Int): SpaceSkin {
        return skinsList.firstOrNull { it.id == id } ?: skinsList[0]
    }
}
