# Quicklist

A shopping list built on a fixed list of ingredients. Every ingredient has a storage tag (Dry, Chilled, Frozen).
The shopping list is sorted automatically in that order, so chilled and frozen goods go into the cart last.

## Open in Android Studio
1. Unzip the archive
2. Android Studio → File → Open → select the `Quicklist` folder
3. Wait for the Gradle sync, then press ▶ Run

## Structure
- `data/Model.kt` – Ingredient, ShoppingEntry (references the ingredient by id only)
- `data/AppRepository.kt` – stores everything locally with DataStore (no login, no server)
- `MainViewModel.kt` – logic: sorting (always derived, never stored), duplicates → quantity +1, undo
- `ui/` – Compose screens, `ui/theme/Theme.kt` – colors and font (Exo 2)

Icons: Lucide (ISC license), https://lucide.dev · Font: Exo 2 (SIL Open Font License)
