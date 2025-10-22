# Gusto – Recipes Desktop Application

Gusto is a **desktop application for managing recipes**. It allows users to browse, track, and organize recipes, ingredients, and their nutritional information. The application uses a **layered architecture** in Java with **Swing** for the user interface and supports data persistence, filtering, and statistics.

---

## Features

- **Recipe Management**
  - Insert, update, and delete recipes
  - Assign recipes to categories
  - View recipes based on filters (e.g., category, nutritional value)

- **Category Management**
  - Insert, update, and delete categories
  - Assign categories to recipes

- **Ingredient Management**
  - Insert, update, and delete ingredients
  - Track nutritional information (calories, macros, etc.)
  - Assign ingredients to recipes with **custom units** (grams, milliliters, cups, etc.) and amounts

- **Custom Units**
  - Define and manage custom units for ingredients
  - Assign appropriate units to recipe ingredients

- **Statistics**
  - View nutritional statistics for recipes
  - Track total calories, macros, and other nutritional information

- **Data Import/Export**
  - Export recipe and ingredient data
  - Import data back into the application

---

## Architecture

The project follows a **layered architecture**, separating responsibilities into:

- **Presentation Layer**
  - Swing GUI
  - MigLayout for flexible UI layouts
  - FlatLaf for modern look and feel

- **Service Layer**
  - Business logic for recipes, categories, ingredients, and units
  - Data validation using **Jakarta Validation** and **Hibernate Validator**

- **Data Layer**
  - H2 in-memory database for persistence
  - DAO/Repository pattern for CRUD operations

---

## Technologies Used

- **Java 21**
- **Swing** for desktop UI
- **MigLayout** for layout management
- **FlatLaf** for modern look and feel
- **H2 Database** for embedded data storage
- **MapStruct** for object mapping between layers
- **Spring Context** for dependency injection
- **Jakarta Validation & Hibernate Validator** for validating inputs
- **Jackson Databind** for JSON serialization/deserialization
- **JUnit 5**, **TestNG**, **AssertJ**, **Mockito** for unit testing
- **SLF4J** for logging
- **Result4j** for functional-style result handling
