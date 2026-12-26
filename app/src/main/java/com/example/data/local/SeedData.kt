package com.example.data.local

object SeedData {

    val categories: List<CategoryEntity> = listOf(
        CategoryEntity(
            id = "romance",
            nameBn = "রোমান্টিক",
            nameEn = "Romance",
            subtitleBn = "মন ছুঁয়ে যাওয়া ভালোবাসা ও বিরহ",
            iconKey = "favorite",
            startColorHex = 0xFFFF9A62,
            endColorHex = 0xFFE85D04,
            sortOrder = 1,
        ),
        CategoryEntity(
            id = "thriller",
            nameBn = "থ্রিলার ও রহস্য",
            nameEn = "Thriller & Mystery",
            subtitleBn = "অন্ধকার গলি, সূত্র আর টানটান উত্তেজনা",
            iconKey = "search",
            startColorHex = 0xFF4A372F,
            endColorHex = 0xFF211713,
            sortOrder = 2,
        ),
        CategoryEntity(
            id = "historical",
            nameBn = "ঐতিহাসিক",
            nameEn = "Historical",
            subtitleBn = "হারিয়ে যাওয়া বাংলার রাজপথ ও নদী",
            iconKey = "account_balance",
            startColorHex = 0xFFE09F3E,
            endColorHex = 0xFF9E5A14,
            sortOrder = 3,
        ),
        CategoryEntity(
            id = "social",
            nameBn = "সামাজিক",
            nameEn = "Social",
            subtitleBn = "পরিবার, সমাজ ও সম্পর্কের টানাপোড়েন",
            iconKey = "groups",
            startColorHex = 0xFF6B8E78,
            endColorHex = 0xFF3E5E4B,
            sortOrder = 4,
        ),
        CategoryEntity(
            id = "classic",
            nameBn = "ক্লাসিক ধাঁচ",
            nameEn = "Classic / Literary",
            subtitleBn = "সহজ হাসি, বিষাদ আর মধ্যবিত্তের মায়া",
            iconKey = "auto_stories",
            startColorHex = 0xFFD97736,
            endColorHex = 0xFF8C3B11,
            sortOrder = 5,
        ),
        CategoryEntity(
            id = "horror",
            nameBn = "ভৌতিক",
            nameEn = "Horror",
            subtitleBn = "কুয়াশাচ্ছন্ন রাত আর অচেনা পায়ের শব্দ",
            iconKey = "dark_mode",
            startColorHex = 0xFF5D465E,
            endColorHex = 0xFF261A29,
            sortOrder = 6,
        ),
        CategoryEntity(
            id = "scifi",
            nameBn = "সায়েন্স ফিকশন",
            nameEn = "Sci-Fi",
            subtitleBn = "ভবিষ্যতের নদী, আকাশ ও কল্পবিজ্ঞান",
            iconKey = "rocket_launch",
            startColorHex = 0xFF3D7A8A,
            endColorHex = 0xFF1F4554,
            sortOrder = 7,
        ),
        CategoryEntity(
            id = "novella",
            nameBn = "ছোট উপন্যাস",
            nameEn = "Novellas",
            subtitleBn = "এক বসায় পড়ে ফেলার মতো তীক্ষ্ণ গল্প",
            iconKey = "menu_book",
            startColorHex = 0xFFE58E26,
            endColorHex = 0xFFB85D0A,
            sortOrder = 8,
        ),
    )

    val authors: List<AuthorEntity> = listOf(
        AuthorEntity(
            id = 1,
            nameBn = "অনন্যা চৌধুরী",
            nameEn = "Ananya Chowdhury",
            bioBn = "বৃষ্টিভেজা শহর, পুরোনো চিঠি আর অপ্রকাশিত অনুভূতির গল্প লেখেন। তাঁর লেখা চারটি উপন্যাস পাঠকের হৃদয়ে বিশেষ জায়গা করে নিয়েছে।",
            cityBn = "ঢাকা",
            initials = "অচ",
            accentHex = 0xFFE85D04,
            followerCount = 14820,
            isFollowed = true,
        ),
        AuthorEntity(
            id = 2,
            nameBn = "তানভীর আহমেদ",
            nameEn = "Tanvir Ahmed",
            bioBn = "পুরান ঢাকা ও উত্তর কলকাতার গলিপথ ঘিরে রহস্য ও গোয়েন্দা উপন্যাস রচনার জন্য পরিচিত। পেশায় স্থপতি, নেশায় গল্পকার।",
            cityBn = "কলকাতা",
            initials = "তা",
            accentHex = 0xFF3B2820,
            followerCount = 21340,
            isFollowed = true,
        ),
        AuthorEntity(
            id = 3,
            nameBn = "সৌমিত্র বন্দ্যোপাধ্যায়",
            nameEn = "Soumitra Banerjee",
            bioBn = "বাংলার নদীমাতৃক ইতিহাস ও পোড়ামাটির মন্দির নিয়ে দীর্ঘদিন গবেষণা করছেন। তাঁর গদ্যে উঠে আসে বিস্মৃত যুগের সোনালি আলো।",
            cityBn = "মুর্শিদাবাদ",
            initials = "সৌ",
            accentHex = 0xFFB86B14,
            followerCount = 9650,
            isFollowed = false,
        ),
        AuthorEntity(
            id = 4,
            nameBn = "ফারহানা রহমান",
            nameEn = "Farhana Rahman",
            bioBn = "সাধারণ মানুষের অসাধারণ লড়াই, যৌথ পরিবারের ভাঙাগড়া ও নারীর আত্মমর্যাদা তাঁর উপন্যাসের মূল উপজীব্য।",
            cityBn = "চট্টগ্রাম",
            initials = "ফা",
            accentHex = 0xFF4F735D,
            followerCount = 11200,
            isFollowed = false,
        ),
        AuthorEntity(
            id = 5,
            nameBn = "শুভ্রজিৎ সেন",
            nameEn = "Shubhrajit Sen",
            bioBn = "ক্লাসিক বাংলা সাহিত্যের সরল রস, মধ্যবিত্তের স্বপ্ন ও হঠাৎ আসা চমক নিয়ে লেখেন। পাঠকদের কাছে তাঁর চরিত্ররা যেন পাশের বাড়ির মানুষ।",
            cityBn = "রাজশাহী",
            initials = "শু",
            accentHex = 0xFFC85A17,
            followerCount = 18940,
            isFollowed = true,
        ),
        AuthorEntity(
            id = 6,
            nameBn = "নওশাদ করিম",
            nameEn = "Nawshad Karim",
            bioBn = "মফস্বলের পুরোনো জমিদারবাড়ি, কুয়াশার রাত এবং লোকজ ভৌতিক কাহিনি তাঁর কলমে নতুন প্রাণ পায়।",
            cityBn = "সিলেট",
            initials = "নক",
            accentHex = 0xFF4C334E,
            followerCount = 7410,
            isFollowed = false,
        ),
        AuthorEntity(
            id = 7,
            nameBn = "মাহির ইশতিয়াক",
            nameEn = "Mahir Ishtiaq",
            bioBn = "জলবায়ু পরিবর্তন, কৃত্রিম স্মৃতি ও ভবিষ্যতের নদীমাতৃক বাংলাকে ঘিরে কল্পবিজ্ঞান রচনা করেন।",
            cityBn = "ঢাকা",
            initials = "মা",
            accentHex = 0xFF2B6777,
            followerCount = 13560,
            isFollowed = false,
        ),
        AuthorEntity(
            id = 8,
            nameBn = "ইরিনা দত্ত",
            nameEn = "Irina Dutta",
            bioBn = "সংক্ষিপ্ত অথচ গভীর ছোট উপন্যাস ও এক বসার কাহিনি লেখায় সিদ্ধহস্ত। প্রতিটি বাক্যে থাকে সূক্ষ্ম পর্যবেক্ষণ।",
            cityBn = "শান্তিনিকেতন",
            initials = "ইদ",
            accentHex = 0xFFD97706,
            followerCount = 8920,
            isFollowed = false,
        ),
    )

