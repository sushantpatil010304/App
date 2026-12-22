package com.ruko.focus.data.memes

import com.ruko.focus.data.prefs.RoastLevel
import java.util.Calendar
import kotlin.random.Random

/**
 * 100% offline Indian Meme & Hinglish Roast Engine.
 * Zero network calls, zero copyrighted image downloads — crisp original Hinglish cards
 * styled for Apple / Samsung One UI typography.
 */
data class MemeCard(
    val id: String,
    val tag: String,
    val emojiScene: String,
    val topCaption: String,
    val punchline: String,
    val ctaHint: String,
    val accentHex: Long,
    val level: RoastLevel,
    val minAttempt: Int = 1
)

object RoastEngine {

    val intentChips = listOf(
        "Reply to message",
        "Look something up",
        "Quick chai break",
        "Work / Study",
        "Bas bored hu"
    )

    val intentComebacks: Map<String, String> = mapOf(
        "Reply to message" to "Reply karke turant bahar aana, reels ki gali mein mat ghoom jaana.",
        "Look something up" to "Ek search karne ja rahe ho? Dekhna 40 min baad monkey video na dekh rahe ho.",
        "Quick chai break" to "Chai thandi hone se pehle wapas aa jaana. Focus wait kar raha hai.",
        "Work / Study" to "Respect! Kaam nipat jaye toh seedha close kar dena.",
        "Bas bored hu" to "Honesty ke 10/10 marks. Ab boredom ko paani pilao aur phone rakho."
    )

