# NewsAPI

An Android news reader built with Jetpack Compose, Hilt, and NewsAPI.org.

## Tech stack

- Kotlin, Gradle (Kotlin DSL), AGP
- Jetpack Compose (Material 3) + Navigation Compose
- Hilt + KSP (dependency injection)
- Retrofit + OkHttp + Gson (networking)
- Room (local storage)
- Coil (image loading)
- JUnit, MockWebServer, Kotlin Coroutines Test, Espresso, Compose UI Test (testing)

## NewsAPI key

For local development, add this line to the root `local.properties` file:

```properties
NEWS_API_KEY=your_newsapi_key
```

Alternatively, set the `NEWS_API_KEY` environment variable before running Gradle. The app sends the key to NewsAPI in the `X-Api-Key` header. If it is missing, the Home screen shows a configuration error and does not make a request.

`local.properties` is ignored by Git. This prevents accidentally committing the key, but it does **not** make the key secret: values packaged into an Android APK can be extracted. Production apps should call NewsAPI through a server-side proxy or use a provider-approved restricted key.