    val novels: List<NovelEntity> = listOf(
        NovelEntity(
            id = 1,
            titleBn = "শ্রাবণের শেষ চিঠি",
            subtitleBn = "বৃষ্টিভেজা বারান্দা আর না-পাঠানো এক খামের গল্প",
            authorId = 1,
            categoryId = "romance",
            moodId = "emotional",
            synopsisBn = "ধানমন্ডির পুরোনো লাল ইটের বাড়ির দোতলার বারান্দায় হঠাৎই খুঁজে পাওয়া যায় পাঁচ বছর আগের একটি না-পাঠানো চিঠি। চিঠির প্রাপক রূপা আজও জানে না, সেদিন শ্রাবণের শেষ বিকেলে অনির্বাণ কেন ট্রেন ছেড়ে নেমে আসেনি। স্মৃতি, বৃষ্টি আর দ্বিতীয় সুযোগের এই আখ্যান আপনাকে ফিরিয়ে নিয়ে যাবে চেনা এক মায়াময় ঢাকায়।",
            charactersCsv = "রূপা, অনির্বাণ, মাধবী মাসি, সোহেল",
            tagsCsv = "বৃষ্টি, প্রেম, ঢাকা, চিঠি, নস্টালজিয়া",
            coverKey = "img_cover_romance",
            coverGradientStartHex = 0xFFFF9A62,
            coverGradientEndHex = 0xFFD9480F,
            statusBn = "চলমান",
            isCompleted = false,
            totalWords = 18400,
            chapterCount = 4,
            rating = 4.9f,
            ratingCount = 1284,
            readsCount = 48600,
            isTrending = true,
            isEditorsPick = true,
            hasNewChapter = true,
            publishedYear = 2026,
        ),
        NovelEntity(
            id = 2,
            titleBn = "রাত্রি দ্বিপ্রহর",
            subtitleBn = "পুরান শহরের লণ্ঠন-জ্বলা গলিতে নিখোঁজ ঘড়িওয়ালার রহস্য",
            authorId = 2,
            categoryId = "thriller",
            moodId = "suspenseful",
            synopsisBn = "প্রতি রাতে ঠিক দুটো তিরিশে পুরোনো ঘড়ির দোকানের দেয়ালঘড়িটা একা একাই বেজে ওঠে। দোকানদার হরেনবাবু নিখোঁজ হওয়ার পর তাঁর রেখে যাওয়া একটি পিতলের চাবি আর আধপোড়া মানচিত্র এসে পৌঁছায় সাংবাদিক আদিত্যর হাতে। কুয়াশায় মোড়া সেই গলিতে প্রতিটি দরজার ওপারে লুকিয়ে আছে আরেকটি সত্য।",
            charactersCsv = "আদিত্য, হরেনবাবু, ইনস্পেক্টর জুবায়ের, নীলা",
            tagsCsv = "রহস্য, গোয়েন্দা, রাত, পুরান শহর, থ্রিলার",
            coverKey = "img_cover_thriller",
            coverGradientStartHex = 0xFF4A372F,
            coverGradientEndHex = 0xFF1A1412,
            statusBn = "সমাপ্ত",
            isCompleted = true,
            totalWords = 24200,
            chapterCount = 4,
            rating = 4.8f,
            ratingCount = 964,
            readsCount = 62100,
            isTrending = true,
            isEditorsPick = true,
            hasNewChapter = false,
            publishedYear = 2025,
        ),
        NovelEntity(
            id = 3,
            titleBn = "সুবর্ণগড়ের উপাখ্যান",
            subtitleBn = "নদীর তীরে পোড়ামাটির প্রাসাদ ও এক বণিককন্যার প্রতিজ্ঞা",
            authorId = 3,
            categoryId = "historical",
            moodId = "nostalgic",
            synopsisBn = "অষ্টাদশ শতকের শেষ প্রান্তে ভাগীরথী আর পদ্মার সংযোগস্থলে ছিল সমৃদ্ধ জনপদ সুবর্ণগড়। রাজার খাজনা আর বণিকদের ষড়যন্ত্রের মাঝে নৌকার মাঝি দেবেন্দ্র ও শিল্পী কন্যার অদম্য সাহস কীভাবে একটি গ্রামের ভবিষ্যৎ বদলে দেয়—তা নিয়েই এই বর্ণাঢ্য ঐতিহাসিক উপন্যাস।",
            charactersCsv = "সুকন্যা, দেবেন্দ্র মাঝি, রাজা প্রতাপনারায়ণ, করিম বখশ",
            tagsCsv = "ইতিহাস, নদী, বাংলা, পোড়ামাটি, মহাকাব্য",
            coverKey = "img_cover_historical",
            coverGradientStartHex = 0xFFE09F3E,
            coverGradientEndHex = 0xFF8C4A0E,
            statusBn = "চলমান",
            isCompleted = false,
            totalWords = 31500,
            chapterCount = 3,
            rating = 4.9f,
            ratingCount = 742,
            readsCount = 35900,
            isTrending = true,
            isEditorsPick = false,
            hasNewChapter = true,
            publishedYear = 2026,
        ),
        NovelEntity(
            id = 4,
            titleBn = "নক্ষত্রের ওপারে",
            subtitleBn = "২০৯৮ সালের ভাসমান বাংলার কাঁচের সেতুতে হারিয়ে যাওয়া স্মৃতি",
            authorId = 7,
            categoryId = "scifi",
            moodId = "suspenseful",
            synopsisBn = "বর্ষার জলসীমা বেড়ে যাওয়ার পর ব-দ্বীপের মানুষ তৈরি করেছে সূর্য-গম্বুজের শহর—‘স্বর্ণদ্বীপ’। সেখানে স্মৃতি সংরক্ষণের প্রকৌশলী রাফি একটি পুরোনো সার্ভার থেকে এমন এক গান উদ্ধার করে, যা কোনো মানুষেরই নয়। সেই সুর অনুসরণ করে সে পৌঁছে যায় নিষিদ্ধ মেঘসেতুর ওপারে।",
            charactersCsv = "রাফি, আরিয়ানা, প্রফেসর সাঈদ, ওরা-৭",
            tagsCsv = "ভবিষ্যৎ, কল্পবিজ্ঞান, বাংলা, মহাকাশ, রহস্য",
            coverKey = "img_cover_scifi",
            coverGradientStartHex = 0xFF3D7A8A,
            coverGradientEndHex = 0xFF1D3E4A,
            statusBn = "চলমান",
            isCompleted = false,
            totalWords = 21900,
            chapterCount = 3,
            rating = 4.7f,
            ratingCount = 618,
            readsCount = 29400,
            isTrending = true,
            isEditorsPick = true,
            hasNewChapter = true,
            publishedYear = 2026,
        ),
        NovelEntity(
            id = 5,
            titleBn = "হলুদ খামের বিকেল",
            subtitleBn = "একজন খেয়ালি ডাকপিয়ন ও মফস্বলের তিন বন্ধু",
            authorId = 5,
            categoryId = "classic",
            moodId = "light",
            synopsisBn = "নব্বইয়ের দশকের এক ছোট শহর। বিকেলের রোদে রিকশার বেল আর চায়ের কাপের টুংটাং শব্দের মাঝে প্রতি শুক্রবার আসে একটি হলুদ খাম—প্রেরকের নাম নেই, ঠিকানা অসম্পূর্ণ। ক্লাসিক বাংলা গদ্যের নির্মল হাসি ও সূক্ষ্ম বিষাদে বোনা এই উপন্যাস আপনার মন হালকা করে দেবে।",
            charactersCsv = "হিমাদ্রি, তপু, শ্যামলদা, বনলতা",
            tagsCsv = "ক্লাসিক, মফস্বল, বন্ধুত্ব, হাস্যরস, স্মৃতি",
            coverKey = "img_cover_classic",
            coverGradientStartHex = 0xFFFFB347,
            coverGradientEndHex = 0xFFC84B04,
            statusBn = "সমাপ্ত",
            isCompleted = true,
            totalWords = 15800,
            chapterCount = 3,
            rating = 4.9f,
            ratingCount = 1520,
            readsCount = 54300,
            isTrending = false,
            isEditorsPick = true,
            hasNewChapter = false,
            publishedYear = 2024,
        ),
        NovelEntity(
            id = 6,
            titleBn = "উঠোনে শিউলি ঝরে",
            subtitleBn = "দুই প্রজন্মের নীরবতা ও একটি যৌথ পরিবারের প্রত্যাবর্তন",
            authorId = 4,
            categoryId = "social",
            moodId = "emotional",
            synopsisBn = "চট্টগ্রামের পাহাড়তলির পুরোনো বাড়িটা বিক্রি হয়ে যাবে—এই খবরে অনেক বছর পর একই ছাদের নিচে ফিরে আসে তিন ভাইবোন। পুরোনো আলমারির গন্ধ, মায়ের হাতের পাটিসাপটা আর অভিমানের স্তর সরিয়ে তারা কি আবার একসাথে বসে চা খেতে পারবে?",
            charactersCsv = "মালিহা, রাহাত, শিউলি খালা, তাসনুভা",
            tagsCsv = "পরিবার, সমাজ, আবেগ, সম্পর্ক, চট্টগ্রাম",
            coverKey = "img_cover_social",
            coverGradientStartHex = 0xFF7CA982,
            coverGradientEndHex = 0xFF31572C,
            statusBn = "সমাপ্ত",
            isCompleted = true,
            totalWords = 19600,
            chapterCount = 3,
            rating = 4.6f,
            ratingCount = 532,
            readsCount = 22800,
            isTrending = false,
            isEditorsPick = false,
            hasNewChapter = false,
            publishedYear = 2025,
        ),
        NovelEntity(
            id = 7,
            titleBn = "শ্যাওলাবাড়ি",
            subtitleBn = "সুরমার ওপারে পরিত্যক্ত দোতলা ঘরের অজানা কাহিনি",
            authorId = 6,
            categoryId = "horror",
            moodId = "suspenseful",
            synopsisBn = "বৃষ্টির রাতে যারা শ্যাওলাবাড়ির খিরকির কাছে গেছে, তাদের প্রত্যেকেই শুনেছে নূপুরের হালকা ঝংকার আর হারমোনিয়ামের ভাঙা সুর। সিলেটের চা-বাগানের পাশে থাকা সেই বাড়িতে এক বর্ষার ছুটিতে থাকতে আসে তিন তরুণ আলোকচিত্রী। তারপর শুরু হয় দীর্ঘতম রাত।",
            charactersCsv = "সাজিদ, ইমন, মৃদুল, বৃদ্ধ মালী",
            tagsCsv = "ভৌতিক, সিলেট, রাত, পরিত্যক্ত বাড়ি, রহস্য",
            coverKey = "img_cover_horror",
            coverGradientStartHex = 0xFF6D4C6D,
            coverGradientEndHex = 0xFF1F1622,
            statusBn = "চলমান",
            isCompleted = false,
            totalWords = 14900,
            chapterCount = 3,
            rating = 4.5f,
            ratingCount = 415,
            readsCount = 19700,
            isTrending = false,
            isEditorsPick = false,
            hasNewChapter = true,
            publishedYear = 2026,
        ),
        NovelEntity(
            id = 8,
            titleBn = "এক কাপ চায়ের দূরত্ব",
            subtitleBn = "শান্তিনিকেতনের শীতের সকালে দুটি অচেনা মানুষের সংলাপ",
            authorId = 8,
            categoryId = "novella",
            moodId = "light",
            synopsisBn = "রেলস্টেশনের পাশে ছোট্ট মাটির ভাঁড়ে চায়ের দোকানে একই বেঞ্চে বসে পড়ে দুই অপরিচিত যাত্রী—একজনের হাতে পুরোনো বেহালা, অন্যজনের হাতে অসম্পূর্ণ ডায়েরি। এক ঘণ্টার ট্রেন দেরি কীভাবে বদলে দেয় দুজনের জীবনের দিক, তারই কোমল ছোট উপন্যাস।",
            charactersCsv = "অভ্র, মৈত্রেয়ী, চায়ের দোকানি রতন",
            tagsCsv = "ছোট উপন্যাস, ভ্রমণ, চা, শান্তিনিকেতন, কোমল",
            coverKey = "img_cover_novella",
            coverGradientStartHex = 0xFFF4A261,
            coverGradientEndHex = 0xFFB5541C,
            statusBn = "সমাপ্ত",
            isCompleted = true,
            totalWords = 7200,
            chapterCount = 3,
            rating = 4.8f,
            ratingCount = 805,
            readsCount = 27600,
            isTrending = false,
            isEditorsPick = true,
            hasNewChapter = false,
            publishedYear = 2025,
        ),
    )

