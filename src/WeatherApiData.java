import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class WeatherApiData{
    public static void main(String[] args) {
        try {
            Scanner scan = new Scanner(System.in);
            String city;

            //Main program loop: allows the user to search for multiple cities
            do {
                System.out.println("========================================");
                System.out.println("          WEATHER API TESTER");
                System.out.println("========================================");
                System.out.println();
                System.out.print("Enter a city name to get weather data: ");
                System.out.println();
                System.out.println("Type 'exit' to close the program.");
                System.out.print("> ");
                city = scan.nextLine();

                //Exit the program if the user enters exit
                if (city.equalsIgnoreCase("exit")){
                    break;
                }

                //Retrieve the city's geographic coordinates
                JSONObject cityLocationData = (JSONObject) getLocationData(city);
                double latitude = (double) cityLocationData.get("latitude");
                double longitude = (double) cityLocationData.get("longitude");

                displayWeatherData(latitude, longitude);

            }while(!city.equalsIgnoreCase("exit"));


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static  JSONObject getLocationData(String city){
        //Format the city name to be used in the API URL
        city = city.replaceAll(" ", "+");

        String urlString = "https://geocoding-api.open-meteo.com/v1/search?name=" + city + "&count=1&language=en&format=json";

        try{

            // Send a request to the API
            HttpURLConnection apiConnection = fetchApiResponse(urlString);

            // Check if the request was successful
            // 200 = connection was a success
            if (apiConnection.getResponseCode() != 200){
                System.out.println("Error - Could not connect to API");
                return null;
            }

            String jsonResponse = readApiResponse(apiConnection);

            //Parse the JSON response and extract location data
            JSONParser parser = new JSONParser();
            JSONObject resultsJsonObj = (JSONObject) parser.parse(jsonResponse);

            JSONArray locationData = (JSONArray) resultsJsonObj.get("results");
            return (JSONObject) locationData.get(0);

        }catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    private static void displayWeatherData(double latitude, double longitude){
        try{
            // Request current weather data using the city's geographic coordinates.
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude + "&longitude=" + longitude + "&current=temperature_2m,relative_humidity_2m,wind_speed_10m";

            HttpURLConnection apiConnection = fetchApiResponse(url);

            //Check if the resquest was successful
            // 200 = connection was a success
            if (apiConnection.getResponseCode() != 200){
                System.out.println("Error - Could not connect to API");
                return;
            }

            String jsonResponse = readApiResponse(apiConnection);

            // Parse the JSON response into a JSONObject
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(jsonResponse);

            //Extract current weather information
            JSONObject currentWeatherJson = (JSONObject) jsonObject.get("current");

            String time = (String) currentWeatherJson.get("time");
            System.out.println("Current Time: " + time);

            double temperature = (double) currentWeatherJson.get("temperature_2m");
            System.out.println("Current Temperature (Celsius): " + temperature);

            long relativeHumidity = (long) currentWeatherJson.get("relative_humidity_2m");
            System.out.println("Relative Humidity: " + relativeHumidity);

            double windSpeed = (double) currentWeatherJson.get("wind_speed_10m");
            System.out.println("Weather Description: " + windSpeed);
        }catch (Exception e){
            e.printStackTrace();
        }


    }

    private static String readApiResponse(HttpURLConnection apiConnection){
        try{
            //Read the API response and store it in a StringBuilder
            StringBuilder resultJson = new StringBuilder();

            Scanner scan = new Scanner(apiConnection.getInputStream());

            //Read the response line bt line
            while(scan.hasNext()){
                resultJson.append(scan.nextLine());
            }

            scan.close();

            return resultJson.toString();
        }catch (IOException e){
            e.printStackTrace();
        }

        return null;
    }

    private static HttpURLConnection fetchApiResponse(String urlString){
        try{
            // Establish an HTTP connection with the API endpoint
            URL url = new URL((urlString));
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            return connection;
        }catch (IOException e){
            e.printStackTrace();
        }

        return null;
    }
}

