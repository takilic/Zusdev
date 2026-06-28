package com.example.data

data class EpgShow(
    val titleEn: String,
    val titleBn: String,
    val time: String,
    val progress: Float, // 0.0 to 1.0
    val durationMin: Int,
    val descriptionEn: String,
    val descriptionBn: String
)

data class IPTVChannel(
    val id: String,
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val category: String, // "Live TV", "Movies", "Series", "Sports", "News"
    val genreEn: String,
    val genreBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val isLocked: Boolean = false,
    val currentShowEn: String,
    val currentShowBn: String,
    val epgTimeline: List<EpgShow>
)

object MockData {
    val Categories = listOf("Live TV", "Movies", "Series", "Sports", "News", "Favorites")

    val Channels = listOf(
        // LIVE TV
        IPTVChannel(
            id = "live_01",
            name = "Smarters Live HD",
            logoUrl = "https://images.unsplash.com/photo-1598257006458-087169a1f08d?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", // Real HLS Stream
            category = "Live TV",
            genreEn = "Entertainment • Live",
            genreBn = "বিনোদন • সরাসরি",
            descriptionEn = "Ultimate 24/7 variety entertainment, broadcasting live talk shows, news updates, and custom serials in stunning quality.",
            descriptionBn = "আজকের সেরা বিনোদনমূলক সরাসরি অনুষ্ঠান ও খবরের আপডেট পেতে আমাদের স্মারটার্স লাইভ দেখুন।",
            isLocked = false,
            currentShowEn = "Morning Star Talkshow",
            currentShowBn = "মর্নিং স্টার টকশো",
            epgTimeline = listOf(
                EpgShow("Morning Star Talkshow", "মর্নিং স্টার টকশো", "08:00 AM - 09:30 AM", 0.75f, 90, "Celebrity interviews and dynamic world discussions.", "তারকাদের সাক্ষাৎকার ও সমসাময়িক খবরের বিশ্লেষণ।"),
                EpgShow("Global News Pulse", "গ্লোবাল নিউজ পালস", "09:30 AM - 10:30 AM", 0.0f, 60, "Hourly breaking headlines across politics and finance.", "বিশ্ব রাজনীতি ও অর্থনীতির সর্বশেষ খবর।"),
                EpgShow("Retro Smarts Series", "রেট্রো স্মার্টস সিরিজ", "10:30 AM - 12:00 PM", 0.0f, 90, "Classic sitcom hits of the golden era.", "নস্টালজিক হাসির পুরোনো ক্লাসিক পর্ব।")
            )
        ),
        IPTVChannel(
            id = "live_02",
            name = "Cinema Pulse 24",
            logoUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8", // Tears of Steel HLS
            category = "Live TV",
            genreEn = "Movies • 24 Hours",
            genreBn = "চলচ্চিত্র • ২৪ ঘণ্টা",
            descriptionEn = "A non-stop luxury movie experience featuring independent short cinema, retro hits, and award-winning documentary pieces.",
            descriptionBn = "২৪ ঘণ্টা বাংলা ও আন্তর্জাতিক চলচ্চিত্র এবং মনকাড়া ছোট গল্পের এক অসাধারণ সংগ্রহশালা।",
            isLocked = false,
            currentShowEn = "Independent Cinema Hour",
            currentShowBn = "স্বাধীন সিনেমা ভিউ",
            epgTimeline = listOf(
                EpgShow("Independent Cinema Hour", "স্বাধীন সিনেমা ভিউ", "07:30 AM - 09:15 AM", 0.90f, 105, "Showcasing visual masterpieces by independent global directors.", "বিশ্বের তরুণ ও প্রতিভাবান পরিচালকদের শিল্পকর্মের চমৎকার প্রদর্শন।"),
                EpgShow("Tears of Steel (Sci-Fi Short)", "টিয়ার্স অফ স্টিল (বৈজ্ঞানিক কল্পকাহিনী)", "09:15 AM - 09:45 AM", 0.0f, 30, "Legendary cybernetic sci-fi movie short.", "ভবিষ্যতের উন্নত রোবট এবং ভালোবাসার দুর্দান্ত বিজ্ঞান রোমাঞ্চ।"),
                EpgShow("Classic Movie Retrospectives", "ক্লাসিক সিনেমার পথ চলা", "09:45 AM - 11:30 AM", 0.0f, 105, "Exploring behind-the-scenes magic of historical movies.", "কিংবদন্তি সিনেমার শুটিং এবং পেছনের না বলা মজার গল্প।")
            )
        ),
        IPTVChannel(
            id = "live_03",
            name = "Space Quest TV",
            logoUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4", // Sintel stream MP4
            category = "Live TV",
            genreEn = "Science & Tech",
            genreBn = "বিজ্ঞান ও প্রযুক্তি",
            descriptionEn = "Explore deep-space nebulas, lunar expeditions, and tech reviews from top science organizations worldwide.",
            descriptionBn = "মহাবিশ্বের ব্ল্যাকহোল, নতুন গ্রহ, মহাকাশ অভিযান এবং মহাজাগতিক বিস্ময়ের বিজ্ঞান বিষয়ক চ্য্যানেল।",
            isLocked = true, // Locked channel for Parental Controls demo!
            currentShowEn = "Hubble Chronicles",
            currentShowBn = "হাবল টেলিস্কোপের চোখ দিয়ে",
            epgTimeline = listOf(
                EpgShow("Hubble Chronicles", "হাবল টেলিস্কোপের চোখ দিয়ে", "08:15 AM - 09:45 AM", 0.40f, 90, "Stunning remote nebula observations and discovery secrets.", "মহাকাশের দূরতম গ্যালাক্সি ও ছায়াপথ আবিষ্কারের রোমাঞ্চকর তথ্য।"),
                EpgShow("Mars Landing Blueprint", "মঙ্গল গ্রহে উপনিবেশ", "09:45 AM - 11:00 AM", 0.0f, 75, "Step-by-step technical analysis of future human colonies on Mars.", "লাল গ্রহে মানব বসতি গড়ে তোলার বৈজ্ঞানিক ও তাত্ত্বিক নকশা।"),
                EpgShow("Interstellar Quantum Physics", "কোয়ান্টাম পদার্থ অ্যান্ড মহাবিশ্ব", "11:00 AM - 12:30 PM", 0.0f, 90, "Demystifying quantum mechanics and general relativity.", "আইনস্টাইনের আপেক্ষিকতাবাদ ও মহাবিশ্বের রহস্য ও সমাধান।")
            )
        ),

        // MOVIES
        IPTVChannel(
            id = "movie_01",
            name = "Big Buck Bunny (Uhd Extra)",
            logoUrl = "https://images.unsplash.com/photo-1505686994434-e3cc5abf1330?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", // Big Buck Bunny MP4
            category = "Movies",
            genreEn = "Animation • Family",
            genreBn = "অ্যানিমেশন • সপরিবারে",
            descriptionEn = "A giant, fluffy comic rabbit encounters mischievous forest rodents who try to damage his precious garden.",
            descriptionBn = "বিগ বাক নামের এক বিশাল আদুরে খরগোশ ও দুষ্টু কাঠবিড়ালী বন্ধুদের মধ্যকার হাস্যকর ডুয়েল রোমাঞ্চ।",
            isLocked = false,
            currentShowEn = "Full Movie Presentation",
            currentShowBn = "পূর্ণদৈর্ঘ্য অ্যানিমেশন থিয়েটার",
            epgTimeline = listOf(
                EpgShow("Full Movie Presentation", "পূর্ণদৈর্ঘ্য অ্যানিমেশন থিয়েটার", "00:00 AM - 02:00 AM", 1.0f, 120, "Enjoy the full high definition animation feature.", "দারুণ মজাদার এই সিনেমাটি আপনার পুরো পরিবারের সাথে উপভোগ করুন।")
            )
        ),
        IPTVChannel(
            id = "movie_02",
            name = "Tears of Steel (Sci-Fi Masterpiece)",
            logoUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            category = "Movies",
            genreEn = "Sci-Fi • Thriller",
            genreBn = "কল্পবিজ্ঞান • থ্রিলার",
            descriptionEn = "In a futuristic dystopian Amsterdam, researchers create cybernetic tech that leads to a dangerous weapon conflict.",
            descriptionBn = "ভবিষ্যতের আমস্টারডামে এক ভয়ংকর জৈব-প্রযুক্তি যুদ্ধের হাত থেকে মানবসভ্যতা রক্ষা করতে মরিয়া একদল গবেষক।",
            isLocked = false,
            currentShowEn = "Full Movie Presentation",
            currentShowBn = "পূর্ণদৈর্ঘ্য সিনেমা",
            epgTimeline = listOf(
                EpgShow("Full Movie Presentation", "পূর্ণদৈর্ঘ্য সিনেমা", "00:00 AM - 02:15 AM", 1.0f, 135, "Full cinematic sci-fi experience.", "কল্পবিজ্ঞানের অনন্য সৃষ্টি ও যুদ্ধ-রোমাঞ্চ উপভোগ করুন।")
            )
        ),
        IPTVChannel(
            id = "movie_03",
            name = "Sintel (Premium Fantasy)",
            logoUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
            category = "Movies",
            genreEn = "Fantasy • Emotional",
            genreBn = "কল্পকাহিনী • আবেগপূর্ণ",
            descriptionEn = "Sintel, a lonely female warrior, rescues and bonds with a baby dragon, but must search the ends of earth when it is stolen.",
            descriptionBn = "সিনটেল একজন একা সাহসী কন্যা। সে এক দুর্লভ ড্রাগন শাবককে রক্ষা করে, কিন্তু এক ডাকাত তাকে ছিনিয়ে নিলে শুরু হয় বিপজ্জনক মিশন।",
            isLocked = true, // Locked for demo!
            currentShowEn = "Full Movie Presentation",
            currentShowBn = "পূর্ণদৈর্ঘ্য ড্রাগন থিয়েটার",
            epgTimeline = listOf(
                EpgShow("Full Movie Presentation", "পূর্ণদৈর্ঘ্য ড্রাগন থিয়েটার", "00:00 AM - 02:30 AM", 1.0f, 150, "Full theatrical fantasy animation.", "ড্রাগনের প্রতি অবর্ণনীয় আত্মত্যাগ ও এক অসমসাহসী মেয়ের উপাখ্যান।")
            )
        ),

        // SERIES
        IPTVChannel(
            id = "series_01",
            name = "Cosmic Odyssey (Season 1)",
            logoUrl = "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            category = "Series",
            genreEn = "Sci-Fi Docuseries",
            genreBn = "বিজ্ঞান ডকু-সিরিজ",
            descriptionEn = "A groundbreaking docuseries exploring extreme physical phenomena across outer galaxies and relativistic physics.",
            descriptionBn = "মহাবিশ্বের অদ্ভুত ব্ল্যাকহোল এবং অতি আধুনিক তত্ত্ব নিয়ে নির্মিত বৈজ্ঞানিক ডকু-সিরিজের প্রথম সিজন।",
            isLocked = false,
            currentShowEn = "Episode 2: Dark Singularity",
            currentShowBn = "পর্ব ২: অন্ধকার ব্ল্যাকহোল",
            epgTimeline = listOf(
                EpgShow("Episode 2: Dark Singularity", "পর্ব ২: অন্ধকার ব্ল্যাকহোল", "09:00 AM - 10:00 AM", 0.50f, 60, "Journeying into the event horizon of supermassive black holes.", "সুপারম্যাসিভ ব্ল্যাকহোলের তলদেশে মহাকর্ষের অবিশ্বাস্য আচরণ।"),
                EpgShow("Episode 3: Chrono Distortion", "পর্ব ৩: সময় গোলকধাঁধা", "10:00 AM - 11:00 AM", 0.0f, 60, "How high speed and extreme gravity warp time.", "তীব্র অভিকর্ষ ও আলোর গতিবেগ কীভাবে আপনার ঘড়ির সময় ধীর করে দেয়।")
            )
        ),
        IPTVChannel(
            id = "series_02",
            name = "The Green Valley (Mini Series)",
            logoUrl = "https://images.unsplash.com/photo-1500485035595-cbe6f645feb1?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            category = "Series",
            genreEn = "Nature • Leisure",
            genreBn = "প্রকৃতি • অবকাশ",
            descriptionEn = "Follow an epic journey across scenic canyons, organic farms, and hidden rainforests of the southern hemisphere.",
            descriptionBn = "দক্ষিণ গোলার্ধের নদী, সবুজ উপত্যকা ও ঘন অরণ্যের বুকে মানব সভ্যতার দারুণ রোমাঞ্চ যাত্রা।",
            isLocked = false,
            currentShowEn = "Episode 1: Highland Ridges",
            currentShowBn = "পর্ব ১: পার্বত্য মালভূমি",
            epgTimeline = listOf(
                EpgShow("Episode 1: Highland Ridges", "পর্ব ১: পার্বত্য মালভূমি", "08:30 AM - 09:30 AM", 0.85f, 60, "Uncovering hidden tribes living in the peaks of the Andes.", "আন্দিজ পর্বতের চূড়ায় আধুনিক সভ্যতার ছোঁয়া ছাড়া বেঁচে থাকা মানুষের গল্প।"),
                EpgShow("Episode 2: Rain Shield Operations", "পর্ব ২: বৃষ্টির অরণ্য রক্ষা", "09:30 AM - 10:30 AM", 0.0f, 60, "Combating dangerous deforestation using smart visual drone AI.", "আই ড্রোন প্রযুক্তির মাধ্যমে রেইনফরেস্টের বন উজাড়কারীদের মোকাবেলা করার অভিযান।")
            )
        ),

        // SPORTS
        IPTVChannel(
            id = "sports_01",
            name = "Speed Ring Arena HD",
            logoUrl = "https://images.unsplash.com/photo-1511919884226-fd3cad34687c?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            category = "Sports",
            genreEn = "Motorsports • Racing",
            genreBn = "কার রেসিং • স্পোর্টস",
            descriptionEn = "Pulse-pounding rally car racing, off-road trials, and direct interviews with elite championship formula drivers.",
            descriptionBn = "তীব্র গতির অফ-রোড গাড়ি রেসিং এবং বিশ্বসেরা ফর্মুলা ওয়ান রেসারদের সরাসরি দ্বন্দ্ব ও লাইভ রেস ট্র্যাকার।",
            isLocked = false,
            currentShowEn = "Extreme Rally Car GP",
            currentShowBn = "চরম অফ-রোড র‍্যালি জিপি",
            epgTimeline = listOf(
                EpgShow("Extreme Rally Car GP", "চরম অফ-রোড র‍্যালি জিপি", "08:00 AM - 10:00 AM", 0.60f, 120, "High adrenaline dirt race in muddy canyon trails.", "কাদামাটি ও রুক্ষ পাহাড়ের খাঁজে বিশ্বের সবচেয়ে বিপজ্জনক পাহাড় ট্র্যাকার জিপি।"),
                EpgShow("Paddock Tech Insights", "প্যাডক টেক বিশ্লেষণ", "10:00 AM - 11:00 AM", 0.0f, 60, "Up close look at double wishbone suspension and telemetry systems.", "ফর্মুলা ওয়ান ইঞ্জিনের সুক্ষ্ণ টিউনিং ও দ্বিমুখী টেলিমোশন ডাটা বিশ্লেষণ।")
            )
        ),
        IPTVChannel(
            id = "sports_02",
            name = "Apex Extreme Sports",
            logoUrl = "https://images.unsplash.com/photo-1541252260730-0412e8e2108e?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            category = "Sports",
            genreEn = "Adrenaline • Sports",
            genreBn = "রোমাঞ্চকর • খেলাধুলা",
            descriptionEn = "Extreme snowboarding, base jumping, big-wave surfing, and high elevation mountain climbing diaries.",
            descriptionBn = "উঁচু পাহাড়ে স্কিইং, স্কাইডাইভিং, দানব তরঙ্গে সার্ফিং ও পৃথিবীর দুর্গম পর্বতারোহণের রুদ্ধশ্বাস কাহিনী।",
            isLocked = false,
            currentShowEn = "Big Wave Surfing Hawaii",
            currentShowBn = "দানব তরঙ্গ সার্ফিং হাওয়াই",
            epgTimeline = listOf(
                EpgShow("Big Wave Surfing Hawaii", "দানব তরঙ্গ সার্ফিং হাওয়াই", "07:30 AM - 09:15 AM", 0.95f, 105, "Surfers conquer 50-foot waves at Maui's famous Pe'ahi beach.", "হাওয়াই সমুদ্র সৈকতের ৫০ ফুট উঁচু দানবীয় তরঙ্গের চূড়ায় সার্ফদের বীরত্ব।"),
                EpgShow("Base Jump Diaries", "বেস জাম্প ডায়েরি", "09:15 AM - 10:15 AM", 0.0f, 60, "Jumping off vertical cliffs in Switzerland with custom wing suits.", "সুইজারল্যান্ডের খাঁড়া পর্বত চূড়া থেকে উইংসুট পরে পাখির মতো ওড়ার আত্মকাহিনী।")
            )
        ),

        // NEWS
        IPTVChannel(
            id = "news_01",
            name = "Global News Network",
            logoUrl = "https://images.unsplash.com/photo-1504711434969-e33886168f5c?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            category = "News",
            genreEn = "World News • 24/7",
            genreBn = "বিশ্ব সংবাদ • ২৪ ঘণ্টা",
            descriptionEn = "Instant breaking news from premium global news rooms. Covering business indices, geopolitical trends, and live reports.",
            descriptionBn = "রাজনীতি, ব্যবসা ও প্রযুক্তির গরম খবর নিয়ে বিশ্বমঞ্চের সরাসরি সম্প্রচারিত সংবাদ মাধ্যম।",
            isLocked = false,
            currentShowEn = "Market Open Live Report",
            currentShowBn = "শেয়ার বাজার আপডেট",
            epgTimeline = listOf(
                EpgShow("Market Open Live Report", "শেয়ার বাজার আপডেট", "08:30 AM - 09:45 AM", 0.65f, 75, "Live tracking of major international indexes and startup listings.", "নিউ ইয়র্ক ও এশিয়ান শেয়ার মার্কেটের সকালের লেনদেনের ওঠানামা ও লাইভ চার্ট।"),
                EpgShow("Tech Breakthrough Forum", "প্রযুক্তির আধুনিক বিশ্ব", "09:45 AM - 10:45 AM", 0.0f, 60, "Roundtable on AI ethics, fusion energy, and autonomous aviation.", "কৃত্রিম বুদ্ধিমত্তা ও মহাকাশ গবেষণার আধুনিকতা নিয়ে বিশ্ব বিশেষজ্ঞদের বিতর্ক।")
            )
        ),
        IPTVChannel(
            id = "news_02",
            name = "Weather & Terra HD",
            logoUrl = "https://images.unsplash.com/photo-1418065460487-3e41a6c84dc5?w=400&auto=format&fit=crop&q=60",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            category = "News",
            genreEn = "Climate • Geography",
            genreBn = "জলবায়ু • ভূগোল",
            descriptionEn = "Continuous mapping of global tropical storms, climate analytics, geological shifting, and volcanic trends.",
            descriptionBn = "জলবায়ু পরিবর্তনের ফলে সৃষ্ট ঘুর্ণিঝড়, সুনামি, ভূমিকম্প ও প্রাকৃতিক বিপর্যয় ট্র্যাকিং টিভি।",
            isLocked = false,
            currentShowEn = "Siberian Freeze Forecast",
            currentShowBn = "সাইবেরিয়ান তুষার ঝড় পূর্বাভাস",
            epgTimeline = listOf(
                EpgShow("Siberian Freeze Forecast", "সাইবেরিয়ান তুষার ঝড় পূর্বাভাস", "08:15 AM - 09:30 AM", 0.88f, 75, "Documenting the coldest winter waves moving down continental Asia.", "সাইবেরিয়া থেকে ধেয়ে আসা এশিয়ার শৈত্যপ্রবাহ ও আবহাওয়া সতর্কতা।"),
                EpgShow("Tectonic Watch Network", "টেকটোনিক টেকনিক্যাল আপডেট", "09:30 AM - 10:30 AM", 0.0f, 60, "Measuring mantle movements along the Pacific Ring of Fire.", "প্রশান্ত মহাসাগরীয় অঞ্চলের ভূমিকম্প প্রবণ গভীর টেকটোনিক প্লেইটের কম্পন পরিমাপ।")
            )
        )
    )
}
