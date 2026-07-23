package com.example.data

import com.example.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class ContentItem(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val lyrics: String,
    val translation: String,
    val audioUrl: String = ""
)

object DevotionalContent {
    val items = listOf(
        ContentItem(
            id = "aarti_sukhkarta",
            category = "Aarti",
            title = "Sukhkarta Dukhharta Aarti",
            subtitle = "Traditional Ganesha Aarti composed by Samarth Ramdas",
            lyrics = """Sukhakarta Dukhaharta Varta Vighnachi |
Nuravi Puravi Prema Krupala Jayachi |
Sarvangi Sundar Uti Shendurachi |
Kanthi Jhalke Mal Mukataphalaanchi || 1 ||

Jai Dev Jai Dev, Jai Mangal Murti |
Darshanmatre Manakamana Purti |
Jai Dev Jai Dev || (Refrain)

Ratnakhachit Phara Tujh Gauri Kumara |
Chandanaachi Uti Kumkumkeshara |
Hirejadit Mugut Shobhato Bara |
Runjhunati Nupure Charani Ghagariya || 2 ||

Lambodar Pitambar Phanivarvandana |
Saral Sond Vakratunda Trinayana |
Das Ramacha Vat Pahe Sadana |
Sankati Pavave Nirvani Rakshave Survarsandana || 3 ||""",
            translation = "Lord Ganesha is the bestower of happiness and the destroyer of grief. He removes all obstacles and showers love and grace. His beautiful body is adorned with red vermillion, and a pearl necklace shines around his neck. Victory to the Lord, the auspicious form, whose mere sight fulfills all desires of the heart."
        ),
        ContentItem(
            id = "mantra_mool",
            category = "Mantra",
            title = "Ganesh Mool Mantra",
            subtitle = "Om Gan Ganapataye Namah",
            lyrics = """Om Shreem Hreem Kleem Glaum Gam Ganapataye |
Vara Varada Sarvajaname Vashamanaya Svaha ||

Om Gang Ganapataye Namah |
Om Gang Ganapataye Namah |
Om Gang Ganapataye Namah |
Om Gang Ganapataye Namah |
Om Gang Ganapataye Namah |""",
            translation = "My salutations to Lord Ganesha, the leader of the Ganas (divine forces). He is the giver of boons and controller of the universe. I bow before him in deep reverence."
        ),
        ContentItem(
            id = "chalisa_ganesh",
            category = "Chalisa",
            title = "Shree Ganesh Chalisa",
            subtitle = "40 Verses of Devotional Praise",
            lyrics = """Doha:
Jai Ganapati Sadguna Sadan, Kavi Nayaka Kripala |
Vighna Harana Mangala Karana, Chari Chari Pratipala ||

Jai Jai Girija Suta Suvana, Deva Deva Maharaja |
Prathama Pujya Gananayaka, Shobhita Sura Samaja ||

Chaupai:
Jai Girija suta mangala karana | Vighna harana dukha dravana harana ||
Ladata suvana sundara bhalachandra | Karuna nidhama mangala sukhasandra ||
Asana lalita mukuta shira dhari | Kanaka kunda shruti kundala bhari ||
Bhala vishala laala shobhita vara | Sura sena nayaka dukha hara ||""",
            translation = "Victory to Ganesha, the home of all virtues, the wise leader, and the merciful guardian. He destroys obstacles, creates auspiciousness, and protects all creation."
        ),
        ContentItem(
            id = "stotra_sankat",
            category = "Stotra",
            title = "Sankat Nashanam Ganesha Stotram",
            subtitle = "From Narada Purana",
            lyrics = """Pranamya Shirasa Devam Gauri Putram Vinayakam |
Bhaktavasam Smarennityam Ayuh Kamartha Siddhaye || 1 ||

Prathamam Vakratundam Cha Ekadantam Dvitiyakam |
Tritiyam Krishnapingaksham Gajavaktram Chaturthakam || 2 ||

Lambodaram Panchamam Cha Shastham Vikatameva Cha |
Saptamam Vighnarajam Cha Dhumravarnam Tathashtamam || 3 ||

Navamam Bhalachandram Cha Dashamam Tu Vinayakam |
Ekadasham Ganapatim Dvadasham Tu Gajananam || 4 ||""",
            translation = "Bowing with his head, the devotee should daily remember Gauri's son Lord Vinayaka to acquire long life, prosperity, and fulfillment of all desires. The twelve names are: Vakratunda, Ekadanta, Krishnapingaksha, Gajavaktra, Lambodara, Vikata, Vighnaraja, Dhumravarna, Bhalachandra, Vinayaka, Ganapati, and Gajanana."
        ),
        ContentItem(
            id = "katha_wisdom",
            category = "Katha",
            title = "The Sacred Wisdom Contest",
            subtitle = "Story of Ganesha and Kartikeya circling the world",
            lyrics = """Once, Lord Shiva and Goddess Parvati held a contest for their two sons, Ganesha and Kartikeya. The challenge was to circle the entire universe three times, and whoever returned first would win a divine, miraculous fruit of knowledge.

Kartikeya immediately jumped on his swift vehicle, the peacock, and flew off across the cosmos.

Ganesha, whose vehicle was the humble little mouse (Mushika), knew he could not compete with Kartikeya's speed. He sat in contemplation. Then, with deep respect, he asked Lord Shiva and Goddess Parvati to sit side by side. 

Ganesha walked around his parents three times with utmost devotion. 

When asked why he did not travel the cosmos, Ganesha replied: 'My parents are my universe. Circling them is equivalent to circling the entire universe.' 

Shiva and Parvati were deeply touched by his wisdom and devotion, and they declared Ganesha the winner of the contest.""",
            translation = "This story teaches that true knowledge is understanding that love and respect for one's parents exceeds any outward search for power or cosmic speed."
        ),
        ContentItem(
            id = "atharvashirsha_ganesh",
            category = "Atharvashirsha",
            title = "Ganapati Atharvashirsha",
            subtitle = "Upanishadic prayer to Ganesha",
            lyrics = """Om Namaste Ganapataye |
Tvam-Eva Pratyaksham Tattvam-Asi |
Tvam-Eva Kevalam Karta-Asi |
Tvam-Eva Kevalam Dharta-Asi |
Tvam-Eva Kevalam Harta-Asi |
Tvam-Eva Sarvam Khalvidam Brahma-Asi |
Tvam Sakshat-Atma-Asi Nityam || 1 ||

Rtam Vachmi | Satyam Vachmi || 2 ||

Ava Tvam Mam | Ava Vaktaram | Ava Shrotaram |
Ava Dataram | Ava Dhataram |
Avanuchanam-Ava Shishyam |
Ava Pashchat-Tat | Ava Purastat |
Avo-Uttarat-Tat | Ava Dakshinat-Tat |
Ava-Chordhvat-Tat | Ava-Adharat-Tat |
Sarvato Mam Pahi Pahi Samantat || 3 ||""",
            translation = "Salutations to Ganapati. You are the visible, ultimate truth. You are the sole creator, sustainer, and destroyer of all. You are indeed the all-pervading Brahman, the eternal Self. I speak the divine order, I speak the truth. Protect me, protect the speaker, the listener, the giver, and the disciple from all directions."
        ),
        ContentItem(
            id = "names_108",
            category = "108 Names",
            title = "Shree Ganesh Ashtottara Shatanamavali",
            subtitle = "The 108 Sacred Names of Ganesha",
            lyrics = """1. Om Vinayakaya Namah (The Remover of Obstacles)
2. Om Vighnarajaya Namah (The Lord of Obstacles)
3. Om Gauripatrayaya Namah (The Beloved Son of Gauri)
4. Om Ganesharaya Namah (The Ruler of Ganas)
5. Om Bhalachandraya Namah (Who wears the crescent moon on His forehead)
6. Om Ekadantaya Namah (The Single-Tusked Lord)
7. Om Lambodaraya Namah (The Large-Bellied Lord)
8. Om Vakratundaya Namah (Who has a curved trunk)
9. Om Gajanandaya Namah (Who has an elephant face)
10. Om Shurpakarnaya Namah (Whose ears are like fans)
11. Om Herambaya Namah (The Protector of the Weak)
12. Om Chaturbhujaya Namah (The Four-Armed Lord)
13. Om Vighnahartre Namah (The Destroyer of Hurdles)
14. Om Mangalamurtaye Namah (The Auspicious Form)
...and 108 names total of Ganesha.""",
            translation = "These 108 names represent the infinite auspicious qualities of Lord Ganesha. Chanting these names brings peace, prosperity, wisdom, and dissolves all negative energies."
        ),
        ContentItem(
            id = "nityaseva_daily",
            category = "Ganesh Nityaseva",
            title = "Daily Devotional Schedule",
            subtitle = "Nitya Puja Vidhi for daily peace",
            lyrics = """Morning puja (Pratah Kala Puja) represents the awakening of divine energies inside our body:

1. Snana (Bath) and wearing fresh clothes.
2. Achamanam: Sipping water for inner purity.
3. Ganesh Dhyanam: Visualizing Ganesha's form with devotion.
4. Offering Akshata (consecrated rice), flowers (especially red hibiscus), and Durva grass (21 blades).
5. Offering Prasad (Modak or Ladoo).
6. Lighting incense and deepa (saffron-scented ghee lamp).
7. Chanting the Ganesha Gayatri Mantra:
'Om Ekadantaya Viddhmahe, Vakratundaya Dheemahi, Tanno Danti Prachodayat.'
8. Performing the Aarti.
9. Seeking forgiveness (Kshama Prarthana) for any procedural mistakes.""",
            translation = "This daily discipline establishes peace, focus, and a direct spiritual connection with the divine energy of Ganesha."
        )
    )

