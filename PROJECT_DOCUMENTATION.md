# PROJECT DOCUMENTATION: Helping Families Reunite

**Student Name:** [YOUR NAME HERE]
**Project Name:** Helping Families Reunite
**Language:** Kotlin
**Architecture:** Model-View-Adapter (Standard Android Pattern)

---

# SECTION A: PROJECT OVERVIEW

### 1. What is this app?
"Helping Families Reunite" is an Android application designed to help locate missing persons (specifically focusing on handicapped or vulnerable individuals). It bridges the gap between families searching for loved ones and the public who might spot them.

### 2. What problem does it solve?
When a vulnerable person goes missing, every second counts. Traditional methods (posters on walls) are slow. This app digitizes the process, allowing instant reporting and global visibility.

### 3. Who uses it?
*   **Families:** To report their missing loved ones and track status.
*   **Public (Guests):** To view missing persons and report "Sightings" (if they see someone).
*   **Admins:** To moderate content, verify sightings, and manage users.

---

# SECTION B: COMPLETE FILE-BY-FILE EXPLANATION

Here is every single file in your project explained.

## 1. System & Configuration Files (The "Brain" & "Settings")

### `AndroidManifest.xml`
*   **Location:** `app/src/main/`
*   **Purpose:** The **ID Card** of your app.
*   **Why it exists:** It tells the Android System what activities exist, which one to launch first (`SplashActivity`), and what permissions are needed.
*   **If removed:** The app will not install or run because Android won't know how to start it.
*   **Key Line:** `<activity android:name=".SplashActivity" ...>` (Starts here).

### `build.gradle` (Module: app)
*   **Location:** `app/`
*   **Purpose:** The **Recipe** for building the app.
*   **Why it exists:** Tells the compiler which Kotlin version to use and which libraries (dependencies) to include (like Material Design, JUnit for testing).

### `colors.xml`
*   **Location:** `res/values/`
*   **Purpose:** Stores all color codes (Hex).
*   **Why:** Instead of writing `#6750A4` everywhere, we write `@color/primary`. Changing it here changes the whole app color.
*   **Key Colors:** `primary` (Purple), `error` (Red for alerts).

### `strings.xml`
*   **Location:** `res/values/`
*   **Purpose:** Stores all text used in the app.
*   **Why:** Makes it easy to change text without touching code (or translate to other languages).
*   **Key Strings:** App Name, Button texts like "Login", and Arrays for Spinners (Gender, Disability types).

### `themes.xml`
*   **Location:** `res/values/`
*   **Purpose:** Defines the overall look (Style).
*   **Why:** Sets the base theme `Theme.Material3.DayNight.NoActionBar` so we can design our own toolbars.

### `backup_rules.xml` & `data_extraction_rules.xml`
*   **Location:** `res/xml/`
*   **Purpose:** Configures how Android backs up app data to Google Drive.
*   **Why:** New Android versions require these files to know what to save if a user switches phones.
*   **If removed:** The app might warn about backup configuration errors during build, but might still run.

## 2. Activities (The Screens)

#### Authentication
*   **`SplashActivity.kt`**: The logic for the 2-second loading screen.
*   **`LoginActivity.kt`**: The central hub. Directs users to Register, Guest Dashboard, or Login forms.
*   **`SignInActivity.kt`**: The actual email/password form. Checks if you are ADMIN or FAMILY.
*   **`RegisterActivity.kt`**: Form to create a new account.
*   **`ForgotPasswordActivity.kt`**: Simulates sending a password reset email.

#### Public / Guest
*   **`PublicDashboardActivity.kt`**: Read-only home screen. Lists missing persons. Contains buttons for "Filter" and "Add Sighting".
*   **`AddSightingActivity.kt`**: Form for public to report "I saw this person".

#### Family
*   **`FamilyDashboardActivity.kt`**: Private home screen. Options: "Report Missing Person", "My Reports".
*   **`AddReportActivity.kt`**: The main form to add a missing person. Includes validation (age > 0, location required) and image upload simulation.
*   **`MyReportsActivity.kt`**: Shows only the reports created by the logged-in user.

#### Admin
*   **`AdminDashboardActivity.kt`**: The boss screen. Links to manage Users, Reports, and Sightings.
*   **`AdminUsersActivity.kt`**: Lists all registered users.
*   **`AdminReportsActivity.kt`**: List of all missing cases (View/Delete).
*   **`AdminSightingsActivity.kt`**: List of "Found" reports from public.
*   **`AdminReviewActivity.kt`**: Where admin approves/rejects a report.
*   **`SightingDetailActivity.kt`**: Where admin approves/rejects a sighting.

#### Details & Features
*   **`ReportDetailsActivity.kt`**: Shows full profile of a missing person.
*   **`PosterPreviewActivity.kt`**: Generates a "MISSING" poster layout.
*   **`UserDetailActivity.kt`**: Shows details of a specific app user (Admin view).
*   **`SettingsActivity.kt`**: Placeholder for app settings (Notifications, Account).

## 3. Adapters & Models (The Data Handlers)

*   **`UsersAdapter.kt`**: Connects User data list -> `item_user.xml`. Handles clicks on user rows.
*   **`MissingPersonAdapter.kt`**: Connects Missing Person data -> `item_missing_person.xml`. Used in Dashboards.
*   **`SightingsAdapter.kt`**: Connects Sighting data -> `item_sighting.xml`. Used in Admin Sighting view.

