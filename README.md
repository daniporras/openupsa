# OpenUPSA

[Español](README.es.md)

My final degree project in Computer Science at the Universidad Pontificia de Salamanca: bringing scattered research information together in one database and making it easy to browse. **Graded 9.4 out of 10.**

> This is a presentation of the project, not its full source code. The original repository is private because it contains third-party data. The public website is no longer online.

## The problem

Information about a university's research lives in many places: CVs in PDF, web pages, publication databases and the thesis repository. Answering a simple question, such as who works on a project or what a group has published, meant checking each one separately.

## What I built

| Part | What it does | Technology |
| --- | --- | --- |
| Desktop application | Imports, reviews, edits and exports the data | Java, Swing, Maven |
| CV import | Reads academic CVs in PDF, in the standard Spanish CVN format | Apache PDFBox |
| Web import | Collects research groups from web pages | jsoup |
| External sources | Queries publications and theses through APIs | Scopus, SUMMA |
| Database | Relates people, groups, projects, publications and theses | MySQL |
| Public website | Shows profiles, groups, projects, publications and statistics | PHP, JavaScript |
| Semantic query screen | Prototype for querying the data with SPARQL, using CERIF terms | SPARQL |

[CERIF](https://eurocris.org/services/main-features-cerif) is the European model for describing research information.

## Screenshots

These show the original application and website, running with invented data and a simulated database. University logos and photos have been removed. The totals at the top of the website are fixed figures from the original page.

**Importing an academic CV from a PDF**

![CV import screen with the details of an invented researcher](images/cv-import.png)

**Semantic query prototype**

![Screen with a SPARQL query that uses CERIF terms](images/semantic-query.png)

**Website: home page**

![Home page with invented researchers and research groups](images/website-home.png)

**Website: researcher profile**

![Profile of an invented researcher with projects and publications](images/website-researcher.png)

## How it fits together

```mermaid
flowchart LR
    CV[CVs in PDF] --> APP[Java application]
    WEB[Web pages] --> APP
    API[Scopus and SUMMA] --> APP
    APP <--> DB[(MySQL)]
    DB --> SITE[PHP website]
    APP --> CSV[CSV export]
    APP -. prototype .-> SPARQL[SPARQL endpoint]
```

## Main data

```mermaid
erDiagram
    PERSON }o--o{ PROJECT : "takes part in"
    PERSON }o--o{ PUBLICATION : writes
    PERSON }o--o{ THESIS : supervises
    PERSON }o--o{ GROUP : "belongs to"
```

This is a simplified view. "Thesis" covers bachelor's, master's and doctoral work.

## Code examples

I rewrote three parts of the original for this repository, fixing problems I found when I came back to the code. They use only standard Java and invented data.

| Example | Before | Now |
| --- | --- | --- |
| [CvnTextParser](examples/src/openupsa/CvnTextParser.java) | Found labels anywhere in a line and printed personal data to the console | Matches labels at the start of the line and leaves out ID numbers, birth dates and phones |
| [ResearcherRepository](examples/src/openupsa/ResearcherRepository.java) | One insert had 14 columns and 13 values, and some website queries included text from the URL | Every value is a bound parameter, and a check compares columns and values |
| [SparqlClient](examples/src/openupsa/SparqlClient.java) | The typed query never reached the server | Sends the query, with time limits and error handling |

The CV example starts from text that has already been extracted from the PDF.

### Run the checks

You need JDK 17 or later. From the root of the repository:

```bash
javac --release 17 -encoding UTF-8 -d out examples/src/openupsa/*.java examples/test/openupsa/*.java
java -cp out openupsa.ExamplesTest
```

The checks use a simulated database and a local server, so there is nothing to install or configure.

## What I would do differently today

- Keep passwords and API keys out of the code from the first day.
- Write automated tests, especially for imports.
- Share one template between web pages instead of copying them.
- Separate the import logic from the windows of the desktop application.
- Store only the personal data the project really needs.

## Author

Daniel Porras · [GitHub](https://github.com/daniporras) · [LinkedIn](https://www.linkedin.com/in/daniporras)

This is a personal repository. It is not an official university publication.
