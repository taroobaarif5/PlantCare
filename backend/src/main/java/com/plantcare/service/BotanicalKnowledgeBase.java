package com.plantcare.service;

import com.plantcare.model.DiagnosisResult;
import com.plantcare.model.PlantProfile;
import com.plantcare.model.TroubleShootItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BotanicalKnowledgeBase provides documented plant care requirements,
 * species profiles, and comprehensive bilingual (English and Urdu) diagnostic
 * and troubleshooting databases.
 */
public class BotanicalKnowledgeBase {

    private static final Map<String, PlantProfile> PLANT_PROFILES = new LinkedHashMap<>();
    private static final Map<String, DiagnosisResult> DIAGNOSES = new LinkedHashMap<>();
    private static final List<TroubleShootItem> TROUBLESHOOT_ITEMS = new ArrayList<>();

    static {
        initPlantProfiles();
        initDiagnoses();
        initTroubleshootItems();
    }

    private static void initPlantProfiles() {
        addProfile(new PlantProfile(
            "monstera",
            "Monstera Deliciosa",
            "Monstera deliciosa",
            "Tropical Foliage",
            6,
            "Bright Indirect",
            7,
            "Water when top 5 cm (2 inches) of soil is completely dry.",
            "Well-draining chunky aroid mix with perlite and bark.",
            18, 30,
            65,
            "Easy to Moderate",
            "Famous for its iconic fenestrated leaves; thrives in warm and humid indoor spaces."
        ));

        addProfile(new PlantProfile(
            "snake_plant",
            "Snake Plant (Mother-in-Law's Tongue)",
            "Dracaena trifasciata",
            "Succulent / Foliage",
            4,
            "Low to Bright Indirect",
            14,
            "Allow soil to dry out completely between waterings. Highly drought tolerant.",
            "Fast-draining cactus or succulent soil mix.",
            15, 32,
            40,
            "Very Easy (Beginner Friendly)",
            "Virtually indestructible air-purifying plant with upright variegated sword-like leaves."
        ));

        addProfile(new PlantProfile(
            "peace_lily",
            "Peace Lily",
            "Spathiphyllum wallisii",
            "Flowering Indoor",
            5,
            "Low to Medium Indirect",
            5,
            "Keep soil evenly moist but never waterlogged. Droops noticeably when thirsty.",
            "Rich, organic, moisture-retentive potting mix with peat.",
            18, 27,
            70,
            "Easy",
            "Elegant deep green leaves with crisp white floral spathes; sensitive to direct sun."
        ));

        addProfile(new PlantProfile(
            "golden_pothos",
            "Golden Pothos (Devil's Ivy)",
            "Epipremnum aureum",
            "Climbing Vine",
            5,
            "Medium to Bright Indirect",
            8,
            "Water thoroughly when top half of soil feels dry.",
            "Standard well-aerated potting soil with perlite.",
            16, 29,
            55,
            "Very Easy",
            "Fast-growing trailing vine with heart-shaped golden variegated foliage."
        ));

        addProfile(new PlantProfile(
            "rose",
            "Garden Rose",
            "Rosa rubiginosa",
            "Flowering Shrub",
            8,
            "Full Sun",
            4,
            "Deep watering at root zone 2-3 times per week; avoid wetting foliage.",
            "Rich loamy soil with plenty of organic matter and neutral pH (6.0-6.8).",
            15, 28,
            50,
            "Moderate to High",
            "Classic ornamental flower requiring ample direct sunshine and steady nutrients."
        ));

        addProfile(new PlantProfile(
            "sweet_basil",
            "Sweet Basil",
            "Ocimum basilicum",
            "Culinary Herb",
            7,
            "Full Sun to Bright Light",
            3,
            "Keep soil consistently moist. Water gently at the base in early morning.",
            "Moist, fertile, and free-draining garden soil.",
            20, 30,
            60,
            "Easy",
            "Aromatic kitchen herb with tender leaves; flourishes under warm sunlight."
        ));

        addProfile(new PlantProfile(
            "fiddle_leaf_fig",
            "Fiddle Leaf Fig",
            "Ficus lyrata",
            "Indoor Tree",
            6,
            "Bright Filtered Sunlight",
            9,
            "Water when top 5 cm of soil is dry; avoid letting water sit in the saucer.",
            "Well-draining, rich indoor potting soil with good aeration.",
            18, 26,
            60,
            "Moderate",
            "Dramatic violin-shaped leaves; sensitive to sudden drafts, relocation, and wet feet."
        ));

        addProfile(new PlantProfile(
            "spider_plant",
            "Spider Plant",
            "Chlorophytum comosum",
            "Hanging Foliage",
            5,
            "Bright Indirect",
            6,
            "Water when the top inch of soil is dry. Use filtered water if tip burn occurs.",
            "Well-aerated, light potting mix.",
            15, 27,
            50,
            "Very Easy",
            "Resilient arching variegated ribbons that readily produce baby plantlets."
        ));

        addProfile(new PlantProfile(
            "tomato",
            "Tomato Plant",
            "Solanum lycopersicum",
            "Vegetable Crop",
            8,
            "Full Direct Sun",
            3,
            "Deep, consistent watering to prevent blossom end rot and fruit splitting.",
            "Deep, fertile, well-draining loamy soil enriched with compost (pH 6.2-6.8).",
            18, 30,
            65,
            "Moderate",
            "Heavy feeder needing strong sunlight, vertical support stakes, and steady watering."
        ));

        addProfile(new PlantProfile(
            "lavender",
            "English Lavender",
            "Lavandula angustifolia",
            "Aromatic Perennial",
            8,
            "Full Direct Sun",
            10,
            "Allow soil to dry thoroughly. Very sensitive to excess moisture and root rot.",
            "Lean, sandy or gravelly alkaline soil with exceptional drainage.",
            15, 30,
            35,
            "Moderate",
            "Fragrant purple blossoms and silvery foliage that crave Mediterranean sun and dry soil."
        ));

        addProfile(new PlantProfile(
            "succulent",
            "Echeveria Succulent",
            "Echeveria elegans",
            "Succulent Rosette",
            6,
            "Bright Direct to Indirect",
            14,
            "Soak and dry method; water only when leaves feel slightly soft and soil is dry.",
            "Coarse gritty mineral soil (50% perlite/pumice, 50% potting soil).",
            16, 28,
            35,
            "Easy",
            "Compact lotus-like rosette with fleshy chalky leaves that store water."
        ));

        addProfile(new PlantProfile(
            "boston_fern",
            "Boston Fern",
            "Nephrolepis exaltata",
            "Frond Fern",
            4,
            "Medium Indirect / Dappled Shade",
            4,
            "Keep soil constantly damp but not muddy. Mist fronds regularly.",
            "Peat-moss rich, fluffy, moisture-holding potting substrate.",
            16, 24,
            75,
            "Moderate",
            "Feathery lush green fronds requiring gentle filtered light and high humidity."
        ));

        addProfile(new PlantProfile(
            "hibiscus",
            "Tropical Hibiscus",
            "Hibiscus rosa-sinensis",
            "Tropical Flowering",
            7,
            "Full Sun to Partial Sun",
            3,
            "Water daily during hot blooming season; reduce in cooler winter months.",
            "Rich, acidic, well-draining potting soil with high potassium content.",
            18, 32,
            65,
            "Moderate",
            "Magnificent vibrant tropical blooms that demand warmth, water, and direct sunlight."
        ));

        addProfile(new PlantProfile(
            "orchid",
            "Moth Orchid",
            "Phalaenopsis",
            "Epiphyte Flower",
            4,
            "Gentle Indirect Light",
            9,
            "Drench roots under running lukewarm water when roots turn silvery-gray.",
            "Chunky pine bark, sphagnum moss, and charcoal epiphyte mix (never garden dirt).",
            18, 28,
            60,
            "Moderate",
            "Long-lasting majestic blooms; aerial roots require ample air circulation."
        ));
    }

