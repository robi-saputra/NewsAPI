# NewsAPI

An Android news reader built with Jetpack Compose, Hilt, and NewsAPI.org.

## NewsAPI key

For local development, add this line to the root `local.properties` file:

```properties
NEWS_API_KEY=your_newsapi_key
```

Alternatively, set the `NEWS_API_KEY` environment variable before running Gradle. The app sends the key to NewsAPI in the `X-Api-Key` header. If it is missing, the Home screen shows a configuration error and does not make a request.

`local.properties` is ignored by Git. This prevents accidentally committing the key, but it does **not** make the key secret: values packaged into an Android APK can be extracted. Production apps should call NewsAPI through a server-side proxy or use a provider-approved restricted key.
