"""
Disease knowledge used by the real AI models.

1. PLANTVILLAGE_CLASSES maps every output index of the PlantVillage-trained MobileNetV2
   (weights/plant_disease_mobilenetv2, 38 classes, trained on the Kaggle "New Plant Diseases Dataset")
   to: (catalog crop key, diagnosis family key in DIAGNOSES_REGISTRY, disease name EN, disease name UR)
2. EXTRA_DIAGNOSES adds disease families that the original registry did not cover.
3. LEAF_CONDITION_PROMPTS / FLOWER_CONDITION_PROMPTS are the CLIP zero-shot health prompts used for
   plants the PlantVillage model was never trained on (results are labelled as visual estimates).
"""

PLANTVILLAGE_CLASSES = {
    0: ("apple", "fungal_rot", "Apple Scab", "سیب کا اسکیب (فنگس)"),
    1: ("apple", "fungal_rot", "Apple Black Rot", "سیب کی کالی سڑن"),
    2: ("apple", "rust", "Cedar Apple Rust", "سیب کا زنگ (سیڈر ایپل رسٹ)"),
    3: ("apple", "healthy", None, None),
    4: ("blueberry", "healthy", None, None),
    5: ("cherry", "powdery_mildew", "Cherry Powdery Mildew", "چیری پر سفید پھپھوندی"),
    6: ("cherry", "healthy", None, None),
    7: ("corn", "leaf_spot", "Corn Gray Leaf Spot (Cercospora)", "مکئی کے پتوں کے سرمئی دھبے"),
    8: ("corn", "rust", "Corn Common Rust", "مکئی کا عام زنگ"),
    9: ("corn", "blight", "Corn Northern Leaf Blight", "مکئی کا شمالی پتہ جھلساؤ"),
    10: ("corn", "healthy", None, None),
    11: ("grape", "fungal_rot", "Grape Black Rot", "انگور کی کالی سڑن"),
    12: ("grape", "fungal_rot", "Grape Esca (Black Measles)", "انگور کا ایسکا (کالا خسرہ)"),
    13: ("grape", "leaf_spot", "Grape Leaf Blight (Isariopsis Leaf Spot)", "انگور کے پتوں کے دھبے"),
    14: ("grape", "healthy", None, None),
    15: ("citrus", "bacterial_spot", "Citrus Greening (Huanglongbing)", "ترشاوہ پھلوں کی سبز بیماری (گریننگ)"),
    16: ("peach", "bacterial_spot", "Peach Bacterial Spot", "آڑو کے بیکٹیریائی دھبے"),
    17: ("peach", "healthy", None, None),
    18: ("pepper", "bacterial_spot", "Bell Pepper Bacterial Spot", "شملہ مرچ کے بیکٹیریائی دھبے"),
    19: ("pepper", "healthy", None, None),
    20: ("potato", "blight", "Potato Early Blight", "آلو کا اگیتا جھلساؤ"),
    21: ("potato", "blight", "Potato Late Blight", "آلو کا پچھیتا جھلساؤ"),
    22: ("potato", "healthy", None, None),
    23: ("raspberry", "healthy", None, None),
    24: ("soybean", "healthy", None, None),
    25: ("pumpkin", "powdery_mildew", "Squash Powdery Mildew", "کدو پر سفید پھپھوندی"),
    26: ("strawberry", "leaf_spot", "Strawberry Leaf Scorch", "اسٹرابیری کے پتوں کا جھلسنا"),
    27: ("strawberry", "healthy", None, None),
    28: ("tomato", "bacterial_spot", "Tomato Bacterial Spot", "ٹماٹر کے بیکٹیریائی دھبے"),
    29: ("tomato", "blight", "Tomato Early Blight", "ٹماٹر کا اگیتا جھلساؤ"),
    30: ("tomato", "blight", "Tomato Late Blight", "ٹماٹر کا پچھیتا جھلساؤ"),
    31: ("tomato", "leaf_spot", "Tomato Leaf Mold", "ٹماٹر کے پتوں کی پھپھوندی (لیف مولڈ)"),
    32: ("tomato", "leaf_spot", "Tomato Septoria Leaf Spot", "ٹماٹر کے سیپٹوریا دھبے"),
    33: ("tomato", "physical_pest_damage", "Tomato Spider Mites (Two-spotted)", "ٹماٹر پر مکڑی جوئیں (اسپائیڈر مائٹ)"),
    34: ("tomato", "leaf_spot", "Tomato Target Spot", "ٹماٹر کے نشانہ نما دھبے"),
    35: ("tomato", "viral_infection", "Tomato Yellow Leaf Curl Virus", "ٹماٹر کا پیلا پتہ مروڑ وائرس"),
    36: ("tomato", "viral_infection", "Tomato Mosaic Virus", "ٹماٹر کا موزیک وائرس"),
    37: ("tomato", "healthy", None, None),
}