    val chapters: List<ChapterEntity> = listOf(
        // Novel 1: শ্রাবণের শেষ চিঠি (Romance)
        ChapterEntity(
            id = 101,
            novelId = 1,
            chapterNumber = 1,
            titleBn = "বৃষ্টি আর পুরোনো বারান্দা",
            content = """আকাশটা সকাল থেকেই মেঘলা ছিল, যেন কোনো পুরোনো কথা বুকে চেপে ধরে বসে আছে। রূপা যখন জানালার কপাট দুটো খুলে দিল, তখন প্রথম ফোঁটা বৃষ্টিটা এসে পড়ল তার কপালে। নিচের রাস্তায় রিকশার ক্রিং-ক্রিং শব্দ আর চায়ের দোকানে কেটলির মৃদু শিস—সব মিলিয়ে ধানমন্ডির এই গলিটা আজও পাঁচ বছর আগের মতোই আছে।

দোতলার গ্রিলের কোণে রাখা টবে কদম ফুলের দুটো কুঁড়ি ফুটেছে। রূপা মাটির ভাঁড়ে ধোঁয়া-ওঠা চা নিয়ে বসেছিল কাঠের চেয়ারটায়। হঠাৎই পুরোনো বইয়ের তাক ঝাড়তে গিয়ে রবীন্দ্রসঙ্গীতের স্বরলিপি বইয়ের ভেতর থেকে খসে পড়ল একটি হালকা হলুদ খাম। খামের ওপর নীল কালিতে লেখা ছোট্ট একটি ঠিকানা—তারই নাম।

হাত দুটো সামান্য কেঁপে উঠল। অনির্বাণের হাতের লেখা সে হাজার মানুষের ভিড়েও চিনতে পারে। বাঁকানো ‘র’, আর মাত্রার ওপর অকারণে সামান্য দীর্ঘ টান। খামের কোণে শুকিয়ে যাওয়া একটি ছোট্ট ফুলের পাপড়ি তখনও লেগে আছে, ঠিক যেন সময়ের কোনো ভাঁজ।

রূপা সুতোটা আলগা করে চিঠিটা খুলল। বাইরে তখন ঝমঝমিয়ে শ্রাবণ নেমেছে। রাস্তার সোডিয়াম বাতিগুলো জলের পর্দায় অস্পষ্ট সোনালি রেখা আঁকছে। চিঠির প্রথম লাইনটা পড়তেই বুকের ভেতরটা কেমন যেন ফাঁকা হয়ে গেল—“রূপা, যদি কোনোদিন এই খামটা তোমার হাতে পৌঁছায়, তবে জেনো সেদিন স্টেশনে আমি দাঁড়িয়েছিলাম ঠিকই, শুধু ডাকার সাহসটা হারিয়ে ফেলেছিলাম…”

বাকি শব্দগুলো ঝাপসা হয়ে গেল কি বৃষ্টির ছাঁটে, নাকি চোখের কোণে জমে ওঠা অদৃশ্য শিশিরে—রূপা বুঝতে চাইল না। সে শুধু খামটা বুকের কাছে চেপে ধরে তাকিয়ে রইল ভেজা রাস্তার ওপারে, যেখানে এখনো একটা রিকশা থেমে আছে চেনা সেই ছাতার আড়ালে।""",
            wordCount = 248,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "৩ দিন আগে",
        ),
        ChapterEntity(
            id = 102,
            novelId = 1,
            chapterNumber = 2,
            titleBn = "কমলাপুর স্টেশনের সেই বিকেল",
            content = """পাঁচ বছর আগের সেই বিকেলে প্ল্যাটফর্ম নম্বর চারে অদ্ভুত কোলাহল ছিল। চায়ের ফেরিওয়ালার হাঁক, মাইকের অস্পষ্ট ঘোষণা, আর দৌড়াতে থাকা যাত্রীদের তাড়াহুড়ো। তার ঠিক মাঝখানে একটি নীল শাড়ি পরে স্থির দাঁড়িয়ে ছিল রূপা।

অনির্বাণ এসেছিল প্রায় পনেরো মিনিট দেরি করে, হাতে ছিল সাদা কাগজে মোড়ানো দুটো কদম ফুল আর একটি বাদামি ডায়েরি। ট্রেনের হুইসেল যখন প্রথমবার বেজে উঠল, তখন দুজনের মাঝখানে দূরত্ব ছিল মাত্র দশ হাত। তবু কেন যেন মনে হয়েছিল, সেই দশ হাত পেরোতে শতাব্দী লেগে যাবে।

“আমি ভেবেছিলাম তুই আর আসবি না,” রূপা খুব নিচু স্বরে বলেছিল। ওর চোখে তখন অভিমানের চেয়েও বেশি ছিল ক্লান্তি।

“আসার ইচ্ছেটা ছিল প্রবল, কিন্তু কিছু কথা বলার আগে মানুষ নিজেকেই ভয় পায়,” উত্তর দিয়েছিল অনির্বাণ। আজ যখন রূপা পুরোনো চিঠির দ্বিতীয় পাতাটা উল্টাল, তখন সে প্রথমবার জানতে পারল—সেদিন অনির্বাণের পকেটে চট্টগ্রামের একমুখী টিকিট ছিল না, ছিল দুটি ফিরতি টিকিট।

মাধবী মাসি নিচ থেকে ডাক দিলেন, “রূপা, বারান্দায় বসে ভিজছিস নাকি? চা ঠান্ডা হয়ে গেল তো!” রূপা তাড়াতাড়ি চিঠিটা ভাঁজ করে টেবিলের ওপর রাখল। কিন্তু তার মনে হলো, এই শহরের কোনো একটা কোণে হয়তো সেই গল্পটার এখনো একটা শেষ অধ্যায় বাকি আছে।""",
            wordCount = 198,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "২ দিন আগে",
        ),
        ChapterEntity(
            id = 103,
            novelId = 1,
            chapterNumber = 3,
            titleBn = "ছায়ার ওপারে কণ্ঠস্বর",
            content = """পরদিন বিকেলে টিএসসির বইয়ের স্টলের সামনে হঠাৎই দেখা হলো সোহেলের সাথে। অনির্বাণের সবচেয়ে কাছের বন্ধু। সোহেল তখনো আগের মতোই কাঁধে কাপড়ের ঝোলা নিয়ে ঘুরে বেড়ায়, চশমার কাচ বৃষ্টির ফোঁটায় ভিজে ঝাপসা।

“তুই এখনো এই শহরে?” সোহেল অবাক হয়ে হাসল। “আমি তো ভেবেছিলাম লেখালেখি ছেড়ে পাহাড়ে চলে গেছিস।”

রূপা হালকা হেসে বলল, “পাহাড় তো ডাকেনি, কিন্তু একটা পুরোনো চিঠি কাল রাতে খুব করে ডাকল।” কথাটা শুনেই সোহেলের হাসিটা থেমে গেল। সে কয়েক মুহূর্ত রূপার চোখের দিকে তাকিয়ে থেকে ধীরে ধীরে বলল, “তাহলে তুই পেয়েছিস। ও গত মাসেই ঢাকা ফিরেছে—পুরোনো প্রেসের পাশেই একটা ছোট্ট পাঠাগার খুলেছে।”

হৃদস্পন্দন যেন এক মুহূর্তের জন্য থমকে গেল। রাস্তার ওপারে কৃষ্ণচূড়ার ডাল থেকে টুপটাপ জল ঝরছে। রূপা কাঁধের ব্যাগটা ঠিক করে নিল। আজ আর দেরি করা যাবে না। যে প্রশ্নগুলো পাঁচ বছর ধরে নীরবতায় জমেছিল, আজ বৃষ্টি থামার আগেই তাদের উত্তর খুঁজতে হবে।""",
            wordCount = 152,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "গতকাল",
        ),
        ChapterEntity(
            id = 104,
            novelId = 1,
            chapterNumber = 4,
            titleBn = "পাঠাগারের নীল বাতি",
            content = """সন্ধ্যার পর নীলক্ষেতের গলি পেরিয়ে ছোট্ট কাঠের সিঁড়িটা উঠে গেছে দোতলায়। দরজার ওপর হাতে আঁকা ছোট্ট ফলক—‘অক্ষর ও মেঘ’। ভেতর থেকে ভেসে আসছে হালকা সেতারের সুর আর পুরোনো কাগজের চেনা গন্ধ।

রূপা দরজায় টোকা দেওয়ার আগেই পর্দাটা সরে গেল। অনির্বাণ দাঁড়িয়ে আছে হাতে একগাদা নতুন মলাট-লাগানো বই নিয়ে। তার চুলের কিনারায় এখনো সামান্য রুপোলি ক্লান্তি, কিন্তু চোখের ভাষাটা একটুও বদলায়নি।

দুজনের কেউই প্রথমে কথা বলল না। জানালার বাইরে তখন শ্রাবণের মেঘ সরে গিয়ে একফালি কমলা আলো ফুটে উঠেছে। অনির্বাণ ধীরে ধীরে বইগুলো টেবিলে রেখে বলল, “খামটা পৌঁছাতে বড় দেরি হয়ে গেল, তাই না?”

রূপা মৃদু হেসে তার ব্যাগ থেকে বের করল সেই পুরোনো হলুদ খাম। “দেরি হয়েছে, কিন্তু ঠিক সময়েই পৌঁছেছে। এবার চা খাওয়াবে?”""",
            wordCount = 128,
            isLocked = true,
            coinCost = 10,
            isDownloaded = false,
            publishedLabelBn = "নতুন",
        ),

        // Novel 2: রাত্রি দ্বিপ্রহর (Thriller)
        ChapterEntity(
            id = 201,
            novelId = 2,
            chapterNumber = 1,
            titleBn = "আড়াইটের ঘড়ি",
            content = """পুরোনো শাঁখারীবাজারের সরু গলিটায় রাত এগারোটার পর আর তেমন কেউ হাঁটে না। শুধু পিতলের ল্যাম্পপোস্টের নিচে ভেজা পাথরের ওপর লম্বা ছায়া পড়ে। সেই গলির শেষ প্রান্তে ছিল হরেনবাবুর ঘড়ির দোকান—‘সময় ও সংকেত’।

রাত তখন ঠিক দুটো তিরিশ। সাংবাদিক আদিত্য তার ফ্ল্যাটের জানালা দিয়ে দেখল, বন্ধ দোকানের শাটারের ফাঁক দিয়ে জ্বলছে ক্ষীণ হলুদ আলো। অথচ পুলিশ বলেছিল, হরেনবাবু নাকি তিন দিন আগে থেকেই নিখোঁজ!

আদিত্য কোটের পকেটে টর্চ আর নোটবুক নিয়ে নিচে নেমে এল। কুয়াশার গন্ধের সাথে মিশে আছে পুরোনো ধূপ আর মরচে-পড়া লোহার গন্ধ। দোকানের দরজার নিচে পড়ে থাকা একটি ছোট্ট চিরকুট তার নজরে এল। তাতে শুধু লেখা তিনটি সংখ্যা: ৪-১২-২৬। আর পাশে আঁকা একটি ভাঙা পেন্ডুলামের রেখাচিত্র।

ঠিক তখনই ভেতর থেকে টিক-টক শব্দ থেমে গেল। এবং ভারী গম্ভীর কণ্ঠে দেয়ালঘড়িটা পরপর তিনবার ঢং-ঢং করে বেজে উঠল। আদিত্য নিশ্চিত ছিল, গলির অন্য প্রান্তে ঠিক এই মুহূর্তে আরও একজন মানুষ দাঁড়িয়ে আছে—যার পায়ের শব্দ ভেজা পাথরে শোনা যাচ্ছে না।""",
            wordCount = 171,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "১ সপ্তাহ আগে",
        ),
        ChapterEntity(
            id = 202,
            novelId = 2,
            chapterNumber = 2,
            titleBn = "পিতলের চাবি",
            content = """ইনস্পেক্টর জুবায়ের কফির কাপে চুমুক দিয়ে চিরকুটটা আলোর দিকে ধরলেন। “সংখ্যাগুলো কোনো ব্যাংকের লকার নম্বর নয়, আদিত্য। ভালো করে দেখো—এগুলো পুরোনো পোস্ট অফিসের বাক্সের চিহ্ন।”

আদিত্য মাথা নাড়ল। “আমারও তাই মনে হয়েছে। কিন্তু তার চেয়েও অদ্ভুত ব্যাপার কী জানেন? হরেনবাবুর দোকানের প্রতিটি ঘড়ি ঠিক দুটো তিরিশেই থামিয়ে রাখা হয়েছে—শুধু একটি ছাড়া।”

“কোনটি?”

“জানালায় ঝোলানো কাঁসার পকেট ঘড়িটা। ওর পেছনে খোদাই করা আছে একটি নাম—‘নীলাভ্র’।”

জুবায়েরের চোখ দুটো মুহূর্তেই সতর্ক হয়ে উঠল। এই নামটা তিনি আগেও শুনেছেন, পনেরো বছর আগের একটি অমীমাংসিত নথির পাতায়। সেই রাতেই দুজনে রওনা দিলেন পুরোনো সদরঘাটের পরিত্যক্ত গুদামের দিকে।""",
            wordCount = 112,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "৫ দিন আগে",
        ),
        ChapterEntity(
            id = 203,
            novelId = 2,
            chapterNumber = 3,
            titleBn = "আধপোড়া মানচিত্র",
            content = """গুদামের লোহার দরজাটা খুলতেই ভেতর থেকে বেরিয়ে এল পুরোনো কাগজ আর নোনা বাতাসের ঝাপটা। টেবিলের ওপর তখনও একটি মোমবাতি গলে শেষ হওয়ার পথে। পাশে রাখা রয়েছে একটি পিতলের চাবি আর লাল কালি দিয়ে দাগানো শহরের আধপোড়া মানচিত্র।

মানচিত্রের ঠিক কেন্দ্রে বৃত্ত এঁকে চিহ্নিত করা হয়েছে একটি পুরোনো প্রাসাদের ভূগর্ভস্থ পথ। আদিত্য টর্চটা তুলে ধরল দেয়ালের দিকে—আর ঠিক তখনই ছায়ার ভেতর থেকে একটি পরিচিত কণ্ঠস্বর ভেসে এল: “এত দেরি করে এলে কেন, আদিত্য? সত্যিটা তো আরও আগেই জানা উচিত ছিল।”""",
            wordCount = 87,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৪ দিন আগে",
        ),
        ChapterEntity(
            id = 204,
            novelId = 2,
            chapterNumber = 4,
            titleBn = "শেষ কাঁটা",
            content = """হরেনবাবু জীবিত ছিলেন, কিন্তু বন্দি ছিলেন নিজেরই আবিষ্কারের জালে। তিনি ধীরে ধীরে জানালেন, পনেরো বছর আগে হারিয়ে যাওয়া দুর্লভ পান্ডুলিপিগুলো রক্ষার জন্যই তিনি সময়ের এই ধাঁধা তৈরি করেছিলেন।

যখন সকালের প্রথম আলো নদীর ওপারে ছড়িয়ে পড়ল, তখন গলির সেই দেয়ালঘড়িটা আবার ঠিকমতো চলতে শুরু করল। শহর জেগে উঠল, কিন্তু রাতের সেই কুয়াশাচ্ছন্ন রহস্যের কথা শুধু তিনজনই জানল।""",
            wordCount = 67,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৩ দিন আগে",
        ),

        // Novel 3: সুবর্ণগড়ের উপাখ্যান (Historical)
        ChapterEntity(
            id = 301,
            novelId = 3,
            chapterNumber = 1,
            titleBn = "সোনালি গোধূলির নৌকা",
            content = """পশ্চিম আকাশ তখন গলানো সোনার মতো জ্বলছে। ভাগীরথীর প্রশস্ত বুকে ভেসে চলেছে একটি মাস্তুল-তোলা কাঠের নৌকা। হাল ধরে বসে আছে তরুণ মাঝি দেবেন্দ্র, আর তার চোখের কোণে দূর দিগন্তে জেগে ওঠা পোড়ামাটির মন্দিরচূড়া।

সুবর্ণগড় তখন বাংলার অন্যতম শ্রেষ্ঠ বাণিজ্যকেন্দ্র। রেশমের থান, মশলা আর তামার শিল্পে মুখরিত প্রতিটি ঘাট। কিন্তু সেই সন্ধ্যায় বাতাসে ছিল এক অজানা অস্থিরতার গন্ধ। রাজার দরবার থেকে নতুন ফরমান জারি হয়েছে—আগামী পূর্ণিমার আগেই সমস্ত নৌকাকে দ্বিগুণ খাজনা দিতে হবে।

নৌকার ছইয়ের নিচে বসে সুকন্যা তার শেষ পোড়ামাটির ফলকটি নরম কাপড়ে মুড়ে রাখছিল। তার চোখে ভয় ছিল না; বরং ছিল এমন এক দৃঢ়তা, যা নদীর স্রোতের চেয়েও গভীর। “দেবেন্দ্রদা,” সে শান্ত স্বরে বলল, “যে রাজপ্রাসাদ মানুষের ঘাম চেনে না, তার দেয়ালও একদিন নুয়ে পড়ে।”""",
            wordCount = 132,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৬ দিন আগে",
        ),
        ChapterEntity(
            id = 302,
            novelId = 3,
            chapterNumber = 2,
            titleBn = "রাজদরবারের গুপ্তচর",
            content = """রাতের বাজারে তখন মশালের আলোয় লাল হয়ে উঠেছে বটতলার চত্বর। করিম বখশ চুপিচুপি সুকন্যার হাতে গুঁজে দিল একটি সিলমোহর-করা তালপাতা। “এখানেই লেখা আছে, কারা খাজনার আসল হিসাব লুকিয়ে রেখেছে,” সে ফিসফিসিয়ে বলল।

সুবর্ণগড়ের অলিগলিতে তখন কেবল বাতাসের শিস নয়, ইতিহাসও যেন নিঃশ্বাস আটকে অপেক্ষা করছিল এক নতুন ভোরের জন্য।""",
            wordCount = 58,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৪ দিন আগে",
        ),
        ChapterEntity(
            id = 303,
            novelId = 3,
            chapterNumber = 3,
            titleBn = "অগ্নিপরীক্ষা",
            content = """ভোরের আজানের সাথে সাথে ঘাটে এসে ভিড়ল চল্লিশটি গ্রাম্য নৌকা। কোনো অস্ত্র নয়, বরং হাজারো শিল্পী ও মাঝির ঐক্যবদ্ধ নীরব প্রতিবাদে সেদিন স্তব্ধ হয়ে গিয়েছিল রাজার সেনাপতি। নদীর বুক চিড়ে উঠে এল এক নতুন সূর্য—সুবর্ণগড়ের মুক্ত আকাশ।""",
            wordCount = 43,
            isLocked = true,
            coinCost = 10,
            isDownloaded = false,
            publishedLabelBn = "নতুন",
        ),

        // Novel 4: নক্ষত্রের ওপারে (Sci-Fi)
        ChapterEntity(
            id = 401,
            novelId = 4,
            chapterNumber = 1,
            titleBn = "মেঘসেতুর প্রথম সূর্যোদয়",
            content = """২০৯৮ সালের সকালগুলো শুরু হয় কাঁচের গম্বুজের ভেতর কৃত্রিম শিশিরের শব্দে। নিচে বিস্তীর্ণ সোনালি নদী-বদ্বীপ, আর তার তিনশো মিটার ওপরে ঝুলে আছে স্বর্ণদ্বীপের ভাসমান বাগানগুলো।

স্মৃতি-প্রকৌশলী রাফি তার হলোগ্রাফিক ডেস্কে বসে কাজ করছিল। হঠাৎই পুরোনো আর্কাইভ সেক্টর ‘পদ্মা-০৯’ থেকে ভেসে এল একটি অচেনা তরঙ্গ। কম্পিউটারের পর্দায় ফুটে উঠল কোনো গাণিতিক সংকেত নয়—বরং একটি ভাঙা বাংলা ভাটিয়ালি গানের সুর!

“ওরা-৭, এই ফাইলের উৎস কোথায়?” রাফি জানতে চাইল।

কৃত্রিম সহকারী কিছুক্ষণ নীরব থেকে জানাল, “উৎস অজানা। তবে সুরটির বয়স প্রায় একশো বছর। এটি মেঘসেতুর নিষিদ্ধ পশ্চিম গম্বুজ থেকে সম্প্রচারিত হচ্ছে।”

সেদিনই রাফি বুঝতে পারল, ভবিষ্যতের এই ঝকঝকে শহরের নিচে এখনো বেঁচে আছে হারিয়ে যাওয়া মানুষের কণ্ঠস্বর।""",
            wordCount = 123,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৫ দিন আগে",
        ),
        ChapterEntity(
            id = 402,
            novelId = 4,
            chapterNumber = 2,
            titleBn = "নিষিদ্ধ বাগানের দ্বার",
            content = """কাঁচের সেতু পেরোতে গিয়ে রাফির সাথে পরিচয় হলো আরিয়ানার—সে এই ভাসমান অরণ্যের শেষ উদ্ভিদবিজ্ঞানী। তার কাছে সংরক্ষিত ছিল বাংলার শেষ প্রকৃত শিউলি ও বকুল গাছের বীজ।

“সবাই যখন কেবল তথ্য জমা করতে ব্যস্ত, তখন আমি মাটির গন্ধটা বাঁচিয়ে রেখেছি,” আরিয়ানা মৃদু হেসে বলল।""",
            wordCount = 46,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৩ দিন আগে",
        ),
        ChapterEntity(
            id = 403,
            novelId = 4,
            chapterNumber = 3,
            titleBn = "নক্ষত্রের সংকেত",
            content = """রাতের আকাশে তখন অর্ধচন্দ্রের পাশে জ্বলজ্বল করছে কৃত্রিম উপগ্রহের সারি। ঠিক মধ্যরাতে মেঘসেতুর মাঝখানে দাঁড়িয়ে রাফি সেই গানটি আবার বাজিয়ে দিল—আর অবাক বিস্ময়ে দেখল, দিগন্তের ওপারের প্রতিটি গম্বুজ একে একে কমলা আলোয় সাড়া দিচ্ছে!""",
            wordCount = 40,
            isLocked = true,
            coinCost = 15,
            isDownloaded = false,
            publishedLabelBn = "নতুন",
        ),

        // Novel 5: হলুদ খামের বিকেল (Classic)
        ChapterEntity(
            id = 501,
            novelId = 5,
            chapterNumber = 1,
            titleBn = "শুক্রবারের অদ্ভুত ডাক",
            content = """আমাদের ছোট মফস্বল শহরে ডাকপিয়ন হরিপদবাবুর সাইকেলের বেল শোনা যেত বিকেল ঠিক চারটে পনেরোয়। বেলের শব্দটা ছিল একেবারে আলাদা—ক্রিং, ক্রিং, তারপর একটু থেমে আরেকটা মিষ্টি ক্রিং।

হিমাদ্রি প্রতিদিন চায়ের দোকানের বেঞ্চে বসে থাকত শুধু দেখার জন্য, আজ কার নামে হলুদ খাম আসে। খামগুলোর ওপর কোনো প্রেরকের নাম থাকত না, কিন্তু ভেতরে থাকত এক লাইনের ছোট্ট কোনো বিস্ময়: “আজ আকাশের রঙ দেখার কথা ভুলবেন না।” কিংবা “বৃষ্টি এলে পুরোনো বন্ধুকে অন্তত একবার মনে করবেন।”

তপু হাসতে হাসতে বলল, “আরে, এটা নিশ্চয়ই আমাদের শ্যামলদার কাজ! ও ছাড়া এই শহরে এত বেকার দার্শনিক আর কে আছে?”

কিন্তু শ্যামলদা যখন চায়ে চুমুক দিয়ে গভীর গলায় বললেন, “হতে পারে, আবার নাও হতে পারে”—তখনই শুরু হলো শহরের সবচেয়ে মজার অনুসন্ধান।""",
            wordCount = 132,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "২ সপ্তাহ আগে",
        ),
        ChapterEntity(
            id = 502,
            novelId = 5,
            chapterNumber = 2,
            titleBn = "ছাদের ওপর আড্ডা",
            content = """সন্ধ্যা নামতেই হিমাদ্রিদের ছাদে জমে উঠল তুমুল আড্ডা। মুড়ি, কাঁচামরিচ আর সরিষার তেলের সাথে যুক্ত হলো বনলতার আনা গরম সিঙাড়া। সবাই মিলে তালিকা বানাতে শুরু করল, কোন শুক্রবার কে কোন খাম পেয়েছে।

শেষে দেখা গেল, প্রতিটি খাম এসে পৌঁছেছে ঠিক সেই দিন—যেদিন সেই মানুষটির মন সবচেয়ে বেশি খারাপ ছিল।""",
            wordCount = 58,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "১ সপ্তাহ আগে",
        ),
        ChapterEntity(
            id = 503,
            novelId = 5,
            chapterNumber = 3,
            titleBn = "শেষ চিঠির ঠিকানা",
            content = """একদিন আবিষ্কৃত হলো, হলুদ খামের আসল লেখক আর কেউ নন—শহরের বৃদ্ধ লাইব্রেরিয়ান। তিনি চেয়েছিলেন, ব্যস্ত জীবনের ফাঁকে মানুষ যেন একটুখানি আকাশের দিকে তাকায়। সেদিনের পর থেকে আর কেউ অজ্ঞাত চিঠি পায়নি, কারণ পুরো শহরটাই একে অপরকে ভালো কথা লিখতে শিখে গিয়েছিল।""",
            wordCount = 48,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৫ দিন আগে",
        ),

        // Novel 6: উঠোনে শিউলি ঝরে (Social)
        ChapterEntity(
            id = 601,
            novelId = 6,
            chapterNumber = 1,
            titleBn = "পাহাড়তলির পুরোনো গেট",
            content = """অনেক বছর পর লোহার গেটটা ঠেলতেই মৃদু ক্যাঁচ শব্দ হলো। উঠোনের শিউলি গাছটা এখনো তেমনি দাঁড়িয়ে আছে, শুধু ডালগুলো ছাদের কার্নিশ ছুঁয়ে ফেলেছে। মালিহা তার সুটকেসটা বারান্দায় রেখে দীর্ঘশ্বাস ফেলল।

বাড়ির ভেতর থেকে ভেসে আসছে হালকা এলাচ আর আদা-চায়ের গন্ধ। শিউলি খালা দোরগোড়ায় দাঁড়িয়ে অবাক হয়ে দেখলেন, “তুই এসেছিস রে মা? কতদিন পর এই উঠোনটা আবার ভরল!”""",
            wordCount = 68,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "১ সপ্তাহ আগে",
        ),
        ChapterEntity(
            id = 602,
            novelId = 6,
            chapterNumber = 2,
            titleBn = "অভিমানের স্তর",
            content = """রাতে খাবার টেবিলে কেউই বাড়ি বিক্রির কথাটা প্রথমে তুলতে পারল না। রাহাত চুপচাপ ভাত নাড়ছিল, আর তাসনুভা তাকিয়ে ছিল দেয়ালের পুরোনো ফ্যামিলি ফটোটার দিকে। মায়ের হাসিমাখা মুখটা যেন এখনো সবাইকে আগলে ধরে আছে।""",
            wordCount = 38,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৬ দিন আগে",
        ),
        ChapterEntity(
            id = 603,
            novelId = 6,
            chapterNumber = 3,
            titleBn = "নতুন ভোরের উঠোন",
            content = """ভোরবেলা শিউলি কুড়াতে গিয়ে তিন ভাইবোন একসাথে হেসে উঠল। সেই হাসির শব্দেই সব সিদ্ধান্ত বদলে গেল—এই বাড়ি বিক্রি হবে না; বরং প্রতি শরতে এখানেই ফিরে আসবে পরিবারের শিকড়।""",
            wordCount = 32,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৪ দিন আগে",
        ),

        // Novel 7: শ্যাওলাবাড়ি (Horror)
        ChapterEntity(
            id = 701,
            novelId = 7,
            chapterNumber = 1,
            titleBn = "সুরমার কুয়াশা",
            content = """সন্ধ্যা নামতেই চা-বাগানের ওপর নেমে এল ঘন সাদা কুয়াশা। সাজিদ ক্যামেরার লেন্স পরিষ্কার করতে করতে বলল, “এই বাড়িটা নিয়ে এত গল্প শুনেছি, অথচ দেখ—কী শান্ত!”

কিন্তু বৃদ্ধ মালী হারিকেনটা উঁচু করে ধরে ফিসফিস করে বললেন, “রাত বারোটার পর দোতলার পশ্চিমের জানালাটা খুলবেন না বাবু। ওখান থেকে বাতাস নয়, পুরোনো দিনের সুর আসে।”""",
            wordCount = 62,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৩ দিন আগে",
        ),
        ChapterEntity(
            id = 702,
            novelId = 7,
            chapterNumber = 2,
            titleBn = "হারমোনিয়ামের ভাঙা সুর",
            content = """রাত ঠিক বারোটা দশ। বিদ্যুৎ চলে যাওয়ার ঠিক পাঁচ মিনিট পরই নিচতলার অন্ধকার থেকে ভেসে এল একটি মৃদু সুর—যেন কেউ অনেক দূর থেকে পুরোনো হারমোনিয়ামের রিডে আঙুল বোলাচ্ছে। ইমন টর্চ জ্বেলে সিঁড়ির দিকে যেতেই দেখল, ধুলোর ওপর পড়ে আছে ভেজা পায়ের ছাপ।""",
            wordCount = 47,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "২ দিন আগে",
        ),
        ChapterEntity(
            id = 703,
            novelId = 7,
            chapterNumber = 3,
            titleBn = "ভোরের আলো",
            content = """সারারাত জেগে থাকার পর যখন প্রথম পাখির ডাক শোনা গেল, তখন দেখা গেল পশ্চিমের জানালাটা ভেতর থেকেই বন্ধ। শুধু ক্যামেরার মেমোরি কার্ডে রয়ে গেছে একটি রহস্যময় ছায়ামূর্তির অস্পষ্ট আলোকচিত্র।""",
            wordCount = 34,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "নতুন",
        ),

        // Novel 8: এক কাপ চায়ের দূরত্ব (Novella)
        ChapterEntity(
            id = 801,
            novelId = 8,
            chapterNumber = 1,
            titleBn = "শীতের স্টেশন ও মাটির ভাঁড়",
            content = """বোলপুর স্টেশনে সকালের রোদ তখনো ঠিকমতো নামেনি। চায়ের দোকানি রতন গরম দুধ-চা ঢালছে মাটির ভাঁড়ে। একই কাঠের বেঞ্চে এসে বসলেন দুজন অচেনা যাত্রী—অভ্র আর মৈত্রেয়ী।

“ট্রেনটা কি সত্যিই এক ঘণ্টা দেরি?” মৈত্রেয়ী জিজ্ঞেস করল।

“দেরি না হলে তো এই শীতের সকালটা এত সুন্দর করে দেখা হতো না,” হেসে উত্তর দিল অভ্র, পাশে রাখা পুরোনো বেহালার বাক্সে হাত রেখে।""",
            wordCount = 67,
            isLocked = false,
            coinCost = 0,
            isDownloaded = true,
            publishedLabelBn = "১০ দিন আগে",
        ),
        ChapterEntity(
            id = 802,
            novelId = 8,
            chapterNumber = 2,
            titleBn = "অসম্পূর্ণ ডায়েরি",
            content = """কথার ফাঁকে মৈত্রেয়ী জানাল সে একজন চিত্রশিল্পী, রঙের খোঁজে বেরিয়েছে শহর ছেড়ে। আর অভ্র জানাল সে গানের সুর খোঁজে মানুষের হাসি-কান্নার মাঝে। দুজনের আড্ডায় কখন যে এক ঘণ্টা কেটে গেল, কেউই টের পেল না।""",
            wordCount = 39,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৯ দিন আগে",
        ),
        ChapterEntity(
            id = 803,
            novelId = 8,
            chapterNumber = 3,
            titleBn = "আবার দেখা হবে",
            content = """ট্রেনের হুইসেল বাজলে দুজন দুজনের ঠিকানা লিখল না—শুধু রেখে গেল একটি প্রতিশ্রুতি: পরের শীতে ঠিক এই বেঞ্চেই আবার হবে আরেক কাপ চায়ের আড্ডা।""",
            wordCount = 26,
            isLocked = false,
            coinCost = 0,
            isDownloaded = false,
            publishedLabelBn = "৮ দিন আগে",
        ),
    )