    private static void addProfile(PlantProfile p) {
        PLANT_PROFILES.put(p.getSpeciesId(), p);
    }

    private static void initDiagnoses() {
        DIAGNOSES.put("yellow_leaves", new DiagnosisResult(
            "Yellowing Leaves (Chlorosis)",
            "پتے پیلے ہونا (کلوروسس)",
            "Yellowing leaves occur when chlorophyll production diminishes. In indoor and garden plants, this is most commonly caused by overwatering, poor root aeration, or lack of nitrogen/iron.",
            "پتے پیلے ہونے کی بنیادی وجہ کلوروفل کی کمی ہے۔ عام طور پر یہ زیادہ پانی دینے، جڑوں میں ہوا کی بندش، یا نائٹروجن اور آئرن کی کمی کی وجہ سے ہوتا ہے۔",
            Arrays.asList(
                "Overwatering leading to root oxygen starvation",
                "Improper container drainage or stagnant water in saucer",
                "Nitrogen or micronutrient deficiency in old soil",
                "Natural shedding of older bottom leaves"
            ),
            Arrays.asList(
                "حد سے زیادہ پانی دینا جس سے جڑوں کو آکسیجن نہیں ملتی",
                "گملے کے نیچے نکاس کا سوراخ بند ہونا یا پلیٹ میں پانی کھڑا رہنا",
                "پرانی مٹی میں نائٹروجن یا فولاد (آئرن) کی کمی",
                "پودے کے نیچے والے پرانے پتوں کا قدرتی طور پر پیلا ہو کر گرنا"
            ),
            Arrays.asList(
                "Leaves turning pale or bright yellow starting from lower foliage",
                "Soft, limp yellow leaves rather than crispy dry ones",
                "Slow or halted new shoot emergence"
            ),
            Arrays.asList(
                "نچلے پتوں کا بتدریج ہلکا یا گہرا پیلا ہونا",
                "پتوں کا نرم اور لٹکا ہوا محسوس ہونا (خشک ہونے کے بجائے)",
                "نئی شاخوں کی افزائش کا رک جانا"
            ),
            Arrays.asList(
                "Inspect the bottom 5 cm of soil before watering again; allow topsoil to dry.",
                "Ensure the pot has drainage holes and empty excess saucer water within 15 minutes.",
                "Gently prune severely decayed or fully yellowed leaves using clean shears.",
                "Apply balanced organic compost tea or diluted liquid fertilizer if soil hasn't been fed recently."
            ),
            Arrays.asList(
                "دوبارہ پانی دینے سے پہلے مٹی کو 2 انچ تک چیک کریں اور خشک ہونے دیں۔",
                "گملے کے نکاس کے سوراخ کو چیک کریں اور نیچے رکھی پلیٹ سے فالتو پانی فوری نکالیں۔",
                "مکمل پیلے اور خراب پتوں کو صاف قینچی سے نرمی سے الگ کر دیں۔",
                "اگر مٹی پرانی ہو تو ہلکی نامیاتی کھاد یا کمپوسٹ کا اضافہ کریں۔"
            ),
            Arrays.asList(
                "Chelated Iron or Balanced N-P-K (20-20-20) diluted to half strength.",
                "Warning: Do not over-fertilize stressed or waterlogged plants; dry the roots first."
            ),
            Arrays.asList(
                "آئرن چیلیٹ یا متوازن این پی کے (20-20-20) کھاد کو آدھی مقدار میں پانی میں ملا کر دیں۔",
                "تنبیہ: گیلے اور مرجھائے پودے کو فوراً زیادہ کھاد نہ دیں، پہلے مٹی خشک ہونے دیں۔"
            ),
            Arrays.asList(
                "Never apply high-nitrogen fertilizers when roots are rotting.",
                "Avoid pouring water directly over cold roots in the evening."
            ),
            Arrays.asList(
                "جب جڑیں سڑ رہی ہوں تو تیز کیمیائی کھادیں ہرگز نہ ڈالیں۔",
                "شام کے وقت گملے میں زیادہ ٹھنڈا پانی ڈالنے سے پرہیز کریں۔"
            ),
            Arrays.asList(
                "Adopt a finger-probe soil test before every watering schedule.",
                "Use well-aerated potting mix containing coarse perlite or pumice."
            ),
            Arrays.asList(
                "پانی دینے سے پہلے ہمیشہ انگلی سے مٹی کی نمی چیک کرنے کی عادت بنائیں۔",
                "گملے کے لیے ایسی مٹی استعمال کریں جس میں پرلائٹ یا ریت شامل ہو۔"
            ),
            "Visual color metric indicates chlorotic shift. Cross-referenced with watering habits for maximum accuracy.",
            "تصویر کے رنگ اور نمی کے اصولوں کی بنیاد پر یہ تشخیص کی گئی ہے۔"
        ));

        DIAGNOSES.put("brown_spots", new DiagnosisResult(
            "Fungal or Bacterial Leaf Spot",
            "پتوں پر بھورے اور سیاہ دھبے",
            "Brown spots with yellow halos or dark concentric rings indicate fungal pathogens (such as Septoria or Alternaria) or bacterial leaf spot, commonly triggered by wet foliage and poor airflow.",
            "پتوں پر زرد دائروں کے ساتھ بھورے یا کالے دھبے عام طور پر پھپھوندی (فنگس) یا بیکٹیریا کے حملے کی علامت ہوتے ہیں۔ یہ پتوں پر مسلسل نمی رہنے اور ہوا کی کمی سے پھیلتے ہیں۔",
            Arrays.asList(
                "Overhead watering causing water droplets to linger on leaves",
                "High ambient humidity combined with stagnant indoor air",
                "Infected plant debris or contaminated pruning shears",
                "Water splash transporting soil spores to lower foliage"
            ),
            Arrays.asList(
                "اوپر سے پانی دینا جس سے پانی کے قطرے گھنٹوں پتوں پر ٹھہرے رہتے ہیں",
                "زیادہ نمی اور کمرے میں ہوا کا مناسب گزر نہ ہونا",
                "خراب گرے ہوئے پتوں کی عدم صفائی یا گندی قینچی کا استعمال",
                "پانی کے چھینٹوں کے ساتھ مٹی کے جراثیم کا پتوں تک پہنچنا"
            ),
            Arrays.asList(
                "Discrete brown or black necrotic lesions across leaf surface",
                "Yellowish halo rings encircling the brown dead spots",
                "Spreading patches that eventually cause premature leaf drop"
            ),
            Arrays.asList(
                "پتوں کی سطح پر چھوٹے بڑے بھورے یا سیاہ نشانات",
                "بھورے دھبوں کے گرد باریک پیلا ہالہ بننا",
                "دھبوں کا بڑھ کر پورے پتے کو خراب کرنا"
            ),
            Arrays.asList(
                "Carefully snip off affected leaves and dispose of them (do not compost).",
                "Water exclusively at soil level; keep foliage completely dry.",
                "Increase air circulation around the plant with gentle ventilation or spacing.",
                "Prepare a mild baking soda spray: 1 tsp baking soda + 1/2 tsp mild liquid soap in 1 liter of water; spray lightly."
            ),
            Arrays.asList(
                "متاثرہ پتوں کو کاٹ کر دور پھینک دیں (انہیں کھاد کے ڈھیر میں نہ ڈالیں)۔",
                "پانی صرف مٹی کی جڑوں میں ڈالیں اور پتوں کو ہمیشہ خشک رکھیں۔",
                "پودوں کو ایک دوسرے سے تھوڑا فاصلے پر رکھیں تاکہ ہوا کا گزر ہو سکے۔",
                "گھریلو اسپرے: ایک لیٹر پانی میں ایک چائے کا چمچ میٹھا سوڈا اور چند قطرے صابن ملا کر ہلکا اسپرے کریں۔"
            ),
            Arrays.asList(
                "Organic Copper Fungicide or Potassium Bicarbonate foliar spray.",
                "Neem Oil Solution (0.5% concentration) applied in early evening out of direct sun."
            ),
            Arrays.asList(
                "تانبے پر مشتمل نامیاتی فنگس کش دوا (کاپر فنگسائیڈ) یا نیم کے تیل کا اسپرے کریں۔",
                "نیم کے تیل کا اسپرے ہمیشہ شام کے وقت کریں تاکہ دھوپ سے پتے نہ جلیں۔"
            ),
            Arrays.asList(
                "Do not spray systemic chemical pesticides without confirmed severe fungal spread.",
                "Never spray fungicides during hot midday sunlight."
            ),
            Arrays.asList(
                "معمولی دھبوں پر فورا تیز کیمیائی زہر کا اسپرے نہ کریں۔",
                "تیز دھوپ کے دوران کوئی بھی اسپرے کرنے سے گریز کریں۔"
            ),
            Arrays.asList(
                "Always water in the morning so incidental splashes dry quickly.",
                "Disinfect pruners with 70% rubbing alcohol between plant cuts."
            ),
            Arrays.asList(
                "صبح سویرے پانی دیں تاکہ دن کی روشنی میں نمی جلدی سوکھ جائے۔",
                "کٹائی کرنے والی قینچی کو الکحل سے صاف کر کے استعمال کریں۔"
            ),
            "Foliar necrotic patch analysis detected. High confidence for moisture-related fungal pathogen.",
            "پتوں کی خرابی کے تجزیے سے پھپھوندی کے اثرات کی تصدیق ہوتی ہے۔"
        ));

        DIAGNOSES.put("wilting", new DiagnosisResult(
            "Wilting & Foliage Droop",
            "پتوں کا مرجھانا اور لٹکنا",
            "Wilting occurs when plant cells lose turgor pressure. This can stem from severe soil dryness (underwatering) or paradoxically from root rot (overwatering) where damaged roots can no longer take up water.",
            "پودے کے خلیوں میں پانی کے دباؤ کی کمی سے پتے لٹک جاتے ہیں۔ یہ دو وجوہات سے ہو سکتا ہے: شدید پیاس (کم پانی) یا زیادہ پانی سے جڑوں کا سڑنا، جس کی وجہ سے جڑیں پانی نہیں کھینچ پاتیں۔",
            Arrays.asList(
                "Prolonged underwatering and bone-dry root ball",
                "Severe root rot from continuous saturation preventing water absorption",
                "Heat stress or sudden transition into scorching direct sun",
                "Root shock following recent repotting or root disturbance"
            ),
            Arrays.asList(
                "طویل عرصے تک پانی نہ ملنا اور مٹی کا پتھر کی طرح خشک ہونا",
                "زیادہ پانی سے جڑیں گل جانا جس سے وہ پودے کو پانی نہیں پہنچا سکتیں",
                "شدید گرمی یا اچانک تیز دھوپ میں پودا رکھنا",
                "گملے کی تبدیلی کے بعد جڑوں پر تناؤ (روٹ شاک)"
            ),
            Arrays.asList(
                "Limp, drooping stems and floppy foliage",
                "If dry: Soil pulled away from pot edge, light pot weight",
                "If overwatered: Soil sopping wet despite drooping leaves, sour soil odor"
            ),
            Arrays.asList(
                "تنے اور پتوں کا بے دم ہو کر نیچے ڈھلک جانا",
                "اگر کم پانی ہو: مٹی گملے کے کناروں سے الگ ہو جاتی ہے اور گملہ ہلکا لگتا ہے",
                "اگر زیادہ پانی ہو: مٹی ہر وقت گیلی رہتی ہے اور اس سے بو آتی ہے"
            ),
            Arrays.asList(
                "Conduct weight check: Lift the pot. If feather-light, bottom-water in a basin of water for 30 minutes.",
                "If heavy and wet: Stop watering immediately, aerate the soil gently with a chopstick, and move to bright indirect light.",
                "Shield the plant from heat vents, air conditioners, and scorching midday windows.",
                "Give the plant 24-48 hours of recovery time in stable conditions."
            ),
            Arrays.asList(
                "گملے کو اٹھا کر وزن دیکھیں: اگر بہت ہلکا ہو تو گملے کو ٹب میں رکھ کر نیچے سے 30 منٹ پانی پلائیں۔",
                "اگر گملہ بھاری اور گیلا ہو: پانی فورا بند کریں، مٹی میں باریک لکڑی سے سوراخ کر کے ہوا کا گزر بنائیں اور تیز بالواسطہ روشنی میں رکھیں۔",
                "پودے کو اے سی اور ہیٹر کے براہ راست رخ سے دور رکھیں۔",
                "پودے کو بحال ہونے کے لیے 24 سے 48 گھنٹے کا وقت دیں۔"
            ),
            Arrays.asList(
                "Mild seaweed/kelp extract solution to alleviate transplant shock and rebuild root vigor.",
                "Root rooting hormone or beneficial mycorrhizal fungi when repotting."
            ),
            Arrays.asList(
                "سمندری گھاس کا عرق (سی ویڈ ایکسٹریکٹ) جڑوں کی کمزوری دور کرنے کے لیے مفید ہے۔",
                "گملہ بدلتے وقت جڑوں کی افزائش والا پاؤڈر استعمال کریں۔"
            ),
            Arrays.asList(
                "Do not add chemical fertilizer to a wilted, dehydrated plant; it will burn the roots.",
                "Do not continuously flood an already waterlogged wilting plant."
            ),
            Arrays.asList(
                "مرجھائے اور پیاسے پودے کو کبھی فوری کیمیائی کھاد نہ دیں ورنہ جڑیں جل جائیں گی۔",
                "پہلے سے گیلے پودے میں اور پانی نہ ڈالیں۔"
            ),
            Arrays.asList(
                "Establish a consistent moisture routine tailored to your plant species.",
                "Use containers with adequate drainage holes."
            ),
            Arrays.asList(
                "پودے کی نوعیت کے مطابق پانی دینے کا باقاعدہ نظام بنائیں۔",
                "ہمیشہ نکاس والے گملے استعمال کریں۔"
            ),
            "Loss of cell turgidity detected. Soil inspection is critical to differentiate drought vs root suffocation.",
            "پتوں کے جھکاؤ کی تصدیق ہوئی ہے۔ مٹی کی نمی کے مطابق علاج اختیار کریں۔"
        ));

        DIAGNOSES.put("root_rot", new DiagnosisResult(
            "Root Rot (Pythium / Phytophthora)",
            "جڑوں کا سڑنا (روٹ راٹ)",
            "Root rot is a lethal condition caused by anaerobic soil pathogens when roots remain waterlogged for extended periods. Healthy roots turn black, brown, mushy, and foul-smelling.",
            "جڑوں کا سڑنا ایک خطرناک بیماری ہے جو گملے میں زیادہ دیر پانی کھڑا رہنے اور ہوا کی کمی سے پیدا ہوتی ہے۔ اس سے صحت مند سفید جڑیں کالی، نرم اور بدبودار ہو جاتی ہیں۔",
            Arrays.asList(
                "Chronic overwatering without letting soil dry between waterings",
                "Potting in containers lacking drainage holes",
                "Heavy, clay-dense soil that traps moisture indefinitely",
                "Oversized pot holding excessive damp soil volume"
            ),
            Arrays.asList(
                "مسلسل ضرورت سے زیادہ پانی دینا",
                "بغیر سوراخ والے گملوں کا استعمال",
                "بہت سخت اور وزنی مٹی جس سے پانی نہ نکل سکے",
                "چھوٹے پودے کے لیے ضرورت سے زیادہ بڑا گملہ منتخب کرنا"
            ),
            Arrays.asList(
                "Widespread yellowing and shedding of lower and upper foliage",
                "Soft, mushy, dark brown or blackened roots easily sloughing off",
                "Stale, swampy odor rising from the root ball"
            ),
            Arrays.asList(
                "اوپر اور نیچے کے پتوں کا پیلا ہو کر تیزی سے گرنا",
                "جڑوں کا کالا، نرم اور آسانی سے ٹوٹنے والا ہو جانا",
                "گملے کی مٹی سے گندے پانی جیسی بدبو آنا"
            ),
            Arrays.asList(
                "Unpot the plant immediately and rinse soil off root system under cool running water.",
                "Using sterilized scissors, prune away all dark, soft, mushy, or hollow roots back to firm healthy tissue.",
                "Dip remaining roots in a 3% hydrogen peroxide solution (1 part peroxide to 2 parts water) for 5 minutes.",
                "Repot into clean pot with fresh, well-draining potting soil mixed with 30% perlite."
            ),
            Arrays.asList(
                "پودے کو فورا گملے سے نکالیں اور جڑوں کو صاف پانی سے دھو لیں۔",
                "صاف قینچی سے تمام کالی، نرم اور سڑی ہوئی جڑوں کو کاٹ کر الگ کر دیں۔",
                "باقی بچ جانے والی صاف جڑوں کو ہائیڈروجن پر آکسائیڈ کے ہلکے محلول میں 5 منٹ کے لیے ڈبوئیں۔",
                "پودے کو بالکل نئی اور ہوا دار مٹی (جس میں پرلائٹ یا ریت ہو) کے ساتھ نئے گملے میں لگائیں۔"
            ),
            Arrays.asList(
                "Diluted Hydrogen Peroxide (3%) drench (1 tbsp per cup of water).",
                "Commercial organic bio-fungicide containing Bacillus subtilis."
            ),
            Arrays.asList(
                "ہائیڈروجن پر آکسائیڈ کا ہلکا پانی جراثیم ختم کرنے کے لیے۔",
                "باسیلس سبٹیلس پر مشتمل نامیاتی فنگس کش پاؤڈر۔"
            ),
            Arrays.asList(
                "Do not reuse old contaminated soil; discard it safely.",
                "Do not fertilize a recovering root-pruned plant for at least 4 weeks."
            ),
            Arrays.asList(
                "پرانی بیمار مٹی کو دوبارہ استعمال نہ کریں، اسے تلف کر دیں۔",
                "علاج کے بعد کم از کم ایک ماہ تک کوئی کھاد نہ دیں۔"
            ),
            Arrays.asList(
                "Always ensure potting mix contains coarse bark or perlite.",
                "Empty saucers 10 minutes after watering."
            ),
            Arrays.asList(
                "مٹی میں پرلائٹ یا باریک لکڑی کا برادہ ضرور ملائیں۔",
                "پانی دینے کے 10 منٹ بعد پلیٹ کا فالتو پانی خالی کریں۔"
            ),
            "Foliage collapse coupled with water stress indications. Emergency root inspection advised.",
            "پتوں اور نمی کے معائنے سے جڑوں کی خرابی کا شبہ ہے۔ فوری نگہداشت ضروری ہے۔"
        ));

        DIAGNOSES.put("powdery_mildew", new DiagnosisResult(
            "Powdery Mildew (Podosphaera / Erysiphe)",
            "سفوفی پھپھوندی (پاؤڈری ملڈیو)",
            "Powdery mildew presents as a talcum-powder-like white or grayish fungal coating on leaves, young stems, and buds. It flourishes in dry soil combined with humid, stagnant air and shaded foliage.",
            "پاؤڈری ملڈیو میں پتوں، کلیوں اور شاخوں پر سفید پاؤڈر یا راکھ جیسی تہہ جم جاتی ہے۔ یہ خشک مٹی، زیادہ نمی اور بغیر ہوا کے بند ماحول میں تیزی سے پھیلتی ہے۔",
            Arrays.asList(
                "High relative humidity coupled with poor air movement",
                "Overcrowded plant arrangements preventing cross ventilation",
                "Shaded leaves that receive minimal morning sunshine",
                "Fluctuating day/night temperatures creating leaf condensation"
            ),
            Arrays.asList(
                "ہوا کے گزر کے بغیر کمرے میں زیادہ نمی ہونا",
                "پودوں کا ایک دوسرے کے ساتھ بہت زیادہ گھنا جڑا ہونا",
                "پتوں تک صبح کی تازہ دھوپ نہ پہنچنا",
                "دن اور رات کے درجہ حرارت میں زیادہ فرق ہونا"
            ),
            Arrays.asList(
                "Circular powdery white patches on leaf surface and undersides",
                "Leaf curling, distortion, and browning underneath the fungal spots",
                "Premature bud dropping on flowering plants like roses"
            ),
            Arrays.asList(
                "پتوں کے اوپر اور نیچے سفید پاؤڈر جیسے گول دھبے بننا",
                "پتوں کا مڑنا، سکڑنا اور رنگت کا ماند پڑ جانا",
                "پھولوں کی کلیوں کا کھلنے سے پہلے گر جانا"
            ),
            Arrays.asList(
                "Wipe infected leaves with a damp cloth to physically reduce fungal spore count.",
                "Isolate the plant from other houseplants immediately to stop contagion.",
                "Mix milk spray remedy: 1 part milk to 9 parts water; spray in bright indirect light (milk proteins combat mildew under light).",
                "Alternatively, spray neem oil emulsion every 7 days until resolved."
            ),
            Arrays.asList(
                "گیلے کپڑے سے پتوں پر لگا سفید پاؤڈر آہستہ سے صاف کریں۔",
                "بیمار پودے کو فورا دوسرے پودوں سے الگ کر کے رکھیں۔",
                "دودھ اور پانی کا گھریلو اسپرے: ایک حصہ دودھ اور نو حصے پانی ملا کر پتوں پر اسپرے کریں۔",
                "یا ہر 7 دن بعد نیم کے تیل کے ہلکے محلول کا اسپرے کریں۔"
            ),
            Arrays.asList(
                "Potassium Bicarbonate spray (MilStop or food-grade baking equivalent).",
                "Sulfur-based botanical dust or liquid sulfur (do not apply within 30 days of oil sprays)."
            ),
            Arrays.asList(
                "پوٹاشیم بائی کاربونیٹ یا میٹھے سوڈے کا محلول۔",
                "سلفر پر مشتمل فنگس کش دوا (تیل کے اسپرے کے ساتھ مت ملائیں)۔"
            ),
            Arrays.asList(
                "Never apply sulfur sprays in temperatures exceeding 30°C (85°F).",
                "Do not mix sulfur and oil treatments within two weeks of each other."
            ),
            Arrays.asList(
                "30 ڈگری سے زیادہ گرمی میں سلفر کا اسپرے نہ کریں۔",
                "سلفر اور نیم کے تیل کا اسپرے ایک ساتھ ہرگز نہ کریں۔"
            ),
            Arrays.asList(
                "Provide good spacing and prune congested interior foliage for airflow.",
                "Expose plants to early morning direct sunlight."
            ),
            Arrays.asList(
                "پودوں کے درمیان مناسب فاصلہ رکھیں تاکہ ہوا چلتی رہے۔",
                "صبح کی نرم دھوپ پودے کو لگنے دیں۔"
            ),
            "Characteristic chalky white surface coating identified. Classic fungal powdery mildew symptom.",
            "پتوں پر سفید سفوف جیسے نشانات کی نشاندہی ہوئی ہے، یہ پاؤڈری ملڈیو فنگس ہے۔"
        ));

        DIAGNOSES.put("pest_damage", new DiagnosisResult(
            "Common Pest Infestation (Spider Mites / Aphids)",
            "کیڑوں کا حملہ (مکڑی کے کیڑے اور ایفڈز)",
            "Plant pests such as spider mites, aphids, or thrips feed by piercing plant cells and sucking vital sap. This causes stippled yellow dots, fine webbing, sticky honeydew residue, and deformed leaves.",
            "مکڑی کے باریک کیڑے (اسپائیڈر مائٹس) یا تیلہ (ایفڈز) پتوں کا رس چوستے ہیں۔ اس سے پتوں پر باریک پیلے نقطے، جالے، چپچپا پن اور پتوں کا سکڑاؤ پیدا ہوتا ہے۔",
            Arrays.asList(
                "Dry, dusty indoor air creating favorable breeding grounds for mites",
                "Contaminated newly purchased plants introduced without quarantine",
                "Lack of natural outdoor predators in indoor settings",
                "Over-fertilizing with nitrogen causing succulent tender growth favored by aphids"
            ),
            Arrays.asList(
                "کمرے کی خشک اور گرد آلود ہوا جس میں کیڑے تیزی سے بڑھتے ہیں",
                "نئے خریدے گئے پودوں کو بغیر جانچ کے دوسرے پودوں کے پاس رکھنا",
                "گھر کے اندر کیڑوں کو کھانے والے قدرتی کیڑوں کا نہ ہونا",
                "بہت زیادہ نائٹروجن والی کھاد دینا جس سے کیڑوں کے لیے خوراک بڑھتی ہے"
            ),
            Arrays.asList(
                "Fine yellow stippling (tiny dots) across the upper leaf surface",
                "Delicate silky webbing stretched between leaf stems and petioles",
                "Clusters of tiny green, black, or brown insects on new shoots",
                "Sticky shiny clear honeydew droplets on foliage"
            ),
            Arrays.asList(
                "پتوں پر باریک پیلے اور سفید نقطے نظر آنا",
                "شاخوں اور پتوں کے جوڑوں پر باریک ریشمی جالے",
                "نئی کلیوں اور شاخوں پر باریک کیڑوں کا جھرمٹ",
                "پتوں پر شہد جیسا چپچپا مادہ موجود ہونا"
            ),
            Arrays.asList(
                "Rinse foliage thoroughly in the sink or shower with lukewarm water spray to dislodge pests.",
                "Prepare insecticidal soap: 1 tbsp pure unscented Castile soap per 1 liter water; wipe both leaf sides.",
                "Isolate plant immediately to prevent bugs migrating to neighboring pots.",
                "Increase room humidity; spider mites despise moist, humid environments."
            ),
            Arrays.asList(
                "پودے کو شاور کے نیچے رکھ کر ہلکے گرم پانی سے دھوئیں تاکہ کیڑے جھڑ جائیں۔",
                "صابن کا اسپرے: ایک لیٹر پانی میں ایک چمچ خالص بے خوشبو صابن ملا کر پتوں کے آگے پیچھے اسپرے کریں۔",
                "پودے کو فوری طور پر دیگر پودوں سے الگ کر دیں۔",
                "کمرے میں نمی بڑھائیں کیونکہ خشک ہوا میں یہ کیڑے زیادہ پھیلتے ہیں۔"
            ),
            Arrays.asList(
                "Cold-pressed Neem Oil Spray (5 ml neem + 2 ml mild soap in 1 liter water).",
                "Commercial Horticultural Insecticidal Soap spray (safe for indoor use)."
            ),
            Arrays.asList(
                "خالص نیم کے تیل کا اسپرے (5 ملی لیٹر نیم کا تیل + 2 ملی لیٹر صابن فی لیٹر پانی)۔",
                "پودوں کے لیے مخصوص کیڑے مار صابن کا اسپرے کریں۔"
            ),
            Arrays.asList(
                "Avoid harsh synthetic pyrethroid bug sprays indoors that harm beneficial indoor air quality.",
                "Do not spray soap solutions under hot sun to prevent leaf scorch."
            ),
            Arrays.asList(
                "گھر کے اندر تیز کیمیائی زہریلے کیڑے مار اسپرے استعمال نہ کریں۔",
                "دھوپ میں صابن یا تیل کا اسپرے نہ کریں تاکہ پتے نہ جھلسیں۔"
            ),
            Arrays.asList(
                "Regularly wipe leaves with a damp microfiber cloth to remove dust.",
                "Quarantine newly bought greenhouse plants for 14 days before joining your collection."
            ),
            Arrays.asList(
                "پتوں کو گیلے کپڑے سے باقاعدگی سے صاف کرتے رہیں تاکہ مٹی نہ جمے۔",
                "نئے پودے کو کم از کم دو ہفتے الگ رکھ کر دیکھیں تاکہ کیڑے نہ ہوں۔"
            ),
            "Foliar stippling and surface texture variations detected consistent with sap-sucking arthropod activity.",
            "پتوں کی سطح پر نقطوں اور خرابی سے رس چوسنے والے کیڑوں کے حملے کا اندیشہ ہے۔"
        ));

        DIAGNOSES.put("underwatering", new DiagnosisResult(
            "Underwatering & Leaf Scorch",
            "کم پانی اور خشک خستہ پتوں کے کنارے",
            "Severe underwatering starves plant cells of required moisture. The plant prioritizes core survival, sacrificing outer leaf tips and margins, causing them to turn crisp, brown, and paper-dry.",
            "پودے کو کافی عرصے پانی نہ ملنے سے خلیے سوکھ جاتے ہیں۔ پودا زندہ رہنے کے لیے بیرونی پتوں کی قربانی دیتا ہے، جس سے پتوں کے کنارے بھورے، خشک اور پاپڑ جیسے ہو جاتے ہیں۔",
            Arrays.asList(
                "Infrequent watering schedule or forgetting plants during warm spells",
                "Hydrophobic potting soil that repels water straight down container sides",
                "Hot dry indoor heating or direct sun exposure exceeding plant tolerance",
                "Root-bound container where roots have crowded out all soil volume"
            ),
            Arrays.asList(
                "طویل عرصے تک پانی نہ دینا یا گرمیوں میں پانی دینا بھول جانا",
                "مٹی کا اتنا سوکھ جانا کہ پانی جذب ہونے کے بجائے کناروں سے بہہ نکلے",
                "کمرے میں ہیٹر کی خشک گرمی یا پودے کی برداشت سے زیادہ تیز دھوپ",
                "گملے میں جڑوں کا بہت زیادہ بھر جانا جس سے مٹی ختم ہو چکی ہو"
            ),
            Arrays.asList(
                "Crispy, brittle, brown leaf tips and dry papery edges",
                "Dull foliage color and dry drooping leaves",
                "Extremely lightweight container; bone-dry soil cracked away from edge"
            ),
            Arrays.asList(
                "پتوں کے کناروں کا خشک، خستہ، بھورا اور ٹوٹنے والا ہونا",
                "پتوں کی چمک ختم ہونا اور لٹک جانا",
                "گملے کا وزن انتہائی ہلکا ہونا اور مٹی کا سوکھ کر سکڑ جانا"
            ),
            Arrays.asList(
                "Bottom-water immediately: Place pot in a saucer/sink filled with 5-7 cm water for 45 minutes until topsoil is moist.",
                "Trim off purely dry crispy edges with clean scissors, leaving a tiny brown margin so live tissue isn't cut.",
                "Mulch the soil surface with moss or pebble layer to retain moisture in hot months.",
                "Move plant away from direct heating drafts or scorching midday window glass."
            ),
            Arrays.asList(
                "فوری نیچے سے پانی پلائیں: گملے کو پانی کے برتن میں 45 منٹ رکھیں تاکہ نیچے سے مٹی پانی پی لے۔",
                "خشک پاپڑ بنے کناروں کو صاف قینچی سے تراش دیں، مگر سبز حصے کو نہ کاٹیں۔",
                "مٹی کی سطح پر ہلکی گھاس یا باریک کنکریاں رکھیں تاکہ نمی برقرار رہے۔",
                "پودے کو ہیٹر کے سامنے سے ہٹا کر کسی پرسکون روشن جگہ پر رکھیں۔"
            ),
            Arrays.asList(
                "Soil wetting agent or yucca extract to break soil hydrophobicity.",
                "Mild vitamin B1 / kelp root reviver once moisture is restored."
            ),
            Arrays.asList(
                "مٹی کی خشکی توڑنے کے لیے ہلکا گیلا کرنے والا قدرتی محلول۔",
                "نمی بحال ہونے کے بعد وٹامن بی-1 یا سی ویڈ کا ہلکا پانی۔"
            ),
            Arrays.asList(
                "Do not pour gallons of ice-cold water all at once; let root ball absorb gradually.",
                "Never fertilize bone-dry soil; salts will severely burn roots."
            ),
            Arrays.asList(
                "ایک دم برف جیسا ٹھنڈا پانی نہ ڈالیں، نارمل پانی استعمال کریں۔",
                "خشک مٹی میں کبھی کیمیائی کھاد نہ ڈالیں ورنہ جڑیں جھلس جائیں گی۔"
            ),
            Arrays.asList(
                "Check soil moisture weekly; use self-watering pots for thirsty tropicals.",
                "Group plants together to create a microclimate with natural humidity."
            ),
            Arrays.asList(
                "ہر ہفتے مٹی چیک کریں اور پودوں کو باقاعدگی سے مناسب پانی دیں۔",
                "پودوں کو ایک ساتھ رکھیں تاکہ قدرتی نمی کا ماحول قائم رہے۔"
            ),
            "Crispy desiccation pattern identified on leaf margins. High certainty of moisture deficit.",
            "پتوں کے کناروں کی خشکی سے پانی کی شدید کمی ظاہر ہو رہی ہے۔"
        ));

        DIAGNOSES.put("nutrient_deficiency", new DiagnosisResult(
            "Nutrient Deficiency (Nitrogen / Magnesium Chlorosis)",
            "غذائی اجزاء کی کمی (نائٹروجن اور میگنیشیم کی کمی)",
            "Nutrient deficiency manifests as uneven pale foliage, interveinal chlorosis (yellow leaves with green veins), and stunted new growth when soil runs out of essential macro and micronutrients.",
            "جب گملے کی مٹی میں غذائی اجزاء ختم ہو جائیں تو پتے بے رنگ، زرد اور رگیں سبز رہ جاتی ہیں، اور پودے کا قد بڑھنا رک جاتا ہے۔",
            Arrays.asList(
                "Depleted potting soil that hasn't been refreshed or fertilized in over 6 months",
                "Improper soil pH locking out root nutrient absorption (pH too acidic or alkaline)",
                "Excessive leaching from frequent heavy waterings washing out minerals",
                "Root binding choking root tips that absorb nutrients"
            ),
            Arrays.asList(
                "پرانی مٹی جس میں 6 ماہ سے کوئی کھاد یا نیا مکسچر نہ ڈالا گیا ہو",
                "مٹی کی پی ایچ (pH) خراب ہونا جس سے جڑیں خوراک نہیں لے پاتیں",
                "بہت زیادہ پانی بہانے سے مٹی کے معدنیات کا ضائع ہو جانا",
                "جڑوں کا آپس میں الجھ جانا جس سے وہ خوراک جذب نہیں کر سکتیں"
            ),
            Arrays.asList(
                "Overall pale yellowish-green tint on mature leaves (Nitrogen deficiency)",
                "Yellowing between leaf veins while veins stay bright green (Magnesium/Iron deficiency)",
                "Small, undersized, slow-growing new leaves"
            ),
            Arrays.asList(
                "پرانے پتوں کا ہلکا پیلا زردی مائل رنگ ہو جانا (نائٹروجن کی کمی)",
                "پتوں کی رگیں سبز اور درمیانی حصہ پیلا ہو جانا (آئرن/میگنیشیم کی کمی)",
                "نئے پتوں کا سائز بہت چھوٹا رہ جانا اور آہستہ بڑھنا"
            ),
            Arrays.asList(
                "Feed with a balanced organic liquid houseplant fertilizer (NPK 10-10-10) diluted to half strength.",
                "Add 1/2 teaspoon of Epsom salt (magnesium sulfate) in 1 liter water for interveinal chlorosis.",
                "Top-dress container with 2 cm of fresh organic worm castings or compost.",
                "Flush soil with plain filtered water once to dissolve salt buildup before feeding."
            ),
            Arrays.asList(
                "متوازن مائع کھاد (این پی کے) کو آدھی مقدار میں پانی میں گھول کر پودے کو دیں۔",
                "اگر رگیں سبز اور پتے پیلے ہوں تو ایک لیٹر پانی میں آدھا چمچ ایپسم سالٹ ملا کر دیں۔",
                "گملے کے اوپر 2 سینٹی میٹر تازہ کیچوا کھاد (ورمی کمپوسٹ) ڈالیں۔",
                "کھاد دینے سے پہلے ایک بار سادہ پانی سے مٹی دھو لیں تاکہ پرانے نمکیات صاف ہوں۔"
            ),
            Arrays.asList(
                "Balanced Water-Soluble Organic Fertilizer (N-P-K with micronutrients: Fe, Mg, Zn).",
                "Chelated Iron foliar spray for rapid greening."
            ),
            Arrays.asList(
                "مائیکرو نیوٹرینٹس والی متوازن نامیاتی کھاد (فولاد، میگنیشیم، زنک)۔",
                "فوری بحالی کے لیے آئرن چیلیٹ کا ہلکا اسپرے کریں۔"
            ),
            Arrays.asList(
                "Do not exceed recommended fertilizer doses; chemical burns will scorch leaf tips.",
                "Never apply fertilizer to bone-dry soil; always moisten soil first."
            ),
            Arrays.asList(
                "کھاد کی مقدار مقررہ حد سے زیادہ ہرگز نہ بڑھائیں ورنہ پتے جل جائیں گے۔",
                "خشک مٹی میں کبھی کھاد نہ ڈالیں، پہلے ہلکا پانی ضرور دیں۔"
            ),
            Arrays.asList(
                "Repot into fresh potting mix every 12-18 months.",
                "Establish a gentle bi-weekly feeding schedule during spring and summer growing season."
            ),
            Arrays.asList(
                "ہر سال یا ڈیڑھ سال بعد گملے کی مٹی تبدیل کریں۔",
                "بہار اور گرمیوں میں ہر دو ہفتے بعد ہلکی کھاد دینے کا معمول بنائیں۔"
            ),
            "Chlorophyll density reduction and color variance detected. Consistent with chronic soil nutrient depletion.",
            "پتوں کے رنگ کی کمی سے مٹی میں غذائی اجزاء کے فقدان کا واضح پتہ چلتا ہے۔"
        ));

        DIAGNOSES.put("healthy", new DiagnosisResult(
            "Healthy Foliage (No Disease Detected)",
            "صحت مند پودا (کوئی بیماری نہیں پائی گئی)",
            "The foliage demonstrates robust chlorophyll pigmentation, vigorous cell turgor, and healthy tissue integrity with no apparent signs of pathology, pest infestation, or physiological stress.",
            "پودے کے پتے صحت مند، گہرے سبز اور تروتازہ ہیں۔ اس پر کسی قسم کی بیماری، فنگس، کیڑوں کے حملے یا غذائی کمی کے کوئی اثرات موجود نہیں ہیں۔",
            Arrays.asList(
                "Optimal balance of light exposure and watering frequency",
                "Adequate nutrient uptake and healthy root aeration",
                "Favorable ambient humidity and temperature"
            ),
            Arrays.asList(
                "روشنی اور پانی کی مناسب اور متوازن فراہمی",
                "جڑوں میں ہوا کا اچھا گزر اور متوازن غذائیت",
                "موزوں درجہ حرارت اور ہوا میں نمی کا درست تناسب"
            ),
            Arrays.asList(
                "Vibrant, uniform green coloration across leaves",
                "Crisp turgid leaf stems and intact leaf margins",
                "Active growth of new healthy leaves and shoots"
            ),
            Arrays.asList(
                "پتوں کا خوبصورت اور یکساں سبز رنگ",
                "شاخوں اور پتوں میں مناسب تروتازگی اور مضبوطی",
                "نئی کونپلوں اور پتوں کی باقاعدہ نشوونما"
            ),
            Arrays.asList(
                "Maintain the current watering rhythm; check soil moisture before adding water.",
                "Keep the plant in its current location with suitable bright indirect sunlight.",
                "Gently dust leaves with a soft damp cloth monthly to facilitate optimal photosynthesis.",
                "Feed with a mild balanced organic fertilizer during the active growing season (spring/summer)."
            ),
            Arrays.asList(
                "موجودہ معمول کے مطابق پانی دیں؛ پہلے مٹی کی نمی ضرور چیک کریں۔",
                "پودے کو اسی جگہ رکھیں جہاں مناسب اور بالواسطہ روشنی مل رہی ہو۔",
                "مہینے میں ایک بار پتوں کو گیلے کپڑے سے صاف کریں تاکہ ضیائی تالیف (فوٹوسنتھیسز) بہتر ہو۔",
                "بہار اور گرمیوں میں ہلکی نامیاتی کھاد کا استعمال جاری رکھیں۔"
            ),
            Arrays.asList(
                "No chemical treatment needed. Optional: Periodic preventive spray with organic cold-pressed neem oil (5ml per liter) to deter common pests."
            ),
            Arrays.asList(
                "کسی کیمیائی دوا کی ضرورت نہیں۔ احتیاطی تدابیر کے طور پر کبھی کبھار نیم کے تیل کا ہلکا سپرے کیا جا سکتا ہے۔"
            ),
            Arrays.asList(
                "Avoid sudden dramatic changes in lighting or ambient temperature.",
                "Do not over-fertilize or let the container sit in stagnant drainage water."
            ),
            Arrays.asList(
                "پودے کی جگہ، روشنی یا درجہ حرارت میں اچانک بڑی تبدیلی سے بچیں۔",
                "ضرورت سے زیادہ کھاد ڈالنے یا نیچے پلیٹ میں پانی کھڑا رہنے سے گریز کریں۔"
            ),
            Arrays.asList(
                "Maintain consistent care following the species-specific care guidelines.",
                "Ensure containers always have clean, unobstructed drainage holes.",
                "Inspect undersides of leaves weekly for early signs of pests."
            ),
            Arrays.asList(
                "پودے کی قسم کے مطابق روشنی اور پانی کی رہنمائی پر عمل کریں۔",
                "گملے کے نکاس کے سوراخ کو ہمیشہ کھلا اور صاف رکھیں۔",
                "ہفتہ وار بنیاد پر پتوں کے نیچے کیڑوں کی جانچ کرتے رہیں۔"
            ),
            "Visual color analysis shows strong chlorophyll vigor and balanced botanical pigments. Plant is in prime health.",
            "تصویر کے رنگ اور کلوروفل کے تناسب سے پودا مکمل طور پر تندرست اور توانا نظر آتا ہے۔"
        ));
    }

