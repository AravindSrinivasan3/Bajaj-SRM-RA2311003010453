import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

public class QuizLeaderboard {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    
    
    private static final String REG_NO = "RA2311003010453"; 

    public static void main(String[] args) {
        Set<String> processedEvents = new HashSet<>();
        Map<String, Integer> participantScores = new HashMap<>();

        try {
            
            for (int poll = 0; poll < 10; poll++) {
                String urlString = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
                System.out.println("Fetching poll " + poll + "...");
                
                String responseBody = sendGetRequest(urlString);

                if (responseBody != null) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    JSONArray events = jsonResponse.optJSONArray("events");

                    if (events != null) {
                        for (int i = 0; i < events.length(); i++) {
                            JSONObject event = events.getJSONObject(i);
                            String roundId = event.getString("roundId");
                            String participant = event.getString("participant");
                            int score = event.getInt("score");

                            
                            String uniqueKey = roundId + "-" + participant;

                            if (processedEvents.add(uniqueKey)) {
                                
                                participantScores.put(
                                    participant, 
                                    participantScores.getOrDefault(participant, 0) + score
                                );
                            }
                        }
                    }
                }

                
                if (poll < 9) {
                    Thread.sleep(5000);
                }
            }

            
            List<Map.Entry<String, Integer>> sortedLeaderboard = new ArrayList<>(participantScores.entrySet());
            sortedLeaderboard.sort((a, b) -> b.getValue().compareTo(a.getValue())); // Descending

            
            JSONObject submitPayload = new JSONObject();
            submitPayload.put("regNo", REG_NO);

            JSONArray leaderboardArray = new JSONArray();
            for (Map.Entry<String, Integer> entry : sortedLeaderboard) {
                JSONObject userScore = new JSONObject();
                userScore.put("participant", entry.getKey());
                userScore.put("totalScore", entry.getValue());
                leaderboardArray.put(userScore);
            }
            submitPayload.put("leaderboard", leaderboardArray);

            
            System.out.println("\nSubmitting Final Leaderboard...");
            String submitUrl = BASE_URL + "/quiz/submit";
            sendPostRequest(submitUrl, submitPayload.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    private static String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        int responseCode = con.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            return response.toString();
        } else {
            System.out.println("GET request failed. Response Code: " + responseCode);
            return null;
        }
    }

    
    private static void sendPostRequest(String urlString, String jsonInputString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("Accept", "application/json");
        con.setDoOutput(true);

        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = con.getResponseCode();
        System.out.println("Submission Response Code: " + responseCode);

        BufferedReader in = new BufferedReader(new InputStreamReader(
                (responseCode >= 200 && responseCode <= 299) ? con.getInputStream() : con.getErrorStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        
        System.out.println("Submission Response Body: " + response.toString());
    }
}