    val wallpapers = listOf(
        WallpaperItem("wp_classic_saffron", "Saffron Aura", "Saffron and Orange subtle mandala aura, devotional elegant background", "Ganesha", R.drawable.img_hero_banner),
        WallpaperItem("wp_golden_murti", "Golden Ganesha", "Golden exquisite statue layout with ambient deep saffron rays", "Ganesha", R.drawable.img_app_icon),
        WallpaperItem("wp_shiva_meditation", "Shiva Himalayas", "Serene Lord Shiva meditating in Mount Kailash with glowing crescent moon", "Shiva", R.drawable.img_shiva),
        WallpaperItem("wp_sai_blessings", "Sai Shirdi Devotion", "Gentle smiling face of Sai Baba of Shirdi, bestowing faith and patience", "Saints", R.drawable.img_sai_baba),
        WallpaperItem("wp_swami_maharaj", "Swami Samarth", "The peaceful blessing posture of Akkalkot Swami Samarth Maharaj", "Saints", R.drawable.img_swami_samarth),
        WallpaperItem("wp_lakshmi_lotus", "Mahalakshmi Blessing", "Goddess Lakshmi showering gold and wealth from her pink lotus throne", "Lakshmi", R.drawable.img_lakshmi),
        WallpaperItem("wp_hanuman_strength", "Lord Hanuman", "Lord Hanuman meditating in deep devotion, orange and golden highlights", "Hanuman", R.drawable.img_hanuman)
    )

