# StageFinder – Android Application

## Overview

StageFinder is an Android-based location application developed to help students and other commuters identify transport stages around Dedan Kimathi University of Technology (DeKUT) and locate the nearest available stage.

The application uses Google Maps and the device's location services to display nearby public matatu stages and institutional shuttle points. It provides information about transport operators, SACCOs and destination corridors to make local transport information easier to access.

## Features

- **Interactive Google Map:** Displays the DeKUT campus and nearby transport stages.
- **Five Transport Stage Locations:** Shows five mapped transport points around the university.
- **Stage Information:** Displays each stage's transport type, operators, SACCOs and service corridors.
- **Current Location Tracking:** Identifies the user's current location using the device's location services.
- **Nearest Stage Detection:** Calculates the distance to available stages and highlights the nearest one in green.
- **Distance Visualization:** Draws a line between the user's current location and the nearest stage.
- **Place Search:** Allows users to search for locations by name using geocoding.
- **Multiple Map Views:** Supports Normal, Satellite, Hybrid and Terrain map types.
- **Location Permission Handling:** Allows the application to display stage locations even when location permission is denied.

## Transport Stages Included

| Stage | Transport Type |
|---|---|
| Kimathi University Stage Bus Stop | Public Matatu (Highway) |
| University Round About Bus Stop | Public Matatu (Highway) |
| Northern Gate Bus Stop | Public Matatu (Highway) |
| Kimathi University Bus Park | Institutional Shuttle |
| DeKUT-Town Bus Point | Institutional Shuttle |

The application displays the relevant operators, SACCOs and destination corridors when a user selects a stage.

## Technologies Used

- **Programming Language:** Java
- **Development Environment:** Android Studio
- **Maps:** Google Maps SDK for Android
- **Location Services:** Google Play Services Location API
- **Geocoding:** Android Geocoder
- **User Interface:** XML Layouts
- **Minimum SDK:** Android API 24

## How It Works

1. Launch the application to view the map centred around DeKUT.
2. Grant location permission to enable current location tracking.
3. View the available transport stages displayed on the map.
4. Tap a stage marker to view its complete transport information.
5. The application identifies the nearest stage and displays its distance from the user's current location.
6. Use the search field to find another location.
7. Use the map type button to switch between the available map views.

## Location Permissions

StageFinder requests the following Android permissions:

- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`
- `INTERNET`

Location access is used to identify the user's position and calculate the nearest transport stage.

If location permission is denied, the application continues displaying the mapped transport stages, while nearest-stage detection remains unavailable.

## Project Setup

1. Clone this repository:

   ```bash
   git clone https://github.com/TabbyMacharia/StageFinder.git
   ```

2. Open the project using Android Studio.
3. Obtain a Google Maps API key from the Google Cloud Console.
4. Enable the Maps SDK for Android and configure the appropriate API restrictions.
5. Add your API key to the project-level `local.properties` file:

   ```properties
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   ```

6. Sync the project with Gradle.
7. Connect an Android device or start an emulator.
8. Build and run the application.

**Important:** Never commit your actual Google Maps API key or `local.properties` file to GitHub.

## Learning Outcomes

This project demonstrates practical Android application development concepts, including:

- Integrating Google Maps into an Android application.
- Working with GPS and device location services.
- Requesting and handling runtime permissions.
- Calculating geographical distances between coordinates.
- Using markers, polylines and map controls.
- Implementing forward geocoding.
- Organising Android application code using Java classes.

## Author

**Tabitha Macharia**

GitHub: [@TabbyMacharia](https://github.com/TabbyMacharia)

## Project Status

Completed – Developed as part of an Android application development practical assignment.
