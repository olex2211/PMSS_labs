Application: Emergency Flashlight
Student: Oleksandr Posatskyi
Variant: 16

## Lab 7 Firebase configuration

To enable cloud sync, set the project's Firebase client API key as `pmss.firebaseApiKey` in
`emergency-flashlight/local.properties` or set the `PMSS_FIREBASE_API_KEY` environment variable
before running Gradle. The key must allow Identity Toolkit API and Token Service API.
Without a configured key, local features remain available and cloud requests fail without
contacting Firebase.
