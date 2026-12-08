# OrçaFácil

A simple Android application for estimating service costs, built with Kotlin and XML layouts. Academic project for UC00609.

## Status

In development. The core flow works end to end; saved estimates are kept in memory only.

### Implemented

- **Splash screen** shown for two seconds at startup (`SplashActivity`), then the home screen opens.
- **Home screen** (`MainActivity`) with the list of saved estimates (newest first) in a `RecyclerView`, an empty-state message, and a button to create a new estimate.
- **Estimate form** (`OrcamentoActivity`) with service description, estimated hours, hourly rate and additional expenses. Validation: the description is required, hours and hourly rate must be greater than zero, expenses cannot be negative. A comma is accepted as the decimal separator.
- **Result screen** (`ResultadoActivity`) showing the itemised estimate: service cost, expenses and total. From here the user can go back and edit the values, or save the estimate to the list.
- **Calculation** (`calcularOrcamento` in `CalculadoraOrcamento.kt`): service cost = hours × hourly rate, plus expenses, with every value rounded to two decimals.
- **Remove an estimate** with a long press on a list item, after a confirmation dialog.

### Not implemented yet

- Persistence: estimates are lost when the app is closed (the list starts from sample data in `OrcamentoMock`).
- Editing an estimate that is already saved.
- Automated tests (the project only has the default example tests).

## Technologies

- Kotlin
- Android SDK (minSdk 23, targetSdk 37)
- XML layouts with ViewBinding
- RecyclerView, Material Components
- Android Studio

## Project structure

```
app/src/main/java/com/example/orcafacil/
├── views/       SplashActivity, MainActivity, OrcamentoActivity, ResultadoActivity
├── adapter/     OrcamentoAdapter (RecyclerView adapter for the list)
├── model/       Orcamento, DadosFormulario, ResultadoOrcamento
├── data/        OrcamentoMock (sample data for the list)
└── CalculadoraOrcamento.kt   estimate calculation and rounding
app/src/main/res/layout/      XML layouts for the four screens and the list item
```
