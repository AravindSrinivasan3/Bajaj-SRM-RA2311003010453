# Bajaj-SRM-RA2311003010453
This is a assesment submission for Bajaj Finserv Health
# Quiz Leaderboard System - Java Qualifier

This repository contains the solution for the Bajaj Finserv Health Java Qualifier assignment.

## Approach & Logic
1. **API Polling & Delay:** The application uses `HttpURLConnection` to make 10 GET requests (polls 0-9). A mandatory 5-second delay is enforced between each poll using `Thread.sleep(5000)`.
2. **Deduplication:** A `HashSet<String>` is used to track processed events. A unique composite key is generated for every event using `roundId + "-" + participant`. If the `HashSet` already contains this key, the duplicate data is ignored.
3. **Aggregation:** A `HashMap<String, Integer>` is used to maintain a running total of each participant's score.
4. **Sorting:** The HashMap entries are converted into a `List` and sorted in descending order based on the `totalScore`.
5. **Submission:** After all 10 polls are successfully completed and processed, the final JSON payload is constructed using `org.json` and submitted via a single POST request to the `/quiz/submit` endpoint.

## Technologies Used
* Java 8+
* `java.net.HttpURLConnection` (for REST API calls)
* `org.json` library (for JSON parsing and payload construction)

## Execution
To run this project:
1. Import as a Maven project to resolve the `org.json` dependency.
2. Run `QuizLeaderboard.java` as a Java Application.