    val initialProgress: List<ReadingProgressEntity> = listOf(
        ReadingProgressEntity(
            novelId = 1,
            chapterId = 102,
            chapterNumber = 2,
            scrollIndex = 1,
            percentComplete = 0.42f,
            isChapterCompleted = false,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 15,
        ),
        ReadingProgressEntity(
            novelId = 2,
            chapterId = 204,
            chapterNumber = 4,
            scrollIndex = 0,
            percentComplete = 1.0f,
            isChapterCompleted = true,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 24,
        ),
        ReadingProgressEntity(
            novelId = 5,
            chapterId = 502,
            chapterNumber = 2,
            scrollIndex = 0,
            percentComplete = 0.66f,
            isChapterCompleted = false,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 8,
        ),
    )

    val initialBookmarks: List<BookmarkEntity> = listOf(
        BookmarkEntity(novelId = 1, shelfId = "reading", savedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 5),
        BookmarkEntity(novelId = 5, shelfId = "reading", savedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 12),
        BookmarkEntity(novelId = 3, shelfId = "want_to_read", savedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 30),
        BookmarkEntity(novelId = 4, shelfId = "want_to_read", savedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 48),
        BookmarkEntity(novelId = 2, shelfId = "finished", savedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 72),
    )

    val initialHighlights: List<HighlightEntity> = listOf(
        HighlightEntity(
            novelId = 1,
            chapterId = 101,
            paragraphIndex = 3,
            selectedText = "যদি কোনোদিন এই খামটা তোমার হাতে পৌঁছায়, তবে জেনো সেদিন স্টেশনে আমি দাঁড়িয়েছিলাম ঠিকই, শুধু ডাকার সাহসটা হারিয়ে ফেলেছিলাম…",
            note = "এই লাইনটাই পুরো উপন্যাসের প্রাণ—নীরব ভালোবাসার অসাধারণ প্রকাশ।",
            colorHex = 0xFFFFD8A8,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 60 * 6,
        ),
        HighlightEntity(
            novelId = 5,
            chapterId = 501,
            paragraphIndex = 1,
            selectedText = "আজ আকাশের রঙ দেখার কথা ভুলবেন না।",
            note = "প্রতিদিনের ব্যস্ততার মাঝে মনে রাখার মতো একটি বাক্য।",
            colorHex = 0xFFCDEFD8,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 60 * 24,
        ),
    )

