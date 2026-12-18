# Service Centre Management System (Java Swing)

A desktop application written in Java (Swing GUI) for managing a vehicle service centre. It was built as a **group assignment** for the Object-Oriented Programming module at Asia Pacific University (APU).

## Features
- Login and registration with four roles: **Manager, Counter Staff, Technician and Customer**
- Appointment booking and management
- Technician assignments and vehicle inspections
- Issue help and recommendations for customers
- Payments, service prices and feedback
- Manager dashboard with reports and a performance monitor
- Data stored in plain text files (`data/`), read and written through a `FileManager` class

## Structure
```
src/
  Main.java      entry point
  model/         User, Customer, Manager, Technician, CounterStaff, Appointment, Inspection, Issue, Payment, ServicePrice
  service/       AuthService, UserService, AppointmentService, InspectionService, IssueService, PaymentService, PriceService, FileManager
  ui/            Swing frames, dashboards and panels
data/            sample data files
```

## Run
Requires Java 17 or higher.
```
javac -d bin -sourcepath src src/Main.java
java -cp bin Main
```
Run it from the project root so the program can find the `data/` folder.

## Notes
- Group project. The data files hold sample/demo accounts only.