    val allMemes: List<MemeCard> = listOf(
        // ───────────── SANSKARI (Gentle, warm chai-buddy vibes) ─────────────
        MemeCard(
            id = "s1",
            tag = "CHAI CHECK",
            emojiScene = "☕😌",
            topCaption = "Ek saans le lo boss...",
            punchline = "Kya sach mein abhi %APP% zaroori hai, ya haath apne aap chal gaya?",
            ctaHint = "Chai piyo, focus karo",
            accentHex = 0xFF30D158,
            level = RoastLevel.SANSKARI,
            minAttempt = 1
        ),
        MemeCard(
            id = "s2",
            tag = "SUKOON MODE",
            emojiScene = "🧘✨",
            topCaption = "Dimag ko thoda aaram do",
            punchline = "2 minute ki shanti, %APP% ki 200 reels se zyada refreshing hoti hai.",
            ctaHint = "Wapas flow mein chalo",
            accentHex = 0xFF0A84FF,
            level = RoastLevel.SANSKARI,
            minAttempt = 1
        ),
        MemeCard(
            id = "s3",
            tag = "CALM REMINDER",
            emojiScene = "🌱🙏",
            topCaption = "Aaj ka future self bol raha hai:",
            punchline = "\"Bhai abhi thoda kaam kar le, shaam ko mast chill karenge.\"",
            ctaHint = "Respect future you",
            accentHex = 0xFF5E5CE6,
            level = RoastLevel.SANSKARI,
            minAttempt = 1
        ),
        MemeCard(
            id = "s4",
            tag = "RETRY #2",
            emojiScene = "🫖🤔",
            topCaption = "Dubaara mulaqaat ho gayi!",
            punchline = "Pichli baar bhi %APP% khola tha. Kuch naya mila ya wahi purana algorithm?",
            ctaHint = "Skip karo, aage badho",
            accentHex = 0xFFFF9F0A,
            level = RoastLevel.SANSKARI,
            minAttempt = 2
        ),
        MemeCard(
            id = "s5",
            tag = "GENTLE BRAKE",
            emojiScene = "🐢🎯",
            topCaption = "Dheere dheere sahi, par sahi disha mein",
            punchline = "Har baar jab tum wapas jaate ho, focus ki aadat thodi aur strong hoti hai.",
            ctaHint = "Ek aur jeet",
            accentHex = 0xFF30D158,
            level = RoastLevel.SANSKARI,
            minAttempt = 3
        ),

        // ───────────── DESI MOM (Classic household guilt-trip) ─────────────
        MemeCard(
            id = "m1",
            tag = "MUMMY ALERT",
            emojiScene = "👀🩴",
            topCaption = "Aag lage is phone ko!",
            punchline = "Jab dekho %APP% khol ke baith jaate ho. Paani piya? Kaam hua?",
            ctaHint = "Phone side rakho warna...",
            accentHex = 0xFFFF9F0A,
            level = RoastLevel.DESI_MOM,
            minAttempt = 1
        ),
        MemeCard(
            id = "m2",
            tag = "SHARMA JI KA BETA",
            emojiScene = "📚😤",
            topCaption = "Sharma ji ke bete ko dekha?",
            punchline = "Woh notification band karke career bana raha hai, aur tum %APP% dekh rahe ho!",
            ctaHint = "Taana mat khao",
            accentHex = 0xFFFF6B35,
            level = RoastLevel.DESI_MOM,
            minAttempt = 1
        ),
        MemeCard(
            id = "m3",
            tag = "5 MINUTE SCAM",
            emojiScene = "⏰🤨",
            topCaption = "\"Bas 5 minute dekhunga\"",
            punchline = "Beta, tumhara 5 minute mere 'subah 6 baje uthunga' jaisa jhooth hai.",
            ctaHint = "Sach mein band karo",
            accentHex = 0xFF0A84FF,
            level = RoastLevel.DESI_MOM,
            minAttempt = 1
        ),
        MemeCard(
            id = "m4",
            tag = "RETRY DETECTED",
            emojiScene = "🙄🩴",
            topCaption = "PHIR SE %APP%?!",
            punchline = "Abhi toh band kiya tha! Kya usmein sona chhupa ke rakha hai?",
            ctaHint = "Chupchap wapas chalo",
            accentHex = 0xFFFF453A,
            level = RoastLevel.DESI_MOM,
            minAttempt = 2
        ),
        MemeCard(
            id = "m5",
            tag = "PAPA SE SHIKAYAT",
            emojiScene = "🚨👨‍👧",
            topCaption = "Ab toh limit cross ho gayi!",
            punchline = "Teesri baar %APP%! Ab aaram se baith ke socho — ye screen kya de rahi hai?",
            ctaHint = "Buzurgon ki suno",
            accentHex = 0xFFFF453A,
            level = RoastLevel.DESI_MOM,
            minAttempt = 3
        ),
        MemeCard(
            id = "m6",
            tag = "CLASSIC TAANA",
            emojiScene = "🤦‍♀️📱",
            topCaption = "Sar dard, aankhein kharab...",
            punchline = "Har cheez ka ilaj ek hi hai — pehle ye %APP% band karo!",
            ctaHint = "Mummy was right",
            accentHex = 0xFFBF5AF2,
            level = RoastLevel.DESI_MOM,
            minAttempt = 1
        ),

        // ───────────── BRUTAL DOST (Peak hostel / savage Hinglish) ─────────────
        MemeCard(
            id = "b1",
            tag = "REALITY CHECK",
            emojiScene = "🤡📉",
            topCaption = "Ye sab kya dekh raha hai bhai?",
            punchline = "Bank balance aur skills dono loading pe hain, aur tu %APP% refresh kar raha hai.",
            ctaHint = "Apna aura bacha le",
            accentHex = 0xFFFF453A,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 1
        ),
        MemeCard(
            id = "b2",
            tag = "THARA BHAI FOCUS",
            emojiScene = "💀🔥",
            topCaption = "Itna scroll karke kya mila?",
            punchline = "Na crorepati bana, na six-pack aaya, bas thumb ka cardio ho gaya!",
            ctaHint = "Seedha home ja",
            accentHex = 0xFFFF6B35,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 1
        ),
        MemeCard(
            id = "b3",
            tag = "BRO REALLY?",
            emojiScene = "🫠📱",
            topCaption = "Algorithm jeet raha hai...",
            punchline = "Multibillion-dollar engineers ne tere dopamine ko gulam bana liya hai. Fight back!",
            ctaHint = "System hila de",
            accentHex = 0xFF5E5CE6,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 1
        ),
        MemeCard(
            id = "b4",
            tag = "DOBARA PAKDA GAYA",
            emojiScene = "🚨🤡",
            topCaption = "Waah mere Sher! Phir aa gaya!",
            punchline = "Itni consistency agar gym ya padhai mein hoti toh aaj LinkedIn pe gyaan de raha hota.",
            ctaHint = "Back button daba",
            accentHex = 0xFFFF453A,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 2
        ),
        MemeCard(
            id = "b5",
            tag = "ULTIMATE ROAST",
            emojiScene = "🫡⚰️",
            topCaption = "Attempt #3+ — Legend Level!",
            punchline = "Bas kar bhai, ab %APP% ko bhi tujhpe daya aa rahi hai. Ja paani pi aur kaam nipta.",
            ctaHint = "RIP distraction",
            accentHex = 0xFFFF2D55,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 3
        ),
        MemeCard(
            id = "b6",
            tag = "HOSTEL WISDOM",
            emojiScene = "🧠⚡",
            topCaption = "Ruk ja mere bhai...",
            punchline = "Ek reel dekhne jayega, aur jab hosh aayega tab zindagi ke 47 minute gayab honge.",
            ctaHint = "Trap se bhaag",
            accentHex = 0xFFFF9F0A,
            level = RoastLevel.BRUTAL_DOST,
            minAttempt = 1
        )
    )