    val initialReactions: List<ReactionEntity> = listOf(
        ReactionEntity(101, "love", 142, true),
        ReactionEntity(101, "emotional", 98, false),
        ReactionEntity(101, "thrilling", 14, false),
        ReactionEntity(101, "masterpiece", 64, false),
        ReactionEntity(102, "love", 86, false),
        ReactionEntity(102, "emotional", 74, true),
        ReactionEntity(201, "thrilling", 168, true),
        ReactionEntity(201, "masterpiece", 92, false),
        ReactionEntity(301, "masterpiece", 54, false),
        ReactionEntity(501, "love", 121, false),
    )

    val initialComments: List<CommentEntity> = listOf(
        CommentEntity(
            novelId = 1,
            chapterId = 101,
            userName = "তাহমিনা আক্তার",
            body = "কদম ফুল আর ধোঁয়া-ওঠা চায়ের বর্ণনা পড়ে মনে হলো সত্যিই বৃষ্টির বিকেলে ধানমন্ডির বারান্দায় বসে আছি!",
            isSpoiler = false,
            likes = 34,
            createdAtLabel = "২ ঘণ্টা আগে",
        ),
        CommentEntity(
            novelId = 1,
            chapterId = 102,
            userName = "অর্ণব পাল",
            body = "দুটো ফিরতি টিকিটের অংশটা পড়ে সত্যিই চোখে জল এসে গেল। অনির্বাণ এতটা নীরবে ভালোবাসত!",
            isSpoiler = true,
            likes = 27,
            createdAtLabel = "৫ ঘণ্টা আগে",
        ),
        CommentEntity(
            novelId = 2,
            chapterId = 201,
            userName = "রাকিব হাসান",
            body = "রাত আড়াইটায় ঘড়ি বেজে ওঠার দৃশ্যটা দারুণ গা-ছমছমে ছিল। এক নিঃশ্বাসে পড়ে ফেলেছি।",
            isSpoiler = false,
            likes = 41,
            createdAtLabel = "১ দিন আগে",
        ),
        CommentEntity(
            novelId = 2,
            chapterId = 203,
            userName = "সুমি দাস",
            body = "হরেনবাবু আসলে নিজেই পান্ডুলিপি লুকিয়ে রেখেছিলেন—এই টুইস্টটা একদমই আশা করিনি!",
            isSpoiler = true,
            likes = 19,
            createdAtLabel = "২ দিন আগে",
        ),
    )

