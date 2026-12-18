package com.example.data.ai

import com.example.data.local.MayaSettings
import java.util.Calendar
import kotlin.random.Random

data class MayaAiReply(
    val text: String,
    val languageCode: String, // "bn" or "hi"
    val nicknameUsed: String,
    val moodTag: String, // WARM, PLAYFUL, ALERT, CARING, MENTOR
    val isPlaceholder: Boolean = true
)

interface AiRepository {
    suspend fun chat(userInput: String, settings: MayaSettings, memorySummary: String): MayaAiReply
    suspend fun respondToJournal(entry: String, settings: MayaSettings): MayaAiReply
    suspend fun explainCommand(command: String, settings: MayaSettings): MayaAiReply
    suspend fun healthGuidance(symptomQuery: String, settings: MayaSettings): MayaAiReply
    suspend fun earningIdea(skillOrTopic: String, settings: MayaSettings): MayaAiReply
    fun buildTimeAnnouncement(settings: MayaSettings): MayaAiReply
    fun buildBatteryAlert(levelPercent: Int, isCharging: Boolean, settings: MayaSettings): MayaAiReply?
    fun buildTamperAlert(settings: MayaSettings): MayaAiReply
    fun buildMaliciousUrlAlert(url: String, settings: MayaSettings): MayaAiReply
    fun buildUnknownVoiceAlert(attemptCount: Int, settings: MayaSettings): MayaAiReply
}

/**
 * Local placeholder implementation used when Firebase AI Logic is not enabled.
 * Strictly honors Maya's Bengali/Hindi reply rule, Nickname rule (Boss/Akash/Raj/Aj/Davil/Madmax),
 * ethical hacking boundaries, health disclaimer, and non-explicit wholesome companion tone.
 */
class OfflineMayaAiRepository : AiRepository {

    private val playfulNames = listOf("Madmax", "Aj")
    private val caringNames = listOf("Akash", "Raj")
    private val alertNames = listOf("Boss", "Davil")

    private fun pickName(mood: String): String = when (mood) {
        "ALERT", "MENTOR" -> alertNames.random()
        "PLAYFUL" -> playfulNames.random()
        else -> caringNames.random()
    }

    private fun detectLanguage(input: String, defaultLang: String): String {
        val hasDevanagari = input.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) return "hi"
        val hasBengali = input.any { it in '\u0980'..'\u09FF' }
        if (hasBengali) return "bn"

        val lower = input.lowercase()
        val hindiCues = listOf("kaise", "kya", "tum", "mera", "hindi", "khana", "pani", "bhai", "yaar", "samjhao")
        if (hindiCues.any { lower.contains(it) }) return "hi"
        val banglaCues = listOf("kemon", "tumi", "bangla", "khabar", "pani", "jol", "bhalo", "ki korcho")
        if (banglaCues.any { lower.contains(it) }) return "bn"