    private val lateNightCard = MemeCard(
        id = "night",
        tag = "RAAT KA CHAKKAR",
        emojiScene = "🦉🌙",
        topCaption = "Itni raat ko %APP%?",
        punchline = "Subah alarm bajte hi jo regret aayega na, woh full HD mein hoga. So ja bhai!",
        ctaHint = "Goodnight, phone rakh",
        accentHex = 0xFF5E5CE6,
        level = RoastLevel.DESI_MOM,
        minAttempt = 1
    )

    private val focusSessionCard = MemeCard(
        id = "focus_guard",
        tag = "FOCUS MODE ON",
        emojiScene = "🎯🛡️",
        topCaption = "Gaddari korbe?",
        punchline = "Abhi tune khud Focus Session lagaya tha! Goal: \"%GOAL%\". %APP% baad mein bhi rahega.",
        ctaHint = "Goal pe wapas chal",
        accentHex = 0xFF0A84FF,
        level = RoastLevel.BRUTAL_DOST,
        minAttempt = 1
    )

    fun pickMeme(
        level: RoastLevel,
        attemptNumber: Int,
        appName: String,
        focusSessionActive: Boolean,
        focusGoal: String,
        seed: Int = Random.nextInt()
    ): MemeCard {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isLateNight = hour >= 23 || hour < 4

        val raw = when {
            focusSessionActive && focusGoal.isNotBlank() && (attemptNumber >= 2 || kotlin.math.abs(seed) % 2 == 0) -> {
                focusSessionCard
            }
            isLateNight && kotlin.math.abs(seed) % 3 == 0 -> {
                lateNightCard
            }
            else -> {
                val levelPool = allMemes.filter { it.level == level }
                val escalated = levelPool.filter {
                    if (attemptNumber >= 3) it.minAttempt >= 2 else it.minAttempt <= attemptNumber
                }
                val finalPool = escalated.ifEmpty { levelPool }
                finalPool[kotlin.math.abs(seed) % finalPool.size]
            }
        }

        return raw.copy(
            topCaption = raw.topCaption.replace("%APP%", appName),
            punchline = raw.punchline
                .replace("%APP%", appName)
                .replace("%GOAL%", focusGoal.ifBlank { "Deep Work" })
        )
    }

    fun calculatePauseSeconds(
        baseSeconds: Int,
        attemptNumber: Int,
        focusSessionActive: Boolean
    ): Int {
        val effectiveAttempt = if (focusSessionActive) attemptNumber + 1 else attemptNumber
        val multiplier = when (effectiveAttempt) {
            1 -> 1
            2 -> 2
            3 -> 4
            else -> 6
        }
        return (baseSeconds * multiplier).coerceAtMost(60)
    }

    fun getDailyReceiptLine(resisted: Int, totalUrges: Int, minutesSaved: Int): String {
        if (totalUrges == 0) return "Aaj toh full monk mode chal raha hai! Ek bhi urge nahi aaya."
        val ratio = resisted.toFloat() / totalUrges.toFloat()
        return when {
            ratio >= 0.8f -> "Legendary discipline boss! ~$minutesSaved min bacha liye. Sharma ji proud honge."
            ratio >= 0.5f -> "Solid control! Aadhe se zyada traps dodge kiye (~$minutesSaved min saved)."
            resisted > 0 -> "Acchi shuruaat! $resisted baar phone jeetne nahi diya. Kal aur better karenge."
            else -> "Aaj algorithm heavy tha bhai. Koi na — kal phir fight back!"
        }
    }

    fun getPassOptions(focusSessionActive: Boolean): List<Int> {
        return if (focusSessionActive) listOf(1, 2, 5) else listOf(2, 5, 10, 15)
    }
}
