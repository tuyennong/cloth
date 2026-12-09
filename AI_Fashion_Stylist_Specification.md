# AI Fashion Stylist

## Product Requirements & Technical Specification

**Document version:** 1.1\
**Project type:** Android native application\
**Product name:** AI Fashion Stylist\
**UI direction:** Cute Pastel --- cute but premium\
**Languages:** English and Vietnamese\
**Core experience:** AI-powered outfit recommendations and 3D virtual
try-on

------------------------------------------------------------------------

## 1. Product Overview

AI Fashion Stylist is a personal AI fashion assistant. It recommends
outfits based on a user's wardrobe, weather, planned occasion, style
preferences, and optional body measurements. Users can save outfits and
preview selected clothing as an AI-generated 3D look through a 3D
Virtual Try-On feature.

The product should be visual-first, easy to use, and suitable for
different age groups. Recommendations should prioritize clothing the
user already owns, while optionally suggesting items from an online
catalog.

Users enter the app immediately and can explore every screen before
sharing personal information. Missing details are requested later, only
when a specific feature needs them, and always in a friendly,
progress-oriented tone.

### Product principles

-   **Visual first:** clothing and outfit images should be prominent;
    avoid long blocks of text.
-   **One-tap experience:** common actions should require as few steps
    as practical.
-   **Entry first, ask later:** let people into the app immediately and
    request information only when a feature genuinely needs it.
-   **Bilingual by default:** English and Vietnamese are first-class
    languages across every screen.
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

Age group is optional at first launch. If it is not set, use a neutral
general-adult default for styling and tone until the user provides it in
context.

------------------------------------------------------------------------

## 3. Core User Journey

The app is **entry-first**: a new user lands in the app immediately and
can explore before providing any personal information. Setup is
**progressive** and requested only at the moment a feature needs it.

1.  Open the app and land on Home in Guest Mode with a demo profile and
    sample preferences.
2.  Browse the wardrobe, catalog, and outfit suggestions.
3.  Add clothing to the digital wardrobe using the camera, gallery, or
    virtual catalog.
4.  Select an occasion or accept the app's suggested context.
5.  Generate 5--10 outfit recommendations.
6.  View the reason behind each recommendation.
7.  Save an outfit or replace an item.
8.  Tap **Create 3D Look** to generate a 3D try-on image. If required
    information is missing, the app shows a short, friendly setup step
    for only that information.
9.  Review the 3D result; save or delete it.
10. Share the result only after reviewing privacy settings.

### 3.1 Progressive setup rules

-   No mandatory onboarding gate. Age group, style, colors, body
    information, photo, and location are optional at first launch.
-   Ask for a piece of information only when the user starts an action
    that needs it.
-   The first 3D look is the only flow that may require missing
    information before continuing. Everywhere else, prompts are optional
    suggestions and the user can proceed with defaults.
-   Ask for one thing at a time, explain why it helps, and show how many
    steps remain.
-   Allow **Skip for now** for anything not strictly required, and offer
    **Complete later** from Profile.
-   Never block browsing or outfit generation because profile data is
    incomplete; use sensible defaults instead.

### 3.2 Microcopy tone

Missing-information prompts must feel like progress, not a demand.

-   Prefer: "Just one more step!", "Almost there --- add a photo to see
    your 3D look.", "1 of 2 done".
-   Avoid: "Required", "You must", "Invalid", "Complete your profile to
    continue".
-   Vietnamese examples: "Chỉ còn 1 bước nữa thôi!", "Sắp xong rồi ---
    thêm ảnh để xem bản 3D nhé.", "Đã xong 1/2 bước".
-   Always pair a missing field with what it unlocks and a gentle
    secondary action such as **Later**.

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

### 4.6 Language and localization

The app ships in **English and Vietnamese**.

-   Default language follows the device locale; fall back to English when
    the locale is neither English nor Vietnamese.
-   A language switch is available on the welcome screen and in
    **Profile → Settings**, and applies immediately without restarting
    the app.
-   All user-facing strings live in Android string resources
    (`values/strings.xml`, `values-vi/strings.xml`). No hard-coded UI
    text.
-   The microcopy tone in Section 3.2 must be reproduced in both
    languages, not translated word-for-word from a demanding tone.
