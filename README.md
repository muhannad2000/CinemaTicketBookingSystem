# Cinema Ticket Booking System

A Java Swing desktop application for cinema ticket booking. The graphical screens use standard Java Swing; the booking, payment, receipt and reporting logic stays in the project classes. No external libraries or database are required.

## Requirements

- JDK 17 or newer
- Visual Studio Code, IntelliJ IDEA, or Eclipse (optional)

## Run on macOS or Linux

From the project folder:

```sh
mkdir -p out
javac --release 17 -d out $(find src -name "*.java")
java -cp out main.Main
```

## Run on Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out
$sources = Get-ChildItem src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac --release 17 -d out $sources
java -cp out main.Main
```

## Run in an IDE

Open the project folder and run `src/main/Main.java`. The Book Ticket window opens directly.

## Features

- Movies, showtimes and seat selection with independent availability per showtime.
- Customer information, Regular/Student/VIP prices and the optional `CINEMA10` discount.
- Simulated cash or card payment, receipt generation, booking history and cancellation.
- Seat release after cancellation and an updated sales report.

The project retains the 20 core application classes and `Payable` interface in their original packages. Swing presentation classes are kept separately in `guimain`, `guibooking` and `guirecords`. Five-member core responsibilities are listed in [Team Task Distribution](docs/Team_Task_Distribution.md). See the [UML diagram](docs/UML_Class_Diagram.puml), [project report](docs/Project_Report.md), [GUI layer guide](docs/GUI_Layer_Guide.md), and [study guides](docs/Study_Guides/).

Customer and booking data remain in memory for one run. Payment is simulated; no actual card information is requested.
