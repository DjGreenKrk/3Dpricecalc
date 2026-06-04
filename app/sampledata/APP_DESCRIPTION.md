# 3D Price Calc

## Purpose

This application is a proof-of-concept created in Google AppSheet.

The app calculates 3D printing costs for projects based on:

* filament usage,
* material usage,
* electricity cost,
* printer amortization,
* print duration.

The goal is to recreate this app in Android Studio as a native Android application.

---

# Main sections

## Projects

Stores printable projects.

Each project contains:

* name,
* print time,
* image,
* used filaments,
* used materials,
* electricity cost,
* total print cost.

Projects can contain multiple filament entries and multiple material entries.

---

## Filaments

Stores filament spools.

Each filament contains:

* spool name,
* spool price,
* spool weight,
* calculated price per kg.

Projects reference filaments with:

* used filament weight in grams,
* calculated filament cost.

---

## Materials

Stores additional materials used in projects.

Example:

* screws,
* inserts,
* magnets,
* accessories.

Projects can reference multiple materials.

---

## Other Costs

Stores additional global costs.

Example:

* printer amortization per hour.

---

## Electricity

Stores electricity pricing.

Used to calculate electricity cost based on print duration.

---

# Relationships

## Project -> FilamentUsage -> Filament

Many-to-many relationship.

A project may use many filaments.
A filament may be used in many projects.

FilamentUsage contains:

* projectId
* filamentId
* usedWeightGrams
* calculatedCost

---

## Project -> MaterialUsage -> Material

Many-to-many relationship.

MaterialUsage contains:

* projectId
* materialId
* quantity
* calculatedCost

---

# UI requirements

Dark UI.
Green accent color.
Card-based layout.

The original AppSheet UI is only a visual reference.
Do not copy it literally.

---

# Technical expectations

Use:

* Kotlin
* Jetpack Compose
* Room database
* MVVM architecture

Prepare the app for future synchronization with cloud backend.

---

# Notes

The Excel file contains the original AppSheet database tables.

The screenshots show:

* list views,
* detail views,
* edit forms,
* navigation structure,
* relations between entities.
