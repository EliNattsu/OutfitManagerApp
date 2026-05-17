# OutfitManager

Android aplikace pro správu šatníku a outfitů.

## Funkce

- Přidávání kusů oblečení pomocí fotoaparátu nebo galerie
- Kategorizace oblečení (tričko, tilko, kraťasy, ...)
- Tagování (barvy, vzory, ...)
- Filtrování skříně podle kategorií a tagů
- Sestavování a ukládání outfitů z uložených kusů
- Detail outfitu s přehledem všech kusů

## Technologie

- **Jazyk:** Kotlin
- **Architektura:** MVVM (Model-View-ViewModel)
- **Databáze:** Room (SQLite)
- **Obrázky:** Coil
- **UI:** Material Design 3, RecyclerView
- **Jetpack:** ViewModel, LiveData, KSP

## Požadavky

- Android 6.0 (API 23) a vyšší
- Oprávnění: Fotoaparát, Přístup k fotkám

## Spuštění

1. Klonuj repozitář
2. Otevři projekt v Android Studiu
3. Spusť na emulátoru nebo fyzickém zařízení

## Struktura projektu

```
com.example.outfitmanager
├── data          # Room entity, DAO, databáze
├── repository    # Repozitář
├── viewmodel     # ViewModel
└── ui            # Activity, Adaptery
```
