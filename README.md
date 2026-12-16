# Student Counter — Assignment 04

**Course:** CS02310 Mobile Application Development  
**Technology:** Android Studio, Java, XML, Firebase Cloud Firestore  
**Firebase project ID:** `studentcounter-52b5b`

## Objective
Create an Android application that saves student names and sections to Cloud Firestore, assigns sequential document IDs, and retrieves saved records.

## Features
- Pastel lavender and white student input screen.
- Required-field validation for student name and section.
- Firestore `students` collection with `Student-01`, `Student-02`, ... document IDs.
- Persistent counter stored in `counters/students_counter`.
- Firestore transaction commits the student record and counter update together.
- Student records screen displays document ID, name, and section.
- Loading, empty collection, and failure messages.

## Data structure
`students/Student-01`:
```json
{ "name": "Example Student", "section": "BSCS-7W" }
```
`counters/students_counter`:
```json
{ "lastId": 1 }
```

## Setup
1. Open this folder in Android Studio.
2. Use JDK 17 and allow Gradle sync to complete.
3. The app module uses package `com.example.studentcounter`.
4. `google-services.json` is supplied locally for this Firebase project. If it is missing, download your own Android config from Firebase Console and place it in the `app/` directory.
5. Ensure Cloud Firestore is enabled in Firebase Console.
6. Run the app on an emulator or Android device with internet access.

## Security
The Firebase config file is ignored by Git. Do not commit `google-services.json`, local.properties, signing keys, or credentials. For a classroom prototype, temporary Firestore test rules can be used while testing, but open test rules are insecure and must not be used in production. Replace them with authenticated, least-privilege rules before deployment.

## Screenshots
Add genuine screenshots from your running app and Firebase Console under `docs/screenshots/`, then embed them here. Do not use mock screenshots as implementation evidence.

## Testing checklist
- [ ] Save three different students and verify Student-01 through Student-03 in Firestore.
- [ ] Close and reopen the app, save another student, and verify Student-04.
- [ ] Open View Students and verify ID, name, and section.
- [ ] Submit empty name and/or section and verify that no record is saved.

## GitHub
Create your own repository for Assignment 04, push this complete source project, and paste the repository URL into the implementation report and course submission form.
