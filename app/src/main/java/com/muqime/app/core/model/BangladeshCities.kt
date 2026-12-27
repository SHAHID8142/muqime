package com.muqime.app.core.model

data class CityPreset(
    val id: String,
    val nameBn: String,
    val divisionBn: String,
    val latitude: Double,
    val longitude: Double,
)

object BangladeshCities {
    val all: List<CityPreset> = listOf(
        // ঢাকা বিভাগ (১৩)
        CityPreset("dhaka", "ঢাকা", "ঢাকা বিভাগ", 23.8103, 90.4125),
        CityPreset("gazipur", "গাজীপুর", "ঢাকা বিভাগ", 24.0023, 90.4264),
        CityPreset("narayanganj", "নারায়ণগঞ্জ", "ঢাকা বিভাগ", 23.6238, 90.5000),
        CityPreset("tangail", "টাঙ্গাইল", "ঢাকা বিভাগ", 24.2513, 89.9167),
        CityPreset("narsingdi", "নরসিংদী", "ঢাকা বিভাগ", 23.9229, 90.7177),
        CityPreset("manikganj", "মানিকগঞ্জ", "ঢাকা বিভাগ", 23.8644, 90.0047),
        CityPreset("munshiganj", "মুন্সীগঞ্জ", "ঢাকা বিভাগ", 23.5422, 90.5305),
        CityPreset("faridpur", "ফরিদপুর", "ঢাকা বিভাগ", 23.6071, 89.8429),
        CityPreset("madaripur", "মাদারীপুর", "ঢাকা বিভাগ", 23.1641, 90.1897),
        CityPreset("shariatpur", "শরীয়তপুর", "ঢাকা বিভাগ", 23.2423, 90.4348),
        CityPreset("gopalganj", "গোপালগঞ্জ", "ঢাকা বিভাগ", 23.0051, 89.8266),
        CityPreset("rajbari", "রাজবাড়ী", "ঢাকা বিভাগ", 23.7574, 89.6445),
        CityPreset("kishoreganj", "কিশোরগঞ্জ", "ঢাকা বিভাগ", 24.4449, 90.7766),
        // চট্টগ্রাম বিভাগ (১১)
        CityPreset("chattogram", "চট্টগ্রাম", "চট্টগ্রাম বিভাগ", 22.3569, 91.7832),
        CityPreset("coxs_bazar", "কক্সবাজার", "চট্টগ্রাম বিভাগ", 21.4272, 92.0058),
        CityPreset("cumilla", "কুমিল্লা", "চট্টগ্রাম বিভাগ", 23.4607, 91.1809),
        CityPreset("feni", "ফেনী", "চট্টগ্রাম বিভাগ", 23.0159, 91.3976),
        CityPreset("noakhali", "নোয়াখালী", "চট্টগ্রাম বিভাগ", 22.8696, 91.0994),
        CityPreset("lakshmipur", "লক্ষ্মীপুর", "চট্টগ্রাম বিভাগ", 22.9425, 90.8412),
        CityPreset("chandpur", "চাঁদপুর", "চট্টগ্রাম বিভাগ", 23.2333, 90.6713),
        CityPreset("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "চট্টগ্রাম বিভাগ", 23.9571, 91.1119),
        CityPreset("rangamati", "রাঙ্গামাটি", "চট্টগ্রাম বিভাগ", 22.6533, 92.1789),
        CityPreset("bandarban", "বান্দরবান", "চট্টগ্রাম বিভাগ", 22.1953, 92.2184),
        CityPreset("khagrachhari", "খাগড়াছড়ি", "চট্টগ্রাম বিভাগ", 23.1193, 91.9847),
        // সিলেট বিভাগ (৪)
        CityPreset("sylhet", "সিলেট", "সিলেট বিভাগ", 24.8949, 91.8687),
        CityPreset("moulvibazar", "মৌলভীবাজার", "সিলেট বিভাগ", 24.4829, 91.7774),
        CityPreset("habiganj", "হবিগঞ্জ", "সিলেট বিভাগ", 24.3749, 91.4155),
        CityPreset("sunamganj", "সুনামগঞ্জ", "সিলেট বিভাগ", 25.0658, 91.3950),
        // রাজশাহী বিভাগ (৮)
        CityPreset("rajshahi", "রাজশাহী", "রাজশাহী বিভাগ", 24.3745, 88.6042),
        CityPreset("bogura", "বগুড়া", "রাজশাহী বিভাগ", 24.8465, 89.3776),
        CityPreset("pabna", "পাবনা", "রাজশাহী বিভাগ", 24.0064, 89.2372),
        CityPreset("sirajganj", "সিরাজগঞ্জ", "রাজশাহী বিভাগ", 24.4534, 89.7007),
        CityPreset("naogaon", "নওগাঁ", "রাজশাহী বিভাগ", 24.7936, 88.9318),
        CityPreset("natore", "নাটোর", "রাজশাহী বিভাগ", 24.4206, 89.0003),
        CityPreset("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "রাজশাহী বিভাগ", 24.5965, 88.2775),
        CityPreset("joypurhat", "জয়পুরহাট", "রাজশাহী বিভাগ", 25.0968, 89.0227),
        // খুলনা বিভাগ (১০)
        CityPreset("khulna", "খুলনা", "খুলনা বিভাগ", 22.8456, 89.5403),
        CityPreset("jashore", "যশোর", "খুলনা বিভাগ", 23.1664, 89.2081),
        CityPreset("kushtia", "কুষ্টিয়া", "খুলনা বিভাগ", 23.9013, 89.1205),
        CityPreset("satkhira", "সাতক্ষীরা", "খুলনা বিভাগ", 22.7185, 89.0705),
        CityPreset("bagerhat", "বাগেরহাট", "খুলনা বিভাগ", 22.6516, 89.7859),
        CityPreset("jhenaidah", "ঝিনাইদহ", "খুলনা বিভাগ", 23.5448, 89.1539),
        CityPreset("magura", "মাগুরা", "খুলনা বিভাগ", 23.4873, 89.4199),
        CityPreset("narail", "নড়াইল", "খুলনা বিভাগ", 23.1725, 89.5127),
        CityPreset("chuadanga", "চুয়াডাঙ্গা", "খুলনা বিভাগ", 23.6402, 88.8418),
        CityPreset("meherpur", "মেহেরপুর", "খুলনা বিভাগ", 23.7622, 88.6318),
        // বরিশাল বিভাগ (৬)
        CityPreset("barishal", "বরিশাল", "বরিশাল বিভাগ", 22.7010, 90.3535),
        CityPreset("bhola", "ভোলা", "বরিশাল বিভাগ", 22.6859, 90.6482),
        CityPreset("patuakhali", "পটুয়াখালী", "বরিশাল বিভাগ", 22.3596, 90.3299),
        CityPreset("pirojpur", "পিরোজপুর", "বরিশাল বিভাগ", 22.5841, 89.9720),
        CityPreset("jhalokathi", "ঝালকাঠি", "বরিশাল বিভাগ", 22.6406, 90.1987),
        CityPreset("barguna", "বরগুনা", "বরিশাল বিভাগ", 22.1592, 90.1255),
        // রংপুর বিভাগ (৮)
        CityPreset("rangpur", "রংপুর", "রংপুর বিভাগ", 25.7439, 89.2752),
        CityPreset("dinajpur", "দিনাজপুর", "রংপুর বিভাগ", 25.6217, 88.6355),
        CityPreset("kurigram", "কুড়িগ্রাম", "রংপুর বিভাগ", 25.8054, 89.6362),
        CityPreset("gaibandha", "গাইবান্ধা", "রংপুর বিভাগ", 25.3288, 89.5281),
        CityPreset("nilphamari", "নীলফামারী", "রংপুর বিভাগ", 25.9318, 88.8560),
        CityPreset("lalmonirhat", "লালমনিরহাট", "রংপুর বিভাগ", 25.9923, 89.2847),
        CityPreset("thakurgaon", "ঠাকুরগাঁও", "রংপুর বিভাগ", 26.0337, 88.4617),
        CityPreset("panchagarh", "পঞ্চগড়", "রংপুর বিভাগ", 26.3411, 88.5542),
        // ময়মনসিংহ বিভাগ (৪)
        CityPreset("mymensingh", "ময়মনসিংহ", "ময়মনসিংহ বিভাগ", 24.7471, 90.4203),
        CityPreset("jamalpur", "জামালপুর", "ময়মনসিংহ বিভাগ", 24.9375, 89.9378),
        CityPreset("netrokona", "নেত্রকোণা", "ময়মনসিংহ বিভাগ", 24.8709, 90.7279),
        CityPreset("sherpur", "শেরপুর", "ময়মনসিংহ বিভাগ", 25.0205, 90.0153),
    )

    val defaultCity: CityPreset = all.first()

    fun findById(id: String): CityPreset = all.firstOrNull { it.id == id } ?: defaultCity

    fun nearestTo(lat: Double, lon: Double): CityPreset = all.minByOrNull { city ->
        val dLat = city.latitude - lat
        val dLon = city.longitude - lon
        dLat * dLat + dLon * dLon
    } ?: defaultCity
}
