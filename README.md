# JAVAPOS_SYSTEM
JAVAPOS_XAMPP — HOW TO RUN THE SYSTEM
Extract the folder

Extract the entire JavaPOS_XAMPP folder to your computer, such as your Desktop or NetBeansProjects folder.
Set up the database in XAMPP

Open the XAMPP Control Panel and start MySQL and Apache.
In your browser, go to http://localhost/phpmyadmin.
Open the SQL tab (or the Import tab) and run database/javapos.sql.
Add the MySQL Connector/J driver

Download mysql-connector-j-*.jar from the official MySQL website.
Place it inside the lib/ folder.
Open the project in Apache NetBeans

Option A — Open the project directly: In NetBeans, select File > Open Project and choose JavaPOS_XAMPP.
Option B — Copy the files manually: Create a new Java with Ant > Java Application project named JavaPOS_XAMPP, then copy the entire contents of the src/ folder into it.
Right-click Libraries, select Add JAR/Folder, and choose mysql-connector-j-*.jar from the lib/ folder.
Run the system

Press F6 in NetBeans to open the LoginForm.
Admin login: admin / admin123
Cashier login: cashier / cashier123
