\# GestHotel — Hotel Management System



\## Overview



GestHotel is a hotel management application developed as an academic database engineering project at the National Engineering School of Carthage (ENICarthage).



The application combines an Oracle relational database, PL/SQL business logic and a JavaFX graphical user interface to manage hotel operations.



\## Main Features



\- Client management

\- Room and equipment management

\- Room availability checking

\- Reservation creation and modification

\- Reservation cancellation

\- Check-in and check-out management

\- Room transfers and stay extensions

\- Payment and refund management

\- Housekeeping management

\- Reservation and transaction history

\- Database activity monitoring

\- User authentication

\- Management dashboard



\## Technologies



| Technology | Purpose |

|------------|---------|

| Oracle Database 21c XE | Relational database |

| SQL | Database definition and queries |

| PL/SQL | Business logic |

| Java 19 | Application development |

| JavaFX 19 | Graphical user interface |

| JDBC | Database connectivity |

| Apache NetBeans | Development environment |

| Apache Ant | Build configuration |

| UML | System modeling |

| Git and GitHub | Version control |



\## System Architecture



The project follows a layered architecture:



&#x20;   JavaFX User Interface

&#x20;           |

&#x20;          JDBC

&#x20;           |

&#x20;   PL/SQL Business Logic

&#x20;           |

&#x20;   Oracle Database



Business rules are primarily implemented at the database level using stored procedures, functions, packages, triggers and integrity constraints.



\## Database Design



The database contains 13 relational tables covering hotel operations, reservations, customers, employees, payments, housekeeping and activity tracking.



The PL/SQL implementation is organized into five packages:



\- PKG\_CHAMBRE

\- PKG\_CLIENT

\- PKG\_RESERVATION

\- PKG\_NETTOYAGE

\- PKG\_MESSAGES



The database also uses sequences, indexes, constraints and triggers to maintain data integrity and enforce business rules.



\## Project Structure



&#x20;   GestHotel/

&#x20;   ├── application/

&#x20;   │   ├── src/

&#x20;   │   │   └── gesthotel/

&#x20;   │   ├── nbproject/

&#x20;   │   ├── build.xml

&#x20;   │   └── manifest.mf

&#x20;   ├── database/

&#x20;   │   └── GestHotel\_schema.sql

&#x20;   ├── .gitignore

&#x20;   └── README.md



\## Installation



\### Prerequisites



\- Oracle Database 21c XE

\- Oracle SQL Developer

\- JDK 19

\- JavaFX SDK 19

\- Oracle JDBC driver (ojdbc11.jar)

\- Apache NetBeans



\### Database Configuration



1\. Create a dedicated Oracle schema named GESTHOTEL.

2\. Review the required database privileges.

3\. Import the SQL schema from the database directory.

4\. Verify that all database objects compile successfully.

5\. Create synthetic demonstration data and test accounts.



The default database connection is:



&#x20;   jdbc:oracle:thin:@//localhost:1521/XEPDB1



\### Application Configuration



Open the application directory as a project in Apache NetBeans.



Configure the following local Ant properties:



&#x20;   javafx.sdk=PATH\_TO\_JAVAFX\_SDK

&#x20;   oracle.jdbc.jar=PATH\_TO\_OJDBC11\_JAR



These properties can be defined in the local

nbproject/private/private.properties file.



Set the database password as an environment variable.



Windows CMD:



&#x20;   set "GESTHOTEL\_PASSWORD=YOUR\_PASSWORD"



Linux or macOS:



&#x20;   export GESTHOTEL\_PASSWORD="YOUR\_PASSWORD"



Launch the application using gesthotel.Main.

The application process must inherit the environment variable.



\## Security and Privacy



Database credentials are not hardcoded in the database connection class.



Private IDE configurations, compiled files, backups and sensitive local configuration files are excluded from version control.



The database export is intended to contain the schema and business logic rather than personal records.



\## Current Limitations



\- This is an academic project, not a production-ready hotel management platform.

\- Application password storage requires stronger security through password hashing.

\- Role-based access restrictions require further development.

\- Reservation expiration processing requires explicit execution.

\- Installation on a fresh environment has not yet been fully validated.



\## Learning Outcomes



This project demonstrates practical skills in:



\- Relational database design

\- SQL and advanced PL/SQL programming

\- Database integrity and business rules

\- Transaction management

\- Stored procedures and database triggers

\- JavaFX desktop application development

\- JDBC database integration

\- UML modeling

\- Software architecture



\## Author



\*\*Asma Gzara\*\*



Computer Engineering Student



National Engineering School of Carthage — ENICarthage



Academic Year: 2026–2027



\## Project Status



Academic project — functional prototype developed for educational purposes.



