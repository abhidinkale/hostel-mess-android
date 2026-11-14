# HostelMess (Android)

Native Kotlin + Jetpack Compose hostel mess companion app for browsing daily meal menus, live meal cards, dish details, special services, and real-time mess crowd status.

## Structure
- `app/src/main/kotlin/com/hostel/mess/data/` — Menu models & repository
- `app/src/main/kotlin/com/hostel/mess/ui/components/` — `LiveMealCard`, `CrowdStatusView`, `DaySelector`, `DishCard`, `DishDetailDialog`, `SpecialServicesSheet`
- `app/src/main/kotlin/com/hostel/mess/ui/main/` — `MainScreen` & `MainScreenViewModel`

## Build
```sh
./gradlew assembleDebug
```