-   Dates, numbers, measurements, and currency use the selected locale.
-   Backend-generated text (AI explanations, catalog labels) is requested
    with `Accept-Language` and returned in the user's selected language
    where supported.


------------------------------------------------------------------------

## 5. Main Screens

### 5.1 First Launch and Progressive Setup

-   Splash → **Home** directly. There is no mandatory onboarding wizard.
-   A new guest starts with a demo profile, sample avatar, and default
    preferences so every screen is usable immediately.
-   Language is chosen from the system locale (English or Vietnamese)
    and can be changed at any time.
-   Profile information is collected later, in context, and only when a
    feature needs it. Examples:
    -   Location → when the user opens weather or asks for
      weather-aware suggestions.
    -   Occasion and style → inside the Stylist when generating outfits.
    -   Photo, body type, and measurements → when the user creates a 3D
      look for the first time.
-   Only the first 3D look may require missing information before
    continuing. The prompts above are otherwise optional and can be
    skipped.
-   Each contextual setup step asks a single question, shows progress
    ("Just one more step"), explains the benefit in one line, and offers
    **Skip for now** where possible.
-   A **Finish setting up** card on Home and Profile lists remaining
    optional items without blocking the app.


### 5.2 Home

Show:

-   Greeting and profile shortcut
-   Current weather and forecast summary
-   Best outfit recommendation for the day
-   Prominent **Try This Outfit** action
-   Occasion shortcuts: Work, School, Date, Party, Travel, Everyday
-   Additional outfit cards
-   A **Finish setting up** card for optional profile items, shown only
    when something is still missing

The Home screen should answer: "What should I wear today?" It is the
first screen after launch and must be fully usable without any profile
setup.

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

### 5.5 3D Virtual Try-On

User flow:

1.  From an outfit or the Try On tab, tap **Create 3D Look**.
2.  If required information is missing, show a short setup step that asks
    only for what this 3D look needs (for example a full-body photo or
    basic body type). Use progress copy such as "Just one more step!" and
    allow **Later** for optional items.
3.  Select or upload a personal photo.
4.  Validate image quality and suitability.
5.  Select an outfit or individual garments.
6.  Start generation.
7.  Show processing progress and status.
8.  Display the generated 3D-style preview.
9.  Allow the user to change an item and regenerate.
10. Save or delete the result.

The 3D look is an **AI-generated 3D-style visual simulation**. It is not
a live fitting room and must not be presented as a reliable size or fit
prediction. Changing a garment may require another generation, and the
result may not preserve every garment detail.

Personal photos and body information are requested only at this point,
never at app entry.

### 5.6 Profile

Include:

-   Basic profile information
-   Age group
-   Optional body measurements
-   Style preferences
-   Favorite colors
-   Preferred fit and comfort settings
-   Language (English / Vietnamese)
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

  ONB                     Progressive setup       Contextual prompts for
                                                  language, location,
                                                  style, avatar, photo,
                                                  and body info only
                                                  when a feature needs
                                                  them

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

  VTO                     3D Virtual Try-On       Upload, validate,
                                                  generate 3D-style
                                                  preview, track status,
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

Guest Mode must not require a setup wizard. A guest session is created
silently on first launch and the user goes straight to Home. Profile
completeness is tracked separately and filled in progressively.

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

### 7.6 3D Virtual Try-On processing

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

### 7.7 Language, localization, and copy

-   Ship English and Vietnamese at launch. Both are first-class: no
    screen may exist in only one language.
-   Store strings in `values/strings.xml` (English) and
    `values-vi/strings.xml` (Vietnamese).
-   Default to the device locale; if it is neither English nor
    Vietnamese, use English.
-   Provide an in-app language switch that changes the UI immediately
    and persists the choice.
-   Apply the friendly progress tone from Section 3.2 in both languages
    for every missing-information prompt.
-   Send `Accept-Language` on API calls so AI explanations and generated
    labels come back in the selected language.
-   Localize date, time, number, and measurement formats.
-   Review both language versions for text overflow, line breaks, and
    truncated buttons.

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

Localization requirements:

-   `res/values/strings.xml` for English and `res/values-vi/strings.xml`
    for Vietnamese.
