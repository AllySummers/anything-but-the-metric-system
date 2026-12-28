package com.example.data

object ScaleCatalog {
  const val STANDARD_BANANA_ID = "banana"

  val items: List<ScaleObject> =
    listOf(
      // --- PRODUCE ---
      ScaleObject(
        id = "banana",
        name = "Banana",
        pluralName = "Bananas",
        category = ObjectCategory.PRODUCE,
        emoji = "🍌",
        avgLengthCm = 17.8,
        avgWeightGrams = 118.0,
        dimensionLabel = "tip-to-stem curve",
        fieldNote =
          "The undisputed international unit of internet photography. Medium Cavendish average: 7.0 in, 4.2 oz.",
      ),
      ScaleObject(
        id = "blueberry",
        name = "Blueberry",
        pluralName = "Blueberries",
        category = ObjectCategory.PRODUCE,
        emoji = "🫐",
        avgLengthCm = 1.4,
        avgWeightGrams = 1.8,
        dimensionLabel = "diameter",
        fieldNote =
          "For when a banana feels recklessly large. You need 65.5 blueberries to equal one banana by weight.",
      ),
      ScaleObject(
        id = "strawberry",
        name = "Strawberry",
        pluralName = "Strawberries",
        category = ObjectCategory.PRODUCE,
        emoji = "🍓",
        avgLengthCm = 4.2,
        avgWeightGrams = 18.0,
        dimensionLabel = "stem-to-tip height",
        fieldNote =
          "Technically an accessory fruit, officially a tiny crimson measuring cone.",
      ),
      ScaleObject(
        id = "avocado",
        name = "Avocado",
        pluralName = "Avocados",
        category = ObjectCategory.PRODUCE,
        emoji = "🥑",
        avgLengthCm = 10.2,
        avgWeightGrams = 170.0,
        dimensionLabel = "length",
        fieldNote =
          "Standard Hass avocado. Roughly 30% of its weight is the pit you immediately throw away.",
      ),
      ScaleObject(
        id = "egg",
        name = "Large Egg",
        pluralName = "Large Eggs",
        category = ObjectCategory.PRODUCE,
        emoji = "🥚",
        avgLengthCm = 5.7,
        avgWeightGrams = 57.0,
        dimensionLabel = "height",
        fieldNote =
          "USDA Grade A Large. Surprisingly close to a standardized laboratory weight (2.0 oz each).",
      ),
      ScaleObject(
        id = "lemon",
        name = "Lemon",
        pluralName = "Lemons",
        category = ObjectCategory.PRODUCE,
        emoji = "🍋",
        avgLengthCm = 7.6,
        avgWeightGrams = 85.0,
        dimensionLabel = "tip-to-tip length",
        fieldNote =
          "When life gives you lemons, line them up to check if your couch fits through the door.",
      ),
      ScaleObject(
        id = "potato",
        name = "Russet Potato",
        pluralName = "Russet Potatoes",
        category = ObjectCategory.PRODUCE,
        emoji = "🥔",
        avgLengthCm = 12.7,
        avgWeightGrams = 213.0,
        dimensionLabel = "length",
        fieldNote =
          "Idaho's most versatile structural unit. Dense enough to feel confident in any comparison.",
      ),
      ScaleObject(
        id = "carrot",
        name = "Carrot",
        pluralName = "Carrots",
        category = ObjectCategory.PRODUCE,
        emoji = "🥕",
        avgLengthCm = 17.0,
        avgWeightGrams = 61.0,
        dimensionLabel = "length",
        fieldNote =
          "Nearly as long as a banana at almost half the weight. High length-per-gram efficiency.",
      ),
      ScaleObject(
        id = "tomato",
        name = "Tomato",
        pluralName = "Tomatoes",
        category = ObjectCategory.PRODUCE,
        emoji = "🍅",
        avgLengthCm = 7.2,
        avgWeightGrams = 123.0,
        dimensionLabel = "diameter",
        fieldNote =
          "Average globe tomato. Weight is roughly 94% water, which explains the suspicious heft.",
      ),
      ScaleObject(
        id = "cucumber",
        name = "Cucumber",
        pluralName = "Cucumbers",
        category = ObjectCategory.PRODUCE,
        emoji = "🥒",
        avgLengthCm = 21.0,
        avgWeightGrams = 301.0,
        dimensionLabel = "length",
        fieldNote =
          "Longer and heavier than a banana. The heavyweight contender of the salad drawer.",
      ),
      ScaleObject(
        id = "watermelon",
        name = "Watermelon",
        pluralName = "Watermelons",
        category = ObjectCategory.PRODUCE,
        emoji = "🍉",
        avgLengthCm = 35.6,
        avgWeightGrams = 9072.0,
        dimensionLabel = "length",
        fieldNote =
          "A textbook 20 lb picnic boulder. Always carries the threat of rolling out of the trunk.",
      ),
      ScaleObject(
        id = "pumpkin",
        name = "Pumpkin",
        pluralName = "Pumpkins",
        category = ObjectCategory.PRODUCE,
        emoji = "🎃",
        avgLengthCm = 28.0,
        avgWeightGrams = 5443.0,
        dimensionLabel = "width",
        fieldNote =
          "Classic front-porch carving size (~12 lb). Certified October unit of volume.",
      ),
      // --- ANIMALS ---
      ScaleObject(
        id = "hamster",
        name = "Hamster",
        pluralName = "Hamsters",
        category = ObjectCategory.ANIMALS,
        emoji = "🐹",
        avgLengthCm = 13.0,
        avgWeightGrams = 120.0,
        dimensionLabel = "nose-to-tail",
        fieldNote =
          "A Syrian hamster weighs almost exactly the same as one medium banana. Do not confuse them.",
      ),
      ScaleObject(
        id = "duck",
        name = "Mallard Duck",
        pluralName = "Mallard Ducks",
        category = ObjectCategory.ANIMALS,
        emoji = "🦆",
        avgLengthCm = 58.0,
        avgWeightGrams = 1130.0,
        dimensionLabel = "beak-to-tail",
        fieldNote =
          "Average adult mallard (~2.5 lb). Aerodynamic, waterproof, deeply unimpressed by centimeters.",
      ),
      ScaleObject(
        id = "penguin",
        name = "Emperor Penguin",
        pluralName = "Emperor Penguins",
        category = ObjectCategory.ANIMALS,
        emoji = "🐧",
        avgLengthCm = 115.0,
        avgWeightGrams = 30000.0,
        dimensionLabel = "standing height",
        fieldNote =
          "Basically a heavily insulated 66 lb bowling pin wearing a tuxedo.",
      ),
      ScaleObject(
        id = "house_cat",
        name = "House Cat",
        pluralName = "House Cats",
        category = ObjectCategory.ANIMALS,
        emoji = "🐈",
        avgLengthCm = 46.0,
        avgWeightGrams = 4300.0,
        dimensionLabel = "body length (no tail)",
        fieldNote =
          "Length changes dramatically depending on whether the cat is currently a loaf or a liquid.",
      ),
      ScaleObject(
        id = "raccoon",
        name = "Raccoon",
        pluralName = "Raccoons",
        category = ObjectCategory.ANIMALS,
        emoji = "🦝",
        avgLengthCm = 71.0,
        avgWeightGrams = 6800.0,
        dimensionLabel = "nose-to-tail",
        fieldNote =
          "About 15 lb of pure porch-pirate mischief. Suburbia's native metric alternative.",
      ),
      ScaleObject(
        id = "corgi",
        name = "Corgi",
        pluralName = "Corgis",
        category = ObjectCategory.ANIMALS,
        emoji = "🐶",
        avgLengthCm = 63.5,
        avgWeightGrams = 12200.0,
        dimensionLabel = "nose-to-rump",
        fieldNote =
          "Pembroke Welsh Corgi (~27 lb). Roughly 25 inches of toasted loaf on tiny suspension.",
      ),
      ScaleObject(
        id = "golden_retriever",
        name = "Golden Retriever",
        pluralName = "Golden Retrievers",
        category = ObjectCategory.ANIMALS,
        emoji = "🐕",
        avgLengthCm = 96.5,
        avgWeightGrams = 30800.0,
        dimensionLabel = "nose-to-base-of-tail",
        fieldNote =
          "Average 68 lb good boy. Frequently used to measure the severity of backyard puddles.",
      ),
      ScaleObject(
        id = "bald_eagle",
        name = "Bald Eagle",
        pluralName = "Bald Eagles",
        category = ObjectCategory.ANIMALS,
        emoji = "🦅",
        avgLengthCm = 86.0,
        avgWeightGrams = 4500.0,
        dimensionLabel = "head-to-tail length",
        fieldNote =
          "Only ~10 lb despite massive freedom aura. Wingspan hits ~6.8 ft when fully deployed.",
      ),
      ScaleObject(
        id = "capybara",
        name = "Capybara",
        pluralName = "Capybaras",
        category = ObjectCategory.ANIMALS,
        emoji = "🦫",
        avgLengthCm = 122.0,
        avgWeightGrams = 49900.0,
        dimensionLabel = "nose-to-rump",
        fieldNote =
          "World's largest rodent (~110 lb). Radiates the calm energy of a soggy ottoman.",
      ),
      ScaleObject(
        id = "elephant",
        name = "African Elephant",
        pluralName = "African Elephants",
        category = ObjectCategory.ANIMALS,
        emoji = "🐘",
        avgLengthCm = 600.0,
        avgWeightGrams = 5443000.0,
        dimensionLabel = "body length",
        fieldNote =
          "Roughly 6 tons (12,000 lb) and nearly 20 ft long. Local headlines love this unit.",
      ),
      // --- EVERYDAY OBJECTS ---
      ScaleObject(
        id = "golf_ball",
        name = "Golf Ball",
        pluralName = "Golf Balls",
        category = ObjectCategory.EVERYDAY,
        emoji = "⛳",
        avgLengthCm = 4.27,
        avgWeightGrams = 45.9,
        dimensionLabel = "diameter",
        fieldNote =
          "Regulated strictly at 1.68 in and 1.62 oz. Hailstones are legally obligated to be compared to this.",
      ),
      ScaleObject(
        id = "credit_card",
        name = "Credit Card",
        pluralName = "Credit Cards",
        category = ObjectCategory.EVERYDAY,
        emoji = "💳",
        avgLengthCm = 8.56,
        avgWeightGrams = 5.0,
        dimensionLabel = "width",
        fieldNote =
          "Featherweight plastic (0.18 oz) with an astonishing ability to feel very heavy on statement day.",
      ),
      ScaleObject(
        id = "dollar_bill",
        name = "US Dollar Bill",
        pluralName = "Dollar Bills",
        category = ObjectCategory.EVERYDAY,
        emoji = "💵",
        avgLengthCm = 15.6,
        avgWeightGrams = 1.0,
        dimensionLabel = "length",
        fieldNote =
          "Exactly 1.0 gram and 6.14 in long. A surprisingly decent pocket ruler in a pinch.",
      ),
      ScaleObject(
        id = "soda_can",
        name = "Soda Can",
        pluralName = "Soda Cans",
        category = ObjectCategory.EVERYDAY,
        emoji = "🥤",
        avgLengthCm = 12.27,
        avgWeightGrams = 384.0,
        dimensionLabel = "height (full 12 fl oz)",
        fieldNote =
          "Full 12 oz aluminum cylinder (including liquid). The true calibration unit of every pantry.",
      ),
      ScaleObject(
        id = "burger",
        name = "Fast-Food Burger",
        pluralName = "Burgers",
        category = ObjectCategory.EVERYDAY,
        emoji = "🍔",
        avgLengthCm = 10.2,
        avgWeightGrams = 215.0,
        dimensionLabel = "bun diameter",
        fieldNote =
          "Classic double-patty fast-food burger (~7.6 oz). Compact, aerodynamic, deeply American.",
      ),
      ScaleObject(
        id = "brick",
        name = "Red Brick",
        pluralName = "Red Bricks",
        category = ObjectCategory.EVERYDAY,
        emoji = "🧱",
        avgLengthCm = 20.3,
        avgWeightGrams = 2041.0,
        dimensionLabel = "length",
        fieldNote =
          "Standard modular clay brick (8.0 in, 4.5 lb). Zero charm, maximum structural certainty.",
      ),
      ScaleObject(
        id = "basketball",
        name = "Basketball",
        pluralName = "Basketballs",
        category = ObjectCategory.EVERYDAY,
        emoji = "🏀",
        avgLengthCm = 24.1,
        avgWeightGrams = 624.0,
        dimensionLabel = "diameter",
        fieldNote =
          "Regulation size 7 (9.5 in, 22 oz). Bouncy reference unit for hoops and oversized pumpkins.",
      ),
      ScaleObject(
        id = "bowling_ball",
        name = "Bowling Ball",
        pluralName = "Bowling Balls",
        category = ObjectCategory.EVERYDAY,
        emoji = "🎳",
        avgLengthCm = 21.8,
        avgWeightGrams = 6350.0,
        dimensionLabel = "diameter (14 lb)",
        fieldNote =
          "Smaller than a basketball yet 10× heavier. An absolute menace in Weight-to-Length mode.",
      ),
      ScaleObject(
        id = "laptop",
        name = "14\" Laptop",
        pluralName = "Laptops",
        category = ObjectCategory.EVERYDAY,
        emoji = "💻",
        avgLengthCm = 31.3,
        avgWeightGrams = 1550.0,
        dimensionLabel = "width",
        fieldNote =
          "Typical 14-inch aluminum notebook (~3.4 lb). Roughly 1.8 bananas wide.",
      ),
      // --- ICONS & GIANTS ---
      ScaleObject(
        id = "refrigerator",
        name = "Home Fridge",
        pluralName = "Fridges",
        category = ObjectCategory.GIANTS,
        emoji = "🧊",
        avgLengthCm = 178.0,
        avgWeightGrams = 104300.0,
        dimensionLabel = "height",
        fieldNote =
          "Standard top-freezer kitchen fridge (~5 ft 10 in, 230 lb). Prime sinkhole comparison unit.",
      ),
      ScaleObject(
        id = "washing_machine",
        name = "Washing Machine",
        pluralName = "Washing Machines",
        category = ObjectCategory.GIANTS,
        emoji = "🧺",
        avgLengthCm = 68.6,
        avgWeightGrams = 79400.0,
        dimensionLabel = "width",
        fieldNote =
          "Immortalized by the legendary 'boulder the size of a large boulder / small washing machine' report.",
      ),
      ScaleObject(
        id = "grand_piano",
        name = "Grand Piano",
        pluralName = "Grand Pianos",
        category = ObjectCategory.GIANTS,
        emoji = "🎹",
        avgLengthCm = 274.0,
        avgWeightGrams = 480000.0,
        dimensionLabel = "concert length",
        fieldNote =
          "9 feet long and over 1,050 lb. Ideal for explaining apartment square footage with drama.",
      ),
      ScaleObject(
        id = "school_bus",
        name = "School Bus",
        pluralName = "School Buses",
        category = ObjectCategory.GIANTS,
        emoji = "🚌",
        avgLengthCm = 1067.0,
        avgWeightGrams = 11340000.0,
        dimensionLabel = "bumper-to-bumper",
        fieldNote =
          "Standard Type C yellow bus (~35 ft, 25,000 lb). The backbone of American asteroid reporting.",
      ),
      ScaleObject(
        id = "nyc_taxi",
        name = "Yellow Cab",
        pluralName = "Yellow Cabs",
        category = ObjectCategory.GIANTS,
        emoji = "🚕",
        avgLengthCm = 475.0,
        avgWeightGrams = 1680000.0,
        dimensionLabel = "bumper-to-bumper",
        fieldNote =
          "Roughly 15.6 ft and 3,700 lb of honking steel. Always double-parked in the bike lane.",
      ),
    )

  val defaultObject: ScaleObject
    get() = items.first { it.id == STANDARD_BANANA_ID }

  fun findById(id: String): ScaleObject =
    items.firstOrNull { it.id == id } ?: defaultObject

  fun filter(category: ObjectCategory?, query: String, favorites: Set<String>, favoritesOnly: Boolean): List<ScaleObject> {
    val trimmed = query.trim().lowercase()
    return items.filter { obj ->
      val matchesCat = category == null || obj.category == category
      val matchesFav = !favoritesOnly || obj.id in favorites
      val matchesQuery =
        trimmed.isEmpty() ||
          obj.name.lowercase().contains(trimmed) ||
          obj.pluralName.lowercase().contains(trimmed) ||
          obj.category.label.lowercase().contains(trimmed) ||
          obj.fieldNote.lowercase().contains(trimmed)
      matchesCat && matchesFav && matchesQuery
    }
  }
}
