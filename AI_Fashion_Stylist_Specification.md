# AI Fashion Stylist

## Product Requirements & Technical Specification

**Document version:** 1.0\
**Project type:** Android native application\
**Product name:** AI Fashion Stylist\
**UI direction:** Cute Pastel --- cute but premium\
**Core experience:** AI-powered outfit recommendations and photo-based
virtual try-on

------------------------------------------------------------------------

## 1. Product Overview

AI Fashion Stylist is a personal AI fashion assistant. It recommends
outfits based on a user's wardrobe, weather, planned occasion, style
preferences, and optional body measurements. Users can save outfits and
preview selected clothing on their own photo through a photo-based AI
Virtual Try-On feature.

The product should be visual-first, easy to use, and suitable for
different age groups. Recommendations should prioritize clothing the
user already owns, while optionally suggesting items from an online
catalog.

### Product principles

-   **Visual first:** clothing and outfit images should be prominent;
    avoid long blocks of text.
-   **One-tap experience:** common actions should require as few steps
    as practical.
-   **Cute but premium:** friendly pastel styling without looking
    childish.
-   **Personalized:** adapt recommendations to age group, preferences,
    wardrobe, weather, and occasion.
-   **Privacy first:** personal photos and body information are optional
    and protected.
-   **Honest AI:** virtual try-on is a visual simulation, not a
    guarantee of fit, size, or exact appearance.

------------------------------------------------------------------------

## 2. Target Users

The app uses one consistent design system with age-appropriate content
and interaction adjustments for seven age groups:

  ------------------------------------------------------------------------
  Group                                          Age Experience
                                                     considerations
  --------------------- ---------------------------- ---------------------
  Baby                                          0--5 Parent/guardian
                                                     manages the profile
                                                     and choices

  Primary school                               6--10 Simple visuals and
                                                     parent/guardian
                                                     involvement

  Middle school                               11--14 Comfortable,
                                                     age-appropriate
                                                     styles

  High school                                 15--17 Trend-aware but
                                                     age-appropriate
                                                     recommendations

  Young adult                                 18--30 Work, study, dating,
                                                     parties, travel,
                                                     everyday wear

  Middle age                                  31--59 Practical, versatile,
                                                     occasion-aware
                                                     styling

  Senior                                         60+ Readable text, clear
                                                     controls, comfortable
                                                     outfit suggestions
  ------------------------------------------------------------------------

For minors, apply appropriate guardian consent and privacy protections.
Do not expose children's photos or profiles publicly.

------------------------------------------------------------------------

## 3. Core User Journey

1.  Open the app and choose an age group.
2.  Select style preferences and favorite colors.
3.  Optionally enter body measurements and choose a profile
    image/avatar.
4.  Allow location access or choose a location manually for weather
    information.
5.  Add clothing to the digital wardrobe using the camera, gallery, or
    virtual catalog.
6.  Select an occasion or accept the app's suggested context.
7.  Generate 5--10 outfit recommendations.
8.  View the reason behind each recommendation.
9.  Save an outfit, replace an item, or try it on using a personal
    photo.
10. Save the try-on result or share it after reviewing privacy settings.

------------------------------------------------------------------------

## 4. Design System

### 4.1 Visual direction

**Cute Pastel / Cute but Premium**

The interface should feel warm, modern, clean, and approachable. Use
large clothing imagery, rounded cards, subtle shadows, and restrained
decoration.

### 4.2 Color palette

  Token       Hex         Usage
  ----------- ----------- -----------------------------
  Cream       `#FFF7F2`   Main background
  Soft Pink   `#FFDDE5`   Primary accent
  Lavender    `#E8DFFF`   Secondary accent
  Mint        `#DFF2E7`   Positive/secondary surfaces
  Peach       `#FFE9C9`   Warm accent
  Dark Text   `#393542`   Main text

### 4.3 Typography

-   **Nunito:** headings and friendly display text.
-   **Inter:** body text, labels, and technical information.

### 4.4 Component guidance

-   Main cards: 20--24dp corner radius.
-   Buttons: approximately 16dp corner radius.
-   Screen horizontal padding: 20dp.
-   Minimum touch target: 48dp.
-   Use clear contrast and scalable text.
-   Keep animations subtle and avoid distracting motion.

