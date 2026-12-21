# SignSpeak

**An Android app that recognises sign language through the phone camera and turns it into text and speech.**

SignSpeak finds your hand with the camera, uses a small machine learning model to decide which sign you are making, and shows the word on screen. It can read the sentence aloud, save it to a history, and teach you the signs. The model runs on the phone, so recognition works **offline**.

It currently recognises **15 American Sign Language (ASL) words**.

---

## Features

- **Live translation:** point the camera at a sign and see the word appear.
- **Hand skeleton overlay:** the detected hand points are drawn over the camera preview.
- **Sentence builder:** recognised words form a sentence. Delete the last word or clear everything.
- **Text-to-speech:** the app reads the sentence aloud, with adjustable speed and pitch.
- **Translation history:** save sentences and review them later (stored on the phone).
- **Learn Signs:** browse all 15 signs with search, categories, step-by-step instructions and pictures.
- **Onboarding, Help and About:** a short first-time introduction, expandable FAQ, and app information.
- **Light and dark mode.**

## Supported words

| Category | Words |
|---|---|
| Greetings | hello, bye, thankyou, please, morning, night |
| Answers | yes, no, fine |
| Questions | where, who, why |
| Needs | wait, hungry, water |

---

## How it works

```
Camera (CameraX)
      |
      v
MediaPipe Hand Landmarker  ->  21 hand points per hand (x, y, z)
      |
      v
Last 2 seconds of frames   ->  30 frames picked evenly
      |
      v
Feature builder            ->  262 numbers per frame
      |
      v
TensorFlow Lite model      ->  probability for each of the 15 words
      |
      v
Prediction smoother        ->  accepts a word only if stable and confident
      |
      v
Sentence on screen  ->  Speak / Save to history
```

The app predicts about every 200 ms. A word is accepted only after the same word is predicted 4 times in a row with at least 60% confidence, and a sign must be released before the same word can repeat.

---

## The machine learning part

**Problem type:** supervised learning, multi-class classification (15 classes).

### Dataset
- **Google - Isolated Sign Language Recognition** (Kaggle competition, based on PopSign). It contains hand, face and body landmarks extracted with MediaPipe.
- The full dataset has 250 signs and about 94,000 recordings. We used **15 words, 5,611 recordings from 21 signers**.
- We did not collect the data ourselves.

### Features (262 numbers per frame)
- Each hand's 21 points are measured **relative to the wrist** and divided by the hand size, so distance from the camera does not matter.
- The wrist position and a "hand visible" flag are kept.
- The hand visible in more frames is placed first (dominant hand), so left and right hand do not matter.
- The **speed of movement** between frames is added.
- Every recording is reduced to exactly **30 frames**.

### Model
- A small **1D Convolutional Neural Network**: three convolution blocks (64, 96 and 128 filters) with batch normalisation, ReLU and pooling, then dropout, a dense layer, and a softmax output of 15 values.
- Trained with the Adam optimizer and sparse categorical cross-entropy loss, with early stopping.
- About 270 thousand parameters. Exported to **TensorFlow Lite** (about 1 MB).

### Training and evaluation
- Trained in a **Kaggle Notebook** (the notebook is not part of this repository).
- **Split by signer, not at random:** 15 signers for training (4,015 recordings), 3 for validation (802) and 3 for testing (794). The test signers were never seen during training.
- **Augmentation:** mirrored copies, small rotations, size changes and shifts (about 24,000 training samples).
- The Kotlin feature code was checked against the Python code with a unit test (`SignFeatureBuilderParityTest`).

### Results (3 unseen test signers)

| Model version | Test accuracy |
|---|---|
| First 1D CNN | 78.1% |
| With augmentation | 79.2% |
| With augmentation and velocity (**final**) | **80.2%** |

Random guessing would give about 7%.

| Word | Accuracy | Word | Accuracy |
|---|---|---|---|
| where | 93% | please | 77% |
| why | 92% | morning | 76% |
| hello | 91% | fine | 74% |
| who | 89% | night | 73% |
| no | 84% | wait | 70% |
| yes | 83% | thankyou | 69% |
| water | 83% | bye | 66% |
| hungry | 79% | | |

---

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Camera | CameraX |
| Hand detection | MediaPipe Hand Landmarker |
| Model runtime | LiteRT (TensorFlow Lite) |
| Local storage | Room database, SharedPreferences |
| Navigation | Navigation Compose |
| Speech | Android TextToSpeech |
| Build | Gradle, KSP |

---

## Project structure

```
app/src/main/
  assets/                     asl15_vel.tflite, labels.txt, hand_landmarker.task
  java/com/signspeak/app/
    MainActivity.kt           app entry, theme and settings
    SignSpeakApp.kt           creates the database and repository
    ml/                       SignClassifier, TfliteSignClassifier, SignFeatureBuilder,
                              PredictionSmoother, RawFrame
    data/                     local/ (Room, preferences), model/ (sign list), repository/
    navigation/               Routes and AppNavHost
    ui/                       components/, screens/, theme/, viewmodel/
  res/drawable/               sign pictures and launcher icon
app/src/test/                 SignFeatureBuilderParityTest and its sample data
```

---

## Getting started

**Requirements**
- Android Studio (a recent version) with Android SDK 37 installed
- An Android phone running **Android 8.0 (API 26) or newer**, with a camera. A real phone is recommended for testing the camera.

**Run the app**
1. Clone the repository: `git clone https://github.com/toobazainab1/SignSpeak.git`
2. Open the folder in Android Studio and let Gradle sync.
3. Connect a phone with USB debugging turned on, select it, and press **Run**.
4. Allow the **camera** permission when the app asks.

**Tips for good recognition**
- Use good light and a plain background.
- Keep your hand fully inside the frame.
- Hold each sign steady for one to two seconds.

**Installing the APK directly**
The app is shared as an APK file for demonstration. On the phone, open the file and allow "Install unknown apps" for the app you opened it from. If an older debug version is installed, uninstall it first, because the signing keys differ.

---

## Limitations

- Recognises only **15 isolated words**, not full continuous sentences.
- It is **ASL**, not Pakistan Sign Language (PSL).
- Trained on data from other cameras and signers, so accuracy on a new phone and person can be lower than 80%.
- Poor light, a busy background or a hand partly outside the frame reduce accuracy.
- Similar signs can be confused (for example bye and hello).

## Future work

- Add Pakistan Sign Language (PSL) words.
- Add more words and our own recordings from many signers.
- Use body position as an extra input.
- Tune the time window and smoothing on more devices.

---

## Team

| Name | Contribution |
|---|---|
| Tooba Zainab | Team lead: project foundation, ML pipeline, onboarding, home and Learn Signs screens, integration and release |
| Tayyaba Sadaqat | Camera, hand detection and the Translate screen |
| Eman Fatima | History, Settings, Help and About screens |
| Rabia Basri | Team member |

Built as a group project for the **Mobile Application Development** course at the International Islamic University Islamabad (IIUI).

## Acknowledgements and credits

- Dataset: **Google - Isolated Sign Language Recognition**, Kaggle (based on PopSign).
- Hand tracking: **MediaPipe Hand Landmarker** by Google.
- Model runtime: **LiteRT / TensorFlow Lite** by Google.
- Sign pictures: [add the source name and link here].
