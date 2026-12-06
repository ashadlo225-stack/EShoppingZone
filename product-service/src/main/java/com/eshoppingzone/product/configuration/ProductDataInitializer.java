package com.eshoppingzone.product.configuration;

import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductDataInitializer.class);

    private final ProductRepository productRepository;
    private final com.eshoppingzone.product.repository.CategoryRepository categoryRepository;

    @org.springframework.beans.factory.annotation.Value("${app.seed-demo-data:true}")
    private boolean seedDemoProducts;

    @Override
    public void run(String... args) {
        // Seed standard marketplace categories if not present
        if (categoryRepository.count() == 0) {
            List<String> defaultCats = Arrays.asList(
                    "Electronics", "Books", "Apparel", "Personal Care", "Home & Kitchen", "Accessories"
            );
            for (String catName : defaultCats) {
                categoryRepository.save(com.eshoppingzone.product.entity.Category.builder()
                        .categoryName(catName)
                        .description("Official catalog department for " + catName)
                        .active(true)
                        .build());
            }
            log.info("Seeded default categories: {}", defaultCats);
        }

        if (!seedDemoProducts) {
            log.info("Demo products are not seeded (app.seed-demo-data=false)");
            return;
        }

        if (productRepository.count() > 0) {
            log.info("Catalog already contains {} products. Preserving existing inventory.", productRepository.count());
            return;
        }

        log.info("Seeding verified product catalog with accurate photos and names...");

        List<Product> products = Arrays.asList(
                // 1. Electronics & Gadgets
                Product.builder()
                        .productName("Apple iPhone 15 (128 GB) - Midnight Blue")
                        .productType("Smartphone")
                        .category("Electronics")
                        .manufacturer("Apple")
                        .rating(4.9)
                        .price(new BigDecimal("71999.00"))
                        .image("https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=600")
                        .description("Dynamic Island, 48MP main camera with 2X Telephoto, A16 Bionic chip, and durable color-infused glass and aluminum design.")
                        .specification("Brand: Apple | Model: iPhone 15 | Storage: 128 GB | Display: 6.1-inch Super Retina XDR | Chip: A16 Bionic")
                        .build(),

                Product.builder()
                        .productName("Apple Watch Series 9 GPS (Midnight Aluminum)")
                        .productType("Smartwatch")
                        .category("Electronics")
                        .manufacturer("Apple")
                        .rating(4.8)
                        .price(new BigDecimal("41900.00"))
                        .image("https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=600")
                        .description("Advanced health sensors, Double Tap gesture, brighter Always-On Retina display, and carbon neutral case combinations.")
                        .specification("Brand: Apple | Case Size: 45mm | Display: Always-On OLED | Sensors: ECG, Blood Oxygen, Temperature | GPS: Yes")
                        .build(),

                Product.builder()
                        .productName("OnePlus 12R 5G (Cool Blue, 256GB)")
                        .productType("Smartphone")
                        .category("Electronics")
                        .manufacturer("OnePlus India")
                        .rating(4.7)
                        .price(new BigDecimal("39999.00"))
                        .image("https://images.unsplash.com/photo-1580910051074-3eb694886505?w=600")
                        .description("Flagship Snapdragon 8 Gen 2 processor, 1.5K 120Hz ProXDR display, 5500mAh massive battery, and 100W SUPERVOOC charging.")
                        .specification("RAM: 16GB | Storage: 256GB | Camera: 50MP Sony IMX890 | Battery: 5500mAh | Charge: 100W")
                        .build(),

                Product.builder()
                        .productName("boAt Airdopes 141 ANC TWS Earbuds")
                        .productType("Audio")
                        .category("Electronics")
                        .manufacturer("boAt Lifestyle")
                        .rating(4.8)
                        .price(new BigDecimal("1499.00"))
                        .image("https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600")
                        .description("India's favorite TWS earbuds featuring 42-hour playtime, Active Noise Cancellation (ANC), and Beast Mode for low-latency gaming.")
                        .specification("Brand: boAt | Playtime: 42 Hours | Driver: 10mm | Bluetooth: 5.3 | Water Resistance: IPX5")
                        .build(),

                Product.builder()
                        .productName("Noise ColorFit Pulse Grand Smartwatch")
                        .productType("Wearable")
                        .category("Electronics")
                        .manufacturer("Noise")
                        .rating(4.6)
                        .price(new BigDecimal("1799.00"))
                        .image("https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=600")
                        .description("India's top selling smartwatch with 1.69-inch HD display, 60 sports modes, 24x7 heart rate & SpO2 blood oxygen tracking.")
                        .specification("Brand: Noise | Display: 1.69-inch LCD | Battery: 7 Days | Sensors: Heart Rate, SpO2, Sleep Tracker")
                        .build(),

                // 2. Groceries & Kitchen Essentials
                Product.builder()
                        .productName("Tata Tea Gold Leaf Tea (1 kg)")
                        .productType("Beverage")
                        .category("Home & Kitchen")
                        .manufacturer("Tata Consumer Products")
                        .rating(4.9)
                        .price(new BigDecimal("520.00"))
                        .image("https://images.unsplash.com/photo-1576092768241-dec231879fc3?w=600")
                        .description("Exquisite blend of Assam CTC tea with 15% gently rolled long leaves for an irresistible aroma and rich taste.")
                        .specification("Weight: 1 kg | Brand: Tata Tea | Roast: Medium CTC & Long Leaf | Origin: Assam, India")
                        .build(),

                Product.builder()
                        .productName("India Gate Basmati Rice Super (5 kg)")
                        .productType("Grocery")
                        .category("Home & Kitchen")
                        .manufacturer("India Gate")
                        .rating(4.8)
                        .price(new BigDecimal("685.00"))
                        .image("https://images.unsplash.com/photo-1586201375761-83865001e31c?w=600")
                        .description("Aged basmati rice renowned for its slender grains, distinct aroma, and delectable texture, perfect for Biryani and Pulao.")
                        .specification("Weight: 5 kg | Grain Length: Extra Long | Ageing: 2 Years | Diet Type: Vegetarian")
                        .build(),

                Product.builder()
                        .productName("Aashirvaad Shudh Chakki Atta (10 kg)")
                        .productType("Grocery")
                        .category("Home & Kitchen")
                        .manufacturer("ITC Limited")
                        .rating(4.9)
                        .price(new BigDecimal("445.00"))
                        .image("https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?w=600")
                        .description("100% pure whole wheat grain flour made with modern 4-step process to ensure softness and nutrient retention.")
                        .specification("Weight: 10 kg | Brand: Aashirvaad | Ingredient: 100% Whole Wheat | Fiber Rich: Yes")
                        .build(),

                Product.builder()
                        .productName("Prestige Iris 750W Mixer Grinder (4 Jars)")
                        .productType("Kitchen Appliance")
                        .category("Home & Kitchen")
                        .manufacturer("Prestige India")
                        .rating(4.7)
                        .price(new BigDecimal("3199.00"))
                        .image("https://images.unsplash.com/photo-1570222094114-d054a817e56b?w=600")
                        .description("Heavy-duty 750-watt motor mixer grinder equipped with 3 stainless steel multipurpose jars and transparent juicer jar.")
                        .specification("Power: 750 Watts | Jars: 4 (Wet, Dry, Chutney, Juicer) | Blade: Stainless Steel | Warranty: 2 Years")
                        .build(),

                Product.builder()
                        .productName("Hawkins Contura Hard Anodized 3L Pressure Cooker")
                        .productType("Cookware")
                        .category("Home & Kitchen")
                        .manufacturer("Hawkins India")
                        .rating(4.8)
                        .price(new BigDecimal("1850.00"))
                        .image("https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=600")
                        .description("Hard anodized body with rounded sides for easier stirring, better visibility, and faster energy-efficient cooking.")
                        .specification("Capacity: 3 Liters | Material: Hard Anodized Aluminum | Base: Induction Compatible | Warranty: 5 Years")
                        .build(),

                // 3. Apparel & Indian Ethnic Fashion
                Product.builder()
                        .productName("FabIndia Men's Pure Cotton Handloom Kurta")
                        .productType("Ethnic Wear")
                        .category("Apparel")
                        .manufacturer("Fabindia")
                        .rating(4.7)
                        .price(new BigDecimal("1499.00"))
                        .stockQuantity(3)
                        .image("https://images.unsplash.com/photo-1617137984095-74e4e5e3613f?w=600")
                        .description("Handcrafted from breathable pure Indian cotton with mandarin collar, long sleeves, and comfort side slits.")
                        .specification("Fabric: 100% Pure Cotton | Fit: Regular | Occasion: Festive & Daily Casual | Craft: Handloom")
                        .build(),

                Product.builder()
                        .productName("Biba Women's Embroidered Anarkali Kurta Set")
                        .productType("Ethnic Wear")
                        .category("Apparel")
                        .manufacturer("Biba India")
                        .rating(4.8)
                        .price(new BigDecimal("2999.00"))
                        .image("https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600")
                        .description("Graceful printed and embroidered Anarkali suit set complete with matching palazzo pants and sheer dupatta.")
                        .specification("Brand: Biba | Set Includes: Kurta, Palazzo, Dupatta | Fabric: Cotton Blend | Care: Hand Wash")
                        .build(),

                Product.builder()
                        .productName("Peter England Men's Slim Fit Formal Cotton Shirt")
                        .productType("Formalwear")
                        .category("Apparel")
                        .manufacturer("Peter England")
                        .rating(4.6)
                        .price(new BigDecimal("999.00"))
                        .image("https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600")
                        .description("Premium combed cotton formal shirt crafted with stiff spread collar and anti-wrinkle all-day finish.")
                        .specification("Fit: Slim Fit | Material: 100% Combed Cotton | Pattern: Solid Sky Blue | Sleeve: Full Sleeve")
                        .build(),

                Product.builder()
                        .productName("Raymond Men's Premium Wool Rich Suit Fabric")
                        .productType("Suiting")
                        .category("Apparel")
                        .manufacturer("Raymond")
                        .rating(4.9)
                        .price(new BigDecimal("3499.00"))
                        .image("https://images.unsplash.com/photo-1594938298603-c8148c4dae35?w=600")
                        .description("Unstitched luxury suiting fabric from Raymond 'The Complete Man' collection, tailored for bespoke perfection.")
                        .specification("Brand: Raymond | Length: 3.0 Meters | Blend: Fine Poly-Wool | Color: Midnight Charcoal")
                        .build(),

                // 4. Personal Care & Ayurvedic Wellness
                Product.builder()
                        .productName("Himalaya Purifying Neem Face Wash (300ml)")
                        .productType("Skincare")
                        .category("Personal Care")
                        .manufacturer("Himalaya Wellness")
                        .rating(4.8)
                        .price(new BigDecimal("320.00"))
                        .image("https://images.unsplash.com/photo-1556228720-195a672e8a03?w=600")
                        .description("Soap-free herbal formulation that clears impurities and helps clear pimples with active Neem and Turmeric.")
                        .specification("Volume: 300 ml | Key Ingredients: Neem, Turmeric | Skin Type: All Skin Types, Acne Prone")
                        .build(),

                Product.builder()
                        .productName("Dabur Chyawanprash 2X Immunity Booster (1 kg)")
                        .productType("Ayurveda")
                        .category("Personal Care")
                        .manufacturer("Dabur India")
                        .rating(4.9)
                        .price(new BigDecimal("395.00"))
                        .image("https://images.unsplash.com/photo-1615485290382-441e4d049cb5?w=600")
                        .description("Time-tested Ayurvedic formulation with more than 40 herbs including Amla to build stamina and 2X daily immunity.")
                        .specification("Weight: 1 kg | Brand: Dabur | Key Herb: Amla, Ashwagandha, Pippali | Vegetarian: 100%")
                        .build(),

                Product.builder()
                        .productName("Biotique Bio Kelp Protein Shampoo (650ml)")
                        .productType("Hair Care")
                        .category("Personal Care")
                        .manufacturer("Biotique")
                        .rating(4.6)
                        .price(new BigDecimal("410.00"))
                        .image("https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=600")
                        .description("Intensive hair growth treatment shampoo enriched with pure Kelp, natural proteins, and Peppermint oil.")
                        .specification("Volume: 650 ml | Ayurvedic Recipe | Key Ingredients: Kelp, Neem Bark, Bhringraj")
                        .build(),

                Product.builder()
                        .productName("Forest Essentials Soundarya Radiance Cream")
                        .productType("Luxury Skincare")
                        .category("Personal Care")
                        .manufacturer("Forest Essentials")
                        .rating(4.9)
                        .price(new BigDecimal("3250.00"))
                        .image("https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?w=600")
                        .description("Luxurious Ayurvedic face cream infused with 24 Karat Gold Bhasma and SPF 25 to restore elasticity and natural glow.")
                        .specification("Volume: 50g | Active: 24K Gold Bhasma, Saffron, Ghee | Sun Protection: SPF 25")
                        .build(),

                // 5. Books (Iconic Bestsellers)
                Product.builder()
                        .productName("Wings of Fire: An Autobiography")
                        .productType("Autobiography")
                        .category("Books")
                        .manufacturer("Universities Press")
                        .rating(4.9)
                        .price(new BigDecimal("350.00"))
                        .image("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600")
                        .description("The inspiring autobiography of India's Missile Man and beloved 11th President, Dr. A.P.J. Abdul Kalam.")
                        .specification("Author: Dr. A.P.J. Abdul Kalam | Pages: 180 | Language: English | Format: Paperback")
                        .build(),

                Product.builder()
                        .productName("The Immortals of Meluha (Shiva Trilogy 1)")
                        .productType("Mythology Fiction")
                        .category("Books")
                        .manufacturer("Westland Books")
                        .rating(4.8)
                        .price(new BigDecimal("399.00"))
                        .image("https://images.unsplash.com/photo-1512820790803-83ca734da794?w=600")
                        .description("By Amish Tripathi. The phenomenon bestselling mythological fantasy that traces the legend of Lord Shiva.")
                        .specification("Author: Amish Tripathi | Pages: 436 | Series: Shiva Trilogy Book 1 | Language: English")
                        .build(),

                Product.builder()
                        .productName("Chanakya Neeti: Strategies for Life & Success")
                        .productType("Self-Help")
                        .category("Books")
                        .manufacturer("Diamond Books")
                        .rating(4.7)
                        .price(new BigDecimal("199.00"))
                        .image("https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600")
                        .description("Timeless wisdom and statecraft strategies from ancient India's greatest teacher and philosopher, Acharya Chanakya.")
                        .specification("Author: B.K. Chaturvedi | Pages: 160 | Language: English & Sanskrit Slokas | Format: Paperback")
                        .build(),

                // 6. Accessories & Travel
                Product.builder()
                        .productName("Titan Neo Analog Blue Dial Men's Watch")
                        .productType("Wristwatch")
                        .category("Accessories")
                        .manufacturer("Titan Company")
                        .rating(4.8)
                        .price(new BigDecimal("4495.00"))
                        .image("https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=600")
                        .description("Iconic classic wristwatch from Tata's Titan featuring rich blue dial, quartz movement, and brown genuine leather strap.")
                        .specification("Brand: Titan | Dial Color: Blue | Movement: Quartz | Water Resistance: 50M | Warranty: 2 Years")
                        .build(),

                Product.builder()
                        .productName("Safari Pentagon 55cm Cabin Trolley Bag")
                        .productType("Luggage")
                        .category("Accessories")
                        .manufacturer("Safari Bags")
                        .rating(4.7)
                        .price(new BigDecimal("1999.00"))
                        .image("https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?w=600")
                        .description("Ultra-durable scratch resistant polypropylene hard body luggage with 360-degree 4-wheel spinner system.")
                        .specification("Size: 55 cm (Cabin) | Material: Polypropylene | Lock: Combination Lock | Warranty: 3 Years")
                        .build(),

                Product.builder()
                        .productName("Wildcraft 45L Camo Trail Rucksack Backpack")
                        .productType("Backpack")
                        .category("Accessories")
                        .manufacturer("Wildcraft India")
                        .rating(4.7)
                        .price(new BigDecimal("2299.00"))
                        .stockQuantity(0)
                        .image("https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600")
                        .description("Engineered for rugged Indian trails with ergonomic back padding, rain cover pouch, and durable ripstop fabric.")
                        .specification("Capacity: 45 Liters | Weight: 600g | Material: Nylon Ripstop | Compartments: 3")
                        .build(),

                Product.builder()
                        .productName("iQOO Neo 6 5G (Dark Nova, 128GB, 8GB RAM)")
                        .productType("Smartphone")
                        .category("Electronics")
                        .manufacturer("iQOO")
                        .rating(4.6)
                        .price(new BigDecimal("24999.00"))
                        .stockQuantity(15)
                        .image("https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600")
                        .description("Snapdragon 870 5G processor, 120Hz E4 AMOLED Display, 80W FlashCharge, 64MP OIS Main Camera.")
                        .specification("Brand: iQOO | Model: Neo 6 5G | RAM: 8 GB | Storage: 128 GB | Processor: Snapdragon 870 | Charging: 80W")
                        .build()
        );

        // Seeded demo products must be visible straight away; otherwise a fresh install shows an empty storefront
        // until an admin approves each of them.
        products.forEach(p -> p.setStatus(com.eshoppingzone.product.entity.ProductStatus.APPROVED));
        productRepository.saveAll(products);
        log.info("Successfully seeded {} verified popular products into catalog!", products.size());
    }
}