    val festivals = listOf(
        FestivalItem(
            id = "fest_chaturthi",
            title = "Ganesh Chaturthi",
            date = "September 11, 2026",
            description = "The grand birth anniversary of Lord Ganesha. Homes and public pandals install beautiful Ganesha clay murtis for worship over 1.5, 3, 5, 7, or 11 days with elaborate prayers and Modak offerings.",
            icon = "🎉"
        ),
        FestivalItem(
            id = "fest_visarjan",
            title = "Anant Chaturdashi (Visarjan)",
            date = "September 21, 2026",
            description = "The farewell day of Ganesha. Clay idols are carried to lakes, rivers, or oceans in joyous musical processions and immersed, symbolizing Ganesha's return to Mount Kailash with the prayer: 'Pudhchya varshi lavkar ya' (Return early next year!).",
            icon = "🌊"
        ),
        FestivalItem(
            id = "fest_sankashti",
            title = "Sankashti Chaturthi (Monthly)",
            date = "Every month's 4th day of dark fortnight",
            description = "A monthly fasting day dedicated to Ganesha. Devotees fast until moonrise to dissolve all obstacles and break the fast after seeing the moon and performing Ganesha puja.",
            icon = "🌙"
        ),
        FestivalItem(
            id = "fest_vinayaka",
            title = "Vinayaki Chaturthi (Monthly)",
            date = "Every month's 4th day of bright fortnight",
            description = "A monthly auspicious day for Ganesha worship. Devotees fast in the daytime and break the fast after performing special afternoon Ganesha rituals.",
            icon = "☀️"
        )
    )
}

data class WallpaperItem(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val imageResId: Int
)

data class FestivalItem(
    val id: String,
    val title: String,
    val date: String,
    val description: String,
    val icon: String
)
