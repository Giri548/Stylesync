/* ==========================================================================
   StyleSync – AI Fashion Assistant
   Centralized localStorage Data Store & Demo Seed Engine
   ========================================================================== */

(function (global) {
  'use strict';

  const STORAGE_KEY = 'stylesync_db_v1';

  // Resolve asset prefix whether called from root or /admin/
  function assetBase() {
    const p = window.location.pathname.replace(/\\/g, '/');
    return p.includes('/admin/') ? '../' : '';
  }

  function buildSeedData() {
    const today = new Date();
    const fmtDate = (offset) => {
      const d = new Date(today);
      d.setDate(d.getDate() + offset);
      return d.toISOString().split('T')[0];
    };

    const categories = [
      { id: 'cat-outerwear', name: 'Outerwear', icon: 'bi-layers', description: 'Tailored blazers, wool overcoats & trench silhouettes', color: '#141210', status: 'Active' },
      { id: 'cat-tops', name: 'Tops & Knitwear', icon: 'bi-stars', description: 'Silk blouses, poplin shirts & fine cashmere knits', color: '#B9A58B', status: 'Active' },
      { id: 'cat-bottoms', name: 'Bottoms', icon: 'bi-rulers', description: 'Pleated trousers, tailored pants & midi skirts', color: '#766D63', status: 'Active' },
      { id: 'cat-dresses', name: 'Dresses', icon: 'bi-gem', description: 'Column silhouettes, draped silk & evening attire', color: '#322D28', status: 'Active' },
      { id: 'cat-accessories', name: 'Accessories', icon: 'bi-handbag', description: 'Structured leather bags, belts & fine jewelry', color: '#9B8568', status: 'Active' },
      { id: 'cat-footwear', name: 'Footwear', icon: 'bi-boot', description: 'Leather loafers, ankle boots & minimal heels', color: '#5A5046', status: 'Active' }
    ];

    const wardrobe = [
      {
        id: 'w-1',
        name: 'Monochrome Tailored Capsule Set',
        brand: 'Atelier Noir',
        category: 'Bottoms',
        color: 'Black',
        colorHex: '#141210',
        season: 'All Season',
        occasion: 'Casual',
        size: 'M',
        price: 340,
        wears: 18,
        notes: 'Charcoal wool trousers paired with matte black tee and minimal white leather sneakers.',
        image: 'assets/images/wardrobe-blazer.jpg',
        createdAt: fmtDate(-42)
      },
      {
        id: 'w-2',
        name: 'Crisp White Heavyweight Cotton Tee',
        brand: 'Maison Creme',
        category: 'Tops & Knitwear',
        color: 'White',
        colorHex: '#FAF7F2',
        season: 'All Season',
        occasion: 'Casual',
        size: 'S',
        price: 95,
        wears: 24,
        notes: 'Organic combed cotton essential for crisp monochrome layering.',
        image: 'assets/images/wardrobe-silk-blouse.jpg',
        createdAt: fmtDate(-35)
      },
      {
        id: 'w-3',
        name: 'Camel Zip Bomber Jacket',
        brand: 'Studio Beige',
        category: 'Outerwear',
        color: 'Camel',
        colorHex: '#B99A73',
        season: 'Autumn',
        occasion: 'Casual',
        size: 'M',
        price: 245,
        wears: 19,
        notes: 'Relaxed silhouette with warm matte zipper hardware.',
        image: 'assets/images/outfit-trench-classic.jpg',
        createdAt: fmtDate(-28)
      },
      {
        id: 'w-4',
        name: 'Quilted Noir Leather Crossbody',
        brand: 'Verve Leather',
        category: 'Accessories',
        color: 'Black',
        colorHex: '#1F1C19',
        season: 'All Season',
        occasion: 'Evening',
        size: 'One Size',
        price: 520,
        wears: 31,
        notes: 'Chevron-quilted calfskin with brushed gold chain strap.',
        image: 'assets/images/wardrobe-leather-bag.jpg',
        createdAt: fmtDate(-24)
      },
      {
        id: 'w-5',
        name: 'Cream Open-Knit Tassel Poncho',
        brand: 'Nordic Loom',
        category: 'Tops & Knitwear',
        color: 'Cream',
        colorHex: '#EDE4D7',
        season: 'Spring',
        occasion: 'Weekend',
        size: 'M',
        price: 220,
        wears: 15,
        notes: 'Airy textured cream weave ideal over fitted monochrome layers.',
        image: 'assets/images/outfit-weekend-knit.jpg',
        createdAt: fmtDate(-18)
      },
      {
        id: 'w-6',
        name: 'Classic Belted Sand Trench Coat',
        brand: 'Atelier Noir',
        category: 'Outerwear',
        color: 'Beige',
        colorHex: '#C7B49A',
        season: 'Autumn',
        occasion: 'Work',
        size: 'M',
        price: 460,
        wears: 11,
        notes: 'Water-resistant gabardine with horn buttons and crisp lapel.',
        image: 'assets/images/wardrobe-beige-trousers.jpg',
        createdAt: fmtDate(-12)
      },
      {
        id: 'w-7',
        name: 'Suede Belted City Trench',
        brand: 'Maison Creme',
        category: 'Dresses',
        color: 'Beige',
        colorHex: '#B9A58B',
        season: 'Autumn',
        occasion: 'Evening',
        size: 'S',
        price: 390,
        wears: 6,
        notes: 'Fluid belted coat styled over a sleek obsidian turtleneck.',
        image: 'assets/images/outfit-evening-black.jpg',
        createdAt: fmtDate(-9)
      },
      {
        id: 'w-8',
        name: 'Muted Sage Cotton Essentials',
        brand: 'Solenne',
        category: 'Tops & Knitwear',
        color: 'Charcoal',
        colorHex: '#5C6660',
        season: 'Summer',
        occasion: 'Casual',
        size: 'M',
        price: 110,
        wears: 14,
        notes: 'Breathable soft-washed cotton crewnecks in muted earth tone.',
        image: 'assets/images/wardrobe-cashmere-knit.jpg',
        createdAt: fmtDate(-5)
      }
    ];

    const outfits = [
      {
        id: 'out-1',
        title: 'Ivory Atelier Trench',
        occasion: 'Work',
        style: 'Quiet Luxury',
        season: 'All Season',
        palette: ['#C7B49A', '#FFFFFF', '#141210'],
        weather: '18°C · Mild & Clear',
        matchScore: 98,
        featured: true,
        status: 'Published',
        items: ['Sand Double-Breasted Trench', 'Ivory Ribbed Top', 'Tailored Neutral Trousers', 'Gold Pendant Necklace'],
        notes: 'Soft architectural neutrals paired with crisp ivory layers for effortless poise.',
        image: 'assets/images/wardrobe-beige-trousers.jpg',
        createdAt: fmtDate(-30)
      },
      {
        id: 'out-2',
        title: 'Parisian Rain Silhouette',
        occasion: 'Evening',
        style: 'Editorial',
        season: 'Autumn',
        palette: ['#141210', '#B9A58B', '#FAF7F2'],
        weather: '14°C · Mist & Evening Glow',
        matchScore: 96,
        featured: true,
        status: 'Published',
        items: ['Belted Suede Trench Coat', 'Black Fine-Knit Turtleneck', 'Slim Black Trousers', 'Quilted Noir Bag'],
        notes: 'Dramatic belted tailoring contrasted against a sleek obsidian base layer.',
        image: 'assets/images/outfit-evening-black.jpg',
        createdAt: fmtDate(-26)
      },
      {
        id: 'out-3',
        title: 'Sunlit Sandstone Street',
        occasion: 'Casual',
        style: 'Classic',
        season: 'Spring',
        palette: ['#E8DFD3', '#B99A73', '#1F1C19'],
        weather: '21°C · Sunny & Breezy',
        matchScore: 94,
        featured: true,
        status: 'Published',
        items: ['Charcoal Cropped Jacket', 'Camel Chinos', 'Beige Cap', 'Minimal White Sneakers'],
        notes: 'Balanced warm earth tones grounded by clean white sneakers.',
        image: 'assets/images/outfit-casual-linen.jpg',
        createdAt: fmtDate(-21)
      },
      {
        id: 'out-4',
        title: 'Architectural Noir Suit',
        occasion: 'Work',
        style: 'Minimalist',
        season: 'All Season',
        palette: ['#141210', '#FAF7F2', '#766D63'],
        weather: '17°C · Clear',
        matchScore: 95,
        featured: true,
        status: 'Published',
        items: ['Obsidian Tailored Suit', 'Crisp White Poplin Shirt', 'Minimalist Dress Watch', 'Black Oxford Shoes'],
        notes: 'Sharp executive precision elevated by clean monochrome proportions.',
        image: 'assets/images/outfit-mens-minimal.jpg',
        createdAt: fmtDate(-17)
      },
      {
        id: 'out-5',
        title: 'Cream Knit Sunday Ritual',
        occasion: 'Weekend',
        style: 'Quiet Luxury',
        season: 'Spring',
        palette: ['#F3EDE3', '#C9B79F', '#141210'],
        weather: '16°C · Crisp Morning',
        matchScore: 97,
        featured: false,
        status: 'Published',
        items: ['Cream Open-Knit Poncho', 'Ivory Cotton Tank', 'Soft Beige Trousers'],
        notes: 'Relaxed tactile knitwear designed for slow mornings and gallery strolls.',
        image: 'assets/images/outfit-weekend-knit.jpg',
        createdAt: fmtDate(-14)
      },
      {
        id: 'out-6',
        title: 'Curated Capsule Rotation',
        occasion: 'Streetwear',
        style: 'Editorial',
        season: 'All Season',
        palette: ['#E6D7C3', '#FAF7F2', '#141210'],
        weather: '20°C · Mild',
        matchScore: 93,
        featured: true,
        status: 'Published',
        items: ['Camel Overshirt', 'Black Knit Layer', 'Cream Patterned Shirt', 'Tailored Charcoal Pants'],
        notes: 'Mix-and-match neutral rack essentials curated for seamless weekly rotation.',
        image: 'assets/images/outfit-resort-draped.jpg',
        createdAt: fmtDate(-11)
      },
      {
        id: 'out-7',
        title: 'Off-Duty Monochrome Kit',
        occasion: 'Casual',
        style: 'Minimalist',
        season: 'All Season',
        palette: ['#141210', '#EFEAE2', '#766D63'],
        weather: '19°C · Clear',
        matchScore: 96,
        featured: true,
        status: 'Published',
        items: ['Heavyweight Black Tee', 'Heather Wool Trousers', 'White Leather Sneakers', 'Silver Mesh Watch'],
        notes: 'Minimalist daily uniform combining structured comfort and tonal restraint.',
        image: 'assets/images/wardrobe-blazer.jpg',
        createdAt: fmtDate(-8)
      },
      {
        id: 'out-8',
        title: 'Warm Camel Bomber Layer',
        occasion: 'Weekend',
        style: 'Classic',
        season: 'Autumn',
        palette: ['#C89B7B', '#FFFFFF', '#141210'],
        weather: '14°C · Cloudy',
        matchScore: 92,
        featured: false,
        status: 'Published',
        items: ['Camel Zip Bomber Jacket', 'Crisp White Tee', 'Slim Black Trousers', 'Quilted Leather Bag'],
        notes: 'A versatile autumn outerwear statement anchored in crisp monochrome.',
        image: 'assets/images/outfit-trench-classic.jpg',
        createdAt: fmtDate(-4)
      }
    ];

    const users = [
      {
        id: 'u-1',
        name: 'Elena Rostova',
        email: 'elena@stylesync.ai',
        password: 'password123',
        role: 'User',
        status: 'Active',
        location: 'Paris, France',
        bio: 'Creative director curating a timeless neutral capsule wardrobe rooted in quiet luxury.',
        stylePreference: 'Quiet Luxury',
        bodyShape: 'Hourglass',
        preferredPalette: ['Cream', 'Beige', 'Black', 'White'],
        sizes: { top: 'S', bottom: 'M', shoe: '38 EU' },
        notifications: { dailyLook: true, weatherAlerts: true, weeklyDigest: false, newCollections: true },
        avatar: 'assets/images/avatar-user.jpg',
        joinedAt: '2026-03-14',
        lastActive: fmtDate(0)
      },
      {
        id: 'u-admin',
        name: 'Julian Mercer',
        email: 'admin@stylesync.ai',
        password: 'admin123',
        role: 'Admin',
        status: 'Active',
        location: 'Milan, Italy',
        bio: 'Head of Fashion Curation & AI Styling Operations at StyleSync.',
        stylePreference: 'Minimalist',
        bodyShape: 'Athletic',
        preferredPalette: ['Black', 'Cream', 'Beige'],
        sizes: { top: 'L', bottom: '32', shoe: '42 EU' },
        notifications: { dailyLook: true, weatherAlerts: true, weeklyDigest: true, newCollections: true },
        avatar: 'assets/images/avatar-admin.jpg',
        joinedAt: '2025-11-02',
        lastActive: fmtDate(0)
      },
      {
        id: 'u-2',
        name: 'Amara Patel',
        email: 'amara.patel@example.com',
        password: 'password123',
        role: 'User',
        status: 'Active',
        location: 'London, UK',
        bio: 'Architect with a love for structured outerwear and tonal ivory layers.',
        stylePreference: 'Minimalist',
        bodyShape: 'Pear',
        preferredPalette: ['White', 'Beige', 'Black'],
        sizes: { top: 'S', bottom: 'S', shoe: '37 EU' },
        notifications: { dailyLook: true, weatherAlerts: false, weeklyDigest: true, newCollections: true },
        avatar: 'assets/images/outfit-street-monochrome.jpg',
        joinedAt: '2026-05-19',
        lastActive: fmtDate(-1)
      },
      {
        id: 'u-3',
        name: 'Noah Lindholm',
        email: 'noah.l@example.com',
        password: 'password123',
        role: 'User',
        status: 'Active',
        location: 'Stockholm, Sweden',
        bio: 'Minimalist menswear enthusiast focused on sustainable cashmere and wool.',
        stylePreference: 'Classic',
        bodyShape: 'Rectangle',
        preferredPalette: ['Black', 'Beige', 'Cream'],
        sizes: { top: 'M', bottom: '31', shoe: '43 EU' },
        notifications: { dailyLook: false, weatherAlerts: true, weeklyDigest: true, newCollections: false },
        avatar: 'assets/images/outfit-mens-minimal.jpg',
        joinedAt: '2026-07-08',
        lastActive: fmtDate(-2)
      },
      {
        id: 'u-4',
        name: 'Camille Laurent',
        email: 'camille.l@example.com',
        password: 'password123',
        role: 'User',
        status: 'Inactive',
        location: 'Lyon, France',
        bio: 'Editorial stylist exploring monochrome silhouettes.',
        stylePreference: 'Editorial',
        bodyShape: 'Hourglass',
        preferredPalette: ['Cream', 'Black'],
        sizes: { top: 'XS', bottom: 'S', shoe: '37 EU' },
        notifications: { dailyLook: true, weatherAlerts: true, weeklyDigest: true, newCollections: true },
        avatar: 'assets/images/outfit-weekend-knit.jpg',
        joinedAt: '2026-08-22',
        lastActive: fmtDate(-14)
      }
    ];

    const planner = [
      { id: 'pl-1', day: 'Monday', outfitId: 'out-1', occasion: 'Work', note: 'Quarterly client presentation at 10 AM' },
      { id: 'pl-2', day: 'Tuesday', outfitId: 'out-8', occasion: 'Work', note: 'Bring compact umbrella — light drizzle forecast' },
      { id: 'pl-3', day: 'Wednesday', outfitId: 'out-4', occasion: 'Streetwear', note: 'Midday gallery visit & coffee meeting' },
      { id: 'pl-4', day: 'Friday', outfitId: 'out-2', occasion: 'Evening', note: 'Candlelight dinner reservation at 8 PM' },
      { id: 'pl-5', day: 'Sunday', outfitId: 'out-5', occasion: 'Weekend', note: 'Relaxed brunch & bookstore stroll' }
    ];

    const favorites = ['out-1', 'out-2', 'out-5', 'out-7'];

    const settings = {
      platformName: 'StyleSync',
      tagline: 'AI Fashion Assistant',
      supportEmail: 'concierge@stylesync.ai',
      defaultTheme: 'Cream Atelier',
      aiEngine: 'StyleSync Vision v3.2',
      matchThreshold: 82,
      enableWeatherSync: true,
      enableAutoTagging: true,
      maintenanceMode: false,
      allowNewRegistrations: true,
      weeklyDigestDay: 'Sunday'
    };

    const activityLog = [
      { id: 'act-1', text: 'Elena Rostova saved "Tailored Boardroom Minimal" to favorites', time: '12 min ago', type: 'favorite' },
      { id: 'act-2', text: 'New garment uploaded: Classic Belted Cotton Trench Coat', time: '1 hr ago', type: 'upload' },
      { id: 'act-3', text: 'AI Engine matched 8 new capsule combinations for Autumn', time: '3 hrs ago', type: 'ai' },
      { id: 'act-4', text: 'Amara Patel scheduled 4 outfits in Weekly Planner', time: '5 hrs ago', type: 'planner' },
      { id: 'act-5', text: 'Admin published "Champagne Draped Soirée" collection look', time: 'Yesterday', type: 'admin' }
    ];

    return {
      categories,
      wardrobe,
      outfits,
      users,
      planner,
      favorites,
      settings,
      activityLog,
      sessionUserId: 'u-1'
    };
  }

  function load() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        return JSON.parse(raw);
      }
    } catch (err) {
      console.warn('StyleSync localStorage read error:', err);
    }
    const seed = buildSeedData();
    save(seed);
    return seed;
  }

  function save(db) {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
    } catch (err) {
      console.warn('StyleSync localStorage write error:', err);
    }
    return db;
  }

  function uid(prefix) {
    return `${prefix}-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 6)}`;
  }

  const Store = {
    DAYS: ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'],
    OCCASIONS: ['Work', 'Casual', 'Evening', 'Weekend', 'Party', 'Streetwear'],
    STYLES: ['Quiet Luxury', 'Minimalist', 'Classic', 'Editorial', 'Romantic'],
    SEASONS: ['All Season', 'Spring', 'Summer', 'Autumn', 'Winter'],
    COLORS: [
      { name: 'Cream', hex: '#FAF7F2' },
      { name: 'Beige', hex: '#D8C8B2' },
      { name: 'Camel', hex: '#B99A73' },
      { name: 'Black', hex: '#141210' },
      { name: 'White', hex: '#FFFFFF' },
      { name: 'Charcoal', hex: '#3A3530' },
      { name: 'Taupe', hex: '#8F8274' }
    ],

    getDB() {
      return load();
    },

    resetDemoData() {
      const fresh = buildSeedData();
      save(fresh);
      return fresh;
    },

    resolveImg(path) {
      if (!path) return assetBase() + 'assets/images/outfit-blazer-chic.jpg';
      if (path.startsWith('data:') || path.startsWith('http://') || path.startsWith('https://')) {
        return path;
      }
      return assetBase() + path.replace(/^(\.\.\/)+/, '');
    },

    // --- Auth & Session ---
    getCurrentUser() {
      const db = load();
      return db.users.find((u) => u.id === db.sessionUserId) || db.users[0];
    },

    login(email, password) {
      const db = load();
      const user = db.users.find(
        (u) => u.email.toLowerCase() === String(email).trim().toLowerCase()
      );
      if (!user) return { ok: false, error: 'No account found with that email address.' };
      if (user.password !== password) return { ok: false, error: 'Incorrect password. Please try again.' };
      if (user.status === 'Inactive') return { ok: false, error: 'This account is currently inactive. Contact admin.' };
      db.sessionUserId = user.id;
      user.lastActive = new Date().toISOString().split('T')[0];
      save(db);
      return { ok: true, user };
    },

    register({ name, email, password, stylePreference }) {
      const db = load();
      const exists = db.users.some((u) => u.email.toLowerCase() === email.trim().toLowerCase());
      if (exists) return { ok: false, error: 'An account with this email already exists.' };
      const newUser = {
        id: uid('u'),
        name: name.trim(),
        email: email.trim().toLowerCase(),
        password,
        role: 'User',
        status: 'Active',
        location: 'New York, USA',
        bio: 'New StyleSync member building a curated everyday wardrobe.',
        stylePreference: stylePreference || 'Quiet Luxury',
        bodyShape: 'Hourglass',
        preferredPalette: ['Cream', 'Beige', 'Black', 'White'],
        sizes: { top: 'M', bottom: 'M', shoe: '38 EU' },
        notifications: { dailyLook: true, weatherAlerts: true, weeklyDigest: true, newCollections: true },
        avatar: 'assets/images/avatar-user.jpg',
        joinedAt: new Date().toISOString().split('T')[0],
        lastActive: new Date().toISOString().split('T')[0]
      };
      db.users.push(newUser);
      db.sessionUserId = newUser.id;
      db.activityLog.unshift({
        id: uid('act'),
        text: `${newUser.name} joined StyleSync`,
        time: 'Just now',
        type: 'admin'
      });
      save(db);
      return { ok: true, user: newUser };
    },

    logout() {
      const db = load();
      db.sessionUserId = null;
      save(db);
    },

    // --- Wardrobe CRUD ---
    getWardrobe() {
      return load().wardrobe;
    },
    addWardrobeItem(item) {
      const db = load();
      const newItem = {
        id: uid('w'),
        wears: 0,
        createdAt: new Date().toISOString().split('T')[0],
        ...item
      };
      db.wardrobe.unshift(newItem);
      db.activityLog.unshift({
        id: uid('act'),
        text: `Uploaded wardrobe item: ${newItem.name}`,
        time: 'Just now',
        type: 'upload'
      });
      save(db);
      return newItem;
    },
    updateWardrobeItem(id, patch) {
      const db = load();
      const idx = db.wardrobe.findIndex((i) => i.id === id);
      if (idx === -1) return null;
      db.wardrobe[idx] = { ...db.wardrobe[idx], ...patch };
      save(db);
      return db.wardrobe[idx];
    },
    deleteWardrobeItem(id) {
      const db = load();
      db.wardrobe = db.wardrobe.filter((i) => i.id !== id);
      save(db);
    },

    // --- Outfits CRUD ---
    getOutfits() {
      return load().outfits;
    },
    getOutfitById(id) {
      return load().outfits.find((o) => o.id === id) || null;
    },
    addOutfit(outfit) {
      const db = load();
      const newOutfit = {
        id: uid('out'),
        matchScore: outfit.matchScore || Math.floor(88 + Math.random() * 11),
        status: outfit.status || 'Published',
        featured: Boolean(outfit.featured),
        createdAt: new Date().toISOString().split('T')[0],
        ...outfit
      };
      db.outfits.unshift(newOutfit);
      db.activityLog.unshift({
        id: uid('act'),
        text: `New curated look added: "${newOutfit.title}"`,
        time: 'Just now',
        type: 'admin'
      });
      save(db);
      return newOutfit;
    },
    updateOutfit(id, patch) {
      const db = load();
      const idx = db.outfits.findIndex((o) => o.id === id);
      if (idx === -1) return null;
      db.outfits[idx] = { ...db.outfits[idx], ...patch };
      save(db);
      return db.outfits[idx];
    },
    deleteOutfit(id) {
      const db = load();
      db.outfits = db.outfits.filter((o) => o.id !== id);
      db.favorites = db.favorites.filter((fid) => fid !== id);
      db.planner = db.planner.filter((p) => p.outfitId !== id);
      save(db);
    },

    // --- Favorites ---
    getFavorites() {
      const db = load();
      return db.favorites;
    },
    isFavorite(outfitId) {
      return load().favorites.includes(outfitId);
    },
    toggleFavorite(outfitId) {
      const db = load();
      const idx = db.favorites.indexOf(outfitId);
      let added = false;
      if (idx === -1) {
        db.favorites.unshift(outfitId);
        added = true;
        const outfit = db.outfits.find((o) => o.id === outfitId);
        if (outfit) {
          db.activityLog.unshift({
            id: uid('act'),
            text: `Saved "${outfit.title}" to favorites`,
            time: 'Just now',
            type: 'favorite'
          });
        }
      } else {
        db.favorites.splice(idx, 1);
      }
      save(db);
      return added;
    },

    // --- Planner ---
    getPlanner() {
      return load().planner;
    },
    setPlanForDay(day, outfitId, occasion, note) {
      const db = load();
      const existing = db.planner.find((p) => p.day === day);
      if (existing) {
        existing.outfitId = outfitId;
        existing.occasion = occasion || existing.occasion;
        existing.note = note !== undefined ? note : existing.note;
      } else {
        db.planner.push({
          id: uid('pl'),
          day,
          outfitId,
          occasion: occasion || 'Casual',
          note: note || ''
        });
      }
      db.activityLog.unshift({
        id: uid('act'),
        text: `Planned outfit for ${day}`,
        time: 'Just now',
        type: 'planner'
      });
      save(db);
    },
    removePlanForDay(day) {
      const db = load();
      db.planner = db.planner.filter((p) => p.day !== day);
      save(db);
    },

    // --- Categories CRUD ---
    getCategories() {
      return load().categories;
    },
    addCategory(cat) {
      const db = load();
      const newCat = { id: uid('cat'), status: 'Active', color: '#141210', icon: 'bi-tag', ...cat };
      db.categories.push(newCat);
      save(db);
      return newCat;
    },
    updateCategory(id, patch) {
      const db = load();
      const idx = db.categories.findIndex((c) => c.id === id);
      if (idx === -1) return null;
      const oldName = db.categories[idx].name;
      db.categories[idx] = { ...db.categories[idx], ...patch };
      if (patch.name && patch.name !== oldName) {
        db.wardrobe.forEach((w) => {
          if (w.category === oldName) w.category = patch.name;
        });
      }
      save(db);
      return db.categories[idx];
    },
    deleteCategory(id) {
      const db = load();
      db.categories = db.categories.filter((c) => c.id !== id);
      save(db);
    },

    // --- Users CRUD ---
    getUsers() {
      return load().users;
    },
    addUser(user) {
      const db = load();
      const newUser = {
        id: uid('u'),
        password: user.password || 'password123',
        role: user.role || 'User',
        status: user.status || 'Active',
        location: user.location || 'New York, USA',
        bio: user.bio || '',
        stylePreference: user.stylePreference || 'Minimalist',
        bodyShape: 'Hourglass',
        preferredPalette: ['Cream', 'Beige', 'Black'],
        sizes: { top: 'M', bottom: 'M', shoe: '39 EU' },
        notifications: { dailyLook: true, weatherAlerts: true, weeklyDigest: false, newCollections: true },
        avatar: user.avatar || 'assets/images/avatar-user.jpg',
        joinedAt: new Date().toISOString().split('T')[0],
        lastActive: new Date().toISOString().split('T')[0],
        ...user
      };
      db.users.push(newUser);
      save(db);
      return newUser;
    },
    updateUser(id, patch) {
      const db = load();
      const idx = db.users.findIndex((u) => u.id === id);
      if (idx === -1) return null;
      db.users[idx] = { ...db.users[idx], ...patch };
      save(db);
      return db.users[idx];
    },
    deleteUser(id) {
      const db = load();
      db.users = db.users.filter((u) => u.id !== id);
      if (db.sessionUserId === id) {
        db.sessionUserId = db.users[0] ? db.users[0].id : null;
      }
      save(db);
    },

    // --- Settings ---
    getSettings() {
      return load().settings;
    },
    updateSettings(patch) {
      const db = load();
      db.settings = { ...db.settings, ...patch };
      db.activityLog.unshift({
        id: uid('act'),
        text: 'Platform settings updated by Admin',
        time: 'Just now',
        type: 'admin'
      });
      save(db);
      return db.settings;
    },

    getActivityLog() {
      return load().activityLog;
    }
  };

  global.StyleSyncStore = Store;
})(window);
