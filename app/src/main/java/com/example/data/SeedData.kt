package com.example.data

object SeedData {
    val defaultMenuItems: List<MenuItem> = listOf(
        // NASHTA (Morning 6 AM – 12 PM)
        MenuItem(
            id = "nashta_nihari",
            name = "Special Beef Nihari",
            urduName = "سپیشل بیف نہاری",
            category = "Nashta",
            priceRs = 650,
            description = "Overnight slow-cooked royal Kasuri beef nihari topped with fresh ginger, lemon, green chili & pure desi ghee.",
            rating = 4.9,
            ratingCount = 412,
            imageKey = "nihari_biryani",
            available = true,
            featured = true,
            prepMins = 12
        ),
        MenuItem(
            id = "nashta_paye",
            name = "Lahori Mutton Paye",
            urduName = "لاہوری مٹن پائے",
            category = "Nashta",
            priceRs = 850,
            description = "Rich bone-marrow broth simmered for 10 hours with royal garam masala. Best enjoyed with crispy kulcha.",
            rating = 4.9,
            ratingCount = 295,
            imageKey = "nihari_biryani",
            available = true,
            featured = true,
            prepMins = 10
        ),
        MenuItem(
            id = "nashta_halwa_puri",
            name = "Shahi Halwa Puri Platter",
            urduName = "شاہی حلوہ پوری پلیٹر",
            category = "Nashta",
            priceRs = 450,
            description = "3 golden fluffy puris, suji saffron halwa, spicy lahore channay, aloo bhujia & tangy achar.",
            rating = 4.8,
            ratingCount = 520,
            imageKey = "hero_feast",
            available = true,
            featured = true,
            prepMins = 12
        ),
        MenuItem(
            id = "nashta_channay",
            name = "Murgh Channay Special",
            urduName = "مرغ چنے سپیشل",
            category = "Nashta",
            priceRs = 420,
            description = "Creamy peppered chickpeas slow-cooked with tender chicken pieces and desi ghee tadka.",
            rating = 4.7,
            ratingCount = 210,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 10
        ),
        MenuItem(
            id = "nashta_paratha",
            name = "Desi Ghee Lachha Paratha",
            urduName = "دیسی گھی لچھا پراٹھا",
            category = "Nashta",
            priceRs = 140,
            description = "Flaky multi-layered tandoori paratha brushed generously with pure desi ghee.",
            rating = 4.8,
            ratingCount = 310,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 8
        ),
        // DESI
        MenuItem(
            id = "desi_biryani",
            name = "Royal Chicken Dum Biryani",
            urduName = "شاہی چکن دم بریانی",
            category = "Desi",
            priceRs = 550,
            description = "Fragrant aged basmati rice layered with saffron, tender spiced chicken, caramelized onions & mint.",
            rating = 4.9,
            ratingCount = 640,
            imageKey = "nihari_biryani",
            available = true,
            featured = true,
            prepMins = 18
        ),
        MenuItem(
            id = "desi_mutton_pulao",
            name = "Yakhni Mutton Pulao",
            urduName = "یخنی مٹن پلاؤ",
            category = "Desi",
            priceRs = 980,
            description = "Aromatic lamb stock pulao with melt-in-mouth mutton chunks served with fresh zeera raita.",
            rating = 4.8,
            ratingCount = 285,
            imageKey = "nihari_biryani",
            available = true,
            featured = false,
            prepMins = 20
        ),
        // KARAHI
        MenuItem(
            id = "karahi_mutton_full",
            name = "Serina Special Mutton Karahi (1kg)",
            urduName = "سرینا سپیشل مٹن کڑاہی",
            category = "Karahi",
            priceRs = 3600,
            description = "Fresh Kasuri mutton tossed in black iron wok with ripe tomatoes, green chilies, ginger & pure butter.",
            rating = 5.0,
            ratingCount = 478,
            imageKey = "bbq_karahi",
            available = true,
            featured = true,
            prepMins = 35
        ),
        MenuItem(
            id = "karahi_chicken_full",
            name = "Charcoal Chicken Karahi (1kg)",
            urduName = "چکن کڑاہی سپیشل",
            category = "Karahi",
            priceRs = 2150,
            description = "Signature smoky chicken karahi crafted with crushed coriander, black pepper & sizzling butter.",
            rating = 4.9,
            ratingCount = 590,
            imageKey = "bbq_karahi",
            available = true,
            featured = true,
            prepMins = 28
        ),
        MenuItem(
            id = "karahi_white",
            name = "Makhni White Chicken Karahi",
            urduName = "مکھنی وائٹ کڑاہی",
            category = "Karahi",
            priceRs = 2350,
            description = "Velvety cream and yogurt gravy infused with white pepper, cardamom & roasted almonds.",
            rating = 4.8,
            ratingCount = 198,
            imageKey = "bbq_karahi",
            available = true,
            featured = false,
            prepMins = 28
        ),
        // BBQ
        MenuItem(
            id = "bbq_seekh_kabab",
            name = "Beef Seekh Kabab (4 pcs)",
            urduName = "بیف سیخ کباب",
            category = "BBQ",
            priceRs = 720,
            description = "Juicy charcoal-grilled minced beef skewers seasoned with herbs, served with mint chutney & salad.",
            rating = 4.9,
            ratingCount = 380,
            imageKey = "bbq_karahi",
            available = true,
            featured = true,
            prepMins = 20
        ),
        MenuItem(
            id = "bbq_malai_boti",
            name = "Chicken Malai Boti (12 pcs)",
            urduName = "چکن ملائی بوٹی",
            category = "BBQ",
            priceRs = 890,
            description = "Creamy, buttery boneless chicken cubes char-grilled over glowing coals until silky tender.",
            rating = 4.9,
            ratingCount = 410,
            imageKey = "bbq_karahi",
            available = true,
            featured = false,
            prepMins = 22
        ),
        // FAST FOOD
        MenuItem(
            id = "fast_zinger",
            name = "Royal Crispy Zinger Burger",
            urduName = "رائل زنگر برگر",
            category = "Fast Food",
            priceRs = 580,
            description = "Double-crunch golden fillet with melted cheddar, signature garlic mayo & crisp lettuce.",
            rating = 4.7,
            ratingCount = 260,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 15
        ),
        MenuItem(
            id = "fast_club",
            name = "Grilled Club Sandwich",
            urduName = "گرلڈ کلب سینڈوچ",
            category = "Fast Food",
            priceRs = 520,
            description = "Triple-layer toasted sandwich packed with smoky chicken, egg, cheese & golden fries.",
            rating = 4.6,
            ratingCount = 142,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 14
        ),
        // CHINESE (Category ready — expanding soon!)
        MenuItem(
            id = "chinese_chowmein",
            name = "Chicken Chowmein (Coming Soon)",
            urduName = "چکن چاؤمین • جلد آرہا ہے",
            category = "Chinese",
            priceRs = 750,
            description = "Our dedicated Royal Chinese wok kitchen is launching soon in Kasur! Admin can enable this dish anytime.",
            rating = 4.8,
            ratingCount = 0,
            imageKey = "hero_feast",
            available = false,
            featured = false,
            prepMins = 20
        ),
        // DRINKS
        MenuItem(
            id = "drink_mint",
            name = "Fresh Mint Margarita",
            urduName = "فریش منٹ مارگریٹا",
            category = "Drinks",
            priceRs = 280,
            description = "Chilled crushed mint, fresh lime & sparkling soda with a pinch of kala namak.",
            rating = 4.9,
            ratingCount = 230,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 5
        ),
        MenuItem(
            id = "drink_lassi",
            name = "Peda Sweet Lassi",
            urduName = "پیڑا میٹھی لسی",
            category = "Drinks",
            priceRs = 320,
            description = "Thick traditional Kasuri creamy yogurt lassi whipped with khoya peda and pistachio.",
            rating = 4.9,
            ratingCount = 304,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 6
        ),
        // CHAI
        MenuItem(
            id = "chai_doodh_patti",
            name = "Serina Gold Doodh Patti",
            urduName = "سرینا گولڈ دودھ پتی",
            category = "Chai",
            priceRs = 160,
            description = "Slow-simmered buffalo milk tea scented with crushed green cardamom & saffron strands.",
            rating = 5.0,
            ratingCount = 720,
            imageKey = "hero_feast",
            available = true,
            featured = true,
            prepMins = 7
        ),
        MenuItem(
            id = "chai_kashmiri",
            name = "Royal Kashmiri Pink Chai",
            urduName = "کشمیری گلابی چائے",
            category = "Chai",
            priceRs = 220,
            description = "Velvety rose-tinted winter tea crowned with crushed almonds and pistachios.",
            rating = 4.9,
            ratingCount = 188,
            imageKey = "hero_feast",
            available = true,
            featured = false,
            prepMins = 8
        )
    )