### 4.5 Main navigation

Use a bottom navigation bar with five destinations:

1.  Home
2.  Wardrobe
3.  Stylist
4.  Try On
5.  Profile

Online catalog search belongs inside **Wardrobe**, not in a separate
bottom navigation tab.

------------------------------------------------------------------------

## 5. Main Screens

### 5.1 Splash and Onboarding

Screens and steps:

-   Welcome / Splash
-   Age group selection
-   Style preferences
-   Favorite colors
-   Optional body information
-   Optional profile photo or avatar
-   Location permission
-   Home

Users should be able to skip optional personal information and use the
app with a sample avatar.

### 5.2 Home

Show:

-   Greeting and profile shortcut
-   Current weather and forecast summary
-   Best outfit recommendation for the day
-   Prominent **Try This Outfit** action
-   Occasion shortcuts: Work, School, Date, Party, Travel, Everyday
-   Additional outfit cards

The Home screen should answer: "What should I wear today?"

### 5.3 Wardrobe

Features:

-   Clothing grid and category filters
-   Search by name, type, color, or tags
-   Add items from camera or gallery
-   Add virtual catalog items
-   Edit or delete clothing items
-   Background removal where supported
-   Clearly distinguish real owned items from virtual/catalog items

Suggested categories:

-   Tops
-   Bottoms
-   Dresses
-   Outerwear
-   Shoes
-   Bags
-   Accessories

### 5.4 AI Stylist

Inputs:

-   Occasion
-   Weather or planned outing time
-   Preferred style
-   Formality level
-   Use existing wardrobe or include catalog items

Outputs:

-   5--10 outfit recommendations
-   Outfit image/preview
-   Short explanation of why the outfit fits the context
-   Save favorite
-   Try on
-   Replace an individual item

Recommendations should avoid returning nearly identical outfits
repeatedly.

### 5.5 Virtual Try-On

User flow:

1.  Select or upload a personal photo.
2.  Validate image quality and suitability.
3.  Select an outfit or individual garments.
4.  Start generation.
5.  Show processing progress and status.
6.  Display the generated preview.
7.  Allow the user to change an item and regenerate.
8.  Save or delete the result.

This is a **photo-based AI simulation**, not a live 3D fitting room.
Changing a garment may require another generation. The result may not
preserve every garment detail and must not be presented as a reliable
size or fit prediction.

### 5.6 Profile

Include:

-   Basic profile information
-   Age group
-   Optional body measurements
-   Style preferences
-   Favorite colors
-   Preferred fit and comfort settings
-   Saved outfits
-   Privacy and photo controls
-   Account settings

------------------------------------------------------------------------

## 6. Functional Modules

  -----------------------------------------------------------------------
  Module ID               Module                  Main responsibilities
  ----------------------- ----------------------- -----------------------
  AUTH                    Authentication          Guest mode, account
                                                  linking, login/logout
                                                  in later versions

  ONB                     Onboarding              Age group, style,
                                                  colors, avatar,
                                                  location

  PROF                    Profile                 Profile details,
                                                  optional measurements,
                                                  preferences

  WTH                     Weather                 Current weather, hourly
                                                  data, forecast,
                                                  caching, manual
                                                  location

  WRD                     Wardrobe                Capture/upload,
                                                  categorize, edit,
                                                  delete, search, source
                                                  type

  CAT                     Catalog                 Search online fashion
                                                  items and save virtual
                                                  catalog entries

  STY                     AI Stylist              Generate, rank,
                                                  explain, diversify, and
                                                  replace outfit items

  VTO                     Virtual Try-On          Upload, validate,
                                                  generate, track status,
                                                  save/delete results

  COL                     Collections             Outfit history,
                                                  favorites, saved try-on
                                                  results
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 7. Functional Requirements

### 7.1 Authentication

For the first prototype, use **Guest Mode**. Design the data model so a
guest profile can later be linked to a registered account.

Later options: - Firebase Authentication - Email/phone authentication -
Account recovery and verification

### 7.2 Weather

The app should support:

