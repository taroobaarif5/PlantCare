"""
Botanical Species Catalog & Pathology Labels for PlantCare-API
Covers both plants (indoor, outdoor, garden, trees, shrubs, succulents, vegetables)
and flowers (roses, sunflowers, jasmine, hibiscus, tulips, orchids, marigolds, daisies, etc.)
"""

# 1. Broad Categories
CATEGORIES = [
    "Flower",
    "Indoor Plant",
    "Outdoor Garden Plant",
    "Succulent & Cactus",
    "Vegetable & Crop",
    "Fruit Tree & Shrub",
    "Unsupported / Non-plant"
]

# 2. Comprehensive Botanical Species Registry with Scientific Names & Urdu Translations
SPECIES_REGISTRY = {
    # Flowers
    "rose": {
        "nameEn": "Rose",
        "nameUr": "گلاب",
        "scientificName": "Rosa rubiginosa",
        "category": "Flower",
        "sunlightEn": "Full sun (6+ hours daily)",
        "sunlightUr": "مکمل دھوپ (روزانہ 6 گھنٹے یا زیادہ)",
        "wateringEn": "Water deeply when top 1-2 inches of soil feels dry. Avoid wetting foliage.",
        "wateringUr": "جب مٹی کی اوپری سطح خشک ہو جائے تو پانی دیں۔ پتوں پر پانی ڈالنے سے گریز کریں۔",
        "generalEn": "Prune dead canes in early spring. Mulch base to retain root moisture.",
        "generalUr": "بہار کے شروع میں سوکھی شاخیں کاٹ دیں۔ نمی برقرار رکھنے کے لیے جڑوں کے گرد گھاس پھونس ڈالیں۔"
    },
    "sunflower": {
        "nameEn": "Sunflower",
        "nameUr": "سورج مکھی",
        "scientificName": "Helianthus annuus",
        "category": "Flower",
        "sunlightEn": "Direct uninterrupted full sunlight (7-8 hours daily)",
        "sunlightUr": "براہ راست تیز دھوپ (روزانہ 7 سے 8 گھنٹے)",
        "wateringEn": "Water moderately once weekly at the root base; avoid waterlogging.",
        "wateringUr": "ہفتے میں ایک بار جڑوں پر معتدل پانی دیں۔ پانی جمع نہ ہونے دیں۔",
        "generalEn": "Stake tall stems to protect from strong wind. Heavy feeder; add organic compost.",
        "generalUr": "تیز ہوا سے بچانے کے لیے تنے کو سہارا دیں۔ نامیاتی کھاد فراہم کریں۔"
    },
    "jasmine": {
        "nameEn": "Jasmine (Chambeli / Motia)",
        "nameUr": "چمبیلی / موتیا",
        "scientificName": "Jasminum officinale / Jasminum sambac",
        "category": "Flower",
        "sunlightEn": "Full sun to partial shade",
        "sunlightUr": "مکمل دھوپ یا ہلکا سایہ",
        "wateringEn": "Keep soil evenly moist during flowering season. Reduce watering in winter.",
        "wateringUr": "پھول آنے کے دوران مٹی میں ہلکی نمی رکھیں۔ سردیوں میں پانی کم کریں۔",
        "generalEn": "Prune right after blooming season to encourage bushy scented growth.",
        "generalUr": "پھول ختم ہونے کے بعد شاخ تراشی کریں تاکہ پودا گھنا اور خوشبودار رہے۔"
    },
    "hibiscus": {
        "nameEn": "Hibiscus (Gudhal)",
        "nameUr": "گڑہل",
        "scientificName": "Hibiscus rosa-sinensis",
        "category": "Flower",
        "sunlightEn": "Bright direct sunlight (at least 6 hours)",
        "sunlightUr": "تیز اور روشن دھوپ (کم از کم 6 گھنٹے)",
        "wateringEn": "Keep soil moist but never soggy. Water daily during hot summer peaks.",
        "wateringUr": "مٹی میں نمی رکھیں لیکن کیچڑ نہ بننے دیں۔ گرمیوں میں روزانہ پانی دیں۔",
        "generalEn": "Feed high-potassium organic fertilizer for abundant showy blooms.",
        "generalUr": "بھرپور پھولوں کے لیے پوٹاشیم والی نامیاتی کھاد استعمال کریں۔"
    },
    "tulip": {
        "nameEn": "Tulip",
        "nameUr": "گل لالہ",
        "scientificName": "Tulipa gesneriana",
        "category": "Flower",
        "sunlightEn": "Full morning sun to light afternoon shade",
        "sunlightUr": "صبح کی تیز دھوپ اور دوپہر کا ہلکا سایہ",
        "wateringEn": "Water thoroughly after planting bulbs; keep moderately moist in cool growth.",
        "wateringUr": "بلب لگانے کے بعد اچھی طرح پانی دیں، بڑھوتری کے دوران معتدل نمی رکھیں۔",
        "generalEn": "Requires winter chill period. Plant bulbs in well-draining sandy loam.",
        "generalUr": "سرد موسم میں بہترین پھلتا پھولتا ہے۔ نکاسی والی ریتلی مٹی میں لگائیں۔"
    },
    "orchid": {
        "nameEn": "Orchid",
        "nameUr": "آرکڈ",
        "scientificName": "Phalaenopsis amabilis",
        "category": "Flower",
        "sunlightEn": "Bright indirect filtered light. Avoid direct harsh sun.",
        "sunlightUr": "روشن لیکن غیر مستقیم روشنی۔ تیز دھوپ سے بچائیں۔",
        "wateringEn": "Water every 7-10 days when bark substrate is dry. Let drain completely.",
        "wateringUr": "ہر 7 سے 10 دن بعد پانی دیں جب چھال خشک ہو۔ پانی اچھی طرح بہہ جانے دیں۔",
        "generalEn": "Grow in pine bark / sphagnum moss; never dense soil. Maintain 50-70% humidity.",
        "generalUr": "درخت کی چھال یا کائی میں اگائیں۔ گملے میں ہوا اور 50 سے 70 فیصد نمی رکھیں۔"
    },
    "marigold": {
        "nameEn": "Marigold (Genda)",
        "nameUr": "گیندا",
        "scientificName": "Tagetes erecta",
        "category": "Flower",
        "sunlightEn": "Full direct sunlight",
        "sunlightUr": "مکمل تیز دھوپ",
        "wateringEn": "Allow soil surface to dry between waterings. Water at base, not flowers.",
        "wateringUr": "پانی دینے کے درمیان مٹی کی سطح خشک ہونے دیں۔ پھولوں پر پانی نہ ڈالیں۔",
        "generalEn": "Excellent natural pest repellent in gardens. Deadhead spent flowers regularly.",
        "generalUr": "باغ کے کیڑوں کو دور رکھنے کے لیے بہترین ہے۔ مرجھائے ہوئے پھول توڑتے رہیں۔"
    },
    "daisy": {
        "nameEn": "Daisy",
        "nameUr": "گل بہار",
        "scientificName": "Bellis perennis",
        "category": "Flower",
        "sunlightEn": "Full sun to partial afternoon shade",
        "sunlightUr": "مکمل دھوپ یا دوپہر کا ہلکا سایہ",
        "wateringEn": "Water moderately when top inch of soil feels dry.",
        "wateringUr": "جب اوپر کی ایک انچ مٹی خشک ہو تو معتدل پانی دیں۔",
        "generalEn": "Very hardy; pinch fading blossoms to promote continuous blooming.",
        "generalUr": "بہت مضبوط پودا ہے؛ پرانے پھول توڑنے سے مزید نئے پھول نکلتے ہیں۔"
    },
    "lotus": {
        "nameEn": "Lotus / Water Lily",
        "nameUr": "کنول کا پھول",
        "scientificName": "Nelumbo nucifera",
        "category": "Flower",
        "sunlightEn": "Full intense sunlight (6+ hours on water surface)",
        "sunlightUr": "مکمل دھوپ (پانی کی سطح پر 6 گھنٹے سے زیادہ)",
        "wateringEn": "Aquatic plant: maintain 2-10 inches of still, warm freshwater above tuber.",
        "wateringUr": "پانی کا پودا: تنے کے اوپر 2 سے 10 انچ صاف تازہ پانی برقرار رکھیں۔",
        "generalEn": "Plant tuber horizontally in rich clay soil submerged in water container.",
        "generalUr": "پانی کے کنٹینر میں وزنی مٹی کے اندر تنے کو افقی حالت میں لگائیں۔"
    },
    "bougainvillea": {
        "nameEn": "Bougainvillea",
        "nameUr": "بوگن ویلیا",
        "scientificName": "Bougainvillea spectabilis",
        "category": "Flower",
        "sunlightEn": "Intense direct full sunlight (minimum 6 hours daily)",
        "sunlightUr": "تیز براہ راست دھوپ (روزانہ کم از کم 6 گھنٹے)",
        "wateringEn": "Drought tolerant: water only when soil is completely dry. Keep slightly dry for best flowers.",
        "wateringUr": "خشکی برداشت کرنے والا پودا: مکمل خشک ہونے پر پانی دیں۔ زیادہ پھولوں کے لیے پانی کم رکھیں۔",
        "generalEn": "Thrives on neglect. Prune vigorously after blooming cycle to direct growth.",
        "generalUr": "کم دیکھ بھال میں بہترین چلتا ہے۔ پھول آنے کے بعد کٹائی کریں۔"
    },

    # House & Foliage Plants
    "monstera": {
        "nameEn": "Monstera Deliciosa (Swiss Cheese Plant)",
        "nameUr": "مونسٹیرا (سوئس پنیر پودا)",
        "scientificName": "Monstera deliciosa",
        "category": "Indoor Plant",
        "sunlightEn": "Bright indirect or filtered sunlight",
        "sunlightUr": "روشن لیکن چھنی ہوئی غیر مستقیم دھوپ",
        "wateringEn": "Water every 1-2 weeks; allow top 2 inches of soil to dry between waterings.",
        "wateringUr": "ہر 1 سے 2 ہفتے بعد پانی دیں، اوپری 2 انچ مٹی خشک ہونے پر پانی دیں۔",
        "generalEn": "Wipe broad leaves monthly with damp cloth. Provide moss pole support.",
        "generalUr": "مہینے میں ایک بار پتوں کو نم کپڑے سے صاف کریں۔ کائی والی چھڑی کا سہارا دیں۔"
    },
    "snake_plant": {
        "nameEn": "Snake Plant (Mother-in-Law's Tongue)",
        "nameUr": "سنیک پلانٹ",
        "scientificName": "Sansevieria trifasciata / Dracaena trifasciata",
        "category": "Indoor Plant",
        "sunlightEn": "Adaptable: thrives from low light to bright indirect light",
        "sunlightUr": "کم روشنی سے لے کر روشن دھوپ تک ہر جگہ چل جاتا ہے",
        "wateringEn": "Very drought tolerant. Water sparingly every 2-3 weeks; let soil dry completely.",
        "wateringUr": "ہر 2 سے 3 ہفتے بعد پانی دیں، مٹی مکمل خشک ہونے پر ہی پانی دیں۔",
        "generalEn": "Exceptional air-purifier. Overwatering is the only real danger.",
        "generalUr": "ہوا کو صاف کرنے والا بہترین پودا ہے۔ زیادہ پانی دینا اس کے لیے نقصان دہ ہے۔"
    },
    "pothos": {
        "nameEn": "Golden Pothos (Money Plant)",
        "nameUr": "منی پلانٹ (پوتھوس)",
        "scientificName": "Epipremnum aureum",
        "category": "Indoor Plant",
        "sunlightEn": "Moderate to bright indirect sunlight; tolerates low light",
        "sunlightUr": "معتدل یا روشن غیر مستقیم روشنی؛ کم روشنی بھی برداشت کر لیتا ہے",
        "wateringEn": "Water when top 50% of potting mix is dry (typically once every 7-10 days).",
        "wateringUr": "جب اوپر کی آدھی مٹی خشک ہو جائے تب پانی دیں (عام طور پر 7 سے 10 دن بعد)۔",
        "generalEn": "Fast-growing vine; trim trailing stems to promote fuller, bushier foliage.",
        "generalUr": "تیزی سے بڑھنے والی بیل؛ گھنا بنانے کے لیے آگے سے شاخیں تراشتے رہیں۔"
    },
    "spider_plant": {
        "nameEn": "Spider Plant",
        "nameUr": "مکڑی پودا (اسپائیڈر پلانٹ)",
        "scientificName": "Chlorophytum comosum",
        "category": "Indoor Plant",
        "sunlightEn": "Bright indirect sunlight",
        "sunlightUr": "روشن اور غیر مستقیم روشنی",
        "wateringEn": "Water moderately about once a week; use filtered water to avoid tip browning.",
        "wateringUr": "ہفتے میں ایک بار معتدل پانی دیں۔ پتوں کے سرے جلنے سے بچانے کے لیے صاف پانی دیں۔",
        "generalEn": "Produces small plantlets on runners. Propagate easily in water or soil.",
        "generalUr": "چھوٹے پودے شاخوں پر نکلتے ہیں جنہیں پانی یا مٹی میں باآسانی لگایا جا سکتا ہے۔"
    },
    "peace_lily": {
        "nameEn": "Peace Lily",
        "nameUr": "پیس للی",
        "scientificName": "Spathiphyllum wallisii",
        "category": "Indoor Plant",
        "sunlightEn": "Low to medium indirect light",
        "sunlightUr": "ہلکی سے درمیانی غیر مستقیم روشنی",
        "wateringEn": "Keep soil lightly moist. The plant will droop dramatically when thirsty.",
        "wateringUr": "مٹی میں ہلکی نمی رکھیں۔ پیاس لگنے پر اس کے پتے خود نیچے جھک جاتے ہیں۔",
        "generalEn": "Thrives in higher humidity; wipe leaves periodically to prevent dust accumulation.",
        "generalUr": "زیادہ نمی پسند کرتا ہے۔ پتوں سے گرد صاف کرتے رہیں۔"
    },
    "fiddle_leaf_fig": {
        "nameEn": "Fiddle Leaf Fig",
        "nameUr": "فڈل لیف انجیر",
        "scientificName": "Ficus lyrata",
        "category": "Indoor Plant",
        "sunlightEn": "Bright consistent filtered light",
        "sunlightUr": "مسلسل روشن لیکن چھنی ہوئی روشنی",
        "wateringEn": "Water when top 2 inches dry out; ensure thorough pot drainage.",
        "wateringUr": "اوپر کی 2 انچ مٹی خشک ہونے پر پانی دیں اور گملے کی نکاسی یقینی بنائیں۔",
        "generalEn": "Dislikes being moved or cold drafts. Rotate 90 degrees every month.",
        "generalUr": "بار بار جگہ بدلنے یا سرد ہوا سے پرہیز کریں۔ مہینے میں ایک بار گملے کا رخ بدلیں۔"
    },

    # Succulents & Cacti
    "aloe_vera": {
        "nameEn": "Aloe Vera (Gwarpatha)",
        "nameUr": "ایلو ویرا (گھیکوار)",
        "scientificName": "Aloe barbadensis miller",
        "category": "Succulent & Cactus",
        "sunlightEn": "Bright indirect light to direct morning sunlight",
        "sunlightUr": "روشن غیر مستقیم روشنی یا صبح کی دھوپ",
        "wateringEn": "Soak and dry method: water deeply once every 2-3 weeks; let soil dry completely.",
        "wateringUr": "ہر 2 سے 3 ہفتے بعد بھرپور پانی دیں اور مٹی کو مکمل خشک ہونے دیں۔",
        "generalEn": "Plant in cactus/succulent gritty mix with drain hole. Avoid cold freezes.",
        "generalUr": "ریتلی مٹی میں لگائیں تاکہ پانی نہ رکے۔ سردی اور کہرے سے بچائیں۔"
    },
    "jade_plant": {
        "nameEn": "Jade Plant (Money Tree)",
        "nameUr": "جیڈ پلانٹ",
        "scientificName": "Crassula ovata",
        "category": "Succulent & Cactus",
        "sunlightEn": "Direct full sun for at least 4-6 hours daily",
        "sunlightUr": "روزانہ کم از کم 4 سے 6 گھنٹے براہ راست دھوپ",
        "wateringEn": "Water when fleshy leaves lose slight firmness or soil is bone dry.",
        "wateringUr": "جب پتے ہلکے نرم محسوس ہوں یا مٹی بالکل خشک ہو تب پانی دیں۔",
        "generalEn": "Symbol of prosperity; can live for decades with minimal water.",
        "generalUr": "خوشحالی کی علامت مانا جاتا ہے؛ کم پانی میں دہائیوں تک زندہ رہتا ہے۔"
    },

    # Vegetables, Crops & Garden Plants
    "tomato": {
        "nameEn": "Tomato Plant",
        "nameUr": "ٹماٹر کا پودا",
        "scientificName": "Solanum lycopersicum",
        "category": "Vegetable & Crop",
        "sunlightEn": "Full sun (6-8 hours direct daily)",
        "sunlightUr": "مکمل دھوپ (روزانہ 6 سے 8 گھنٹے براہ راست)",
        "wateringEn": "Consistent deep watering (1-2 inches weekly); water at soil level to prevent blights.",
        "wateringUr": "باقاعدگی سے گہرا پانی دیں؛ بیماریوں سے بچاؤ کے لیے جڑوں میں پانی دیں، پتوں پر نہیں۔",
        "generalEn": "Support with stakes or cages. Prune suckers to channel energy into fruit production.",
        "generalUr": "پودے کو لکڑی کا سہارا دیں۔ غیر ضروری چھوٹی شاخیں کاٹیں تاکہ پھل بڑا ہو۔"
    },
    "potato": {
        "nameEn": "Potato Plant",
        "nameUr": "آلو کا پودا",
        "scientificName": "Solanum tuberosum",
        "category": "Vegetable & Crop",
        "sunlightEn": "Full sun (6+ hours daily)",
        "sunlightUr": "مکمل دھوپ (روزانہ 6 گھنٹے یا زیادہ)",
        "wateringEn": "Keep evenly moist (1-2 inches per week). Stop watering 2 weeks prior to harvest.",
        "wateringUr": "مٹی میں یکساں نمی رکھیں؛ فصل تیار ہونے سے 2 ہفتے قبل پانی بند کر دیں۔",
        "generalEn": "Hill soil around stems as they grow to shield tubers from sunlight.",
        "generalUr": "بڑھوتری کے دوران تنے کے گرد مٹی چڑھائیں تاکہ آلو دھوپ سے سبز نہ ہوں۔"
    },
    "pepper": {
        "nameEn": "Bell Pepper / Chili Plant",
        "nameUr": "شملہ مرچ / ہری مرچ کا پودا",
        "scientificName": "Capsicum annuum",
        "category": "Vegetable & Crop",
        "sunlightEn": "Full warm sunlight (6-8 hours daily)",
        "sunlightUr": "مکمل اور گرم دھوپ (روزانہ 6 سے 8 گھنٹے)",
        "wateringEn": "Water deeply once or twice a week when top inch dries. Avoid water stress.",
        "wateringUr": "اوپر کی مٹی خشک ہونے پر ہفتے میں 1 سے 2 بار پانی دیں۔ پودے پر پیاس کا دباؤ نہ آنے دیں۔",
        "generalEn": "Feed balanced organic vegetable fertilizer when blossoms appear.",
        "generalUr": "پھول آنے پر متوازن نامیاتی کھاد فراہم کریں۔"
    },
    "grape": {
        "nameEn": "Grape Vine",
        "nameUr": "انگور کی بیل",
        "scientificName": "Vitis vinifera",
        "category": "Fruit Tree & Shrub",
        "sunlightEn": "Full uninterrupted sun (7-8 hours daily)",
        "sunlightUr": "مکمل اور بلا تعطل دھوپ (روزانہ 7 سے 8 گھنٹے)",
        "wateringEn": "Deep watering every 10-14 days during growing season. Requires good drainage.",
        "wateringUr": "بڑھوتری کے موسم میں ہر 10 سے 14 دن بعد گہرا پانی دیں۔ بہترین نکاسی ضروری ہے۔",
        "generalEn": "Provide sturdy trellis or arbor support. Annual winter pruning is vital for fruit yield.",
        "generalUr": "مضبوط جنگلے کا سہارا دیں۔ سردیوں میں سالانہ کٹائی پھل کی پیداوار کے لیے لازمی ہے۔"
    },
    "apple": {
        "nameEn": "Apple Tree",
        "nameUr": "سیب کا درخت",
        "scientificName": "Malus domestica",
        "category": "Fruit Tree & Shrub",
        "sunlightEn": "Full sun (minimum 6-8 hours daily)",
        "sunlightUr": "مکمل دھوپ (کم از کم 6 سے 8 گھنٹے روزانہ)",
        "wateringEn": "Young trees require weekly soaking; established trees need moisture during fruit swelling.",
        "wateringUr": "نئے پودوں کو ہفتہ وار پانی چاہیے، بڑے درختوں کو پھل بننے کے وقت گہرا پانی دیں۔",
        "generalEn": "Prune during winter dormancy for open canopy and adequate air circulation.",
        "generalUr": "سردیوں میں چھانٹی کریں تاکہ درخت کے اندر تک ہوا اور دھوپ پہنچ سکے۔"
    },
    "citrus": {
        "nameEn": "Citrus / Lemon / Orange Tree",
        "nameUr": "لیموں / سنترہ کا درخت",
        "scientificName": "Citrus limon / Citrus sinensis",
        "category": "Fruit Tree & Shrub",
        "sunlightEn": "Full sun (8+ hours daily)",
        "sunlightUr": "بھرپور دھوپ (روزانہ 8 گھنٹے سے زیادہ)",
        "wateringEn": "Deep watering every 7-10 days; allow soil to partially dry between waterings.",
        "wateringUr": "ہر 7 سے 10 دن بعد گہرا پانی دیں اور مٹی کو ہلکا خشک ہونے دیں۔",
        "generalEn": "Apply citrus-specific organic micronutrients (iron, magnesium, zinc) biannually.",
        "generalUr": "سال میں دو بار لوہا، میگنیشیم اور زنک والی نامیاتی کھاد ڈالیں۔"
    },
    "neem": {
        "nameEn": "Neem Tree",
        "nameUr": "نیم کا درخت",
        "scientificName": "Azadirachta indica",
        "category": "Fruit Tree & Shrub",
        "sunlightEn": "Full intense tropical sun",
        "sunlightUr": "مکمل اور تیز گرم دھوپ",
        "wateringEn": "Extremely drought tolerant once established; water moderately while sapling.",
        "wateringUr": "انتہائی خشک سالی برداشت کرنے والا درخت؛ پودا چھوٹا ہو تو معتدل پانی دیں۔",
        "generalEn": "Natural organic antiseptic and botanical pesticide. Thrives in sub-tropical soils.",
        "generalUr": "قدرتی جراثیم کش اور کیڑے مار خصوصیات رکھتا ہے۔ گرم اور خشک علاقوں میں بہترین رہتا ہے۔"
    }
}