    val defaultDeals: List<Deal> = listOf(
        Deal(
            id = "deal_nashta_shahi",
            title = "Shahi Nashta Duo",
            urduTitle = "شاہی ناشتہ جوڑا",
            category = "Nashta Deals",
            description = "2 Special Beef Nihari, 4 Halwa Puri, Channay Bowl & 2 Doodh Patti Chai.",
            dealPriceRs = 1499,
            oldPriceRs = 1990,
            imageKey = "nihari_biryani",
            badge = "SAVE 25%",
            expiresAtMillis = System.currentTimeMillis() + 6L * 3600_000L,
            active = true
        ),
        Deal(
            id = "deal_family_karahi",
            title = "Royal Family Karahi Feast",
            urduTitle = "شاہی فیملی کڑاہی ڈیل",
            category = "Family Deals",
            description = "1kg Mutton Karahi, 4 Beef Seekh Kabab, 6 Roghni Naan, Raita & 1.5L Drink.",
            dealPriceRs = 4299,
            oldPriceRs = 5150,
            imageKey = "bbq_karahi",
            badge = "BESTSELLER",
            expiresAtMillis = System.currentTimeMillis() + 18L * 3600_000L,
            active = true
        ),
        Deal(
            id = "deal_daily_biryani",
            title = "Midnight Biryani & BBQ Combo",
            urduTitle = "مڈنائٹ بریانی کومبو",
            category = "Daily Deals",
            description = "2 Chicken Dum Biryani, 4 Malai Boti pieces & 2 Fresh Mint Margaritas.",
            dealPriceRs = 1699,
            oldPriceRs = 2120,
            imageKey = "nihari_biryani",
            badge = "TONIGHT ONLY",
            expiresAtMillis = System.currentTimeMillis() + 9L * 3600_000L,
            active = true
        ),
        Deal(
            id = "deal_weekend_grand",
            title = "Weekend Mega Dastarkhwan",
            urduTitle = "ویک اینڈ میگا دسترخوان",
            category = "Weekend Offers",
            description = "Chicken Karahi (1kg), Malai Boti (12 pcs), Seekh Kabab (8 pcs), 8 Naan & 4 Chai.",
            dealPriceRs = 4899,
            oldPriceRs = 5900,
            imageKey = "hero_feast",
            badge = "UP TO 17% OFF",
            expiresAtMillis = System.currentTimeMillis() + 48L * 3600_000L,
            active = true
        )
    )

