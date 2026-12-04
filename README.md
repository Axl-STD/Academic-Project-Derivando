<div align="center">

<img src="docs/icon.png" alt="Derivando icon" width="96">

# Derivando

**An Android derivative calculator with its own symbolic engine**

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![GeoGebra](https://img.shields.io/badge/GeoGebra-99F?style=for-the-badge)

</div>

## About

Type a function with the built-in math keyboard and Derivando returns its derivative using its own rule-based engine, with no external math library. The original function is then plotted with GeoGebra. The app UI is in Spanish.

## Screenshots

<table>
  <tr>
    <td><img src="docs/input.png" alt="Math keyboard with a polynomial" width="240"></td>
    <td><img src="docs/polynomial.png" alt="Derivative of a polynomial with its graph" width="240"></td>
    <td><img src="docs/trig.png" alt="Derivative of a trigonometric function with its graph" width="240"></td>
  </tr>
  <tr>
    <td align="center">Math keyboard</td>
    <td align="center">Polynomial</td>
    <td align="center">Trigonometric</td>
  </tr>
</table>

## Features

- 🧮 **Symbolic engine** that applies the power, product, quotient and chain rules.
- 📐 **Trigonometric and exponential functions:** sin, cos, tan, sec, csc, cot and e^x.
- ⌨️ **Custom math keyboard** with cursor controls.
- 📈 **Interactive graph** of the function, powered by GeoGebra (needs internet).
- ✅ **Unit tests** for the derivative engine with JUnit.

## Run locally

Open the project in Android Studio and run it on a device or emulator. Run the tests with:

```bash
./gradlew testDebugUnitTest
```

## Team

Team project for a university course. [Axl](https://github.com/Axl-STD) extended the derivative engine to handle more complex functions; the interface was built by the team.
