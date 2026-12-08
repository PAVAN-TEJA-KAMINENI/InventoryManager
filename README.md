# \# Inventory Management System

# 

# A desktop-based Inventory Management System developed using \*\*Java and JavaFX\*\*. The application helps users manage inventory items, maintain stock details, and generate inventory reports. It uses CSV file handling for data storage without requiring a database.

# 

# \## Features

# 

# \- Add new inventory items.

# \- View and manage existing inventory.

# \- Update item details and stock quantities.

# \- Delete inventory items.

# \- Store and retrieve inventory data using CSV files.

# \- Generate inventory reports.

# \- User-friendly graphical interface using JavaFX.

# 

# \## Technologies Used

# 

# | Technology | Purpose |

# |---|---|

# | Java | Core application logic |

# | JavaFX | Graphical User Interface |

# | CSV | Data storage |

# | File Handling | Reading and writing inventory data |

# | Git \& GitHub | Version control and project hosting |

# 

# \## Project Structure

# 

# ```text

# InventoryManager/

# │

# ├── src/

# │   ├── InventoryApp.java

# │   ├── InventoryService.java

# │   ├── Item.java

# │   ├── FileHandler.java

# │   └── ReportService.java

# │

# ├── Documentation/

# │   └── Inventory\_Manager\_Project\_Report.docx

# │

# ├── Presentation/

# │   └── InventoryManager\_Presentation.pptx

# │

# ├── README.md

# └── .gitignore

# ```

# 

# \## Requirements

# 

# \- JDK 17 or higher

# \- JavaFX SDK (27.0.1.1 used during development)

# \- Windows operating system (development environment)

# 

# \## How to Run the Project

# 

# \### 1. Clone the repository

# 

# ```bash

# git clone https://github.com/PAVAN-TEJA-KAMINENI/InventoryManager.git

# cd InventoryManager

# ```

# 

# \### 2. Compile the Java source files

# 

# Replace the JavaFX SDK path below with the location of your JavaFX SDK installation.

# 

# ```bash

# javac -d out --module-path "C:\\Program Files\\Java\\javafx-sdk-27.0.1.1\\lib" --add-modules javafx.controls src\\\*.java

# ```

# 

# \### 3. Run the application

# 

# ```bash

# java --module-path "C:\\Program Files\\Java\\javafx-sdk-27.0.1.1\\lib" --add-modules javafx.controls -cp out InventoryApp

# ```

# 

# \## Data Storage

# 

# The application uses CSV file handling to store and retrieve inventory information. No external database is required.

# 

# The application may create or update its CSV data file while running. Ensure the application has permission to write to its working directory.

# 

# \## Project Documentation

# 

# \- \*\*Project Report:\*\* Available in the `Documentation` folder.

# \- \*\*Project Presentation:\*\* Available in the `Presentation` folder.

# 

# \## Project Information

# 

# \*\*Project Name:\*\* Inventory Management System

# 

# \*\*Programming Language:\*\* Java

# 

# \*\*GUI Framework:\*\* JavaFX

# 

# \*\*Project Type:\*\* Java Programming Project-Based Learning (PBL)

# 

# \---

# 

# Developed as part of the Java Programming Project-Based Learning course.