    val initialReadingLists: List<ReadingListEntity> = listOf(
        ReadingListEntity(
            titleBn = "বর্ষার সন্ধ্যায় এক কাপ চা",
            descriptionBn = "বৃষ্টির শব্দ, নরম আলো আর মন ভোলানো বাংলা উপন্যাসের সংগ্রহ",
            novelIdsCsv = "1,5,8",
            curatorName = "গল্পসেতু সম্পাদকীয় দল",
            isUserCreated = false,
        ),
        ReadingListEntity(
            titleBn = "রাত জাগা রহস্য ও কল্পবিজ্ঞান",
            descriptionBn = "এক বসায় ঘুম উড়িয়ে দেওয়ার মতো টানটান আখ্যান",
            novelIdsCsv = "2,4,7",
            curatorName = "তানভীর আহমেদ",
            isUserCreated = false,
        ),
        ReadingListEntity(
            titleBn = "বাংলা ও শেকড়ের গল্প",
            descriptionBn = "ইতিহাস, পরিবার আর চেনা জনপদের মায়াময় কথকতা",
            novelIdsCsv = "3,6,5",
            curatorName = "পাঠক ক্লাব ঢাকা",
            isUserCreated = false,
        ),
    )

    val initialDailyStats: List<DailyStatsEntity> = listOf(
        DailyStatsEntity(dateKey = "2026-12-25", minutesRead = 24, chaptersCompleted = 1),
        DailyStatsEntity(dateKey = "2026-12-24", minutesRead = 38, chaptersCompleted = 2),
        DailyStatsEntity(dateKey = "2026-12-23", minutesRead = 31, chaptersCompleted = 1),
        DailyStatsEntity(dateKey = "2026-12-22", minutesRead = 19, chaptersCompleted = 1),
        DailyStatsEntity(dateKey = "2026-12-21", minutesRead = 42, chaptersCompleted = 2),
        DailyStatsEntity(dateKey = "2026-12-20", minutesRead = 27, chaptersCompleted = 1),
        DailyStatsEntity(dateKey = "2026-12-19", minutesRead = 35, chaptersCompleted = 2),
    )
}