-   Current weather
-   Hourly forecast
-   Multi-day forecast
-   Location-based weather
-   Manual location selection
-   Cached weather data
-   Weather-aware recommendations

Use the weather expected at the planned outing time where possible,
rather than relying only on current conditions.

### 7.3 Wardrobe

Each clothing item should include, where available:

-   Name
-   Category
-   Image
-   Color
-   Pattern
-   Season
-   Style tags
-   Formality
-   Source type: `real`, `catalog`, or `virtual`
-   Owner/profile ID
-   Created and updated timestamps

### 7.4 Outfit generation

The first version can combine rule-based ranking with an AI model for
explanations and richer recommendations.

An initial ranking hypothesis:

  Factor                       Initial weight
  -------------------------- ----------------
  Weather suitability                    0.30
  Style preference                       0.25
  Occasion suitability                   0.20
  Personal fit/preferences               0.15
  Outfit diversity                       0.10

These are starting weights for testing, not validated probabilities.
Tune them using user feedback and evaluation data.

### 7.5 Online catalog

Catalog search may support:

-   Text search
-   Image-based similarity search
-   Color and category filters
-   Similar-item discovery
-   Saving catalog items to the virtual wardrobe

Use authorized APIs, licensed catalogs, or permitted data sources. Do
not assume arbitrary retail websites can be scraped.

### 7.6 Virtual Try-On processing

Recommended pipeline:

1.  Receive image upload through a secure endpoint.
2.  Validate file type, size, dimensions, and image quality.
3.  Obtain consent and verify the user is authorized to use the photo.
4.  Prepare person and garment images.
5.  Run the selected virtual try-on model/service.
6.  Perform basic output quality checks.
7.  Store the result in private object storage.
8.  Return a result URL with controlled access and a processing status.

Use asynchronous jobs for image generation. The Android app should show
states such as queued, processing, completed, and failed.

------------------------------------------------------------------------

## 8. Technical Architecture

### 8.1 Android application

Recommended stack:

-   Kotlin
-   Jetpack Compose
-   Material 3
-   Navigation Compose
-   Retrofit or Ktor Client for API communication
-   Kotlin Coroutines and Flow
-   Room for local caching where useful
-   Coil for image loading

Suggested Android source structure:

``` text
android/
└── app/
    └── src/main/
        ├── java/com/aifashionstylist/
        │   ├── core/
        │   │   ├── common/
        │   │   ├── network/
        │   │   ├── database/
        │   │   └── ui/theme/
        │   ├── data/
        │   │   ├── model/
        │   │   ├── repository/
        │   │   └── remote/
        │   ├── feature/
        │   │   ├── onboarding/
        │   │   ├── home/
        │   │   ├── wardrobe/
        │   │   ├── stylist/
        │   │   ├── tryon/
        │   │   ├── profile/
        │   │   └── collection/
        │   └── navigation/
        └── res/
```

Start with one Gradle app module. Split into multiple Gradle modules
only when the codebase grows enough to benefit from it.

### 8.2 Backend

Recommended stack:

-   Python
-   FastAPI
-   Pydantic
-   SQLAlchemy
-   Alembic migrations
-   PostgreSQL
-   Optional Redis for caching and job coordination
-   Private object storage for uploaded and generated images

Suggested backend structure:

``` text
backend/
├── app/
│   ├── main.py
│   ├── api/
│   │   └── v1/
│   ├── core/
│   ├── database/
│   ├── models/
│   ├── schemas/
│   ├── repositories/
│   ├── services/
│   └── ai/
├── tests/
├── alembic/
├── requirements.txt
└── .env.example
```

### 8.3 AI services

-   Use an LLM for natural-language styling explanations and
    conversational assistance.
-   Use vision models for image understanding and clothing attribute
    extraction.
-   Use a dedicated virtual try-on model or service for garment
    rendering.
-   Keep all secret API keys on the backend, never inside the Android
    APK.
-   Do not attempt to run a large image-generation model directly on the
    phone for the initial release.

------------------------------------------------------------------------

## 9. Data Model

Suggested database entities:

