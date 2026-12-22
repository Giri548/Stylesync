# StyleSync – AI Fashion Assistant

A modern, luxury editorial fashion platform built with **HTML, CSS, JavaScript, Bootstrap 5.3, Bootstrap Icons, and Chart.js** using a warm **cream, beige, black, and white** palette.

StyleSync helps users digitize their wardrobe, discover AI-matched outfits based on occasion and style, and plan their daily and weekly fashion calendar — with separate **User Studio** and **Admin Atelier** dashboards.

## Project Structure

```text
Stylesync/
├── README.md
└── frontend/
    ├── index.html            # Home Page (Hero, trending outfits, collections)
    ├── auth.html             # Login & Registration with validation
    ├── dashboard.html        # User Dashboard
    ├── wardrobe.html         # My Wardrobe (upload, preview, filters, CRUD)
    ├── recommendations.html  # AI Outfit Recommendation demo engine
    ├── planner.html          # Daily & Weekly Outfit Planner
    ├── favorites.html        # Saved Favorites archive
    ├── profile.html          # User Profile & Style DNA settings
    ├── admin/
    │   ├── dashboard.html    # Admin Dashboard
    │   ├── users.html        # User Management CRUD
    │   ├── categories.html   # Category Management CRUD
    │   ├── outfits.html      # Outfit Management CRUD
    │   └── analytics.html    # Analytics & Platform Settings
    ├── css/
    │   ├── theme.css         # Core design system & editorial theme
    │   └── dashboard.css     # User & Admin dashboard shells
    ├── js/
    │   ├── store.js          # Centralized localStorage state engine
    │   └── ui.js             # Shared UI helpers, modals, toasts & sidebars
    └── assets/
        └── images/           # Local fashion editorial photography
```

## Demo Login Credentials

- **User Studio**: `elena@stylesync.ai` / `password123`
- **Admin Atelier**: `admin@stylesync.ai` / `admin123`

## Getting Started

Open `frontend/index.html` directly in your browser or serve the `frontend/` directory using any static server (e.g. VS Code Live Server or `npx serve frontend`).

All demo data (wardrobe items, curated outfits, favorites, weekly planner, users, categories, and settings) is persisted locally using browser `localStorage`.