# 3. Pathological Diagnoses & Safe Organic Prescriptions (English & Urdu)
DIAGNOSES_REGISTRY = {
    "healthy": {
        "status": "healthy",
        "diseaseNameEn": "Healthy Foliage / Flower (No Disease Detected)",
        "diseaseNameUr": "صحت مند پودا / پھول (کوئی بیماری نہیں پائی گئی)",
        "symptomsEn": [
            "Vibrant, natural leaf coloration with uniform turgidity",
            "No observable necrotic spotting, fungal mycelium, or chlorotic halos",
            "Firm petiole structure and intact petal tissue"
        ],
        "symptomsUr": [
            "پتوں اور پنکھڑیوں پر قدرتی چمک اور تازگی",
            "کسی قسم کے دھبے، پھپھوندی یا پیلا پن موجود نہیں ہے",
            "شاخیں اور پتے مضبوط اور تروتازہ ہیں"
        ],
        "causesEn": [
            "Proper cultural care and balanced soil nutrition",
            "Optimal watering regimen and adequate light exposure"
        ],
        "causesUr": [
            "پودے کی مناسب دیکھ بھال اور متوازن کھاد",
            "پانی اور روشنی کا صحیح اور معتدل انتظام"
        ],
        "treatmentEn": [
            "No chemical or corrective treatment required",
            "Maintain current watering schedule according to ambient temperature",
            "Gently wipe leaves with damp soft cloth to remove dust and maximize photosynthesis"
        ],
        "treatmentUr": [
            "کسی دوا یا علاج کی ضرورت نہیں ہے",
            "موجودہ معمول کے مطابق پانی اور دھوپ جاری رکھیں",
            "پتوں سے گرد صاف کرنے کے لیے ہلکے گیلے کپڑے سے پونچھیں"
        ],
        "homeRemediesEn": [
            "Occasional spray of plain filtered water to clean foliar surface",
            "Add a handful of well-rotted cow dung or compost once every two months"
        ],
        "homeRemediesUr": [
            "پتوں کی صفائی کے لیے کبھی کبھار سادہ پانی کا ہلکا سپرے کریں",
            "ہر دو ماہ بعد گملے میں ایک مٹھی گلی سڑی دیسی کھاد یا کمپوسٹ ڈالیں"
        ],
        "preventionEn": [
            "Maintain adequate spacing between plants for continuous air circulation",
            "Always water at the soil root level; avoid leaving water on leaves overnight"
        ],
        "preventionUr": [
            "پودوں کے درمیان ہوا کی آمدورفت کے لیے مناسب فاصلہ رکھیں",
            "پانی ہمیشہ جڑوں میں دیں، رات کے وقت پتوں پر پانی کھڑا نہ رہنے دیں"
        ]
    },

    "powdery_mildew": {
        "status": "diseased",
        "diseaseNameEn": "Powdery Mildew (Fungal Infection)",
        "diseaseNameUr": "سفید پھپھوندی (پاؤڈری ملڈیو)",
        "symptomsEn": [
            "White or grayish talcum-like powdery fungal patches on upper leaf surfaces and petals",
            "Curling or distortion of new tender leaves and young flower buds",
            "Premature yellowing, browning, and foliar drop"
        ],
        "symptomsUr": [
            "پتوں اور کلیوں کی اوپری سطح پر سفید آٹے یا پاؤڈر جیسے دھبے",
            "نئے نکلنے والے پتوں کا مڑنا یا ٹیڑھا ہونا",
            "پتوں کا وقت سے پہلے پیلا ہو کر گر جانا"
        ],
        "causesEn": [
            "Fungal spores (Erysiphe / Podosphaera species) thriving in warm, dry weather with high night humidity",
            "Poor air circulation around dense plant foliage",
            "Shaded, damp microclimates with low sunlight exposure"
        ],
        "causesUr": [
            "خشک دن اور مرطوب راتوں میں پھپھوندی کے جراثیم کا پھیلنا",
            "پودوں کے ارد گرد ہوا کا مناسب گزر نہ ہونا",
            "دھوپ کی شدید کمی اور زیادہ نمی"
        ],
        "treatmentEn": [
            "Carefully prune and discard severely infected leaves in trash (do not compost)",
            "Apply cold-pressed organic Neem Oil spray (5ml neem oil + 2ml liquid soap per liter of water) every 7 days",
            "Relocate plant to a sunnier position with improved air circulation"
        ],
        "treatmentUr": [
            "شدید متاثرہ پتوں کو کاٹ کر دور کوڑے میں پھینک دیں (کھاد میں نہ ڈالیں)",
            "خالص نیم کے تیل کا سپرے کریں (1 لیٹر پانی میں 5 قطرے نیم کا تیل اور تھوڑا صابن ملا کر ہر 7 دن بعد چھڑکیں)",
            "پودے کو زیادہ دھوپ اور کھلی ہوا والی جگہ پر منتقل کریں"
        ],
        "homeRemediesEn": [
            "Baking Soda Spray: Dissolve 1 teaspoon baking soda and 1/2 teaspoon liquid soap in 1 liter water; spray weekly",
            "Milk Spray: Mix 1 part whole milk with 9 parts water and spray on sunny mornings (milk proteins produce natural antiseptics in sun)"
        ],
        "homeRemediesUr": [
            "میٹھا سوڈا سپرے: ایک لیٹر پانی میں ایک چمچ میٹھا سوڈا ملا کر ہفتے میں ایک بار چھڑکیں",
            "دودھ کا سپرے: 1 حصہ دودھ اور 9 حصے پانی ملا کر دھوپ کے وقت پتوں پر چھڑکیں"
        ],
        "preventionEn": [
            "Never wet foliage during evening hours",
            "Thin out crowded center branches to let light and wind through",
            "Apply prophylactic neem oil spray once monthly during humid seasons"
        ],
        "preventionUr": [
            "شام کے وقت پتوں پر پانی ہرگز نہ گرائیں",
            "درمیان کی گنجان شاخیں کاٹیں تاکہ اندر تک دھوپ پہنچ سکے",
            "مرطوب موسم میں مہینے میں ایک بار نیم کے تیل کا احتیاطی سپرے کریں"
        ]
    },

    "leaf_spot": {
        "status": "diseased",
        "diseaseNameEn": "Foliar Leaf Spot (Fungal / Septoria / Alternaria)",
        "diseaseNameUr": "پتوں کے دھبے (فنگل لیف اسپاٹ)",
        "symptomsEn": [
            "Circular or angular dark brown, black, or reddish lesions with pale yellow halos",
            "Spots coalescing into larger necrotic dead patches across leaf blade",
            "Premature defoliation starting from the lower older leaves"
        ],
        "symptomsUr": [
            "پتوں پر گول یا کونے دار بھورے، سیاہ یا سرخ دھبے جن کے گرد پیلا دائرہ ہوتا ہے",
            "دھبوں کا آپس میں مل کر بڑے سوکھے ٹکڑے بن جانا",
            "نچلے پرانے پتوں کا تیزی سے سوکھ کر جھڑنا"
        ],
        "causesEn": [
            "Fungal pathogens (Septoria, Cercospora, Alternaria) splashing from contaminated soil during overhead watering",
            "Leaves remaining wet for 8+ consecutive hours",
            "Warm temperatures (20-30°C) with prolonged dampness"
        ],
        "causesUr": [
            "پتوں پر اوپر سے پانی ڈالنے سے مٹی میں موجود فنگس کا اچھل کر پتوں پر لگنا",
            "پتوں کا کئی گھنٹوں تک مسلسل گیلا رہنا",
            "گرم اور مرطوب موسم میں جراثیم کی تیز افزائش"
        ],
        "treatmentEn": [
            "Immediately pick and destroy all spotted leaves to stop spore dissemination",
            "Discontinue all overhead watering; apply water solely to base soil",
            "Spray with organic copper fungicide or sulfur-based organic foliar spray every 7-10 days"
        ],
        "treatmentUr": [
            "فوراً تمام داغدار پتوں کو کاٹ کر ضائع کر دیں تاکہ بیماری نہ پھیلے",
            "پتوں کے اوپر سے پانی دینا بند کریں، صرف نیچے مٹی میں پانی ڈالیں",
            "کاپر فنگس کش یا گندھک (سلفر) کے نامیاتی محلول کا ہر 7 سے 10 دن بعد سپرے کریں"
        ],
        "homeRemediesEn": [
            "Cinnamon spray: Steep 2 tablespoons powdered cinnamon in 1 liter warm water overnight; strain and spray as natural antifungal",
            "Garlic-Chili extract spray: Blend garlic cloves with water and strain; natural broad-spectrum antimicrobial"
        ],
        "homeRemediesUr": [
            "دار چینی کا سپرے: 1 لیٹر پانی میں دو چمچ پسی ہوئی دار چینی رات بھر بھگو کر چھانیں اور چھڑکیں",
            "لہسن کا عرق: لہسن کو پیس کر پانی میں چھان کر اسپرے کریں، یہ قدرتی اینٹی فنگل ہے"
        ],
        "preventionEn": [
            "Spread 1-inch layer of clean mulch over topsoil to prevent rain/water soil splash",
            "Sanitize pruning shears with rubbing alcohol between every single cut",
            "Allow soil surface to dry slightly between irrigations"
        ],
        "preventionUr": [
            "مٹی پر خشک پتوں کی تہہ بچھائیں تاکہ چھینٹے پتوں پر نہ اچھلیں",
            "قینچی کو اسپرٹ سے صاف کر کے شاخ تراشی کریں",
            "دوبارہ پانی دینے سے پہلے مٹی کو ہلکا خشک ہونے دیں"
        ]
    },

    "bacterial_spot": {
        "status": "diseased",
        "diseaseNameEn": "Bacterial Spot / Blight (Xanthomonas)",
        "diseaseNameUr": "بیکٹیریل بلاؤز / بیکٹیریا کے داغ",
        "symptomsEn": [
            "Small water-soaked translucent spots turning dark brown with greasy margins",
            "Torn, shot-hole appearance as dead center tissue falls out",
            "Yellowing around lesions and localized leaf necrosis"
        ],
        "symptomsUr": [
            "پتوں پر پانی بھرے تیل جیسے گہرے بھورے دھبے",
            "دھبوں کا درمیان سے سوکھ کر گرنا جس سے پتے میں سوراخ بن جاتے ہیں",
            "داغوں کے ارد گرد پتے کا زرد ہو جانا"
        ],
        "causesEn": [
            "Bacterial plant pathogens (Xanthomonas / Pseudomonas species)",
            "Bacteria entering through natural stomata or insect wounds in humid rainy conditions",
            "Working with or pruning plants while leaves are wet"
        ],
        "causesUr": [
            "بیکٹیریا کا نم اور برسات کے موسم میں پتوں کے مساموں سے اندر داخل ہونا",
            "گیلے پودے کی کٹائی یا چھونے سے بیماری کا دوسرے پتوں میں منتقل ہونا",
            "کیڑوں کے کاٹنے سے بنے ہوئے زخم"
        ],
        "treatmentEn": [
            "Remove affected leaves strictly when plant is completely dry",
            "Apply organic copper soap bactericide to protect healthy new growth",
            "Avoid excessive high-nitrogen fertilizers that create soft vulnerable tissue"
        ],
        "treatmentUr": [
            "پودا مکمل خشک ہونے پر ہی بیمار پتوں کو احتیاط سے کاٹیں",
            "کاپر والی نامیاتی دوا کا چھڑکاؤ کریں تاکہ نئے پتے محفوظ رہیں",
            "نائٹروجن والی تیز کھاد بند کریں جو پودے کو کمزور بناتی ہے"
        ],
        "homeRemediesEn": [
            "Dilute hydrogen peroxide (3%): Mix 1 tablespoon in 1 liter clean water; spray leaves to sanitize surface bacteria",
            "Keep plant in warm, breezy area with maximum direct sunlight"
        ],
        "homeRemediesUr": [
            "ہائیڈروجن پر آکسائیڈ: 1 لیٹر پانی میں ایک چمچ 3% ہائیڈروجن پر آکسائیڈ ملا کر چھڑکاؤ کریں",
            "پودے کو کھلی ہوا اور دھوپ میں رکھیں تاکہ نمی جلد سوکھے"
        ],
        "preventionEn": [
            "Never touch, spray, or handle plants when wet with rain or dew",
            "Use certified disease-free seeds and potting soils",
            "Rotate crops annually in vegetable garden beds"
        ],
        "preventionUr": [
            "شبنم یا بارش کے وقت پودوں کو ہاتھ نہ لگائیں اور نہ کٹائی کریں",
            "ہمیشہ صاف اور جراثیم سے پاک بیج اور مٹی استعمال کریں",
            "ہر سال سبزیوں کے گملوں کی مٹی تبدیل کریں"
        ]
    },

    "rust": {
        "status": "diseased",
        "diseaseNameEn": "Foliar Rust (Puccinia species)",
        "diseaseNameUr": "پتوں کی زنگ بیماری (رسٹ)",
        "symptomsEn": [
            "Raised powdery pustules of reddish, orange, or rusty-brown color on leaf undersides",
            "Corresponding pale yellow chlorotic flecks on upper leaf surfaces",
            "Stunted growth, leaf twisting, and premature leaf drop"
        ],
        "symptomsUr": [
            "پتے کی نچلی سطح پر نارنجی، سرخ یا زنگ جیسے رنگ کے ابھرے ہوئے دانے",
            "پتے کے اوپر ہلکے پیلے رنگ کے چھوٹے دھبے",
            "پودے کی بڑھوتری رکنا اور پتوں کا گرنا"
        ],
        "causesEn": [
            "Rust fungi requiring high moisture, cool-to-warm temperatures, and free water on leaves for 4-8 hours",
            "Windblown rust spores traveling from surrounding wild vegetation"
        ],
        "causesUr": [
            "زنگ پیدا کرنے والی فنگس جو پتوں پر نمی کھڑی رہنے سے پھیلتی ہے",
            "ہوا کے ذریعے دور دراز سے اڑ کر آنے والے جراثیم"
        ],
        "treatmentEn": [
            "Isolate the plant immediately to protect neighboring plants",
            "Carefully cut off all leaves showing rust pustules and seal in a bag",
            "Spray organic sulfur or neem oil directly on the undersides of all remaining leaves"
        ],
        "treatmentUr": [
            "بیمار پودے کو فوراً دوسرے پودوں سے الگ کر لیں",
            "جن پتوں پر زنگ کے دانے ہوں انہیں کاٹ کر تھیلی میں بند کر کے پھینکیں",
            "باقی ماندہ پتوں کی نچلی طرف سلفر یا نیم کے تیل کا باریک سپرے کریں"
        ],
        "homeRemediesEn": [
            "Baking soda + vegetable oil spray: 1 tsp soda + 1 tsp oil in 1 liter water; prevents spore germination",
            "Ensure full morning sunlight to dry morning dew rapidly"
        ],
        "homeRemediesUr": [
            "میٹھا سوڈا اور سرسوں کا تیل: 1 لیٹر پانی میں ایک چمچ میٹھا سوڈا اور آدھا چمچ تیل ملا کر چھڑکیں",
            "پودے کو صبح کی دھوپ میں رکھیں تاکہ شبنم جلد اڑ جائے"
        ],
        "preventionEn": [
            "Avoid overhead irrigation; use drip or soaker hoses",
            "Space plants widely to prevent leaves touching each other"
        ],
        "preventionUr": [
            "اوپر سے پانی نہ ڈالیں، نچلی مٹی میں پانی دیں",
            "پودوں کو فاصلے پر رکھیں تاکہ پتے آپس میں نہ ٹکرائیں"
        ]
    },

    "chlorosis_yellowing": {
        "status": "diseased",
        "diseaseNameEn": "Chlorosis / Leaf Yellowing (Nutrient Deficiency or Overwatering)",
        "diseaseNameUr": "پتوں کا پیلا پن (غذائی کمی یا زیادہ پانی)",
        "symptomsEn": [
            "Interveinal yellowing (pale yellow leaf blades while veins stay dark green)",
            "General pale chartreuse discoloration across older or newer foliage",
            "Drooping, soft, limp leaves often accompanied by soggy root soil"
        ],
        "symptomsUr": [
            "پتے کی رگیں سبز لیکن درمیانی حصہ پیلا ہو جانا",
            "پتوں کا مجموعی طور پر ہلکا زرد پڑ جانا",
            "پتوں کا نرم پڑ کر لٹکنا اور گملے میں کیچڑ کی بو"
        ],
        "causesEn": [
            "Overwatering suffocating root access to oxygen, preventing nutrient absorption",
            "Iron, nitrogen, or magnesium deficiency in depleted or alkaline soil (pH > 7.5)",
            "Root-bound plant in an undersized container"
        ],
        "causesUr": [
            "ضرورت سے زیادہ پانی جس سے جڑوں کو آکسیجن نہیں ملتی",
            "مٹی میں لوہے (آئرن)، نائٹروجن یا میگنیشیم کی کمی",
            "گملے کا چھوٹا ہونا اور جڑوں کا گچھے کی صورت جکڑ جانا"
        ],
        "treatmentEn": [
            "Immediately reduce watering frequency; check drainage holes in pot bottom",
            "Drench soil with chelated iron (liquid iron) and balanced organic liquid fertilizer",
            "If soil remains waterlogged, repot into fresh airy potting mix with perlite"
        ],
        "treatmentUr": [
            "فوراً پانی دینا بند کریں اور گملے کے سوراخ چیک کریں",
            "آئرن (لوہے) اور نائٹروجن والی نامیاتی کھاد فراہم کریں",
            "اگر مٹی سے پانی نہ نکل رہا ہو تو پودے کو نئی ریتلی مٹی میں منتقل کریں"
        ],
        "homeRemediesEn": [
            "Epsom Salt Drench: Dissolve 1 tablespoon Epsom salt (magnesium sulfate) in 1 liter water; pour around roots monthly",
            "Used Coffee Grounds: Work 2 tablespoons dried used coffee grounds into surface soil to gently lower pH and provide nitrogen"
        ],
        "homeRemediesUr": [
            "ایپسم سالٹ (میگنیشیم سالٹ): 1 لیٹر پانی میں ایک چمچ ایپسم نمک ملا کر جڑوں میں ڈالیں",
            "استعمال شدہ چائے کی پتی: اچھی طرح دھو کر خشک کر کے مٹی کے اوپر بچھائیں تاکہ پودے کو نائٹروجن ملے"
        ],
        "preventionEn": [
            "Test soil moisture with finger before every single watering",
            "Ensure all planters have unobstructed drainage holes",
            "Feed balanced compost tea twice during spring and summer growing season"
        ],
        "preventionUr": [
            "پانی دینے سے پہلے ہمیشہ انگلی ڈال کر مٹی کی نمی چیک کریں",
            "یقینی بنائیں کہ گملے کے نچلے سوراخ کھلے ہیں",
            "بہار اور گرمیوں میں ہر مہینے ہلکی نامیاتی کھاد دیں"
        ]
    },

    "browning_wilting": {
        "status": "physical_damage",
        "diseaseNameEn": "Leaf Margin Browning / Moisture Stress / Sunburn",
        "diseaseNameUr": "پتوں کے کنارے سوکھنا / پانی کی کمی یا دھوپ کا جلنا",
        "symptomsEn": [
            "Crispy, brittle brown tips and dried leaf margins",
            "Entire plant wilting or drooping despite dry surface soil",
            "Bleached white or tan scorched patches on sun-facing leaves"
        ],
        "symptomsUr": [
            "پتوں کے کنارے سوکھ کر بھورے اور پاپڑ جیسے کڑک ہو جانا",
            "پودے کے تمام پتوں کا خشک ہو کر نیچے ڈھلک جانا",
            "تیز دھوپ سے پتوں پر سفید یا بھورے جھلسنے کے نشانات"
        ],
        "causesEn": [
            "Severe underwatering or long periods of dry soil",
            "Low indoor air humidity (<30%) in air-conditioned or heated rooms",
            "Direct harsh midday sun scalding sensitive shade foliage",
            "Excess salt accumulation from chemical fertilizers or tap water"
        ],
        "causesUr": [
            "کئی دنوں تک پودے کو پانی نہ ملنا",
            "کمرے میں شدید خشکی اور نمی کی کمی",
            "دوپہر کی سخت کڑک دھوپ میں پتے جھلس جانا",
            "کھاد کے نمکیات کا گملے میں زیادہ جمع ہو جانا"
        ],
        "treatmentEn": [
            "Give plant a deep bottom-watering soak until moisture reaches the top",
            "Trim fully dead brown leaf parts with clean scissors (leave tiny brown sliver to avoid live tissue damage)",
            "Move away from direct blazing midday sun or harsh hot/cold drafts"
        ],
        "treatmentUr": [
            "گملے کو ایک برتن میں پانی بھر کر رکھیں تاکہ جڑیں نیچے سے پانی پی لیں",
            "سوکھے ہوئے بھورے کناروں کو صاف قینچی سے کاٹ دیں",
            "پودے کو سخت دھوپ یا اے سی کی براہ راست ہوا سے ہٹا کر معتدل جگہ پر رکھیں"
        ],
        "homeRemediesEn": [
            "Pebble humidity tray: Place pot on tray filled with pebbles and water (water must not touch pot bottom)",
            "Group plants together: Clusters of plants naturally transpire and increase localized humidity"
        ],
        "homeRemediesUr": [
            "کنکریوں کی ٹرے: گملے کے نیچے پتھروں اور پانی والی ٹرے رکھیں تاکہ ہوا میں نمی پیدا ہو",
            "پودوں کو قریب قریب رکھیں تاکہ ان کی قدرتی نمی کا دائرہ بنے"
        ],
        "preventionEn": [
            "Water regularly on a consistent schedule before soil turns rock hard",
            "Flush potting soil with clean rainwater or filtered water every 3 months to wash away salt crusts"
        ],
        "preventionUr": [
            "مٹی پتھر کی طرح سخت ہونے سے پہلے باقاعدگی سے پانی دیں",
            "ہر 3 ماہ بعد پودے کو وافر صاف پانی سے دھوئیں تاکہ نمکیات خارج ہو جائیں"
        ]
    },

    "physical_pest_damage": {
        "status": "physical_damage",
        "diseaseNameEn": "Visible Pest / Physical Mechanical Damage",
        "diseaseNameUr": "کیڑوں کا حملہ یا ظاہری جسمانی نقصان",
        "symptomsEn": [
            "Irregular holes, chewed leaf margins, or ragged missing petal sections",
            "Fine stippling, webbing on leaf undersides (spider mites), or sticky honeydew secretions (aphids)",
            "Torn stems or broken petioles from wind, animals, or handling"
        ],
        "symptomsUr": [
            "پتوں اور پنکھڑیوں پر کیڑوں کے چبانے سے بنے سوراخ یا کٹے ہوئے کنارے",
            "پتے کے نیچے باریک جالا (مکڑی) یا چپچپا رس (تیلا / چست کیڑا)",
            "ہوا، جانور یا ہاتھ لگنے سے شاخوں اور پتوں کا ٹوٹنا"
        ],
        "causesEn": [
            "Foliar pests: caterpillars, aphids, spider mites, mealybugs, thrips, or slugs",
            "Mechanical trauma from physical impact, pets, wind, or hail"
        ],
        "causesUr": [
            "باغیچے کے کیڑے جیسے سنڈیاں، تیلا، سفید مکھی یا باریک جوئیں",
            "تیز ہوا، بارش، پالتو جانور یا کسی چیز کے ٹکرانے سے چوٹ"
        ],
        "treatmentEn": [
            "Rinse foliage thoroughly with strong jet of water to dislodge active pests",
            "Spray with natural insecticidal soap or cold-pressed Neem Oil (5ml/L) focusing on leaf undersides",
            "Manually hand-pick large caterpillars or slugs into soapy water"
        ],
        "treatmentUr": [
            "پتوں پر تیز پانی کی دھار مار کر کیڑوں کو نیچے گرائیں",
            "نیم کے تیل کا محلول (1 لیٹر پانی میں 5 قطرے تیل اور ہلکا صابن) پتوں کے نیچے چھڑکیں",
            "بڑی سنڈیوں کو ہاتھ سے چن کر صابن والے پانی میں ڈال دیں"
        ],
        "homeRemediesEn": [
            "Mild liquid dish soap spray: 1 teaspoon dish soap in 1 liter warm water; suffocates soft-bodied aphids and mites",
            "Neem leaf boiled water: Boil fresh neem leaves in water, cool, strain, and spray as natural repellent"
        ],
        "homeRemediesUr": [
            "برتن دھونے والے صابن کا سپرے: 1 لیٹر پانی میں ایک چمچ صابن ملا کر کیڑوں پر سپرے کریں",
            "نیم کے پتوں کا جوشاندہ: نیم کے پتے پانی میں ابال کر ٹھنڈا کر کے چھڑکیں، بہترین قدرتی کیڑے مار ہے"
        ],
        "preventionEn": [
            "Inspect underside of leaves weekly for early signs of eggs or webs",
            "Encourage beneficial insects like ladybugs which naturally eat aphids",
            "Keep garden free of fallen decaying leaves where pests breed"
        ],
        "preventionUr": [
            "ہفتے میں ایک بار پتوں کی پچھلی سطح چیک کرتے رہیں",
            "باغ میں گرے ہوئے سڑے ہوئے پتے صاف رکھیں تاکہ کیڑے افزائش نہ پا سکیں"
        ]
    },

    "uncertain": {
        "status": "uncertain",
        "diseaseNameEn": "Uncertain Foliar Condition (Insufficient Evidence)",
        "diseaseNameUr": "غیر یقینی کیفیت (واضح علامات موجود نہیں)",
        "symptomsEn": [
            "Visual features are subtle, ambiguous, or transitional",
            "Lighting, shadows, or background elements obscure clear symptom edges",
            "Features overlap between early physiological adaptation and mild stress"
        ],
        "symptomsUr": [
            "تصویر میں علامات مدہم یا غیر واضح ہیں",
            "سائے، روشنی یا پس منظر کی وجہ سے پتے کی درست حالت چھپی ہوئی ہے",
            "ابتدائی دباؤ اور عام حالت کے درمیان فرق کرنا مشکل ہے"
        ],
        "causesEn": [
            "Image captured under sub-optimal angle, low resolution, or partial leaf coverage",
            "Early stage condition where specific diagnostic markers have not fully manifested"
        ],
        "causesUr": [
            "تصویر میں فاصلہ زیادہ ہے یا روشنی کم ہے",
            "بیماری کا بالکل ابتدائی مرحلہ جس میں علامات واضح نہیں ہوئیں"
        ],
        "treatmentEn": [
            "Do NOT apply harsh chemical fungicides or treatments without confirmation",
            "Take another clear, well-lit close-up photo of the affected leaf in daytime natural light",
            "Inspect soil moisture and verify whether leaves feel crisp, limp, or normal"
        ],
        "treatmentUr": [
            "بلا تصدیق کوئی تیز دوائی یا کیمیکل ہرگز نہ ڈالیں",
            "دن کی قدرتی روشنی میں پتے کی ایک صاف اور نزدیک سے تصویر دوبارہ لیں",
            "مٹی میں نمی چیک کریں اور دیکھیں کہ پتے نرم ہیں یا سوکھے ہوئے ہیں"
        ],
        "homeRemediesEn": [
            "Ensure regular watering according to the species requirement",
            "Keep plant in good air circulation and observe over the next 48-72 hours"
        ],
        "homeRemediesUr": [
            "پودے کو معمول کے مطابق مناسب پانی اور روشنی دیں",
            "اگلے دو سے تین دن تک پتے پر نظر رکھیں کہ کوئی تبدیلی تو نہیں آ رہی"
        ],
        "preventionEn": [
            "Re-scan in 2-3 days if new definite spots or discolorations develop",
            "Avoid abrupt environmental shifts (temperature extremes, sudden relocations)"
        ],
        "preventionUr": [
            "اگر دو تین دن بعد کوئی نیا داغ یا تبدیلی آئے تو دوبارہ اسکین کریں",
            "پودے کو شدید گرمی یا سردی کی لہر سے بچائیں"
        ]
    },

    "unsupported": {
        "status": "unsupported",
        "diseaseNameEn": "Unsupported Image (Not a Recognized Plant or Flower)",
        "diseaseNameUr": "ناقابلِ شناخت تصویر (پودا یا پھول نظر نہیں آ رہا)",
        "symptomsEn": [
            "Image lacks characteristic plant foliage, leaf venation, stem nodes, or floral petals",
            "Object appears to be an inanimate surface, human, animal, indoor furniture, or non-botanical item"
        ],
        "symptomsUr": [
            "تصویر میں پودوں، پتوں، شاخوں یا پھولوں کی قدرتی بناوٹ موجود نہیں ہے",
            "تصویر میں کوئی بے جان چیز، انسان، جانور یا فرنیچر نظر آ رہا ہے"
        ],
        "causesEn": [
            "Photo submitted does not contain botanical matter or is too blurry/dark to distinguish foliar structures"
        ],
        "causesUr": [
            "اپ لوڈ کی گئی تصویر میں کوئی پودا یا پھول موجود نہیں ہے یا تصویر بہت زیادہ دھندلی ہے"
        ],
        "treatmentEn": [
            "Please upload or capture a clear, focused photograph of a real living plant leaf or flower blossom",
            "Ensure the plant leaf fills at least 50% of the camera frame with good lighting"
        ],
        "treatmentUr": [
            "برائے مہربانی کسی اصلی پودے کے پتے یا پھول کی واضح اور صاف تصویر اپ لوڈ کریں",
            "کوشش کریں کہ پتا کیمرے کے فریم میں صاف اور اچھی روشنی میں نظر آئے"
        ],
        "homeRemediesEn": [],
        "homeRemediesUr": [],
        "preventionEn": [
            "Hold camera steady and tap on the leaf surface to focus before snapping"
        ],
        "preventionUr": [
            "تصویر لیتے وقت کیمرے کو ہلنے نہ دیں اور پتے پر فوکس کر کے تصویر لیں"
        ]
    }
}