-   `users`
-   `user_profiles`
-   `body_measurements`
-   `fashion_preferences`
-   `wardrobe`
-   `clothing_items`
-   `clothing_categories`
-   `outfits`
-   `outfit_items`
-   `weather_logs`
-   `recommendations`
-   `tryon_sessions`
-   `tryon_results`
-   `favorites`

Important relationships:

-   A user has one profile and may have multiple wardrobe items.
-   An outfit contains multiple clothing items.
-   A recommendation belongs to a user and may reference an outfit.
-   A try-on session belongs to a user and may produce one or more
    results.
-   Catalog items must be distinguishable from items the user actually
    owns.

------------------------------------------------------------------------

## 10. API Outline

Base path: `/api/v1`

  Method   Endpoint                   Purpose
  -------- -------------------------- ---------------------------------
  GET      `/weather/current`         Current weather
  GET      `/weather/forecast`        Weather forecast
  GET      `/profile`                 Get profile
  PUT      `/profile`                 Update profile
  GET      `/wardrobe`                List wardrobe items
  POST     `/wardrobe/items`          Add wardrobe item
  PUT      `/wardrobe/items/{id}`     Update wardrobe item
  DELETE   `/wardrobe/items/{id}`     Delete wardrobe item
  GET      `/catalog/search`          Search online catalog
  POST     `/stylist/generate`        Generate outfit recommendations
  POST     `/stylist/replace-item`    Replace an outfit item
  POST     `/tryon/sessions`          Create a try-on session
  GET      `/tryon/sessions/{id}`     Get session status/results
  GET      `/collections`             Get saved outfits
  POST     `/collections/favorites`   Save an outfit as favorite

All endpoints must validate ownership and authorization. Never allow a
user to access another user's private wardrobe or photos by guessing an
ID.

------------------------------------------------------------------------

## 11. Privacy, Security, and Safety

-   Request camera, gallery, and location permissions only when needed.
-   Make personal photo upload optional.
-   Provide a sample avatar or demo mode.
-   Use HTTPS for all network communication.
-   Store uploaded and generated photos in private storage.
-   Use short-lived signed URLs or authenticated access.
-   Provide a way to delete uploaded photos and try-on results.
-   Minimize the amount of personal data collected.
-   Do not use personal photos to train models without explicit informed
    consent.
-   Apply guardian consent and age-appropriate protections for minors.
-   Avoid public sharing by default.
-   Keep API keys and provider credentials on the backend.
-   Explain limitations of generated images clearly.

------------------------------------------------------------------------

## 12. UI States and Error Handling

Every major screen should account for:

-   Loading
-   Empty state
-   Success
-   Error
-   Offline
-   Permission denied
-   Uploading
-   Processing
-   Generation failed
-   Usage limit reached

For slow AI generation, show a clear progress state and allow users to
leave the screen and return to the session.

------------------------------------------------------------------------

## 13. Development Roadmap

A 14-week plan is a possible small-team target, assuming the virtual
try-on service can be integrated rather than built from scratch.

  ------------------------------------------------------------------------
  Phase                                        Weeks Deliverables
  --------------------- ---------------------------- ---------------------
  Foundation                                    1--2 Android skeleton,
                                                     design system,
                                                     navigation, FastAPI,
                                                     database

  Onboarding and core                           3--4 Onboarding, Home,
  UI                                                 Profile, Wardrobe UI,
                                                     Guest Mode

  Weather and wardrobe                          5--6 Weather integration,
                                                     camera/gallery
                                                     upload, wardrobe CRUD

  AI Stylist                                    7--8 Outfit generation,
                                                     ranking,
                                                     explanations,
                                                     favorites

  Virtual Try-On                               9--11 Service integration,
                                                     upload, async
                                                     generation, results

  QA and hardening                            12--13 Testing, performance,
                                                     security, bug fixes

  Beta release                                    14 Beta build,
                                                     documentation,
                                                     feedback cycle
  ------------------------------------------------------------------------

For a solo developer, plan approximately 20--28 weeks or more depending
on experience and the chosen try-on provider.

### Suggested release scope

**Version 1.0** - Guest Mode - Onboarding and profile - Weather -
Digital wardrobe - AI outfit recommendations - Photo-based virtual
try-on through an integrated service - Favorites and saved results

