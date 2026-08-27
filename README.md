# English 3 Primary — Prototype

Android prototype for Grade 3 Primary English learning.

## Included
- Student profile: first name, last name, age
- Pre-Sequence with 3 lessons
- The Alphabet with letter-name text-to-speech
- Capital & small letter matching
- Classroom Instructions with audio and quiz
- Introducing Myself personalized from the student profile
- Basic progress screen
- GitHub Actions workflow that builds a debug APK and uploads it as an artifact

## GitHub
Upload the entire repository, then open **Actions → Build Android APK**. A push to `main` also starts the workflow.

## Notes
This is a functional prototype. Audio currently uses Android Text-to-Speech so no external audio files are required. Human-recorded audio can be added later under `app/src/main/res/raw/`.
