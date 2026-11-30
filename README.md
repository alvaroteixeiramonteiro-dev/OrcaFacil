# OrçaFácil

A simple Android application for estimating service costs, built with Kotlin and XML layouts.

## Status

In development — academic project for UC00609.

### Implemented

- Home screen with a button that opens the estimate form (`MainActivity`).
- Estimate form (`OrcamentoActivity`) with service description, estimated hours, hourly rate and additional expenses.
- Input validation on the form: the description is required, hours and hourly rate must be greater than zero, and expenses cannot be negative. A comma is accepted as the decimal separator.
- Calculation function (`calcularOrcamento` in `CalculadoraOrcamento.kt`): service cost = hours × hourly rate, plus expenses, with every value rounded to two decimals.

### Not implemented yet

- The calculation is not connected to the form: the Calculate button validates the inputs but does not call `calcularOrcamento` or show a result.
- Itemized estimate screen.
- Editing the entered values or starting a new estimate.
- Splash screen at startup.
- Automated tests (the project only has the default example test).

## Technologies

- Kotlin
- Android SDK
- XML layouts with ViewBinding
- Android Studio

## Project structure

- `MainActivity.kt` — home screen and navigation to the form.
- `OrcamentoActivity.kt` — estimate form and input validation.
- `CalculadoraOrcamento.kt` — estimate calculation and rounding.
- `app/src/main/res/layout/` — XML layouts for both screens.
