# TASKORA – Task Management Android Application

## Introduction

TASKORA is an Android-based task management application developed using Java and XML in Android Studio. The application allows users to create an account, log in, and manage their daily tasks through a simple and organized interface.

The project was developed as part of the Mobile Application Development course.

## Technologies Used

- Java
- XML
- Android Studio
- SQLite Database
- Android SDK

## Assignment 2 – Application Features

The application includes the following screens and features:

1. **Splash Screen:** Displays the application introduction.
2. **Login:** Allows registered users to access their accounts.
3. **Registration:** Allows new users to create an account.
4. **Forgot Password:** Provides a password recovery screen.
5. **Reset Password:** Provides an interface for entering a new password.
6. **Dashboard:** Displays the user's tasks and application options.
7. **Profile:** Displays user information and provides logout functionality.

### Additional Implementation

- Activity navigation using explicit intents.
- Input validation for user information.
- LinearLayout, GridLayout, and ConstraintLayout.
- String resources using `strings.xml`.
- Light and dark mode support.

## Assignment 3 – Extended Features

The existing TASKORA application was extended with additional Android components.

### 1. Custom Adapter

A custom `TaskAdapter` based on `BaseAdapter` is used to display task information in a ListView.

### 2. SQLite Database

SQLite is used to store user information and task records locally.

### 3. Options Menu

Provides general application actions such as Refresh, Profile, and Logout.

### 4. Context Menu

Appears when a user long-presses a task and provides task-related actions.

### 5. Popup Menu

Provides task actions through the three-dot menu beside each task.

### 6. Tab Navigation

The dashboard contains three tabs:

- All Tasks
- Pending
- Completed

### 7. Navigation Drawer

Provides navigation between Dashboard, Tasks, Profile, and Logout.

## Task Management

Users can add tasks by entering a title and description. Tasks are stored in the SQLite database and displayed on the dashboard.

Users can mark pending tasks as completed or delete tasks. The tabs allow tasks to be viewed according to their status.

## Project Structure

Important project files include:

- `MainActivity.java` – Main application entry screen, if used for the splash flow.
- `DashboardActivity.java` – Dashboard and task management.
- `DatabaseHelper.java` – SQLite database operations.
- `Task.java` – Task data model.
- `TaskAdapter.java` – Custom ListView adapter.
- `item_task.xml` – Individual task layout.
- `options_menu.xml` – Options menu.
- `drawer_menu.xml` – Navigation drawer menu.

## How to Run

1. Download or clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Connect an Android device or start an emulator.
5. Run the application.

## Conclusion

TASKORA demonstrates the implementation of Android application screens, database operations, custom adapters, menus, and navigation components using Java and XML.

Developed as a Mobile Application Development course project.
