CAMPUS LOST AND FOUND MANAGEMENT SYSTEM
Requirements:
- JDK 17 or higher
- JavaFX SDK 17 or 21 matching your JDK
- javafx.controls module

Files:
- Item.java
- LostFoundApp.java

Windows command line (update JavaFX path):
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls Item.java LostFoundApp.java
java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls LostFoundApp

The file lost_found_items.txt is created automatically in the working directory.