## 4. Layouts (The XML Designs)

Each `.kt` activity has a partner `.xml` file layout.
*   `activity_login.xml`, `activity_dashboard_admin.xml`, etc. define **WHERE** buttons and text are placed.
*   `item_user.xml`, `item_missing_person.xml`: These are **Row Designs**. They define how ONE single item looks in a list (RecyclerView).

---

# SECTION C: CORE ANDROID CONCEPTS (BEGINNER LEVEL)

### 1. What is an Activity?
An Activity is a **Screen**. It has two parts:
*   **XML:** The face (Design).
*   **Kotlin:** The brain (Logic).
*   **Example:** `LoginActivity` is the screen where you type your password.

### 2. What is RecyclerView?
It is a **Smart List**.
*   **Problem:** If you have 1,000 users, creating 1,000 text views will crash the phone (out of memory).
*   **Solution:** RecyclerView creates only ~10 views (enough to fill the screen). When you scroll, it recycles the top view, puts it at the bottom, and fills it with new data.
*   **Used In:** All Dashboards, Admin Lists.

### 3. What is an Adapter?
The **Bridge**.
*   RecyclerView is empty. Data is in a List.
*   **Adapter** takes data from the List -> Puts it into the Layout (`item_xml`) -> Gives it to RecyclerView.
*   **Required:** Yes, RecyclerView cannot work without an Adapter.

### 4. What is Intent?
A **Message** to Android.
*   "Hey Android, start `AdminDashboardActivity`!" (`startActivity`)
*   "Hey, take this User ID with you!" (`putExtra`).

### 5. Click Listeners
*   `setOnClickListener { ... }`
*   It waits for a tap. When tapped, the code inside runs (e.g., navigating to a new page).

### 6. ViewBinding vs. findViewById
*   **Old Way:** `findViewById<Button>(R.id.btnSubmit)` (Slow, risky).
*   **Our Project:** uses `findViewById` for simplicity and standard learning, but modern apps use `ViewBinding` to automatically generate variables for views.

### 7. Status Handling (Approved/Rejected)
*   We use simple strings or Integers on the data object.
*   In the Adapter (`onBindViewHolder`), we check: `if (status == "Approved") textView.setTextColor(Green)`.

---

# SECTION D: FULL APP FLOW (THE STORY)

**"Here is how a user experiences my app:"**

1.  **Launch:** User opens App -> **Splash Screen** -> **Login Hub**.
2.  **Authentication:**
    *   **Guest:** Clicks "Guest" -> Goes straight to **Public Dashboard** (Limited access).
    *   **Family:** Logs in -> **Family Dashboard**. Can click **"Add Report"** to post a missing child.
    *   **Admin:** Logs in -> **Admin Dashboard**.
3.  **Reporting a Case (Family):**
    *   Family fills **Add Report** form (Name, Age, Location).
    *   Clicks **Submit**.
    *   The report now appears on the Public Dashboard for everyone to see.
4.  **Finding Someone (Guest/Public):**
    *   Guest sees the report on Public Dashboard.
    *   They recognize the person.
    *   They click **"Add Sighting"** (I saw him at Central Station).
5.  **Verification (Admin):**
    *   Admin sees "New Sighting" notification.
    *   Admin opens **Sighting Details**.
    *   Admin verifies information and clicks **"Approve"**.
    *   The Family gets updated (Status changes).

---

# SECTION E: USER DOCUMENTATION

**How to Use the App:**

*   **For Families:**
    *   **Register** an account.
    *   Tap **"Report Missing Person"**.
    *   Fill in details clearly. Upload a photo (Tap the card).
    *   Check **"My Reports"** later to see if anyone has found them.

*   **For Public:**
    *   Use **Guest Login** for quick access.
    *   Scroll through the list of missing people.
    *   If you see someone matching a photo, tap **"Report Sighting"**.

*   **For Admins:**
    *   Login with Admin credentials.
    *   Use **"Manage Users"** to ban fake accounts.
    *   Use **"Sightings"** to review public tips.

---

# SECTION F: DEFENSE PREPARATION (SAY THIS TO TEACHER)

**Q: Why did you use Kotlin?**
**A:** "Kotlin is the modern, official language for Android. It reduces crashes (Null Safety) and writes much cleaner code than Java."

**Q: Why use RecyclerView instead of ListView?**
**A:** "RecyclerView is more efficient. It reuses layout views to save memory, which makes scrolling smooth even with thousands of items."

**Q: Why are themes and colors in separate files?**
**A:** "It follows the 'Don't Repeat Yourself' (DRY) principle. If I want to change the app's main color from Purple to Blue, I change it in `colors.xml` ONCE, and it updates everywhere."

**Q: Why explain backup_rules.xml?**
**A:** "It shows I understand modern Android requirements. Since Android 12, Google demands explicit rules for cloud backups to protect user privacy."

**Q: Why is Image Upload a 'dummy' implementation?**
**A:** "In this prototype, I focused on the specific User Interface and Data Flow architecture. Real image hosting requires a backend server (like Firebase), which was outside the current scope, but the UI logic handles it perfectly as a placeholder."

**Q: Future Improvements?**
**A:** "I would add:
1.  **Google Maps Integration** for precise location pinning.
2.  **Push Notifications** to alert families instantly.
3.  **Real Backend (Firebase)** for persistent cloud storage."

---
**END OF DOCUMENTATION**
