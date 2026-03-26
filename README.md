# Showcase Collection App

A Kotlin Android application with XML views for a showcase/collectibles marketplace.

## Features

### Home Screen
- Featured collection display
- Top categories with chips (Anime, Goods, Labuto, Toys)
- Product grid with cards
- Bottom navigation
- Search functionality

### Side Menu
- User profile section
- Navigation items:
  - Messages
  - Collectibles
  - Listing
  - Favorite
  - Order History
  - Archive
  - Settings
  - Contact Us
  - About Us
  - Logout

### User Profile Screen
- Profile header with avatar
- User information (name, location, address)
- Star rating with reviews
- Action buttons (Edit Profile, Add Post, Add Showcase)
- Collection grid (3x2 layout)
- Not-for-sale collection display

## UI Components

### Colors
- Primary Mint: `#B8EAE4`
- Light Mint: `#D4F4F1`
- Dark Mint: `#9DD8D2`

### Layouts
- `activity_home.xml` - Home screen with featured items and categories
- `activity_menu.xml` - Side drawer menu
- `activity_profile.xml` - User profile screen

### Navigation
- Bottom Navigation with 4 tabs:
  - Home
  - Discover
  - Messages
  - Profile

## Activities

1. **MainActivity** - Home screen with featured content
2. **MenuActivity** - Drawer menu with navigation options
3. **ProfileActivity** - User profile with collection grid

## Setup Instructions

1. Open the project in Android Studio
2. Sync Gradle files
3. Run on emulator or physical device (API 24+)

## Dependencies

- AndroidX Core KTX
- AppCompat
- Material Components
- ConstraintLayout
- Navigation Components
- DrawerLayout
- Glide (for image loading)

## Notes

- All images are currently placeholders
- Use Glide or Picasso to load actual images from URLs/resources
- Material Design 3 components for modern UI
- Supports API level 24 and above

## Future Enhancements

- Add real image loading
- Implement search functionality
- Add filtering and sorting
- Create detail screens for products
- Implement cart and checkout
- Add user authentication
- Connect to backend API