**Version 1.1** - Better item replacement - Expanded online catalog
search - Account registration and linking - Improved recommendation
feedback

**Version 2.0** - Research 3D avatar experiences - Explore garment
simulation - Advanced personalization and wardrobe analytics

------------------------------------------------------------------------

## 14. Testing Strategy

### Android tests

-   Onboarding navigation
-   Profile editing
-   Wardrobe add/edit/delete
-   Offline and permission states
-   Image upload behavior
-   Navigation and screen state restoration

### Backend tests

-   API validation
-   Authentication/authorization boundaries
-   Database CRUD
-   Ownership checks
-   Weather provider failures
-   AI provider timeout and error handling
-   Try-on job status transitions

### AI quality evaluation

-   Outfit relevance to occasion
-   Weather suitability
-   Consistency with user preferences
-   Diversity across recommendations
-   Clothing attribute accuracy
-   Virtual try-on output quality

Do not evaluate AI quality only by whether the API returns HTTP 200.
Define test cases and human review criteria.

------------------------------------------------------------------------

## 15. Initial Sprint 0 Decisions

The following setup choices should be confirmed before implementation:

1.  **Backend runtime**
    -   Local FastAPI on Windows
    -   Cloud server
    -   Docker-based environment
2.  **Database**
    -   PostgreSQL in Docker
    -   PostgreSQL installed locally
    -   SQLite temporarily, then migrate to PostgreSQL
3.  **Design and implementation order**
    -   Design all seven main screens first
    -   Build Home and navigation first, then expand
    -   Implement screen by screen while refining design
4.  **Authentication**
    -   Guest Mode initially
    -   Firebase Authentication from the start
    -   Custom email/phone authentication in FastAPI

### Practical default for a first prototype

-   Run FastAPI locally on Windows.
-   Start with Home and navigation, then expand screen by screen.
-   Use Guest Mode first.
-   Use PostgreSQL if the development environment is ready; otherwise
    SQLite can be used temporarily with a planned migration.

------------------------------------------------------------------------

## 16. Definition of Done for the First Prototype

The first prototype is ready for internal review when:

-   The Android app launches and navigation works.
-   The Cute Pastel design system is applied consistently.
-   A user can complete onboarding in Guest Mode.
-   A user can view and edit a basic profile.
-   A user can add, view, edit, and delete wardrobe items.
-   Weather information can be retrieved or a useful fallback is shown.
-   The Stylist can return a set of outfit recommendations.
-   Users can save and revisit favorite outfits.
-   The app can submit a try-on request and display processing/result
    states.
-   Backend endpoints validate input and enforce data ownership.
-   Setup instructions allow another developer to run the project.
-   Known AI limitations and privacy behavior are documented.

------------------------------------------------------------------------

## 17. Key Product Risks

  -----------------------------------------------------------------------
  Risk                                Mitigation
  ----------------------------------- -----------------------------------
  Virtual try-on quality varies       Integrate a proven provider first;
                                      test representative images

  AI generation is slow or expensive  Async jobs, quotas, caching, clear
                                      user feedback

  Weather data is unavailable         Cache recent data and allow manual
                                      location/context

  Catalog data access is restricted   Use authorized APIs and permitted
                                      sources

  Users upload unsuitable photos      Validate images and provide clear
                                      capture guidance

  Recommendations feel repetitive     Add diversity rules and collect
                                      feedback

  Sensitive image data is exposed     Private storage, access controls,
                                      deletion, minimal retention
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 18. Immediate Next Steps

1.  Confirm the four Sprint 0 decisions.
2.  Create the Android project using Kotlin and Jetpack Compose.
3.  Create the FastAPI backend skeleton.
4.  Establish the API contract and database models.
5.  Implement the design tokens and bottom navigation.
6.  Build the Home screen with mock data.
7.  Connect Android to the local backend.
8.  Add Wardrobe CRUD before integrating advanced AI services.

**Important implementation principle:** build and test the app in small
working increments. Keep the first version simple enough to run locally
before adding paid AI services, complex image processing, or cloud
infrastructure.
