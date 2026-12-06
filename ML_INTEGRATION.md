# ML integration notes

## Dependency (app/build.gradle.kts, inside dependencies { })
    implementation("com.google.ai.edge.litert:litert:1.4.2")

## Files to copy (app/src/main/java/com/signspeak/app/ml/)
SignClassifier.kt (replaces old one), FakeSignClassifier.kt (replaces old one),
RawFrame.kt, SignFeatureBuilder.kt, TfliteSignClassifier.kt, PredictionSmoother.kt

## For Tayyaba (Translate screen)
Create once:      val classifier: SignClassifier = TfliteSignClassifier(context)
                  (use FakeSignClassifier() while testing without the model)
                  val smoother = PredictionSmoother()
Every camera frame, after MediaPipe Hand Landmarker returns a result:
  - for each detected hand, read handedness (result.handedness()[i][0].categoryName(): "Left" or "Right")
  - build a FloatArray(63): x, y, z of landmark 0, then landmark 1, ... landmark 20
    (use result.landmarks()[i], values exactly as MediaPipe gives them: no pixel conversion, no flipping)
  - classifier.addFrame(left, right, System.currentTimeMillis())   // null for a hand that is not visible
Every ~200 ms:
  - val prediction = classifier.predict()
  - val word = smoother.update(prediction, System.currentTimeMillis())
  - if (word != null) append it to the sentence
When the user taps Clear:  classifier.reset(); smoother.reset()
Make sure the hand landmarks are upright: pass the camera image rotation to MediaPipe.
