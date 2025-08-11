//package com.example;
//
//import com.mongodb.client.MongoClient;
//import com.mongodb.client.MongoClients;
//import com.mongodb.client.MongoDatabase;
//
//public class App {
//    public static void main(String[] args) {
//        MongoClient client = MongoClients.create("mongodb://localhost:27017");
//        MongoDatabase db = client.getDatabase("movie_booking");
//        System.out.println("Connected to DB: " + db.getName());
//        client.close();
//    }
//}

package com.example;

import com.mongodb.client.*;
import org.bson.Document;

import java.util.Arrays;
import java.util.Scanner;

public class App {

    private static final String DB_NAME = "movie_booking";
    private static final String MOVIES_COLLECTION = "movies";
    private static final String BOOKINGS_COLLECTION = "bookings";

    private static MongoClient client;
    private static MongoDatabase database;
    private static MongoCollection<Document> moviesCollection;
    private static MongoCollection<Document> bookingsCollection;

    public static void main(String[] args) {
        // Connect to MongoDB
        client = MongoClients.create("mongodb+srv://het_savani:123%40456@cluster0.psztuy7.mongodb.net/");
        database = client.getDatabase(DB_NAME);
        moviesCollection = database.getCollection(MOVIES_COLLECTION);
        bookingsCollection = database.getCollection(BOOKINGS_COLLECTION);

        // Preload some movies if collection is empty
        preloadMovies();

        // Run menu
        runMenu();

        // Close DB connection
        client.close();
    }

    private static void preloadMovies() {
        if (moviesCollection.countDocuments() == 0) {
            moviesCollection.insertMany(Arrays.asList(
                    new Document("title", "Inception")
                            .append("showtime", "6:00 PM")
                            .append("availableSeats", 50),
                    new Document("title", "Interstellar")
                            .append("showtime", "9:00 PM")
                            .append("availableSeats", 40),
                    new Document("title", "The Dark Knight")
                            .append("showtime", "8:00 PM")
                            .append("availableSeats", 60)
            ));
        }
    }

    private static void runMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n==== Movie Ticket Booking ====");
            System.out.println("1. View Movies");
            System.out.println("2. Book Ticket");
            System.out.println("3. View Bookings");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    viewMovies();
                    break;
                case 2:
                    bookTicket(sc);
                    break;
                case 3:
                    viewBookings();
                    break;
                case 4:
                    System.out.println("Thank you for using Movie Ticket Booking!");
                    return;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    private static void viewMovies() {
        System.out.println("\n--- Available Movies ---");
        FindIterable<Document> movies = moviesCollection.find();
        for (Document movie : movies) {
            System.out.println("ID: " + movie.getObjectId("_id")
                    + " | Title: " + movie.getString("title")
                    + " | Showtime: " + movie.getString("showtime")
                    + " | Seats Available: " + movie.getInteger("availableSeats"));
        }
    }

    private static void bookTicket(Scanner sc) {
        System.out.print("Enter Movie ID to book: ");
        String movieId = sc.nextLine();

//        Document movie = moviesCollection.find(new Document("_id", new org.bson.types.ObjectId(movieId))).first();
        Document movie = moviesCollection.find(new Document("title", movieId)).first();
        if (movie == null) {
            System.out.println("Movie not found!");
            return;
        }

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        System.out.print("Number of seats: ");
        int seats = sc.nextInt();
        sc.nextLine(); // consume newline

        int availableSeats = movie.getInteger("availableSeats");
        if (seats > availableSeats) {
            System.out.println("Not enough seats available!");
            return;
        }

        // Save booking
        bookingsCollection.insertOne(new Document("movieId", movie.getObjectId("_id"))
                .append("movieTitle", movie.getString("title"))
                .append("userName", name)
                .append("seatsBooked", seats));

        // Update available seats
        moviesCollection.updateOne(
                new Document("_id", movie.getObjectId("_id")),
                new Document("$set", new Document("availableSeats", availableSeats - seats))
        );

        System.out.println("Booking successful for " + movie.getString("title") + "!");
    }

    private static void viewBookings() {
        System.out.println("\n--- All Bookings ---");
        FindIterable<Document> bookings = bookingsCollection.find();
        for (Document booking : bookings) {
            System.out.println("Movie: " + booking.getString("movieTitle")
                    + " | Name: " + booking.getString("userName")
                    + " | Seats: " + booking.getInteger("seatsBooked"));
        }
    }
}