    val defaultHalls: List<Hall> = listOf(
        Hall(
            id = "small_hall",
            name = "Small Royal Hall",
            urduName = "چھوٹا شاہی ہال",
            capacity = 100,
            priceRs = 45000,
            description = "Intimate luxury hall ideal for Birthdays, Nikkah ceremonies, Engagement dinners & Office Parties.",
            features = listOf("AC & Heating", "Royal Lighting", "Sound System", "VIP Stage", "Valet Parking"),
            imageKey = "royal_hall",
            available = true
        ),
        Hall(
            id = "big_hall",
            name = "Grand Serina Ballroom",
            urduName = "گرینڈ سرینا بینکوئٹ ہال",
            capacity = 400,
            priceRs = 110000,
            description = "5-star chandelier ballroom with black marble flooring designed for Barat, Walima & grand weddings.",
            features = listOf("Crystal Chandeliers", "Bridal Room", "400 Guests Seating", "Stage Floral Decor", "Generator Backup"),
            imageKey = "royal_hall",
            available = true
        ),
        Hall(
            id = "open_area",
            name = "Royal Courtyard Lawn",
            urduName = "اوپن ائیر شاہی لان",
            capacity = 250,
            priceRs = 65000,
            description = "Starlight open-air garden courtyard perfect for Qawwali Nights, Mehndi, BBQ Nights & School Functions.",
            features = listOf("Open Air Lawn", "Fairy Lights", "Live BBQ Station", "Qawwali Stage", "Private Entrance"),
            imageKey = "hero_feast",
            available = true
        )
    )

    val defaultRiders: List<Rider> = listOf(
        Rider(
            id = "rider_usman",
            name = "Muhammad Usman",
            phone = "0301-4455821",
            bikeNumber = "KSR-4421",
            rating = 4.9,
            available = true
        ),
        Rider(
            id = "rider_ali",
            name = "Ali Raza",
            phone = "0322-7788910",
            bikeNumber = "KSR-8190",
            rating = 4.8,
            available = true
        ),
        Rider(
            id = "rider_bilal",
            name = "Bilal Ahmed",
            phone = "0345-1122603",
            bikeNumber = "LHR-9055",
            rating = 4.9,
            available = true
        )
    )
}
