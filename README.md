Stripped Pokemon List is a modular Android application built as a technical exercise focused on scalable architecture, clean code, testability, and separation of concerns.

The application consumes the PokeAPI and displays a paginated list of Pokémon using a layered architecture divided into app, features, domain, data, network, and common modules.

The project uses Kotlin Coroutines and Flow for reactive data handling, Koin for dependency injection, Retrofit and Moshi for networking and serialization, Glide for image loading, ViewBinding with XML layouts, and unit tests for domain and data-layer behavior.

The architecture is designed so that presentation, business logic, networking, and data access remain independent and replaceable, making the application easier to test, maintain, and evolve.

- Kotlin
- MVVM
- Clean Architecture
- Multi-module architecture
- Kotlin Coroutines
- Flow / StateFlow
- Koin
- Retrofit
- OkHttp
- Moshi
- Glide
- RecyclerView / ListAdapter / DiffUtil
- ViewBinding
- XML
- Edge-to-edge UI
- Unit Testing
- Mockito