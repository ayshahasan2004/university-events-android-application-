# Smart University Events App

## 👩‍💻 Team Members
*   **Aysha Hasan** — ID: 1220352
*   **Ahlam AboQaree** — ID: 1191612

## 📌 Project Theme
*   **Smallest ID:** 1191612 (Even number ✔)
*   **Last digits sum:** 2 + 2 = 4 (< 5)
*   **Selected Theme:** Right Theme (University Events)

---

## Project Overview
The **BZU Smart Events Application** is a comprehensive Android-based solution designed for Birzeit University students and administrators. It allows users to browse campus events, manage personal profiles, make reservations, and maintain a list of favorite activities. The system features a secure authentication layer and a dual-interface for regular users and administrators.

## Key Features

### User Features
*   **Secure Authentication:** Registration and login with SHA-256 password encryption and strict input validation.
*   **Event Management:** Browse events by category, search by title, or filter by date.
*   **Reservations:** Join events with specific quantities and additional information.
*   **Personalization:** Add events to a "Favorites" list and manage personal profile details (Major, Phone, Name).
*   **Navigation:** Intuitive Navigation Drawer and custom slide/fade animations.
*   **Contact Us:** Direct integration with Phone, Maps, and Email services.

### Admin Features
*   **User Control:** View all registered users and delete non-admin accounts.
*   **Event CRUD:** Full capability to Create, Read, Update, and Delete university events.
*   **Guest Reservations:** Manually add reservations for guests using their email addresses.
*   **Admin Management:** Capability to create new administrative accounts.

---

## Technical Specifications

### Architecture & Tools
*   **Language:** Java
*   **Database:** Local SQLite storage using `DatabaseHelper`.
*   **Networking:** RESTful API integration using **Retrofit 2** and **Gson** for server-side synchronization.
*   **UI Components:** 
    *   Fragments for modular content.
    *   RecyclerView for efficient data listing.
    *   Navigation Drawer for primary app navigation.
    *   Material Design Components (TextInputEditText, Chips, FAB).

### Security & Validation
*   **Password Encryption:** All passwords are hashed using **SHA-256** before being stored in the database.
*   **Data Integrity:** 
    *   Emails must follow standard format.
    *   Names must be 3+ characters.
    *   Passwords must be 6+ characters and include at least one letter and one number.

### Navigation Flow
1.  **Splash Activity:** 3-second fade-in animation.
2.  **Connect Activity (Main):** Synchronizes event data with the external REST API.
3.  **Login Activity:** Handles user/admin authentication.
4.  **Home/Admin Dashboard:** Based on account privileges.

---

## Database Schema
The project utilizes a SQLite database (`BZU_Events.db`) with the following tables:
*   `users`: Stores profile information and administrative status.
*   `events`: Stores event details (title, category, date, time, location).
*   `reservations`: Tracks user bookings for specific events.
*   `favorites`: Maps users to their preferred events.

---

## 🛠 How I Solved the Project
The development of this application followed a structured engineering approach to ensure all functional and technical requirements were met:

1.  **Architecture & Planning:** I established a clear navigation flow starting from a **Splash Screen** with fade-in animations, followed by a **Connection Activity** for data syncing, and finally the **Authentication** and **Dashboard** layers. I used a single-activity multiple-fragment pattern for the main dashboards to ensure smooth transitions.
2.  **Secure Data Management:** I implemented a centralized `DatabaseHelper` to manage the SQLite database with four core tables (`users`, `events`, `reservations`, and `favorites`). To prioritize security, I integrated **SHA-256 hashing** for password protection and enforced strict validation rules for user registration (regex for emails and complexity checks for passwords).
3.  **RESTful Integration:** I utilized **Retrofit 2** to fetch real-time event data from an external API. This ensures the app stays up-to-date with university events while maintaining a local cache in SQLite for offline access and high performance.
4.  **Dynamic UI Development:** I built interactive interfaces using **RecyclerViews** for event listings and **Navigation Drawers** for seamless menu management. I focused on data binding to ensure that user-specific information, like reservation history and favorites, updates dynamically.
5.  **Code Optimization & Cleanup:** Following the "Clean Code" directive, I performed a final systematic pass through the entire codebase to remove all comments, documentation, and debug logs. This resulted in a lean, professional source code that relies on clear, self-documenting naming conventions.

---

## Project Requirements Adherence
*   [x] Implementation of SQLite (at least 4 tables).
*   [x] Implementation of Fragments and RecyclerView.
*   [x] Integration with a RESTful API.
*   [x] Use of Shared Preferences for session management.
*   [x] Advanced UI features (Animations, Navigation Drawer).
*   [x] Clean codebase with all internal source code comments removed.
