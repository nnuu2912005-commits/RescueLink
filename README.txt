RescueLink - Smart Disaster Relief & Humanitarian Aid Management System
Data Structures and Algorithm Analysis (ITCS2321) - Final Project
Interface: Java Console Menu (Option B)

REQUIREMENTS
  JDK 17 or newer. No external libraries.

RUN IN NETBEANS
  1. File > Open Project > RescueLink.
  2. Press Run (F6). The main class is Main.
  3. Click inside the Output window and type the number of your choice.

RUN WITHOUT NETBEANS
  Double-click run.bat.

RUN THE TESTS
  In NetBeans: right-click src/ScenarioTests.java > Run File.
  Without NetBeans: run.bat tests
  The tests print PASS or FAIL for each data structure and for the seven
  scenarios of the project document.

FOLDERS
  src/Main.java            starts the application
  src/ScenarioTests.java   tests
  src/structures/          the data structures, implemented manually
  src/models/              Beneficiary, AidRequest, SupplyItem, Volunteer ...
  src/services/            application logic, inventory arrays, sample data
  src/ui/MainMenu.java     console menus
  report/                  project report (PDF)
  screenshots/             the application running in NetBeans

NOTE
  The entity classes are in the package "models" and not directly in src,
  because Java does not allow a class in a package to import a class from the
  default package.
  Data is kept in memory only. Closing the application restores the sample data.
