# KeepFresh

Application Android de gestion de réfrigérateur et de lutte contre le gaspillage alimentaire, développée en **Kotlin**, **Jetpack Compose** et **Room (SQLite)** selon une architecture **MVVM**.

## Fonctionnalités
- **Suivi des dates de péremption (DLC / DDM)** : calcul des jours restants, badges d'urgence et alertes configurables via `DateUtils`.
- **Écran « Mon frigo »** : filtrage (`ALL`, `EXPIRING_SOON`, `EXPIRED`), recherche par nom ou code-barres, et tri par priorité.
- **Gestion des quantités et statuts** : ajustement rapide des quantités (`delta`), passage automatique à `CONSUMED` à zéro, et suivi des statuts `ACTIVE`, `CONSUMED` et `WASTED`.
- **Ajout manuel et navigation** : écran dédié d'ajout de produit et navigation Compose (`Navigation Compose`).
- **Persistance locale Room** : base SQLite (`KeepFreshDatabase`), `ProductDao`, `Converters`, mapping domaine/entité (`ProductMappers.kt`) et `FridgeRepository` comme source unique de vérité.

## Architecture
- `data/local/` : `Product`, `ProductEntity`, `ProductDao`, `Converters`, `KeepFreshDatabase`, `ProductMappers.kt`
- `data/repository/` : `FridgeRepository` (observation réactive par `Flow` et initialisation `seedIfEmpty`)
- `ui/fridge/` : `FridgeViewModel` (avec `ViewModelProvider.Factory`, `StateFlow<FridgeUiState>`), `FridgeScreen`, `FridgeUiState`
- `ui/add/` & `ui/scanner/` : écrans d'ajout et flux de navigation dans `AppNavigation.kt`
- `util/` : `DateUtils`

## Stack technique
- **Langage** : Kotlin
- **UI** : Jetpack Compose, Material 3, Navigation Compose
- **Persistance** : Room + KSP (`room-runtime`, `room-ktx`, `room-compiler`)
- **Asynchronisme** : Kotlin Coroutines & Flow (`StateFlow`)

## Lancer le projet
1. Cloner le dépôt :
   ```bash
   git clone [https://github.com/rabeb-dev372/KeepFresh.git](https://github.com/rabeb-dev372/KeepFresh.git)
