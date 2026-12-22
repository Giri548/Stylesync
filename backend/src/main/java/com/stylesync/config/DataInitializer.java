package com.stylesync.config;

import com.stylesync.entity.*;
import com.stylesync.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Seeds initial roles, demo accounts, fashion categories, outfits, wardrobe items,
 * favorites, and weekly plans on startup when the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final OutfitRepository outfitRepo;
    private final WardrobeItemRepository wardrobeRepo;
    private final FavoriteRepository favoriteRepo;
    private final OutfitPlanRepository planRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RoleRepository roleRepo,
            UserRepository userRepo,
            CategoryRepository categoryRepo,
            OutfitRepository outfitRepo,
            WardrobeItemRepository wardrobeRepo,
            FavoriteRepository favoriteRepo,
            OutfitPlanRepository planRepo,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
        this.outfitRepo = outfitRepo;
        this.wardrobeRepo = wardrobeRepo;
        this.favoriteRepo = favoriteRepo;
        this.planRepo = planRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = roleRepo.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepo.save(new Role(RoleName.ROLE_USER)));
        Role adminRole = roleRepo.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepo.save(new Role(RoleName.ROLE_ADMIN)));

        User elena = userRepo.findByEmailIgnoreCase("elena@stylesync.ai").orElseGet(() -> {
            User u = new User();
            u.setFullName("Elena Rostova");
            u.setEmail("elena@stylesync.ai");
            u.setPassword(passwordEncoder.encode("password123"));
            u.setLocation("Paris, France");
            u.setBio("Creative director curating a timeless neutral capsule wardrobe rooted in quiet luxury.");
            u.setStylePreference("Quiet Luxury");
            u.setBodyShape("Hourglass");
            u.setPreferredPalette("Cream,Beige,Black,White");
            u.setSizeTop("S");
            u.setSizeBottom("M");
            u.setSizeShoe("38 EU");
            u.setAvatarPath("assets/images/avatar-user.jpg");
            u.setRoles(Set.of(userRole));
            return userRepo.save(u);
        });

        User admin = userRepo.findByEmailIgnoreCase("admin@stylesync.ai").orElseGet(() -> {
            User u = new User();
            u.setFullName("Julian Mercer");
            u.setEmail("admin@stylesync.ai");
            u.setPassword(passwordEncoder.encode("admin123"));
            u.setLocation("Milan, Italy");
            u.setBio("Head of Fashion Curation & AI Styling Operations at StyleSync.");
            u.setStylePreference("Minimalist");
            u.setPreferredPalette("Black,Cream,Beige");
            u.setAvatarPath("assets/images/avatar-admin.jpg");
            u.setRoles(Set.of(adminRole));
            return userRepo.save(u);
        });

        if (categoryRepo.count() == 0) {
            categoryRepo.saveAll(List.of(
                    new Category("Outerwear", "Tailored blazers, wool overcoats & trench silhouettes", "bi-layers", "#141210"),
                    new Category("Tops & Knitwear", "Silk blouses, poplin shirts & fine cashmere knits", "bi-stars", "#B9A58B"),
                    new Category("Bottoms", "Pleated trousers, tailored pants & midi skirts", "bi-rulers", "#766D63"),
                    new Category("Dresses", "Column silhouettes, draped silk & evening attire", "bi-gem", "#322D28"),
                    new Category("Accessories", "Structured leather bags, belts & fine jewelry", "bi-handbag", "#9B8568"),
                    new Category("Footwear", "Leather loafers, ankle boots & minimal heels", "bi-boot", "#5A5046")
            ));
        }

        if (outfitRepo.count() == 0) {
            Outfit o1 = buildOutfit("Ivory Atelier Trench", "Work", "Quiet Luxury", "All Season", "Beige",
                    "#C7B49A,#FFFFFF,#141210", "18°C · Mild & Clear", 98, true,
                    "Sand Double-Breasted Trench,Ivory Ribbed Top,Tailored Neutral Trousers,Gold Pendant Necklace",
                    "Soft architectural neutrals paired with crisp ivory layers.", "assets/images/wardrobe-beige-trousers.jpg", admin);
            Outfit o2 = buildOutfit("Parisian Rain Silhouette", "Evening", "Editorial", "Autumn", "Black",
                    "#141210,#B9A58B,#FAF7F2", "14°C · Mist & Evening Glow", 96, true,
                    "Belted Suede Trench Coat,Black Fine-Knit Turtleneck,Slim Black Trousers,Quilted Noir Bag",
                    "Dramatic belted tailoring contrasted against a sleek obsidian base layer.", "assets/images/outfit-evening-black.jpg", admin);
            Outfit o3 = buildOutfit("Sunlit Sandstone Street", "Casual", "Classic", "Spring", "Beige",
                    "#E8DFD3,#B99A73,#1F1C19", "21°C · Sunny & Breezy", 94, true,
                    "Charcoal Cropped Jacket,Camel Chinos,Beige Cap,Minimal White Sneakers",
                    "Balanced warm earth tones grounded by clean white sneakers.", "assets/images/outfit-casual-linen.jpg", admin);
            Outfit o4 = buildOutfit("Architectural Noir Suit", "Work", "Minimalist", "All Season", "Black",
                    "#141210,#FAF7F2,#766D63", "17°C · Clear", 95, true,
                    "Obsidian Tailored Suit,Crisp White Poplin Shirt,Minimalist Dress Watch,Black Oxford Shoes",
                    "Sharp executive precision elevated by clean monochrome proportions.", "assets/images/outfit-mens-minimal.jpg", admin);
            Outfit o5 = buildOutfit("Cream Knit Sunday Ritual", "Weekend", "Quiet Luxury", "Spring", "Cream",
                    "#F3EDE3,#C9B79F,#141210", "16°C · Crisp Morning", 97, false,
                    "Cream Open-Knit Poncho,Ivory Cotton Tank,Soft Beige Trousers",
                    "Relaxed tactile knitwear designed for slow mornings.", "assets/images/outfit-weekend-knit.jpg", admin);
            Outfit o6 = buildOutfit("Off-Duty Monochrome Kit", "Casual", "Minimalist", "All Season", "Black",
                    "#141210,#EFEAE2,#766D63", "19°C · Clear", 96, true,
                    "Heavyweight Black Tee,Heather Wool Trousers,White Leather Sneakers,Silver Mesh Watch",
                    "Minimalist daily uniform combining structured comfort and restraint.", "assets/images/wardrobe-blazer.jpg", admin);

            List<Outfit> savedOutfits = outfitRepo.saveAll(List.of(o1, o2, o3, o4, o5, o6));

            if (favoriteRepo.count() == 0) {
                favoriteRepo.save(new Favorite(elena, savedOutfits.get(0)));
                favoriteRepo.save(new Favorite(elena, savedOutfits.get(1)));
            }

            if (planRepo.count() == 0) {
                LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
                planRepo.save(buildPlan(elena, savedOutfits.get(0), monday, "Monday", "Work", "Quarterly presentation"));
                planRepo.save(buildPlan(elena, savedOutfits.get(1), monday.plusDays(4), "Friday", "Evening", "Dinner reservation at 8 PM"));
            }
        }

        if (wardrobeRepo.count() == 0) {
            Category outerwear = categoryRepo.findByNameIgnoreCase("Outerwear").orElseThrow();
            Category tops = categoryRepo.findByNameIgnoreCase("Tops & Knitwear").orElseThrow();
            Category accessories = categoryRepo.findByNameIgnoreCase("Accessories").orElseThrow();

            wardrobeRepo.saveAll(List.of(
                    buildItem(elena, outerwear, "Classic Belted Sand Trench Coat", "Atelier Noir", "Beige", "#C7B49A", "Autumn", "Work", "M", new BigDecimal("460.00"), "assets/images/wardrobe-beige-trousers.jpg"),
                    buildItem(elena, tops, "Crisp White Heavyweight Tee", "Maison Creme", "White", "#FAF7F2", "All Season", "Casual", "S", new BigDecimal("95.00"), "assets/images/wardrobe-silk-blouse.jpg"),
                    buildItem(elena, outerwear, "Camel Zip Bomber Jacket", "Studio Beige", "Camel", "#B99A73", "Autumn", "Casual", "M", new BigDecimal("245.00"), "assets/images/outfit-trench-classic.jpg"),
                    buildItem(elena, accessories, "Quilted Noir Leather Crossbody", "Verve Leather", "Black", "#141210", "All Season", "Evening", "One Size", new BigDecimal("520.00"), "assets/images/wardrobe-leather-bag.jpg")
            ));
        }
    }

    private Outfit buildOutfit(String title, String occasion, String style, String season, String color,
                               String palette, String weather, int score, boolean featured,
                               String items, String notes, String imagePath, User creator) {
        Outfit o = new Outfit();
        o.setTitle(title);
        o.setOccasion(occasion);
        o.setStyle(style);
        o.setSeason(season);
        o.setDominantColor(color);
        o.setPalette(palette);
        o.setWeatherNote(weather);
        o.setMatchScore(score);
        o.setFeatured(featured);
        o.setStatus("Published");
        o.setItemsList(items);
        o.setNotes(notes);
        o.setImagePath(imagePath);
        o.setCreatedBy(creator);
        return o;
    }

    private WardrobeItem buildItem(User user, Category cat, String name, String brand, String color,
                                   String hex, String season, String occasion, String size,
                                   BigDecimal price, String imagePath) {
        WardrobeItem item = new WardrobeItem();
        item.setUser(user);
        item.setCategory(cat);
        item.setName(name);
        item.setBrand(brand);
        item.setColor(color);
        item.setColorHex(hex);
        item.setSeason(season);
        item.setOccasion(occasion);
        item.setSize(size);
        item.setPrice(price);
        item.setImagePath(imagePath);
        return item;
    }

    private OutfitPlan buildPlan(User user, Outfit outfit, LocalDate date, String day, String occ, String note) {
        OutfitPlan p = new OutfitPlan();
        p.setUser(user);
        p.setOutfit(outfit);
        p.setPlanDate(date);
        p.setDayOfWeek(day);
        p.setOccasion(occ);
        p.setNotes(note);
        return p;
    }
}