# Crops the PlantVillage model was trained on (its predictions are only trusted for these).
PLANTVILLAGE_CROPS = {v[0] for v in PLANTVILLAGE_CLASSES.values()}

# (prompt, diagnosis family key, specific EN name, specific UR name)
LEAF_CONDITION_PROMPTS = [
    ("a photo of healthy fresh green plant leaves", "healthy", None, None),
    ("a photo of a lush healthy plant with green leaves", "healthy", None, None),
    ("a healthy variegated plant with natural yellow, cream or white leaf stripes and edges", "healthy", None, None),
    ("a healthy houseplant in a pot", "healthy", None, None),
    ("a leaf with brown or black spots and lesions", "leaf_spot", None, None),
    ("a leaf covered with white powdery mildew", "powdery_mildew", None, None),
    ("a leaf with orange rust pustules", "rust", None, None),
    ("a plant with yellowing chlorotic leaves", "chlorosis_yellowing", None, None),
    ("a wilted drooping plant with dry brown crispy leaves", "browning_wilting", None, None),
    ("a wilting houseplant with drooping limp leaves", "browning_wilting", "Wilting / Drooping Leaves", "پتوں کا مرجھانا / لٹکنا"),
    ("a dying potted plant with yellow and brown leaves", "browning_wilting", None, None),
    ("a leaf with holes chewed by insects or covered in aphids", "physical_pest_damage", None, None),
    ("a leaf with large dead brown blighted areas", "blight", None, None),
    ("a leaf with a mottled yellow mosaic pattern and curling", "viral_infection", None, None),
]

FLOWER_CONDITION_PROMPTS = [
    ("a photo of a fresh healthy blooming flower", "healthy", None, None),
    ("a photo of beautiful fresh flowers in bloom", "healthy", None, None),
    ("a close-up of a flower with fresh, vibrant, intact petals", "healthy", None, None),
    ("a healthy flower with natural spots, speckles or stripes on its petals", "healthy", None, None),
    ("a healthy flower with naturally ruffled, frilly or multicolored petals", "healthy", None, None),
    ("a wilted drooping dying flower", "flower_wilting", None, None),
    ("a flower with brown dried discolored petals", "flower_damage", "Flower Discoloration / Petal Browning", "پھول کی رنگت خراب ہونا / پنکھڑیوں کا بھورا ہونا"),
    ("a flower with torn damaged petals eaten by insects", "flower_damage", "Petal Damage (Physical / Insect)", "پنکھڑیوں کو نقصان (کیڑے یا چوٹ)"),
    ("a flower bud covered in aphids or pests", "physical_pest_damage", None, None),
    ("a flower with grey mould fungus botrytis", "fungal_rot", "Botrytis Blight (Grey Mould) on Flower", "پھول پر سرمئی پھپھوندی (بوٹرائٹس)"),
    ("a flower plant with white powdery mildew on leaves", "powdery_mildew", None, None),
    ("a flower plant with black spots on leaves", "leaf_spot", "Black Spot on Leaves", "پتوں پر کالے دھبے"),
]