-   Use `stringResource()` in Compose and avoid hard-coded text.
-   Persist the selected language in DataStore and apply it through
    `AppCompatDelegate` or a Compose locale wrapper.
-   Keep the backend language preference in sync with the app setting.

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
-   Use a dedicated virtual try-on model or service for 3D garment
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

Language: clients send `Accept-Language: en` or `Accept-Language: vi`.
The backend uses it for user-facing messages, AI explanations, and
catalog labels. User content itself is not translated.

Profile completeness: expose which optional fields are missing so the
app can prompt contextually before a 3D look, without blocking normal
browsing.

------------------------------------------------------------------------

## 11. Privacy, Security, and Safety

-   Request camera, gallery, and location permissions only when needed.
    Explain the benefit in one line and use the friendly progress tone.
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
-   Missing information (shown as a friendly progress step, not an
    error)

For slow AI generation, show a clear progress state and allow users to
leave the screen and return to the session.

Missing-information states must follow the tone rules in Section 3.2 and
be available in both English and Vietnamese.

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

  Onboarding and core                           3--4 Entry-first Home,
  UI                                                 progressive setup,
                                                     Profile, Wardrobe
                                                     UI, Guest Mode,
                                                     English/Vietnamese
                                                     strings

  Weather and wardrobe                          5--6 Weather integration,
                                                     camera/gallery
                                                     upload, wardrobe CRUD

  AI Stylist                                    7--8 Outfit generation,
                                                     ranking,
                                                     explanations,
                                                     favorites

  Virtual Try-On                               9--11 Service integration,
                                                     upload, async
                                                     generation, 3D results

  QA and hardening                            12--13 Testing, performance,
                                                     security, bug fixes

  Beta release                                    14 Beta build,
                                                     documentation,
                                                     feedback cycle
  ------------------------------------------------------------------------

For a solo developer, plan approximately 20--28 weeks or more depending
on experience and the chosen try-on provider.

### Suggested release scope

**Version 1.0** - Guest Mode - Entry-first Home with progressive setup -
English and Vietnamese - Weather - Digital wardrobe - AI outfit
recommendations - 3D virtual try-on through an integrated service -
Favorites and saved results

**Version 1.1** - Better item replacement - Expanded online catalog
search - Account registration and linking - Improved recommendation
feedback

**Version 2.0** - Richer 3D avatar experiences - Explore garment
simulation - Advanced personalization and wardrobe analytics

------------------------------------------------------------------------

## 14. Testing Strategy

### Android tests

-   First launch lands on Home with no setup gate
-   Progressive setup prompts appear only when a feature needs them
-   Missing-information copy uses the friendly progress tone
-   English and Vietnamese string coverage and layout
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
5.  **Language**
    -   Ship English and Vietnamese together, defaulting to the device
      locale
    -   English-only first, Vietnamese added later (not recommended)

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
-   A new guest lands on Home immediately with no mandatory onboarding
    gate.
-   Missing profile information is requested only when a feature needs
    it, using the friendly progress tone.
-   A user can view and edit a basic profile.
-   A user can add, view, edit, and delete wardrobe items.
-   Weather information can be retrieved or a useful fallback is shown.
-   The Stylist can return a set of outfit recommendations.
-   Users can save and revisit favorite outfits.
-   The app can create a 3D look, display processing/result states, and
    prompt for missing photo/body information at that moment.
-   The entire UI is available in English and Vietnamese, with an
    in-app language switch.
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

1.  Confirm the five Sprint 0 decisions.
2.  Create the Android project using Kotlin and Jetpack Compose.
3.  Create the FastAPI backend skeleton.
4.  Establish the API contract and database models.
5.  Implement the design tokens, bottom navigation, and English/Vietnamese
    string resources.
6.  Build the Home screen with mock data, reachable immediately after
    launch.
7.  Connect Android to the local backend.
8.  Add Wardrobe CRUD before integrating advanced AI services.
9.  Add the contextual setup prompt for the first 3D look.

**Important implementation principle:** build and test the app in small
working increments. Keep the first version simple enough to run locally
before adding paid AI services, complex image processing, or cloud
infrastructure.
