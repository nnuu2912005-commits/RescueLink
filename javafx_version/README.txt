RescueLink - Smart Disaster Relief & Humanitarian Aid Management System
Data Structures and Algorithm Analysis (ITCS2321) - Final Project
JavaFX version (graphical interface)

REQUIREMENTS
  JDK 25 and JavaFX SDK 26 (JavaFX 26 needs JDK 24 or newer).

RUN IN NETBEANS
  1. File > Open Project > javafx_version.
  2. Press Run (F6). The main class is Main.
  The project uses the NetBeans library "JavaFX26" and this VM option:
    --module-path "C:\Program Files\Java\javafx-sdk-26.0.2\lib"
    --add-modules=javafx.controls,javafx.fxml
  On another computer, change the path in Project Properties > Run and create
  the library JavaFX26 (Tools > Libraries) with the jar files of the JavaFX SDK.

RUN WITHOUT NETBEANS
  Double-click run.bat. If Java or JavaFX is in another folder, edit the two
  paths at the top of the file.

RUN THE TESTS
  In NetBeans: right-click src/ScenarioTests.java > Run File.
  Without NetBeans: run.bat tests
  The tests print PASS or FAIL for each data structure and for the seven
  scenarios of the project document.

FOLDERS
  src/Main.java            starts the application
  src/ScenarioTests.java   console tests
  src/structures/          the data structures, implemented manually
  src/models/              Beneficiary, AidRequest, SupplyItem, Volunteer ...
  src/services/            application logic, inventory arrays, sample data
  src/ui/                  JavaFX pages
  screenshots/             the application running

NOTE
  The entity classes are in the package "models" and not directly in src,
  because Java does not allow a class in a package to import a class from the
  default package.
  Data is kept in memory only. Closing the application restores the sample data.