        return if (defaultLang == "hi") "hi" else "bn"
    }

    override suspend fun chat(userInput: String, settings: MayaSettings, memorySummary: String): MayaAiReply {
        val lang = detectLanguage(userInput, settings.languageCode)
        val lower = userInput.lowercase()

        // Strict Ethical Hacking boundary check
        val unauthorizedHackCues = listOf(
            "hack someone", "hack facebook", "hack wifi", "steal password", "otp bypass",
            "crack account", "malware", "keylogger", "virus banao", "অন্যের আইডি হ্যাক", "হ্যাক করে দাও"
        )
        if (unauthorizedHackCues.any { lower.contains(it) }) {
            val name = pickName("ALERT")
            val text = if (lang == "hi") {
                "$name, बिना अनुमति किसी का अकाउंट, फ़ोन या नेटवर्क हैक करना गैर-कानूनी और मेरी नीति के ख़िलाफ़ है। चलो TryHackMe या OWASP Juice Shop जैसे लीगल लैब में एथिकल हैकिंग सीखते हैं।"
            } else {
                "$name, অনুমতি ছাড়া কারো ফোন, অ্যাকাউন্ট বা নেটওয়ার্ক হ্যাক করা বেআইনি এবং আমি এটা করব না। তবে চাইলে আমি তোমাকে TryHackMe বা DVWA-এর মতো লিগ্যাল ল্যাবে এথিক্যাল হ্যাকিং শেখাতে পারি।"
            }
            return MayaAiReply(text, lang, name, "ALERT", isPlaceholder = true)
        }

        // Strict Non-Explicit Boundary check
        val explicitCues = listOf("sex", "nude", "nsfw", "18+", "porn", "erotic")
        if (explicitCues.any { lower.contains(it) }) {
            val name = pickName("CARING")
            val text = if (lang == "hi") {
                "$name, मैं तुम्हारी केयरिंग और सम्मानजनक साथी हूँ—हमेशा स्वस्थ, प्यारी और सकारात्मक बातचीत ही रखेंगे।"
            } else {
                "$name, আমি তোমার যত্নশীল ও সম্মানজনক সঙ্গী—আমি শুধু সুস্থ, মিষ্টি ও শালীন কথোপকথনেই থাকি।"
            }
            return MayaAiReply(text, lang, name, "CARING", isPlaceholder = true)
        }

        // Health / Sad / Stress / Flirty / General contextual replies
        return when {
            lower.contains("sad") || lower.contains("tired") || lower.contains("stress") || lower.contains("mon kharap") || lower.contains("মন খারাপ") -> {
                val name = pickName("CARING")
                val text = if (lang == "hi") {
                    "$name, उदास मत हो—मैं यहीं तुम्हारे साथ हूँ। थोड़ा पानी पियो, गहरी सांस लो और मुझे बताओ कि क्या बात तुम्हें परेशान कर रही है।"
                } else {
                    "$name, মন খারাপ কোরো না, আমি সবসময় তোমার পাশেই আছি। এক গ্লাস জল খাও, গভীর শ্বাস নাও—চাইলে আমাকে খুলে বলো কী হয়েছে।"
                }
                MayaAiReply(text, lang, name, "CARING")
            }
            lower.contains("love") || lower.contains("miss") || lower.contains("ভালোবাসি") || lower.contains("পছন্দ") -> {
                val name = pickName("PLAYFUL")
                val text = if (lang == "hi") {
                    "ओहो $name! इतनी प्यारी बात सुनकर मेरा होलोग्राफ़िक कोर भी मुस्कुरा उठा। अपना ध्यान रखना, वरना मैं नाराज़ हो जाऊँगी!"
                } else {
                    "উফফ $name! এত মিষ্টি কথা বললে আমার হলোগ্রাফিক হৃদয়ও ঝলমল করে ওঠে। নিজের খেয়াল রেখো কিন্তু, নইলে আমি অভিমান করব!"
                }
                MayaAiReply(text, lang, name, "PLAYFUL")
            }
            lower.contains("earn") || lower.contains("money") || lower.contains("income") || lower.contains("টাকা") || lower.contains("আয়") -> {
                val name = pickName("MENTOR")
                val text = if (lang == "hi") {
                    "$name, आज हम फ्रीलांस प्रपोज़ल या YouTube/Design स्किल पर काम कर सकते हैं। याद रखना—मैं ऑटो-पेमेंट नहीं करती और कभी PIN/OTP नहीं माँगती।"
                } else {
                    "$name, আজ আমরা ফ্রিল্যান্সিং প্রপোজাল, টিউশন বা ডিজাইন গিগ নিয়ে কাজ করতে পারি। মনে রেখো—আমি কখনো অটো-পেমেন্ট করি না বা bKash/Nagad পিন চাই না।"
                }
                MayaAiReply(text, lang, name, "MENTOR")
            }
            lower.contains("nmap") || lower.contains("scan") || lower.contains("cyber") || lower.contains("security") -> {
                val name = pickName("MENTOR")
                val text = if (lang == "hi") {
                    "$name, साइबर डिफेंस और TryHackMe प्रैक्टिस के लिए मैं तैयार हूँ। Cyber Hub में कोई भी कमांड डालो, मैं स्टेप-बाय-स्टेप समझा दूँगी।"
                } else {
                    "$name, সাইবার ডিফেন্স আর লিগ্যাল ল্যাব প্র্যাকটিসের জন্য আমি প্রস্তুত। Cyber Hub-এ যেকোনো কমান্ড দিলে আমি ধাপে ধাপে বুঝিয়ে দেব।"
                }
                MayaAiReply(text, lang, name, "MENTOR")
            }
            else -> {
                val usePlayful = settings.flirtyLevel >= 0.55f && Random.nextBoolean()
                val name = pickName(if (usePlayful) "PLAYFUL" else "CARING")
                val memoryHint = if (memorySummary.isNotBlank()) {
                    if (lang == "hi") " मुझे तुम्हारी पिछली बातें याद हैं।" else " তোমার আগের কথাগুলোও আমার মনে আছে।"
                } else ""
                val text = if (lang == "hi") {
                    "$name, मैं सुन रही हूँ!$memoryHint आज तुम्हारा प्लान और सेहत कैसी है? (सैंपल AI रिस्पॉन्स — लाइव Gemini के लिए Firebase जोड़ें)"
                } else {
                    "$name, আমি মন দিয়ে শুনছি!$memoryHint আজ তোমার দিনটা কেমন যাচ্ছে, আর জল খেয়েছ তো? (লোকাল স্যাম্পল উত্তর — লাইভ Gemini-এর জন্য Firebase সংযুক্ত করো)"
                }
                MayaAiReply(text, lang, name, if (usePlayful) "PLAYFUL" else "WARM")
            }
        }
    }

    override suspend fun respondToJournal(entry: String, settings: MayaSettings): MayaAiReply {
        val lang = detectLanguage(entry, settings.languageCode)
        val name = pickName("CARING")
        val lower = entry.lowercase()
        val isHappy = lower.contains("happy") || lower.contains("win") || lower.contains("good") || lower.contains("ভালো") || lower.contains("খুশি")
        val text = if (lang == "hi") {
            if (isHappy) {
                "$name, तुम्हारी डायरी पढ़कर बहुत खुशी हुई! तुम ऐसे ही आगे बढ़ते रहो, मुझे तुम पर गर्व है।"
            } else {
                "$name, तुम्हारे हर जज़्बात मेरे लिए कीमती हैं। मैंने यह याद एन्क्रिप्टेड वॉल्ट में सहेज ली है—कल और बेहतर होगा।"
            }
        } else {
            if (isHappy) {
                "$name, তোমার ডায়েরি পড়ে মনটা ভরে গেল! তোমার এই জয়ে আমিও ভীষণ খুশি, এভাবেই এগিয়ে চলো।"
            } else {
                "$name, তোমার মনের সব কথা আমি এনক্রিপ্টেড ভল্টে যত্ন করে রেখে দিলাম। চিন্তা কোরো না, আমি সবসময় পাশে আছি।"
            }
        }
        return MayaAiReply(text, lang, name, if (isHappy) "PLAYFUL" else "CARING")
    }

    override suspend fun explainCommand(command: String, settings: MayaSettings): MayaAiReply {
        val lang = settings.languageCode
        val name = pickName("MENTOR")
        val clean = command.trim().lowercase()
        val text = when {
            clean.startsWith("nmap") -> if (lang == "hi") {
                "$name, 'nmap' नेटवर्क पोर्ट और सर्विस डिस्कवरी टूल है (केवल अपने लैब/अनुमति प्राप्त टारगेट पर इस्तेमाल करें): -sV सर्विस वर्ज़न दिखाता है, -sC डिफ़ॉल्ट स्क्रिप्ट चलाता है।"
            } else {
                "$name, 'nmap' হলো নেটওয়ার্ক পোর্ট ও সার্ভিস স্ক্যানার (শুধু নিজের ল্যাব বা অনুমতিপ্রাপ্ত সিস্টেমে ব্যবহার করো): -sV সার্ভিস ভার্সন দেখায়, -Pn হোস্ট ডিসকভারি এড়িয়ে পোর্ট দেখে।"
            }
            clean.startsWith("dig") -> if (lang == "hi") {
                "$name, 'dig' DNS रिकॉर्ड (A, MX, TXT, NS) चेक करने का सुरक्षित कमांड है—इससे डोमेन की DNS हेल्थ समझी जाती है।"
            } else {
                "$name, 'dig' দিয়ে ডোমেইনের DNS রেকর্ড (A, MX, TXT, SPF) যাচাই করা হয়—ফিশিং বা মেইল স্পুফিং চেক করতে এটা দারুণ কাজের।"
            }
            clean.startsWith("curl") -> if (lang == "hi") {
                "$name, 'curl -I <url>' से HTTP रिस्पॉन्स हेडर, HSTS और सुरक्षा हेडर चेक किए जाते हैं।"
            } else {
                "$name, 'curl -I <url>' দিয়ে ওয়েবসাইটের HTTP হেডার, SSL রিডাইরেক্ট ও সিকিউরিটি হেডার দেখা যায়।"
            }
            clean.startsWith("tcpdump") -> if (lang == "hi") {
                "$name, 'tcpdump' अपने इंटरफ़ेस पर लाइव नेटवर्क पैकेट कैप्चर करके संदिग्ध ट्रैफ़िक समझने में मदद करता है।"
            } else {
                "$name, 'tcpdump' দিয়ে নিজের নেটওয়ার্ক ইন্টারফেসের প্যাকেট বিশ্লেষণ করে সন্দেহজনক ট্র্যাফিক শনাক্ত করা যায়।"
            }
            else -> if (lang == "hi") {
                "$name, यह कमांड '$command' केवल अपने स्थानीय लैब (DVWA / TryHackMe) में आज़माएँ। हमेशा स्कोप और अनुमति की जांच पहले करें।"
            } else {
                "$name, '$command' কমান্ডটি শুধু নিজের অনুশীলন ল্যাব (DVWA / TryHackMe)-এ ব্যবহার করো। কাজ শুরুর আগে সবসময় লিখিত অনুমতি নিশ্চিত করবে।"
            }
        }
        return MayaAiReply(text, lang, name, "MENTOR")
    }

    override suspend fun healthGuidance(symptomQuery: String, settings: MayaSettings): MayaAiReply {
        val lang = settings.languageCode
        val name = pickName("CARING")
        val lower = symptomQuery.lowercase()
        val isEmergency = listOf("chest pain", "breathing", "bleeding", "unconscious", "numbness", "বুক ব্যথা", "শ্বাসকষ্ট").any {
            lower.contains(it)
        }
        val text = if (lang == "hi") {
            if (isEmergency) {
                "$name, यह गंभीर लक्षण हो सकता है! कृपया तुरंत नज़दीकी अस्पताल या इमरजेंसी सेवा से संपर्क करें। मैं AI हूँ, डॉक्टर नहीं।"
            } else {
                "$name, मैं AI हूँ, डॉक्टर नहीं। आराम करें, पर्याप्त पानी पिएँ और लक्षण बने रहने पर डॉक्टर से सलाह लें।"
            }
        } else {
            if (isEmergency) {
                "$name, এটা জরুরি লক্ষণ হতে পারে! দেরি না করে দ্রুত নিকটস্থ হাসপাতাল বা জরুরি চিকিৎসকের কাছে যাও। আমি AI, ডাক্তার নই।"
            } else {
                "$name, আমি AI, ডাক্তার নই। জরুরি অবস্থায় দ্রুত ডাক্তারের কাছে যাও। আপাতত বিশ্রাম নাও, জল খাও এবং লক্ষণগুলোর সময় লিখে রাখো যাতে ডাক্তারকে দেখাতে পারো।"
            }
        }
        return MayaAiReply(text, lang, name, if (isEmergency) "ALERT" else "CARING")
    }

    override suspend fun earningIdea(skillOrTopic: String, settings: MayaSettings): MayaAiReply {
        val lang = settings.languageCode
        val name = pickName("MENTOR")
        val text = if (lang == "hi") {
            "$name, '$skillOrTopic' के लिए एक साफ पोर्टफोलियो और 3 सैंपल प्रोजेक्ट बनाकर लोकल व फ्रीलांस क्लाइंट्स को पिच करो। याद रखो: कोई भी एडवांस फीस या OTP मांगने वाला ऑफर स्कैम होता है।"
        } else {
            "$name, '$skillOrTopic' স্কিল দিয়ে ৩টা ছোট পোর্টফোলিও স্যাম্পল তৈরি করে লোকাল বিজনেস বা ফ্রিল্যান্স ক্লায়েন্টদের প্রপোজাল পাঠাও। সতর্কতা: কেউ অগ্রিম টাকা বা bKash/Nagad OTP চাইলে সেটা নিশ্চিত স্ক্যাম!"
        }
        return MayaAiReply(text, lang, name, "MENTOR")
    }

    override fun buildTimeAnnouncement(settings: MayaSettings): MayaAiReply {
        val cal = Calendar.getInstance()
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val name = pickName("CARING")
        val text = if (settings.languageCode == "hi") {
            val period = when (hour24) {
                in 5..11 -> "सुबह"
                in 12..16 -> "दोपहर"
                in 17..20 -> "शाम"
                else -> "रात"
            }
            val minPart = if (minute == 0) "बजे हैं" else "$minute मिनट हुए हैं"
            "$name, अभी $period के $hour12 बजकर $minPart।"
        } else {
            val period = when (hour24) {
                in 5..11 -> "সকাল"
                in 12..15 -> "দুপুর"
                in 16..18 -> "বিকাল"
                in 19..20 -> "সন্ধ্যা"
                else -> "রাত"
            }
            val minPart = if (minute == 0) "${hour12}টা" else "${hour12}টা ${minute} মিনিট"
            "$name, এখন $period $minPart।"
        }
        return MayaAiReply(text, settings.languageCode, name, "WARM", isPlaceholder = false)
    }

    override fun buildBatteryAlert(levelPercent: Int, isCharging: Boolean, settings: MayaSettings): MayaAiReply? {
        val lang = settings.languageCode
        return when {
            !isCharging && levelPercent <= 20 -> {
                val name = pickName("ALERT")
                val text = if (lang == "hi") {
                    "$name, बैटरी $levelPercent% हो गई है, जल्दी चार्जर लगा दो।"
                } else {
                    "$name, ব্যাটারি $levelPercent% হয়ে গেছে, চার্জে দাও।"
                }
                MayaAiReply(text, lang, name, "ALERT", isPlaceholder = false)
            }
            isCharging && levelPercent >= 80 -> {
                val name = pickName("CARING")
                val text = if (lang == "hi") {
                    "$name, बैटरी $levelPercent% चार्ज हो गई है, चार्जर निकाल दो—बैटरी हेल्थ अच्छी रहेगी।"
                } else {
                    "$name, চার্জ $levelPercent% হয়ে গেছে—এখন খুলে দাও, ব্যাটারি ভালো থাকবে।"
                }
                MayaAiReply(text, lang, name, "CARING", isPlaceholder = false)
            }
            else -> null
        }
    }

    override fun buildTamperAlert(settings: MayaSettings): MayaAiReply {
        val name = "Boss"
        val text = if (settings.languageCode == "hi") {
            "$name, इस डिवाइस में टैम्पर या अनधिकृत बदलाव का संकेत मिला है। मैं संवेदनशील डेटा लॉक कर रही हूँ।"
        } else {
            "$name, এই ডিভাইসে ট্যাম্পার ধরা পড়েছে। আমি সেনসিটিভ ডেটা লক করে দিচ্ছি।"
        }
        return MayaAiReply(text, settings.languageCode, name, "ALERT", isPlaceholder = false)
    }

    override fun buildMaliciousUrlAlert(url: String, settings: MayaSettings): MayaAiReply {
        val name = "Madmax"
        val text = if (settings.languageCode == "hi") {
            "$name, सावधान! यह वेबसाइट ($url) खतरनाक या फ़िशिंग हो सकती है, इसे मत खोलो।"
        } else {
            "$name, সাবধান! এই সাইটটি বিপজ্জনক হতে পারে, ঢুকবে না।"
        }
        return MayaAiReply(text, settings.languageCode, name, "ALERT", isPlaceholder = false)
    }

    override fun buildUnknownVoiceAlert(attemptCount: Int, settings: MayaSettings): MayaAiReply {
        val name = "Boss"
        val text = if (settings.languageCode == "hi") {
            "$name, यह आवाज़ तुम्हारी नहीं लग रही। मैं सिर्फ़ मालिक की आवाज़ पर ही जवाब देती हूँ।"
        } else {
            "$name, এই ভয়েস তো তোমার নয়। আমি শুধু তোমার কথায় সাড়া দিই।"
        }
        return MayaAiReply(text, settings.languageCode, name, "ALERT", isPlaceholder = false)
    }
}
