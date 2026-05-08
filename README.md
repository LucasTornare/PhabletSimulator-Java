# Phablet simulation project (Group 2)

## Authors
- Florian Roduit
- Sonny Contat
- Eliot Buff
- Lucas Tornare

## Our Project in a Nutshell

This phablet project consists of four primary applications, each serving a distinct role:

- **Contact**  
  A management system for personal and professional connections that includes personal information, addresses, and visual map locations.

- **Gallery**  
  A media browser where you can view pictures from your personal library or upload new photos by searching them directly on the web. You can also apply filters and organize images into albums.

- **TradingLens**  
  A financial visualization tool that helps you observe market trends and track exchange rates of different currencies.

- **Focus Forest**  
  A productivity application designed to help users stay focused by starting focus sessions, organizing them into *forests*, growing trees, and receiving motivation from their favorite AI.

The project is built using **Java 21** and follows a **modular architecture**, keeping each application distinct while integrating them within the same phablet environment.

## How to Build our Project

### Prerequisites
- Java **21**
  - Go to https://www.oracle.com/fr/java/technologies/downloads/#java21
  - Select your operating system and download the version based on your processor
  - Install Java SE Development Kit on your computer
- Maven **3.9+**
  - https://maven.apache.org/install.html
- Git

### Steps
1. Clone the repository: 
    ```bash
    `git clone https://gitlab.com/hesso-vs/business-information-technology/64-21-intercultural-project/fall-2025/phablet_simulator_group_2.git`
2. Navigate to the project directory: `cd phablet_simulator_group_2`
3. Build the project: `mvn clean package`
4. Run the executable JAR (generated in target/): `PhabletSimulatorGroup2-1.0-SNAPSHOT`

### Javadoc
The generated Javadoc can be found in the `javadoc` folder