def _entry(status, nameEn, nameUr, symEn, symUr, causeEn, causeUr, trEn, trUr, homeEn, homeUr, prevEn, prevUr):
    return {
        "status": status, "diseaseNameEn": nameEn, "diseaseNameUr": nameUr,
        "symptomsEn": symEn, "symptomsUr": symUr, "causesEn": causeEn, "causesUr": causeUr,
        "treatmentEn": trEn, "treatmentUr": trUr, "homeRemediesEn": homeEn, "homeRemediesUr": homeUr,
        "preventionEn": prevEn, "preventionUr": prevUr,
    }


EXTRA_DIAGNOSES = {
    "blight": _entry(
        "diseased", "Leaf Blight (Fungal / Oomycete)", "پتوں کا جھلساؤ (بلائٹ)",
        ["Large brown to black dead patches, often with concentric rings or water-soaked edges",
         "Lesions spread quickly and leaves dry up and fall", "Lower and older leaves are usually affected first"],
        ["پتوں پر بڑے بھورے یا کالے مردہ حصے، بعض اوقات دائروں کی شکل میں",
         "دھبے تیزی سے پھیلتے ہیں اور پتے سوکھ کر گر جاتے ہیں", "عموماً نچلے اور پرانے پتے پہلے متاثر ہوتے ہیں"],
        ["Fungi such as Alternaria or water moulds such as Phytophthora", "Warm humid weather, wet leaves and rain splash",
         "Infected plant debris left in the soil"],
        ["آلٹرنیریا جیسی فنگس یا فائٹوفتھورا جیسے جراثیم", "گرم مرطوب موسم، گیلے پتے اور بارش کے چھینٹے",
         "مٹی میں پڑی پچھلی متاثرہ فصل کی باقیات"],
        ["Remove and destroy infected leaves immediately (do not compost)",
         "Spray a copper-based fungicide or chlorothalonil as per label every 7-10 days",
         "For late blight, act fast: badly infected plants should be pulled out to protect others"],
        ["متاثرہ پتے فوراً توڑ کر تلف کریں (کھاد میں نہ ڈالیں)",
         "لیبل کے مطابق ہر 7 سے 10 دن بعد کاپر والی فنگس کش دوا کا سپرے کریں",
         "پچھیتے جھلساؤ میں جلدی کریں: شدید متاثرہ پودے اکھاڑ دیں تاکہ باقی بچ جائیں"],
        ["Baking soda spray (1 tsp per litre water + few drops of soap) weekly as a mild preventive",
         "Mulch under plants to stop soil splashing onto leaves"],
        ["ہفتہ وار میٹھا سوڈا سپرے (ایک لیٹر پانی میں ایک چمچ + چند قطرے صابن) بطور حفاظتی تدبیر",
         "پودوں کے نیچے ملچ بچھائیں تاکہ مٹی کے چھینٹے پتوں پر نہ پڑیں"],
        ["Water at the base in the morning, never overhead", "Rotate crops; don't plant tomato/potato in the same spot every year",
         "Keep spacing for airflow and remove lower leaves touching soil"],
        ["صبح کے وقت جڑ میں پانی دیں، اوپر سے نہیں", "فصل بدل بدل کر لگائیں؛ ہر سال ایک ہی جگہ ٹماٹر/آلو نہ لگائیں",
         "ہوا کے لیے فاصلہ رکھیں اور مٹی کو چھوتے نچلے پتے ہٹا دیں"]),
    "viral_infection": _entry(
        "diseased", "Viral Infection (Mosaic / Leaf Curl)", "وائرس کی بیماری (موزیک / پتہ مروڑ)",
        ["Mottled light and dark green or yellow mosaic pattern", "Leaves curl upward, crinkle or stay small", "Stunted growth and poor fruiting"],
        ["پتوں پر ہلکے اور گہرے سبز یا پیلے دھبوں کا موزیک نما نقشہ", "پتے اوپر کی طرف مڑ جاتے ہیں یا سکڑ جاتے ہیں", "پودے کی نشوونما رک جاتی ہے اور پھل کم لگتا ہے"],
        ["Plant viruses spread by whiteflies, aphids or contaminated hands/tools", "Infected seedlings or seeds"],
        ["سفید مکھی، تیلے (ایفڈ) یا آلودہ ہاتھوں/اوزاروں سے پھیلنے والے وائرس", "متاثرہ پنیری یا بیج"],
        ["There is no cure for viral plant diseases - remove and bag infected plants",
         "Control whiteflies/aphids with yellow sticky traps and neem oil spray", "Disinfect tools and wash hands after handling plants"],
        ["وائرس کا کوئی علاج نہیں - متاثرہ پودے نکال کر تھیلے میں بند کر کے تلف کریں",
         "سفید مکھی اور تیلے کے لیے پیلے چپکنے والے کارڈ اور نیم کا تیل استعمال کریں", "اوزاروں کو جراثیم سے پاک کریں اور ہاتھ دھوئیں"],
        ["Neem oil spray (5 ml + few drops soap per litre) weekly to repel insect carriers"],
        ["کیڑوں کو بھگانے کے لیے ہفتہ وار نیم کے تیل کا سپرے (ایک لیٹر پانی میں 5 ملی لیٹر + چند قطرے صابن)"],
        ["Use virus-resistant varieties and healthy seedlings", "Cover young plants with insect net", "Remove weeds that host insects"],
        ["وائرس سے محفوظ اقسام اور صحت مند پنیری استعمال کریں", "چھوٹے پودوں کو جالی سے ڈھانپیں", "کیڑوں کو پناہ دینے والی جڑی بوٹیاں صاف کریں"]),
    "fungal_rot": _entry(
        "diseased", "Fungal Rot / Scab", "فنگس سے سڑن / اسکیب",
        ["Dark, sunken or scabby spots on leaves, fruit or petals", "Rotting tissue that may show grey or black fungal growth", "Affected parts shrivel and dry"],
        ["پتوں، پھل یا پنکھڑیوں پر گہرے، دھنسے یا کھردرے دھبے", "سڑتے حصے جن پر سرمئی یا کالی پھپھوندی نظر آ سکتی ہے", "متاثرہ حصے سکڑ کر سوکھ جاتے ہیں"],
        ["Fungal spores spread by rain, wind and infected debris", "Long periods of leaf wetness and poor airflow"],
        ["بارش، ہوا اور متاثرہ باقیات سے پھیلنے والے فنگس کے بیج", "پتوں کا دیر تک گیلا رہنا اور ہوا کی کمی"],
        ["Cut off and destroy infected leaves, fruit and flowers", "Spray a suitable fungicide (copper, sulphur or captan) as per label",
         "Clear all fallen leaves and mummified fruit"],
        ["متاثرہ پتے، پھل اور پھول کاٹ کر تلف کریں", "لیبل کے مطابق مناسب فنگس کش دوا (کاپر، سلفر یا کیپٹان) کا سپرے کریں",
         "گرے ہوئے تمام پتے اور سوکھے پھل صاف کریں"],
        ["Baking soda or diluted milk spray on new growth as a mild preventive"],
        ["نئی بڑھوتری پر میٹھا سوڈا یا پتلے دودھ کا سپرے بطور ہلکی حفاظتی تدبیر"],
        ["Prune for open, airy canopy", "Avoid wetting leaves and flowers when watering", "Sanitize pruning tools between plants"],
        ["شاخ تراشی سے پودے کو ہوادار رکھیں", "پانی دیتے وقت پتے اور پھول گیلے نہ کریں", "ہر پودے کے بعد کٹائی کے اوزار صاف کریں"]),
    "flower_damage": _entry(
        "physical_damage", "Flower / Petal Damage or Discoloration", "پھول / پنکھڑیوں کا نقصان یا رنگت خراب ہونا",
        ["Brown, papery or discolored petal edges", "Torn, chewed or spotted petals", "Flower fading earlier than normal"],
        ["پنکھڑیوں کے کنارے بھورے، کاغذ جیسے یا بے رنگ", "پھٹی، کتری ہوئی یا داغدار پنکھڑیاں", "پھول کا معمول سے پہلے مرجھانا"],
        ["Strong sun or heat scorch, heavy rain or wind", "Insects such as thrips, beetles or caterpillars", "Natural ageing of the bloom or early grey mould"],
        ["تیز دھوپ یا گرمی سے جھلسنا، تیز بارش یا ہوا", "تھرپس، بھونرے یا سنڈیاں جیسے کیڑے", "پھول کا قدرتی طور پر پرانا ہونا یا ابتدائی پھپھوندی"],
        ["Remove damaged flowers (deadhead) so the plant puts energy into new buds",
         "Check under petals and leaves for insects; spray neem oil if pests are present",
         "Provide afternoon shade during extreme heat"],
        ["خراب پھول توڑ دیں تاکہ پودا نئی کلیوں پر توانائی لگائے",
         "پنکھڑیوں اور پتوں کے نیچے کیڑے چیک کریں؛ کیڑے ہوں تو نیم کا تیل چھڑکیں",
         "شدید گرمی میں دوپہر کے وقت سایہ فراہم کریں"],
        ["Mild soap-water spray (1 tsp liquid soap per litre) for soft-bodied insects", "Garlic-chilli spray to repel chewing insects"],
        ["نرم کیڑوں کے لیے ہلکا صابن والا پانی (ایک لیٹر میں ایک چمچ مائع صابن)", "کترنے والے کیڑوں کو بھگانے کے لیے لہسن اور مرچ کا سپرے"],
        ["Water the soil, not the flowers", "Inspect plants weekly for insects", "Feed with potassium-rich fertilizer for stronger blooms"],
        ["پانی مٹی میں دیں، پھولوں پر نہیں", "ہر ہفتے کیڑوں کے لیے پودے کا معائنہ کریں", "مضبوط پھولوں کے لیے پوٹاش والی کھاد دیں"]),
    "flower_wilting": _entry(
        "physical_damage", "Wilting / Drooping Flower", "پھول کا مرجھانا / لٹک جانا",
        ["Flower head and stem drooping", "Soft, limp petals that are losing color", "Leaves may also hang down"],
        ["پھول اور تنا نیچے کو جھک جانا", "نرم اور ڈھیلی پنکھڑیاں جن کا رنگ اڑ رہا ہو", "پتے بھی لٹک سکتے ہیں"],
        ["Underwatering or heat stress", "Overwatering / waterlogged roots", "End of the natural life of the bloom (normal for cut flowers)"],
        ["پانی کی کمی یا گرمی کا دباؤ", "زیادہ پانی / جڑوں میں پانی کھڑا ہونا", "پھول کی قدرتی عمر کا اختتام (کٹے ہوئے پھولوں میں عام بات)"],
        ["Check soil moisture with a finger: water deeply if dry, let it dry out if soggy",
         "Move potted plants out of harsh afternoon sun", "For cut flowers, trim stems at an angle and change vase water daily"],
        ["انگلی سے مٹی کی نمی چیک کریں: خشک ہو تو اچھی طرح پانی دیں، گیلی ہو تو سوکھنے دیں",
         "گملے کو دوپہر کی تیز دھوپ سے ہٹا دیں", "کٹے ہوئے پھولوں کی ڈنڈی ترچھی کاٹیں اور گلدان کا پانی روز بدلیں"],
        ["Add a pinch of sugar and a few drops of lemon juice to vase water for cut flowers"],
        ["کٹے ہوئے پھولوں کے پانی میں ایک چٹکی چینی اور چند قطرے لیموں کا رس ڈالیں"],
        ["Water early in the morning", "Mulch to keep roots cool and moist", "Use pots with drainage holes"],
        ["صبح سویرے پانی دیں", "جڑوں کو ٹھنڈا اور نم رکھنے کے لیے ملچ بچھائیں", "پانی کے نکاس والے گملے استعمال کریں"]),
}
