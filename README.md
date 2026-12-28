# OrçaFácil

An Android application for estimating the cost of a service, built with Kotlin and XML layouts. Each user has an account and their own list of saved estimates, stored in the cloud. Academic project for UC00609.

## Features

- **Splash screen** shown for two seconds at startup (`SplashActivity`). It opens the estimate list if there is a saved session, or the login screen otherwise.
- **Accounts** (Firebase Authentication, email and password):
  - registration with password confirmation (`RegistoActivity`);
  - login (`LoginActivity`), with the session kept between app launches;
  - password recovery by email (`RecuperarPasswordActivity`);
  - sign out, with a confirmation dialog.
- **Estimate list** (`MainActivity`) in a `RecyclerView`, newest first, updated in real time from Firestore, with an empty-state message.
- **Estimate form** (`OrcamentoActivity`): service description, estimated hours, hourly rate and additional expenses. The description is required, hours and hourly rate must be greater than zero, expenses cannot be negative, and a comma is accepted as the decimal separator.
- **Result screen** (`ResultadoActivity`) with the itemised estimate (service cost, expenses and total). From here the user can go back and edit the values, or save the estimate.
- **Calculation** (`calcularOrcamento`): service cost = hours × hourly rate, plus expenses, with every value rounded to two decimals.
- **Edit** a saved estimate with a tap, and **remove** it with a long press followed by a confirmation.
- Material 3 design with a custom colour palette (light and dark themes) and an app icon.

## Technologies

- Kotlin
- Android SDK (minSdk 24, targetSdk 37)
- XML layouts with ViewBinding
- Material Components 3, RecyclerView
- Firebase Authentication and Cloud Firestore
- Gradle with a version catalog (Android Gradle Plugin 9.5)
- Android Studio

## Project structure

```
app/src/main/java/com/example/orcafacil/
├── views/       SplashActivity, LoginActivity, RegistoActivity, RecuperarPasswordActivity,
│                MainActivity, OrcamentoActivity, ResultadoActivity
├── adapter/     OrcamentoAdapter (RecyclerView adapter for the list)
├── model/       Orcamento, DadosFormulario, ResultadoOrcamento
├── data/        OrcamentoRepository (all Firestore access)
└── CalculadoraOrcamento.kt   estimate calculation and rounding
app/src/main/res/             layouts, strings, colours, themes and icons
```

## Data model

Each user's estimates are stored in Firestore under `utilizadores/{uid}/orcamentos/{id}`:

| Field          | Type   | Description                                  |
|----------------|--------|----------------------------------------------|
| `descricao`    | string | service description                          |
| `horas`        | number | estimated hours                              |
| `precoHora`    | number | hourly rate (€)                              |
| `despesas`     | number | additional expenses (€)                      |
| `custoServico` | number | hours × hourly rate (€)                      |
| `total`        | number | service cost plus expenses (€)               |
| `criadoEm`     | number | creation time in milliseconds, used to sort  |

## Running the project

The Firebase configuration file is not in the repository (it is listed in `.gitignore`), so you need your own Firebase project:

1. In the [Firebase console](https://console.firebase.google.com), create a project.
2. Add an Android app using the package name `com.alvaromonteiro.orcafacil` and download `google-services.json` into the `app/` folder.
3. Under **Authentication → Sign-in method**, enable **Email/Password**.
4. Under **Firestore Database**, create a database and publish these security rules, so each user can only read and write their own estimates:

   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /utilizadores/{uid}/orcamentos/{orcamentoId} {
         allow read, write: if request.auth != null && request.auth.uid == uid;
       }
     }
   }
   ```

5. Open the project in Android Studio and run it on an emulator or device with Android 7.0 (API 24) or later.

## Known limitations

- There are no automated tests yet (the project only has the default example tests); the app was tested manually.
- The list is refreshed with `notifyDataSetChanged()`, so items change without animation.
