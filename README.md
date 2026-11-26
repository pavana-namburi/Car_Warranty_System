# Car Warranty Management System

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Database](https://img.shields.io/badge/MySQL-8.x-blue.svg)](https://www.mysql.com/)
[![Build](https://img.shields.io/badge/Build-Maven-red.svg)](https://maven.apache.org/)

A robust, enterprise-grade RESTful backend application built with **Spring Boot 4.1.2** and **Java 21** to automate and manage the end-to-end lifecycle of automobile warranties. The system provides automated basic warranty provisioning for new vehicles, mileage and age-based expiration tracking, dynamic multi-tier extended warranty pricing with surcharge engines, strict eligibility verification, policy purchasing, and instant certificate issuance.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. Key Features](#2-key-features)
- [3. Technology Stack](#3-technology-stack)
- [4. System Architecture](#4-system-architecture)
- [5. Project Structure](#5-project-structure)
- [6. Database Design & Data Model](#6-database-design--data-model)
- [7. Core Business Workflows](#7-core-business-workflows)
- [8. API Documentation](#8-api-documentation)
  - [Vehicle Management Endpoints (`/vehicle`)](#vehicle-management-endpoints-vehicle)
  - [Warranty Configuration Endpoints (`/warrantyconfiguration`)](#warranty-configuration-endpoints-warrantyconfiguration)
  - [Warranty Purchase & Pricing Endpoints (`/warrantypurchase`)](#warranty-purchase--pricing-endpoints-warrantypurchase)
- [9. Configuration and Setup](#9-configuration-and-setup)
  - [Prerequisites](#prerequisites)
  - [Database Setup & Schema DDL](#database-setup--schema-ddl)
  - [Configuration Properties & Environment Variables](#configuration-properties--environment-variables)
  - [Build and Execution](#build-and-execution)
- [10. Testing](#10-testing)
- [11. Future Enhancements](#11-future-enhancements)
- [12. Note](#12-note)
- [13. Author](#13-author)

---

## 1. Project Overview

### Problem Statement
Vehicle dealerships and warranty providers often struggle with manual, error-prone processes when calculating extended warranty costs, validating vehicle eligibility, tracking factory warranty expirations, and administering policy certificates. Determining policy costs involves complex, interdependent variables:
- Distinguishing between **New Vehicles** (which receive factory basic warranty) and **Used Vehicles** (which have no factory warranty and are restricted to limited coverage).
- Tracking dual-limit expiration conditions (e.g., 24 months or 50,000 km, whichever occurs first).
- Calculating dynamic surcharges depending on whether the customer purchases an extended warranty while the factory basic warranty is still active, after it has expired, or for a used car.
- Eliminating overlapping coverage periods and preventing customers from purchasing lower-tier plans after having held higher-tier plans.

### Solution & Purpose
The **Car Warranty Management System** delivers a centralized REST API service designed to:
1. **Automate Factory Basic Warranties**: Automatically initialize and attach a 24-month / 50,000 km basic warranty to every newly registered vehicle.
2. **Track Odometer & Expiry in Real Time**: Continuously monitor vehicle age and odometer readings, automatically transitioning warranty statuses between `Active` and `Expired` when limits are reached.
3. **Enforce Policy Eligibility Matrices**: Restrict used vehicles exclusively to engine-only (Limited) coverage while granting new vehicles access to both Limited and Comprehensive policies; restrict re-purchasing to upgraded tiers only.
4. **Compute Rule-Driven Pricing & Surcharges**: Implement mathematical pricing formulas accounting for plan base price, coverage type multipliers (e.g., 1.20x for Comprehensive), and bracketed age/mileage surcharges (5% to 15%).
5. **Manage Extended Warranty Policy Purchases & Certificates**: Seamlessly sequence policy start dates (day after basic warranty expires or day after previous policy terminates), record pricing audits, and issue unique warranty certificates.

---

## 2. Key Features

- **Automated Basic Warranty Allocation**: Newly registered vehicles (`vehicleTypeId = 1`) automatically receive a linked basic warranty record configured for 24 months or 50,000 km (whichever occurs first).
- **Dual-Limit Expiration Monitoring**: Basic warranties expire automatically whenever either the calendar duration (24 months) or mileage threshold (50,000 km) is exceeded.
- **Odometer Progression Engine**: Validates that new odometer readings never regress (`newReading >= currentKm`) and recalculates basic warranty validity upon every update.
- **Master Configuration Management**: Catalog endpoints expose active vehicle categories, warranty coverage types (with pricing multipliers), and tiered extended warranty plans.
- **Dynamic Multi-Tier Surcharge Calculation**:
  - **During Basic Warranty (`DURING_BASIC`)**: Scaled surcharges (5%, 7%, 9%, 12%) based on vehicle age (1–24 months) and mileage (up to 49,999 km).
  - **After Basic Warranty (`AFTER_BASIC`)**: Flat 15% surcharge applied once the factory warranty expires.
  - **Used Cars (`USED`)**: Flat 8% surcharge for all used car extended warranty purchases.
- **Coverage Type Pricing**: Supports *Limited* (1.00x multiplier) and *Comprehensive* (1.20x multiplier, new cars only) coverage tiers.
- **Anti-Downgrade & Plan Eligibility Safeguards**: Validates customer purchase history to ensure customers cannot downgrade or re-purchase a tier lower than or equal to their previously purchased plan.
- **Contiguous Warranty Scheduling**: Automatically schedules extended warranty start dates to begin seamlessly on the day following the expiration of the previous warranty period, avoiding overlapping or gap periods.
- **Unique Certificate Generation**: Generates and links a unique alphanumeric certificate tracking code upon successful extended warranty purchase.
- **Centralized Error Handling**: A Spring `@ControllerAdvice` component intercepts runtime exceptions and provides consistent, structured JSON error payloads.

---

## 3. Technology Stack

| Layer / Component | Technology / Library | Version | Description |
| :--- | :--- | :--- | :--- |
| **Language** | Java (JDK) | `21` | Modern LTS Java runtime with enhanced switch semantics and pattern matching |
| **Framework** | Spring Boot | `4.1.2` | Core backend framework (`spring-boot-starter-parent:4.1.2`) |
| **Web Framework** | Spring MVC | `4.1.2` | RESTful API controllers (`spring-boot-starter-webmvc`) |
| **Persistence / ORM** | JPA / Hibernate | `6.x` | JPA abstraction layer (`spring-boot-starter-data-jpa`) |
| **Persistence Access** | JPA `EntityManager` | - | Direct persistence context execution via Repository DAO implementations |
| **Database** | MySQL | `8.x` | Relational database management system |
| **Database Driver** | MySQL Connector/J | `9.x` | JDBC driver (`com.mysql:mysql-connector-j`) |
| **Code Generation** | Project Lombok | `1.18.x` | Eliminates boilerplate (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@ToString`) |
| **Build Tool** | Apache Maven | `3.9+` | Build automation, dependency management, and compilation wrapper (`mvnw`) |
| **Testing** | JUnit 5 & Spring Test | - | Context loading tests (`spring-boot-starter-data-jpa-test`, `webmvc-test`) |
| **Developer Tools** | Spring Boot DevTools | `4.1.2` | Hot reloading and development enhancements |

---

## 4. System Architecture

The Car Warranty Management System follows an enterprise **Layered (N-Tier) Architecture** with strict separation of concerns:

```
[ HTTP Client / Frontend ]
          │
          ▼
┌────────────────────────────────────────────────────────┐
│               REST Controller Layer                    │
│  - VehicleController                                   │
│  - WarrantyConfigurationController                     │
│  - WarrantyPurchaseController                          │
│  - GlobalExceptionHandler (@ControllerAdvice)          │
└──────────────────────────┬─────────────────────────────┘
                           │ DTOs (Request / Response)
                           ▼
┌────────────────────────────────────────────────────────┐
│                   Service Layer                        │
│  - VehicleService / VehicleServiceImpl                 │
│  - WarrantyConfigurationService / Impl                 │
│  - WarrantyPurchaseService / Impl                      │
│  (Business Logic, Transaction Boundaries, Math Engine) │
└──────────────────────────┬─────────────────────────────┘
                           │ Domain Entities
                           ▼
┌────────────────────────────────────────────────────────┐
│             DAO / Persistence Layer                    │
│  - VehicleDao / VehicleDaoImpl                         │
│  - WarrantyConfigurationDao / Impl                     │
│  - WarrantyPurchaseDao / Impl                          │
│  (JPA EntityManager, JPQL Queries, Entity Persistence) │
└──────────────────────────┬─────────────────────────────┘
                           │ JDBC / SQL
                           ▼
┌────────────────────────────────────────────────────────┐
│                   Database Layer                       │
│                     MySQL 8.x                          │
│            (`vehicle_warranty_db`)                     │
└────────────────────────────────────────────────────────┘
```

### Layer Responsibilities
1. **Controller Layer (`com.cws.carwarrantysystem.controller`)**: Exposes REST endpoints, validates incoming HTTP requests, maps incoming payloads to DTOs, and returns standardized `ResponseEntity` objects with appropriate HTTP status codes (`200 OK`, `201 CREATED`, `400 BAD_REQUEST`, `404 NOT_FOUND`).
2. **Service Layer (`com.cws.carwarrantysystem.service.impl`)**: Houses core domain logic, manages declarative transactions (`@Transactional`), enforces business rules (mileage checks, purchase date validations, contiguous date math), and computes multi-tiered pricing formulas.
3. **Data Access Layer / DAO (`com.cws.carwarrantysystem.dao.impl`)**: Manages database persistence using injected JPA `EntityManager` instances (`@PersistenceContext`), executing type-safe JPQL queries and persisting entities.
4. **Domain Entity Layer (`com.cws.carwarrantysystem.entity`)**: Defines JPA object-relational mappings for tables, foreign key joins (`@OneToOne`, `@ManyToOne`, `@OneToMany`), and cascade behavior.
5. **Cross-Cutting Concerns (`com.cws.carwarrantysystem.config`)**: `GlobalExceptionHandler` captures unhandled exceptions across all controllers and formats them into consistent error responses.

### Architectural Interaction Diagram

```mermaid
flowchart TD
    subgraph ClientLayer["Client Layer"]
        Client["HTTP REST Client"]
    end

    subgraph PresentationLayer["Presentation Layer (Controllers)"]
        VC["VehicleController"]
        WCC["WarrantyConfigurationController"]
        WPC["WarrantyPurchaseController"]
        GEH["GlobalExceptionHandler"]
    end

    subgraph ServiceLayer["Service Layer (Business Logic)"]
        VS["VehicleServiceImpl"]
        WCS["WarrantyConfigurationServiceImpl"]
        WPS["WarrantyPurchaseServiceImpl"]
    end

    subgraph DAOLayer["Data Access Layer (DAO / EntityManager)"]
        VD["VehicleDaoImpl"]
        WCD["WarrantyConfigurationDaoImpl"]
        WPD["WarrantyPurchaseDaoImpl"]
        EM["JPA EntityManager"]
    end

    subgraph DatabaseLayer["Database Layer (MySQL)"]
        DB[("vehicle_warranty_db")]
    end

    Client -->|/vehicle/*| VC
    Client -->|/warrantyconfiguration/*| WCC
    Client -->|/warrantypurchase/*| WPC

    VC --> VS
    WCC --> WCS
    WPC --> WPS
    WPC --> VS
    WPS --> VS
    WPS --> WCS

    VS --> VD
    VS --> WCD
    WCS --> WCD
    WPS --> WPD
    WPS --> VD
    WPS --> WCD

    VD --> EM
    WCD --> EM
    WPD --> EM
    EM --> DB

    VC -.->|Catches Exceptions| GEH
    WCC -.->|Catches Exceptions| GEH
    WPC -.->|Catches Exceptions| GEH
```

---

## 5. Project Structure

```
car-warranty-system/
├── BRD/
│   └── warranty system.docx         # Original Business Requirements Document
├── src/
│   ├── main/
│   │   ├── java/com/cws/carwarrantysystem/
│   │   │   ├── CarWarrantySystemApplication.java    # Spring Boot Main Entry Point
│   │   │   ├── config/
│   │   │   │   └── GlobalExceptionHandler.java      # Centralized @ControllerAdvice error handler
│   │   │   ├── controller/
│   │   │   │   ├── VehicleController.java               # Vehicle onboarding, odometer, basic warranty APIs
│   │   │   │   ├── WarrantyConfigurationController.java # Master catalog & plan query APIs
│   │   │   │   └── WarrantyPurchaseController.java      # Eligibility, pricing, and purchase APIs
│   │   │   ├── dao/
│   │   │   │   ├── VehicleDao.java                      # Vehicle data access interface
│   │   │   │   ├── WarrantyConfigurationDao.java        # Configuration catalog data access interface
│   │   │   │   ├── WarrantyPurchaseDao.java             # Purchase & surcharge data access interface
│   │   │   │   └── impl/
│   │   │   │       ├── VehicleDaoImpl.java                  # JPA EntityManager implementation
│   │   │   │       ├── WarrantyConfigurationDaoImpl.java    # JPA EntityManager implementation
│   │   │   │       └── WarrantyPurchaseDaoImpl.java         # JPA EntityManager implementation
│   │   │   ├── dto/
│   │   │   │   ├── EligibleWarrantiesDto.java           # Container for eligible plans and warranty types
│   │   │   │   ├── ExtendedWarrantyPlanDto.java         # Extended warranty plan representation
│   │   │   │   ├── VehicleBasicWarrantyDto.java         # Basic warranty detail representation
│   │   │   │   ├── VehicleTypeDto.java                  # Vehicle type representation
│   │   │   │   ├── WarrantyTypeDto.java                 # Warranty coverage type representation
│   │   │   │   ├── request/
│   │   │   │   │   ├── VehicleDetailsRequest.java           # Payload for adding a new vehicle
│   │   │   │   │   ├── WarrantyEligibilityRequest.java      # Payload for checking warranty eligibility
│   │   │   │   │   ├── WarrantyPricingRequest.java          # Payload for requesting pricing quote
│   │   │   │   │   └── WarrantyPurchaseRequest.java         # Payload for executing warranty purchase
│   │   │   │   └── response/
│   │   │   │       ├── BasicWarrantyStatusResponse.java     # Basic warranty remaining months/KM status
│   │   │   │       ├── VehicleDetailsResponse.java          # Full vehicle details response
│   │   │   │       ├── WarrantyCertificateResponse.java     # Issued certificate details
│   │   │   │       ├── WarrantyEligibilityResponse.java     # Detailed eligibility & surcharge breakdown
│   │   │   │       ├── WarrantyPricingResponse.java         # Detailed price calculation breakdown
│   │   │   │       ├── WarrantyPurchasePricingResponse.java # Persisted purchase pricing breakdown
│   │   │   │       └── WarrantyPurchaseResponse.java        # Purchase transaction confirmation response
│   │   │   ├── entity/
│   │   │   │   ├── BasicWarranty.java               # Master config for basic warranty terms
│   │   │   │   ├── ExtendedWarrantyPlan.java        # Master config for extended warranty tiers
│   │   │   │   ├── SurchargeRule.java               # Rule matrix for age/KM surcharges
│   │   │   │   ├── VehicleBasicWarranty.java        # Active basic warranty instance per vehicle
│   │   │   │   ├── VehicleDetails.java              # Vehicle profile and customer details
│   │   │   │   ├── VehicleType.java                 # Vehicle category (New / Used)
│   │   │   │   ├── WarrantyCertificate.java         # Policy certificate entity
│   │   │   │   ├── WarrantyPlanEligibility.java     # Vehicle Type to Plan to Coverage mapping
│   │   │   │   ├── WarrantyPurchase.java            # Extended warranty purchase transaction
│   │   │   │   ├── WarrantyPurchasePricing.java     # Detailed pricing record per purchase
│   │   │   │   └── WarrantyType.java                # Coverage category (Limited / Comprehensive)
│   │   │   ├── enums/
│   │   │   │   └── RuleType.java                    # Surcharge rule discriminator (DURING_BASIC, AFTER_BASIC, USED)
│   │   │   └── service/
│   │   │       ├── VehicleService.java                  # Vehicle management contract
│   │   │       ├── WarrantyConfigurationService.java    # Master catalog contract
│   │   │       ├── WarrantyPurchaseService.java         # Purchase and pricing contract
│   │   │       └── impl/
│   │   │           ├── VehicleServiceImpl.java              # Implementation of vehicle operations
│   │   │           ├── WarrantyConfigurationServiceImpl.java# Implementation of catalog queries
│   │   │           └── WarrantyPurchaseServiceImpl.java     # Implementation of pricing & purchasing
│   │   └── resources/
│   │       ├── application.properties               # Application & DataSource configuration
│   │       ├── static/                              # Static web assets placeholder
│   │       └── templates/                           # View templates placeholder
│   └── test/
│       └── java/com/cws/carwarrantysystem/
│           └── CarWarrantySystemApplicationTests.java # Context loading integration test
├── pom.xml                                          # Maven project descriptor
├── mvnw                                             # Linux/macOS Maven wrapper script
├── mvnw.cmd                                         # Windows Maven wrapper script
└── README.md                                        # System documentation
```

---

## 6. Database Design & Data Model

The database model separates **Master Configuration Tables** (defining default terms, prices, multipliers, and rules) from **Operational Transaction Tables** (tracking customer vehicles, active warranties, pricing snapshots, and issued certificates).

### Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    VEHICLE_TYPES ||--o{ VEHICLE_DETAILS : "categorizes"
    VEHICLE_TYPES ||--o{ BASIC_WARRANTY : "configures"
    VEHICLE_TYPES ||--o{ WARRANTY_PLAN_ELIGIBILITY : "qualifies"
    VEHICLE_TYPES ||--o{ SURCHARGE_RULES : "applies_to"

    VEHICLE_DETAILS ||--o| VEHICLE_BASIC_WARRANTIES : "receives"
    VEHICLE_DETAILS ||--o{ WARRANTY_PURCHASES : "purchases"

    BASIC_WARRANTY ||--o{ VEHICLE_BASIC_WARRANTIES : "defines_terms_for"

    EXTENDED_WARRANTY_PLANS ||--o{ WARRANTY_PLAN_ELIGIBILITY : "mapped_in"
    EXTENDED_WARRANTY_PLANS ||--o{ WARRANTY_PURCHASES : "selected_in"

    WARRANTY_TYPES ||--o{ WARRANTY_PLAN_ELIGIBILITY : "mapped_in"
    WARRANTY_TYPES ||--o{ WARRANTY_PURCHASES : "classified_in"

    SURCHARGE_RULES ||--o{ WARRANTY_PURCHASE_PRICING : "governs"

    WARRANTY_PURCHASES ||--|| WARRANTY_PURCHASE_PRICING : "calculated_as"
    WARRANTY_PURCHASES ||--|| WARRANTY_CERTIFICATES : "generates"

    VEHICLE_TYPES {
        int vehicle_type_id PK
        string vehicle_type_name UK
        boolean is_active
    }

    BASIC_WARRANTY {
        int basic_warranty_id PK
        int vehicle_type_id FK
        int warranty_months
        int warranty_km
        string expiry_condition
        date effective_from
        date effective_to
        boolean is_active
    }

    WARRANTY_TYPES {
        int warranty_type_id PK
        string warranty_type_name UK
        double price_multiplier
        string coverage_description
        boolean is_active
    }

    EXTENDED_WARRANTY_PLANS {
        int plan_id PK
        string plan_name
        int warranty_months
        int warranty_km
        double base_price
        date effective_from
        date effective_to
        boolean is_active
    }

    WARRANTY_PLAN_ELIGIBILITY {
        int eligibility_id PK
        int vehicle_type_id FK
        int plan_id FK
        int warranty_type_id FK
        boolean is_active
    }

    SURCHARGE_RULES {
        int surcharge_rule_id PK
        int vehicle_type_id FK
        string rule_name
        string rule_type
        int min_vehicle_months
        int max_vehicle_months
        int min_km
        int max_km
        double surcharge_percentage
        date effective_from
        date effective_to
        boolean is_active
    }

    VEHICLE_DETAILS {
        bigint vehicle_id PK
        string customer_name
        string customer_mobile
        string registration_number UK
        int vehicle_type_id FK
        string make
        string model
        date purchase_date
        int current_km
        timestamp created_at
    }

    VEHICLE_BASIC_WARRANTIES {
        bigint vehicle_basic_warranty_id PK
        bigint vehicle_id FK,UK
        int basic_warranty_id FK
        date start_date
        date expiry_date
        int expiry_km
        date actual_expiry_date
        string expiry_reason
        string status
    }

    WARRANTY_PURCHASES {
        bigint warranty_purchase_id PK
        bigint vehicle_id FK
        int plan_id FK
        int warranty_type_id FK
        date purchase_date
        int purchase_km
        date warranty_start_date
        date warranty_end_date
        string status
        timestamp created_at
    }

    WARRANTY_PURCHASE_PRICING {
        bigint pricing_id PK
        bigint warranty_purchase_id FK,UK
        double base_price
        double coverage_multiplier
        double coverage_price
        int surcharge_rule_id FK
        double surcharge_percentage
        double surcharge_amount
        double final_price
        double tax_amount
        double total_amount
    }

    WARRANTY_CERTIFICATES {
        bigint certificate_id PK
        bigint warranty_purchase_id FK,UK
        string certificate_number UK
        date issue_date
        string document_path
        string status
    }
```

### Table Definitions & Responsibilities

| Table Name | Primary Key | Key Relationships | Description / Responsibility |
| :--- | :--- | :--- | :--- |
| `vehicle_types` | `vehicle_type_id` | Referenced by vehicle, plan, rule tables | Master catalog for vehicle categories (`New`, `Used`). |
| `basic_warranty` | `basic_warranty_id` | `vehicle_type_id` (FK) | Configures factory warranty defaults (e.g. 24 months, 50,000 km, `WHICHEVER_FIRST`). |
| `warranty_types` | `warranty_type_id` | Referenced by eligibility, purchase | Defines coverage tiers: `Limited` (multiplier 1.00) and `Comprehensive` (multiplier 1.20). |
| `extended_warranty_plans` | `plan_id` | Referenced by eligibility, purchase | Defines extended warranty durations, KM ceilings, and baseline prices (Plans 1 through 5). |
| `warranty_plan_eligibility` | `eligibility_id` | FKs to `vehicle_types`, `plans`, `warranty_types` | Matrix defining which vehicle types are permitted to buy specific plan/coverage combinations. |
| `surcharge_rules` | `surcharge_rule_id` | `vehicle_type_id` (FK) | Threshold matrix determining percentage surcharges based on vehicle age (months), mileage, and rule type. |
| `vehicle_details` | `vehicle_id` | `vehicle_type_id` (FK) | Stores registered vehicle info, owner contact, purchase date, and current odometer reading. |
| `vehicle_basic_warranties` | `vehicle_basic_warranty_id`| `vehicle_id` (One-to-One FK), `basic_warranty_id` (FK) | Tracks active/expired basic warranty status, limits, and expiry reasons for new cars. |
| `warranty_purchases` | `warranty_purchase_id` | FKs to `vehicle_details`, `plans`, `warranty_types` | Records extended warranty purchase transactions, active coverage dates, and status. |
| `warranty_purchase_pricing`| `pricing_id` | `warranty_purchase_id` (One-to-One FK), `surcharge_rule_id` (FK) | Audits the complete mathematical breakdown of prices, multipliers, and surcharges. |
| `warranty_certificates` | `certificate_id` | `warranty_purchase_id` (One-to-One FK) | Stores unique alphanumeric certificate tokens and issue dates linked to purchases. |

---

## 7. Core Business Workflows

### 1. Vehicle Onboarding & Basic Warranty Allocation
1. Client sends a `POST /vehicle/addvehicledetails` request containing vehicle specifications, category (`vehicleTypeId`), purchase date, and initial odometer reading.
2. The service verifies that `purchaseDate` is not in the future, `currentKm >= 0`, and the registration number is unique.
3. If the vehicle is classified as **New** (`name.equalsIgnoreCase("new")`):
   - The system retrieves the active default basic warranty terms (24 months, 50,000 km).
   - It sets `startDate = purchaseDate`, `expiryKm = 50000`, and `expiryDate = purchaseDate + 24 months`.
   - If initial mileage already exceeds 50,000 km or duration exceeds 24 months, status is set to `Expired`; otherwise, it is set to `Active`.
   - The `VehicleBasicWarranty` record is persisted and attached to the vehicle.
4. If the vehicle is **Used**, no basic warranty record is generated.

### 2. Odometer Updates & Automatic Expiration Tracking
1. Client sends a `PATCH /vehicle/updateodometerreading/{id}/{reading}` request.
2. The service verifies that `reading >= vehicle.currentKm` (mileage cannot regress).
3. The odometer value is updated in the database.
4. For active new cars, the system evaluates expiration criteria:
   - If `LocalDate.now()` is not before `expiryDate`: status is marked `Expired`, `actualExpiryDate` is set, and `expiryReason = "Basic warranty months completed!!"`.
   - If `reading >= expiryKm`: status is marked `Expired`, `actualExpiryDate` is set to `LocalDate.now()`, and `expiryReason = "Basic warranty Kilometers completed!!"`.

### 3. Extended Warranty Eligibility Verification
1. Client sends a `POST /warrantypurchase/eligibility/check` request.
2. The service automatically synchronizes the vehicle's odometer to `request.getCurrentKm()`.
3. The system queries `warranty_plan_eligibility` for `(vehicleTypeId, warrantyTypeId, planId)`. If no active record exists (e.g., attempting to buy Comprehensive coverage for a Used car), eligibility is rejected.
4. Surcharge rule type is determined:
   - **Used Car**: Rule type is set to `RuleType.USED`.
   - **New Car with Active Basic Warranty**: Rule type is set to `RuleType.DURING_BASIC`.
   - **New Car with Expired Basic Warranty**: Rule type is set to `RuleType.AFTER_BASIC`.
5. The system queries `surcharge_rules` matching `(vehicleTypeId, ruleType, ageInMonths, currentKm)`. If a matching rule exists, eligibility is confirmed and the surcharge percentage is returned.

### 4. Dynamic Pricing Calculation
When quoting or purchasing, the pricing engine executes the following formula:

$$\text{Coverage Price} = \text{Base Price} \times \text{Coverage Multiplier}$$

$$\text{Surcharge Amount} = \text{Coverage Price} \times \left(\frac{\text{Surcharge Percentage}}{100}\right)$$

$$\text{Final Price} = \text{Coverage Price} + \text{Surcharge Amount}$$

$$\text{Total Amount} = \text{Final Price} + \text{Tax Amount (0.0)}$$

*Example Calculation:*
- Plan 2 Base Price: ₹70,000 (24 Months / 25,000 KM)
- Coverage Type: Comprehensive (Multiplier: `1.20`)
- Vehicle Age: 8 Months, Mileage: 10,000 KM $\rightarrow$ Surcharge: `7%`
- $\text{Coverage Price} = 70000 \times 1.20 = 84000$
- $\text{Surcharge Amount} = 84000 \times 0.07 = 5880$
- $\text{Final Price} = 84000 + 5880 = 89880$

### 5. Policy Purchase & Certificate Issuance
1. Client sends a `POST /warrantypurchase/purchasewarranty` request with `customerConsent = true`.
2. Eligibility and pricing calculations are re-validated.
3. The warranty schedule is computed to guarantee continuity:
   - **New car with Active basic warranty**: $\text{Warranty Start Date} = \text{Basic Warranty Expiry Date} + 1\text{ day}$.
   - **New car with Expired basic warranty OR Used car**:
     - If no prior active extended policy exists: $\text{Warranty Start Date} = \text{Current Date}$.
     - If a prior active extended policy exists: $\text{Warranty Start Date} = \text{Previous Policy End Date} + 1\text{ day}$.
   - $\text{Warranty End Date} = \text{Warranty Start Date} + \text{Plan Duration (months)}$.
4. A unique certificate tracking code is generated (`UUID.randomUUID().toString().replace("-", "").substring(0, 5)`).
5. Entities (`WarrantyPurchase`, `WarrantyPurchasePricing`, `WarrantyCertificate`) are committed within a single database transaction.

---

## 8. API Documentation

### Master Endpoint Summary Table

| HTTP Method | Endpoint | Description | Request Body / Params | Response Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/vehicle/addvehicledetails` | Registers a vehicle & auto-provisions basic warranty for new cars | `VehicleDetailsRequest` (JSON) | `201 CREATED` |
| `GET` | `/vehicle/getvehicledetails/{id}` | Fetches vehicle profile and basic warranty status | `id` (Path variable, Long) | `200 OK` / `404 NOT_FOUND` |
| `PATCH` | `/vehicle/updateodometerreading/{id}/{reading}` | Updates odometer reading and checks basic warranty expiry | `id`, `reading` (Path variables) | `201 CREATED` / `400 BAD_REQUEST` |
| `GET` | `/vehicle/getbasicwarranty/{id}` | Fetches basic warranty details for a vehicle | `id` (Path variable, Long) | `200 OK` / `404 NOT_FOUND` |
| `GET` | `/vehicle/getbasicwarrantystatus/{id}` | Returns real-time basic warranty validity and remaining units | `id` (Path variable, Long) | `200 OK` / `404 NOT_FOUND` |
| `GET` | `/vehicle/extended-warranties/plans/{vehicleId}` | Lists eligible extended warranty plans & coverage tiers | `vehicleId` (Path variable, Long) | `200 OK` / `400 BAD_REQUEST` |
| `GET` | `/warrantyconfiguration/getallvehicles` | Retrieves all active vehicle categories (New, Used) | None | `200 OK` |
| `GET` | `/warrantyconfiguration/getallwarrantytypes` | Retrieves all active warranty coverage types & multipliers | None | `200 OK` |
| `GET` | `/warrantyconfiguration/getallExtendedWarrantyTypes` | Retrieves all active extended warranty plans & base prices | None | `200 OK` |
| `GET` | `/warrantyconfiguration/extendedwarrantytype/{warrantyId}` | Retrieves a single extended warranty plan by ID | `warrantyId` (Path variable, Integer) | `200 OK` / `404 NOT_FOUND` |
| `POST` | `/warrantypurchase/eligibility/check` | Checks vehicle eligibility for a specific plan and coverage | `WarrantyEligibilityRequest` (JSON) | `201 CREATED` / `400 BAD_REQUEST` |
| `POST` | `/warrantypurchase/getpricingdetails` | Generates a complete pricing breakdown quote | `WarrantyPricingRequest` (JSON) | `200 OK` / `400 BAD_REQUEST` |
| `POST` | `/warrantypurchase/purchasewarranty` | Purchases extended warranty policy and issues certificate | `WarrantyPurchaseRequest` (JSON) | `201 CREATED` / `400 BAD_REQUEST` |

---

### Detailed Endpoint Specifications

#### Vehicle Management Endpoints (`/vehicle`)

##### 1. Register Vehicle Details
`POST /vehicle/addvehicledetails`

**Request Body (`VehicleDetailsRequest`):**
```json
{
  "customerName": "John Doe",
  "customerMobile": "9876543210",
  "registrationNumber": "MH12AB1234",
  "vehicleTypeId": 1,
  "make": "Hyundai",
  "model": "Creta",
  "purchaseDate": "2026-01-15",
  "currentKm": 12000
}
```

**Response (`201 CREATED` - `VehicleDetailsResponse`):**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "customerMobile": "9876543210",
  "registrationNumber": "MH12AB1234",
  "vehicleTypeDto": {
    "id": 1,
    "name": "New"
  },
  "make": "Hyundai",
  "model": "Creta",
  "purchaseDate": "2026-01-15",
  "currentKm": 12000,
  "createdAt": "2026-11-22T18:20:00",
  "vehicleBasicWarrantyDto": {
    "id": 1,
    "startDate": "2026-01-15",
    "expiryDate": "2028-01-15",
    "expiryKm": 50000,
    "actualExpiryDate": null,
    "expiryReason": "Which_Ever_First",
    "status": "Active"
  }
}
```

##### 2. Get Vehicle Details by ID
`GET /vehicle/getvehicledetails/{id}`

**Response (`200 OK` - `VehicleDetailsResponse`):**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "customerMobile": "9876543210",
  "registrationNumber": "MH12AB1234",
  "vehicleTypeDto": {
    "id": 1,
    "name": "New"
  },
  "make": "Hyundai",
  "model": "Creta",
  "purchaseDate": "2026-01-15",
  "currentKm": 12000,
  "createdAt": "2026-11-22T18:20:00",
  "vehicleBasicWarrantyDto": {
    "id": 1,
    "startDate": "2026-01-15",
    "expiryDate": "2028-01-15",
    "expiryKm": 50000,
    "actualExpiryDate": null,
    "expiryReason": "Which_Ever_First",
    "status": "Active"
  }
}
```

##### 3. Update Odometer Reading
`PATCH /vehicle/updateodometerreading/{id}/{reading}`

**Response (`201 CREATED` - `VehicleDetailsResponse`):**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "customerMobile": "9876543210",
  "registrationNumber": "MH12AB1234",
  "vehicleTypeDto": {
    "id": 1,
    "name": "New"
  },
  "make": "Hyundai",
  "model": "Creta",
  "purchaseDate": "2026-01-15",
  "currentKm": 52000,
  "createdAt": "2026-11-22T18:20:00",
  "vehicleBasicWarrantyDto": {
    "id": 1,
    "startDate": "2026-01-15",
    "expiryDate": "2028-01-15",
    "expiryKm": 50000,
    "actualExpiryDate": "2026-11-22",
    "expiryReason": "Basic warranty Kilometers completed!!",
    "status": "Expired"
  }
}
```

##### 4. Get Basic Warranty Details
`GET /vehicle/getbasicwarranty/{id}`

**Response (`200 OK` - `VehicleBasicWarrantyDto`):**
```json
{
  "id": 1,
  "startDate": "2026-01-15",
  "expiryDate": "2028-01-15",
  "expiryKm": 50000,
  "actualExpiryDate": null,
  "expiryReason": "Which_Ever_First",
  "status": "Active"
}
```

##### 5. Get Real-Time Basic Warranty Status
`GET /vehicle/getbasicwarrantystatus/{id}`

**Response (`200 OK` - `BasicWarrantyStatusResponse`):**
```json
{
  "vehicleId": 1,
  "basicWarrantyStatus": "Active",
  "vehicleAgeMonths": 10,
  "currentKm": 12000,
  "remainingMonths": 14,
  "remainingKm": 38000,
  "expiryRule": "Which_Ever_First"
}
```

##### 6. Get Eligible Extended Warranties & Plans
`GET /vehicle/extended-warranties/plans/{vehicleId}`

**Response (`200 OK` - `EligibleWarrantiesDto`):**
```json
{
  "warrantyTypeDtos": [
    {
      "id": 1,
      "name": "Limited",
      "priceMultiplier": 1.0,
      "coverageDescription": "Covers only the engine.",
      "isActive": true
    },
    {
      "id": 2,
      "name": "Comprehensive",
      "priceMultiplier": 1.2,
      "coverageDescription": "Covers all components included under comprehensive terms.",
      "isActive": true
    }
  ],
  "warrantyPlanDtos": [
    {
      "id": 1,
      "name": "Plan 1",
      "warrantyMonths": 12,
      "warrantyKm": 10000,
      "basePrice": 50000.0,
      "effectiveFrom": "2026-01-01",
      "effectiveTo": "2030-12-31",
      "isActive": true
    },
    {
      "id": 2,
      "name": "Plan 2",
      "warrantyMonths": 24,
      "warrantyKm": 25000,
      "basePrice": 70000.0,
      "effectiveFrom": "2026-01-01",
      "effectiveTo": "2030-12-31",
      "isActive": true
    }
  ]
}
```

---

#### Warranty Configuration Endpoints (`/warrantyconfiguration`)

##### 1. Get All Vehicle Types
`GET /warrantyconfiguration/getallvehicles`

**Response (`200 OK` - `List<VehicleTypeDto>`):**
```json
[
  {
    "id": 1,
    "name": "New"
  },
  {
    "id": 2,
    "name": "Used"
  }
]
```

##### 2. Get All Warranty Types
`GET /warrantyconfiguration/getallwarrantytypes`

**Response (`200 OK` - `List<WarrantyTypeDto>`):**
```json
[
  {
    "id": 1,
    "name": "Limited",
    "priceMultiplier": 1.0,
    "coverageDescription": "Covers only the engine.",
    "isActive": true
  },
  {
    "id": 2,
    "name": "Comprehensive",
    "priceMultiplier": 1.2,
    "coverageDescription": "Covers all components included under comprehensive terms.",
    "isActive": true
  }
]
```

##### 3. Get All Extended Warranty Plans
`GET /warrantyconfiguration/getallExtendedWarrantyTypes`

**Response (`200 OK` - `List<ExtendedWarrantyPlanDto>`):**
```json
[
  {
    "id": 1,
    "name": "Plan 1",
    "warrantyMonths": 12,
    "warrantyKm": 10000,
    "basePrice": 50000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  },
  {
    "id": 2,
    "name": "Plan 2",
    "warrantyMonths": 24,
    "warrantyKm": 25000,
    "basePrice": 70000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  },
  {
    "id": 3,
    "name": "Plan 3",
    "warrantyMonths": 36,
    "warrantyKm": 30000,
    "basePrice": 90000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  },
  {
    "id": 4,
    "name": "Plan 4",
    "warrantyMonths": 48,
    "warrantyKm": 45000,
    "basePrice": 110000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  },
  {
    "id": 5,
    "name": "Plan 5",
    "warrantyMonths": 60,
    "warrantyKm": 50000,
    "basePrice": 120000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  }
]
```

---

#### Warranty Purchase & Pricing Endpoints (`/warrantypurchase`)

##### 1. Check Warranty Eligibility
`POST /warrantypurchase/eligibility/check`

**Request Body (`WarrantyEligibilityRequest`):**
```json
{
  "vehicleId": 1,
  "extendedWarrantyPlanId": 2,
  "warrantyTypeId": 2,
  "currentKm": 12000
}
```

**Response (`201 CREATED` - `WarrantyEligibilityResponse`):**
```json
{
  "eligible": true,
  "vehicleTypeDto": {
    "id": 1,
    "name": "New"
  },
  "basicWarrantyStatus": "Active",
  "vehicleAgeMonths": 10,
  "currentKm": 12000,
  "surchargeType": "DURING_BASIC",
  "surchargePercentage": 7.0,
  "extendedWarrantyPlanDto": {
    "id": 2,
    "name": "Plan 2",
    "warrantyMonths": 24,
    "warrantyKm": 25000,
    "basePrice": 70000.0,
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2030-12-31",
    "isActive": true
  },
  "warrantyTypeDto": {
    "id": 2,
    "name": "Comprehensive",
    "priceMultiplier": 1.2,
    "coverageDescription": "Covers all components included under comprehensive terms.",
    "isActive": true
  },
  "message": "All conditions satisfied!!",
  "surchargeId": 2
}
```

##### 2. Calculate Pricing Details
`POST /warrantypurchase/getpricingdetails`

**Request Body (`WarrantyPricingRequest`):**
```json
{
  "vehicleId": 1,
  "planId": 2,
  "warrantyTypeId": 2,
  "currentKm": 12000
}
```

**Response (`200 OK` - `WarrantyPricingResponse`):**
```json
{
  "vehicleId": 1,
  "vehicleType": "New",
  "planId": 2,
  "planName": "Plan 2",
  "coverageType": "Comprehensive",
  "durationMonths": 24,
  "surchargeType": "DURING_BASIC",
  "surchargePercentage": 7.0,
  "surchargeAmount": 5880.0,
  "coveragePrice": 84000.0,
  "finalPrice": 89880.0,
  "taxAmount": 0.0,
  "totalAmount": 89880.0
}
```

##### 3. Purchase Extended Warranty
`POST /warrantypurchase/purchasewarranty`

**Request Body (`WarrantyPurchaseRequest`):**
```json
{
  "vehicleId": 1,
  "planId": 2,
  "warrantyTypeId": 2,
  "currentKm": 12000,
  "customerConsent": true
}
```

**Response (`201 CREATED` - `WarrantyPurchaseResponse`):**
```json
{
  "purchaseId": 1,
  "vehicleId": 1,
  "vehicleTypeName": "New",
  "extendedWarrantyPlanId": 2,
  "warrantyTypeId": 2,
  "purchaseDate": "2026-11-22",
  "warrantyStartDate": "2028-01-16",
  "warrantyEndDate": "2030-01-16",
  "createdAt": "2026-11-22T18:25:00",
  "status": "ACTIVE",
  "warrantyPurchasePricing": {
    "id": 1,
    "basePrice": 70000.0,
    "coverageMultiplier": 1.2,
    "coveragePrice": 84000.0,
    "surchargeRuleId": 2,
    "surchargePercentage": 7.0,
    "surchargeAmount": 5880.0,
    "finalPrice": 89880.0,
    "taxAmount": 0.0,
    "totalAmount": 89880.0
  },
  "certificateResponse": {
    "id": 1,
    "certificateNumber": "a7b3c",
    "issueDate": "2026-11-22",
    "status": "ISSUED",
    "documentPath": null
  }
}
```

---

#### Error Handling Format (`GlobalExceptionHandler`)

Unhandled exceptions return an HTTP `500 INTERNAL_SERVER_ERROR` with the following JSON structure:

```json
{
  "timestamp": "2026-11-22T18:30:00.123456",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Vehicle with this id doesnt exist!!",
  "path": "/warrantypurchase/eligibility/check"
}
```

Client validation errors return an HTTP `400 BAD_REQUEST` with a descriptive text message (e.g., `"Required details cant be null!!"` or `"All numerical fields must be valid and consent is required!"`).

---

## 9. Configuration and Setup

### Prerequisites
- **Java Development Kit (JDK)**: Version 21 (LTS) or higher
- **Relational Database**: MySQL 8.0+
- **Build Tool**: Apache Maven 3.9+ (or use the included `./mvnw` wrapper)
- **Git**: For cloning the repository

### Database Setup & Schema DDL

The project sets `spring.jpa.hibernate.ddl-auto=none` in `application.properties`. Therefore, tables and seed data must be manually provisioned in MySQL prior to launching the application.

1. **Connect to your MySQL server:**
   ```bash
   mysql -u root -p
   ```

2. **Execute the Database & Table DDL Script:**
   ```sql
   CREATE DATABASE IF NOT EXISTS vehicle_warranty_db;
   USE vehicle_warranty_db;

   -- 1. Vehicle Types
   CREATE TABLE IF NOT EXISTS vehicle_types (
       vehicle_type_id INT AUTO_INCREMENT PRIMARY KEY,
       vehicle_type_name VARCHAR(50) NOT NULL UNIQUE,
       is_active BOOLEAN DEFAULT TRUE
   );

   -- 2. Basic Warranty Master Configuration
   CREATE TABLE IF NOT EXISTS basic_warranty (
       basic_warranty_id INT AUTO_INCREMENT PRIMARY KEY,
       vehicle_type_id INT,
       warranty_months INT NOT NULL,
       warranty_km INT NOT NULL,
       expiry_condition VARCHAR(50) DEFAULT 'WHICHEVER_FIRST',
       effective_from DATE,
       effective_to DATE,
       is_active BOOLEAN DEFAULT TRUE,
       FOREIGN KEY (vehicle_type_id) REFERENCES vehicle_types(vehicle_type_id)
   );

   -- 3. Warranty Types (Coverage Tiers)
   CREATE TABLE IF NOT EXISTS warranty_types (
       warranty_type_id INT AUTO_INCREMENT PRIMARY KEY,
       warranty_type_name VARCHAR(50) NOT NULL UNIQUE,
       price_multiplier DOUBLE NOT NULL,
       coverage_description VARCHAR(255),
       is_active BOOLEAN DEFAULT TRUE
   );

   -- 4. Extended Warranty Plans
   CREATE TABLE IF NOT EXISTS extended_warranty_plans (
       plan_id INT AUTO_INCREMENT PRIMARY KEY,
       plan_name VARCHAR(100) NOT NULL,
       warranty_months INT NOT NULL,
       warranty_km INT NOT NULL,
       base_price DOUBLE NOT NULL,
       effective_from DATE,
       effective_to DATE,
       is_active BOOLEAN DEFAULT TRUE
   );

   -- 5. Warranty Plan Eligibility Matrix
   CREATE TABLE IF NOT EXISTS warranty_plan_eligibility (
       eligibility_id INT AUTO_INCREMENT PRIMARY KEY,
       vehicle_type_id INT,
       plan_id INT,
       warranty_type_id INT,
       is_active BOOLEAN DEFAULT TRUE,
       FOREIGN KEY (vehicle_type_id) REFERENCES vehicle_types(vehicle_type_id),
       FOREIGN KEY (plan_id) REFERENCES extended_warranty_plans(plan_id),
       FOREIGN KEY (warranty_type_id) REFERENCES warranty_types(warranty_type_id)
   );

   -- 6. Surcharge Rules
   CREATE TABLE IF NOT EXISTS surcharge_rules (
       surcharge_rule_id INT AUTO_INCREMENT PRIMARY KEY,
       vehicle_type_id INT,
       rule_name VARCHAR(100) NOT NULL,
       rule_type VARCHAR(30) NOT NULL,
       min_vehicle_months INT,
       max_vehicle_months INT,
       min_km INT,
       max_km INT,
       surcharge_percentage DOUBLE NOT NULL,
       effective_from DATE,
       effective_to DATE,
       is_active BOOLEAN DEFAULT TRUE,
       FOREIGN KEY (vehicle_type_id) REFERENCES vehicle_types(vehicle_type_id)
   );

   -- 7. Vehicle Details
   CREATE TABLE IF NOT EXISTS vehicle_details (
       vehicle_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       customer_name VARCHAR(150) NOT NULL,
       customer_mobile VARCHAR(15),
       registration_number VARCHAR(30) UNIQUE,
       vehicle_type_id INT,
       make VARCHAR(100),
       model VARCHAR(100),
       purchase_date DATE NOT NULL,
       current_km INT NOT NULL DEFAULT 0,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       FOREIGN KEY (vehicle_type_id) REFERENCES vehicle_types(vehicle_type_id)
   );

   -- 8. Vehicle Basic Warranties
   CREATE TABLE IF NOT EXISTS vehicle_basic_warranties (
       vehicle_basic_warranty_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       vehicle_id BIGINT UNIQUE,
       basic_warranty_id INT,
       start_date DATE NOT NULL,
       expiry_date DATE,
       expiry_km INT NOT NULL,
       actual_expiry_date DATE,
       expiry_reason VARCHAR(50) DEFAULT 'Which_Ever_First',
       status VARCHAR(20) DEFAULT 'Active',
       FOREIGN KEY (vehicle_id) REFERENCES vehicle_details(vehicle_id),
       FOREIGN KEY (basic_warranty_id) REFERENCES basic_warranty(basic_warranty_id)
   );

   -- 9. Warranty Purchases
   CREATE TABLE IF NOT EXISTS warranty_purchases (
       warranty_purchase_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       vehicle_id BIGINT,
       plan_id INT,
       warranty_type_id INT,
       purchase_date DATE NOT NULL,
       purchase_km INT NOT NULL,
       warranty_start_date DATE NOT NULL,
       warranty_end_date DATE NOT NULL,
       status VARCHAR(20) DEFAULT 'ACTIVE',
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       FOREIGN KEY (vehicle_id) REFERENCES vehicle_details(vehicle_id),
       FOREIGN KEY (plan_id) REFERENCES extended_warranty_plans(plan_id),
       FOREIGN KEY (warranty_type_id) REFERENCES warranty_types(warranty_type_id)
   );

   -- 10. Warranty Purchase Pricing Breakdown
   CREATE TABLE IF NOT EXISTS warranty_purchase_pricing (
       pricing_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       warranty_purchase_id BIGINT UNIQUE,
       base_price DOUBLE NOT NULL,
       coverage_multiplier DOUBLE NOT NULL,
       coverage_price DOUBLE NOT NULL,
       surcharge_rule_id INT,
       surcharge_percentage DOUBLE DEFAULT 0,
       surcharge_amount DOUBLE DEFAULT 0,
       final_price DOUBLE NOT NULL,
       tax_amount DOUBLE DEFAULT 0,
       total_amount DOUBLE NOT NULL,
       FOREIGN KEY (warranty_purchase_id) REFERENCES warranty_purchases(warranty_purchase_id),
       FOREIGN KEY (surcharge_rule_id) REFERENCES surcharge_rules(surcharge_rule_id)
   );

   -- 11. Warranty Certificates
   CREATE TABLE IF NOT EXISTS warranty_certificates (
       certificate_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       warranty_purchase_id BIGINT UNIQUE,
       certificate_number VARCHAR(50) NOT NULL UNIQUE,
       issue_date DATE NOT NULL,
       document_path VARCHAR(500),
       status VARCHAR(20) DEFAULT 'ISSUED',
       FOREIGN KEY (warranty_purchase_id) REFERENCES warranty_purchases(warranty_purchase_id)
   );
   ```

3. **Insert Master Seed Data:**
   ```sql
   USE vehicle_warranty_db;

   -- Vehicle Categories
   INSERT INTO vehicle_types (vehicle_type_id, vehicle_type_name, is_active) VALUES
   (1, 'New', TRUE),
   (2, 'Used', TRUE);

   -- Basic Warranty Terms for New Cars (24 Months / 50,000 KM)
   INSERT INTO basic_warranty (basic_warranty_id, vehicle_type_id, warranty_months, warranty_km, expiry_condition, effective_from, is_active) VALUES
   (1, 1, 24, 50000, 'WHICHEVER_FIRST', '2026-01-01', TRUE);

   -- Warranty Coverage Types
   INSERT INTO warranty_types (warranty_type_id, warranty_type_name, price_multiplier, coverage_description, is_active) VALUES
   (1, 'Limited', 1.00, 'Covers only the engine.', TRUE),
   (2, 'Comprehensive', 1.20, 'Covers all components included under comprehensive terms.', TRUE);

   -- Extended Warranty Plans
   INSERT INTO extended_warranty_plans (plan_id, plan_name, warranty_months, warranty_km, base_price, effective_from, effective_to, is_active) VALUES
   (1, 'Plan 1', 12, 10000, 50000.00, '2026-01-01', '2030-12-31', TRUE),
   (2, 'Plan 2', 24, 25000, 70000.00, '2026-01-01', '2030-12-31', TRUE),
   (3, 'Plan 3', 36, 30000, 90000.00, '2026-01-01', '2030-12-31', TRUE),
   (4, 'Plan 4', 48, 45000, 110000.00, '2026-01-01', '2030-12-31', TRUE),
   (5, 'Plan 5', 60, 50000, 120000.00, '2026-01-01', '2030-12-31', TRUE);

   -- Warranty Plan Eligibility Matrix
   -- New Cars: Eligible for Plans 1-5 with Limited and Comprehensive
   INSERT INTO warranty_plan_eligibility (vehicle_type_id, plan_id, warranty_type_id, is_active) VALUES
   (1, 1, 1, TRUE), (1, 1, 2, TRUE),
   (1, 2, 1, TRUE), (1, 2, 2, TRUE),
   (1, 3, 1, TRUE), (1, 3, 2, TRUE),
   (1, 4, 1, TRUE), (1, 4, 2, TRUE),
   (1, 5, 1, TRUE), (1, 5, 2, TRUE),
   -- Used Cars: Eligible for Plans 1-5 with Limited ONLY
   (2, 1, 1, TRUE),
   (2, 2, 1, TRUE),
   (2, 3, 1, TRUE),
   (2, 4, 1, TRUE),
   (2, 5, 1, TRUE);

   -- Surcharge Rules
   INSERT INTO surcharge_rules (surcharge_rule_id, vehicle_type_id, rule_name, rule_type, min_vehicle_months, max_vehicle_months, min_km, max_km, surcharge_percentage, effective_from, is_active) VALUES
   (1, 1, 'New Car 1-6 Months / 0-5k KM', 'DURING_BASIC', 1, 6, 0, 5000, 5.0, '2026-01-01', TRUE),
   (2, 1, 'New Car 6-12 Months / 5k-15k KM', 'DURING_BASIC', 6, 12, 5001, 15000, 7.0, '2026-01-01', TRUE),
   (3, 1, 'New Car 12-16 Months / 15k-30k KM', 'DURING_BASIC', 12, 16, 15001, 30000, 9.0, '2026-01-01', TRUE),
   (4, 1, 'New Car 16-24 Months / 30k-50k KM', 'DURING_BASIC', 16, 24, 30001, 49999, 12.0, '2026-01-01', TRUE),
   (5, 1, 'New Car After Basic Warranty Expiry', 'AFTER_BASIC', NULL, NULL, NULL, NULL, 15.0, '2026-01-01', TRUE),
   (6, 2, 'Used Car Flat Surcharge', 'USED', NULL, NULL, NULL, NULL, 8.0, '2026-01-01', TRUE);
   ```

---

### Configuration Properties & Environment Variables

The application reads its datasource parameters from `src/main/resources/application.properties`:

```properties
spring.application.name=car-warranty-system

# MySQL Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_warranty_db
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Hibernate Configuration
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

#### Environment Variables
You can customize database authentication by defining environment variables prior to launch:
- `DB_USERNAME`: Username for MySQL (default: `root`)
- `DB_PASSWORD`: Password for MySQL (default: empty string)

---

### Build and Execution

1. **Clone the repository:**
   ```bash
   git clone https://github.com/<your-username>/car-warranty-system.git
   cd car-warranty-system
   ```

2. **Compile and compile-test the application:**
   - **Linux / macOS:**
     ```bash
     ./mvnw clean compile
     ```
   - **Windows:**
     ```powershell
     .\mvnw.cmd clean compile
     ```

3. **Run the Spring Boot application:**
   - **Linux / macOS:**
     ```bash
     export DB_USERNAME=root
     export DB_PASSWORD=your_password
     ./mvnw spring-boot:run
     ```
   - **Windows (PowerShell):**
     ```powershell
     $env:DB_USERNAME="root"
     $env:DB_PASSWORD="your_password"
     .\mvnw.cmd spring-boot:run
     ```

4. **Verify Application Availability:**
   The server initializes by default on port `8080`.
   ```
   Base URL: http://localhost:8080
   ```
   Test health by requesting the vehicle categories catalog:
   ```bash
   curl -X GET http://localhost:8080/warrantyconfiguration/getallvehicles
   ```

---

## 10. Testing

### Existing Tests
The project contains an automated integration test in `src/test/java/com/cws/carwarrantysystem/CarWarrantySystemApplicationTests.java`:
- **`contextLoads()`**: Verifies that the Spring ApplicationContext initializes correctly with all beans, DAOs, services, and configurations.

### Executing Tests via Maven
Run the test suite using the Maven wrapper:

- **Linux / macOS:**
  ```bash
  ./mvnw test
  ```
- **Windows:**
  ```powershell
  .\mvnw.cmd test
  ```

> [!NOTE]
> Since the test suite executes a full `@SpringBootTest` context bootstrap, an accessible MySQL database instance matching `application.properties` credentials must be running during test execution.

---

## 11. Future Enhancements

The following roadmap items represent potential architectural and functional enhancements that are not part of the current codebase:

- [ ] **Authentication & Access Control (RBAC)**: Integrate **Spring Security 6** with JWT token validation to isolate endpoints between `DEALER`, `ADMIN`, and `CUSTOMER` roles.
- [ ] **Declarative Bean Validation**: Replace manual null checks in controllers with standard `jakarta.validation.constraints` annotations (`@NotNull`, `@Min`, `@Pattern`) and `@Valid`.
- [ ] **Spring Data JPA Repository Migration**: Migrate from manual `EntityManager` DAO implementations to `JpaRepository<T, ID>` interfaces and Spring Data query specifications.
- [ ] **Automated PDF Certificate Generation**: Integrate a document generation engine (e.g., Apache PDFBox or JasperReports) to create downloadable PDF warranty certificates stored on AWS S3 or local disk (`documentPath`).
- [ ] **Payment Gateway Integration**: Connect with real-world payment providers (Razorpay / Stripe) to handle transaction verification before marking purchases `ACTIVE`.
- [ ] **Automated Expiration Cron Jobs**: Implement Spring `@Scheduled` background tasks to evaluate expiring policies daily and send automated customer notifications via email or SMS.
- [ ] **Comprehensive Unit & Mock Testing**: Add unit test coverage using Mockito and MockMvc for controllers and services, alongside Testcontainers for containerized MySQL integration tests.
- [ ] **Interactive API Documentation**: Integrate `springdoc-openapi-starter-webmvc-ui` to auto-generate interactive Swagger UI documentation at `/swagger-ui.html`.

---
## 12. Note
 ``Kindly read the business requirements document for understanding the business requirements.this project is built from referencing the BRD document``

---
## 13. Author

- **Developer**: [Pavana Namburi / GitHub Profile](https://github.com/pavana-namburi)
- **Project Repository**: [car-warranty-system](https://github.com/your-username/car-warranty-system)