    private static void initTroubleshootItems() {
        TROUBLESHOOT_ITEMS.add(new TroubleShootItem(
            "tb_yellow",
            "Why Are My Plant Leaves Turning Yellow?",
            "میرے پودے کے پتے پیلے کیوں ہو رہے ہیں؟",
            "Foliage Color",
            "Yellow leaves are the single most common plant distress call, usually signaling overwatering, poor drainage, or low nitrogen.",
            "پتوں کا پیلا ہونا پودے کی سب سے عام پریشانی ہے، جو عموماً زیادہ پانی، نکاس کی بندش یا نائٹروجن کی کمی سے ہوتی ہے۔",
            Arrays.asList("Saturated roots from frequent watering", "Lack of drainage hole", "Low nitrogen fertilizer"),
            Arrays.asList("ضرورت سے زیادہ پانی دینا", "گملے کے نیچے سوراخ کا نہ ہونا", "مٹی میں نائٹروجن کھاد کی کمی"),
            Arrays.asList("Allow top 5 cm of soil to dry out", "Empty drainage tray promptly", "Feed with balanced gentle fertilizer"),
            Arrays.asList("اوپر کی 2 انچ مٹی سوکھنے دیں", "نیچے لگی پلیٹ سے فالتو پانی فوری نکالیں", "ہلکی متوازن کھاد دیں"),
            Arrays.asList("Test soil with your finger before each watering", "Use airy potting mix with perlite"),
            Arrays.asList("پانی دینے سے پہلے ہمیشہ انگلی سے نمی چیک کریں", "پرلائٹ والی ہوا دار مٹی استعمال کریں")
        ));

        TROUBLESHOOT_ITEMS.add(new TroubleShootItem(
            "tb_droop",
            "Why Is My Plant Drooping and Limp?",
            "میرا پودا مرجھا کر نیچے کیوں لٹک رہا ہے؟",
            "Plant Posture",
            "Drooping foliage indicates turgor loss, caused either by extreme dryness (thirst) or soggy rotting roots.",
            "پودے کا لٹک جانا خلیوں میں پانی کے دباؤ کی کمی کی علامت ہے، جو پیاس یا جڑوں کے سڑنے سے پیدا ہوتی ہے۔",
            Arrays.asList("Dehydration and bone-dry soil", "Root rot from suffocating wet soil", "Sudden thermal shock"),
            Arrays.asList("شدید پیاس اور خشک مٹی", "زیادہ پانی سے جڑیں گل جانا", "اچانک سردی یا گرمی کا لگنا"),
            Arrays.asList("If pot is light: bottom water thoroughly", "If pot is heavy/wet: stop watering, aerate soil"),
            Arrays.asList("اگر گملہ ہلکا ہو تو نیچے سے پانی پلائیں", "اگر گملہ گیلا ہو تو پانی روک دیں اور مٹی کو ہوا لگنے دیں"),
            Arrays.asList("Maintain species-specific watering intervals", "Protect plants from cold drafts"),
            Arrays.asList("پودے کی نوعیت کے مطابق پانی دینے کا شیڈول رکھیں", "پودوں کو ٹھنڈی ہوا کے جھونکوں سے بچائیں")
        ));

        TROUBLESHOOT_ITEMS.add(new TroubleShootItem(
            "tb_tips",
            "Why Are Leaf Tips Turning Brown and Crispy?",
            "پتوں کی نوکیں بھوری اور خشک کیوں ہو رہی ہیں؟",
            "Leaf Margins",
            "Brown crispy tips usually indicate low humidity, tap water mineral sensitivity, or underwatering.",
            "پتوں کی خشک بھوری نوکیں خشک ہوا، نل کے پانی کے نمکیات یا کم پانی کی وجہ سے بنتی ہیں۔",
            Arrays.asList("Dry indoor air / low humidity", "Tap water chlorine and fluoride sensitivity", "Soil drying too long"),
            Arrays.asList("کمرے میں خشک ہوا اور کم نمی", "نل کے پانی میں کلورین یا نمکیات کی زیادتی", "بہت دیر تک مٹی کا خشک رہنا"),
            Arrays.asList("Trim brown tips with shears", "Use distilled, rain, or filtered water", "Group plants together to raise humidity"),
            Arrays.asList("خشک نوکوں کو قینچی سے نرمی سے کاٹیں", "بارش یا فلٹر شدہ پانی استعمال کریں", "پودوں کو ایک ساتھ رکھیں تاکہ نمی بڑھے"),
            Arrays.asList("Maintain 50%+ humidity for tropicals", "Avoid direct heat radiator vents"),
            Arrays.asList("ٹراپیکل پودوں کے لیے نمی 50 فیصد رکھیں", "ہیٹر اور ریڈی ایٹر کے سامنے نہ رکھیں")
        ));

        TROUBLESHOOT_ITEMS.add(new TroubleShootItem(
            "tb_bugs",
            "How Do I Identify and Treat Houseplant Pests?",
            "گھریلو پودوں کے کیڑوں کی شناخت اور علاج کیسے کریں؟",
            "Pests & Insects",
            "Tiny spider mites, aphids, and fungus gnats weaken plants by feeding on plant sap and roots.",
            "مکڑی کے کیڑے، تیلہ (ایفڈز) اور مچھر نما کیڑے پودے کا رس اور جڑیں کھا کر اسے کمزور کرتے ہیں۔",
            Arrays.asList("Dry stagnant indoor conditions", "Uninspected newly purchased plants", "Overwatering attracting fungus gnats"),
            Arrays.asList("خشک اور گرد آلود کمرے کا ماحول", "بغیر جانچ کے لائے گئے نئے پودے", "زیادہ گیلی مٹی جس میں کیڑے انڈے دیتے ہیں"),
            Arrays.asList("Wash leaves under gentle lukewarm shower", "Spray organic neem oil / insecticidal soap solution weekly", "Isolate affected plant"),
            Arrays.asList("پودے کو شاور کے نیچے ہلکے پانی سے دھوئیں", "ہر ہفتے نیم کے تیل یا صابن کے محلول کا اسپرے کریں", "بیمار پودے کو فورا الگ کریں"),
            Arrays.asList("Wipe foliage with microfiber cloth monthly", "Quarantine new plants for 2 weeks"),
            Arrays.asList("مہینے میں ایک بار پتوں کو گیلے کپڑے سے پونچھیں", "نئے پودوں کو دو ہفتے کے لیے الگ رکھیں")
        ));

        TROUBLESHOOT_ITEMS.add(new TroubleShootItem(
            "tb_sunburn",
            "Can Houseplants Get Sunburn?",
            "کیا گھریلو پودوں کو بھی سن برن (دھوپ کی جلن) ہو سکتی ہے؟",
            "Sunlight Issues",
            "Yes! Direct harsh sun through south or west-facing windows can bleach and scorch indoor plant leaves.",
            "جی ہاں! کھڑکی سے آنے والی تیز سیدھی دھوپ پودوں کے پتوں کو جلا اور سفید یا بھورا کر سکتی ہے۔",
            Arrays.asList("Moving shade-loving plants into direct sun", "Water droplets acting as magnifying lenses under hot sun"),
            Arrays.asList("چھاؤں والے پودے کو اچانک تیز دھوپ میں رکھنا", "تیز دھوپ میں پتوں پر پانی کے قطرے جو لینس کا کام کرتے ہیں"),
            Arrays.asList("Move plant behind a sheer curtain", "Prune scorched leaves that cannot photosynthesize"),
            Arrays.asList("پودے کو پردے کے پیچھے ہلکی چھنی ہوئی روشنی میں رکھیں", "جل کر خراب ہو جانے والے پتوں کو کاٹ دیں"),
            Arrays.asList("Acclimate plants to higher light gradually over 2 weeks", "Never water foliage during hot noon sun"),
            Arrays.asList("روشنی بڑھانے کے لیے پودے کو آہستہ آہستہ دو ہفتوں میں عادی بنائیں", "دوپہر کی تیز دھوپ میں پتوں پر پانی نہ ڈالیں")
        ));
    }

    public static List<PlantProfile> getAllPlantProfiles() {
        return new ArrayList<>(PLANT_PROFILES.values());
    }

    public static PlantProfile getPlantProfile(String speciesId) {
        if (speciesId == null) return null;
        return PLANT_PROFILES.get(speciesId.toLowerCase());
    }

    public static PlantProfile findProfileByName(String name) {
        if (name == null) return null;
        String query = name.toLowerCase().trim();
        for (PlantProfile p : PLANT_PROFILES.values()) {
            if (p.getCommonName().toLowerCase().contains(query) ||
                p.getScientificName().toLowerCase().contains(query) ||
                p.getSpeciesId().equalsIgnoreCase(query)) {
                return p;
            }
        }
        return null;
    }

    public static DiagnosisResult getDiagnosis(String key) {
        return DIAGNOSES.get(key);
    }

    public static Map<String, DiagnosisResult> getAllDiagnoses() {
        return Collections.unmodifiableMap(DIAGNOSES);
    }

    public static List<TroubleShootItem> getAllTroubleshootItems() {
        return Collections.unmodifiableList(TROUBLESHOOT_ITEMS);
    }
}
