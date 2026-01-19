# GPS Waypointing App – Kotlin Jetpack Compose

An Android application built using Kotlin & Jetpack Compose to capture, store and navigate GPS waypoints using real-time location services.

## Overview
This application allows users to record their current GPS position, save it as a waypoint, and view or navigate between saved locations. The UI is fully implemented with Jetpack Compose and follows a modular Compose architecture.

## Features
- Capture live GPS latitude & longitude  
- Save and manage multiple waypoints  
- View list of saved locations  
- Distance calculation from current position  
- Real-time location updates  
- Clean Compose UI with reusable components

## Tech Stack
- Kotlin
- Jetpack Compose UI
- Android Location Services  
- Permission handling  
- State management with Compose  
- Local storage

## Project Structure
- MainActivity.kt – entry point & location logic  
- SharedComposables.kt – reusable Compose UI components  
- ui/theme – Compose theming

## How to Run
1. Open project in Android Studio
2. Grant location permission on device/emulator  
3. Run the app  
4. Tap “Save Waypoint” to store current location

## Screenshots
### Home Screen
![Home](Screenshots/Home.png)

### Track Start
![Track](Screenshots/Trackstart.png)

### Waypoint List
![List](Screenshots/WaypointList.png)

### Delete Waypoint
![Delete](Screenshots/DeleteWaypoint.png)
