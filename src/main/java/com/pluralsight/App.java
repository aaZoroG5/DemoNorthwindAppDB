package com.pluralsight;

import java.util.Scanner;

import java.sql.*;

public class App {

    public static void main(String[] args) {

        //did we pass in a username and password?
        //if not the application must die

        if(args.length != 2){
            System.out.println("Application needs two arguments to run: A username and a password for the DB");
            System.exit(1);//You have to edit App configuration and add the name of the DB and password you used
        }

        //get the username and password from args[]
        String username = args[0];
        String password = args[1];

        //create a scanner to ask user some questions
        Scanner myScanner = new Scanner(System.in);

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/northwind", username, password)) { // connect to the DB by getting server location, username, and password

            while(true){

                System.out.println("""
                        What do you want to do?
                            1) Display All Products
                            2) Display All Customers
                            0) Exit
                        """);

                switch(myScanner.nextInt()){
                    case 1:
                        displayAllProducts(connection);
                        break;
                    case 2:
                        displayAllCustomers(connection);
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice");

                }

            }

        }catch(SQLException e){
            System.out.println("Could not connect to DB");
            System.exit(1);
        }

    }

    public static void displayAllProducts(Connection connection){

        try(
                PreparedStatement preparedStatement = connection.prepareStatement("""
                        SELECT
                            ProductName,
                            UnitPrice,
                            UnitsInStock
                        FROM
                            Products
                        ORDER BY
                            ProductName
                        """);

                ResultSet results = preparedStatement.executeQuery();//this works the same as clicking run on SQL workbench

        ){

            printResults(results);

        }catch(SQLException e){
            System.out.println("Could not get all the products");
            System.exit(1);
        }

    }

    public static void displayAllCustomers(Connection connection){

        try(
                PreparedStatement preparedStatement = connection.prepareStatement("""
                        SELECT
                            ContactName,
                            CompanyName,
                            City,
                            Country,
                            Phone
                        FROM
                            Customers
                        ORDER BY
                            Country
                        """);

                ResultSet results = preparedStatement.executeQuery();//this works the same as clicking run on SQL workbench

        ){

            printResults(results);

        }catch(SQLException e){
            System.out.println("Could not get all the customers");
            System.exit(1);
        }

    }

    //this method will be used in the display methods to print the results to the screen
    public static void printResults(ResultSet results) throws SQLException {//have to add a throw statement for the .getMetaData()
        //get the meta data so we have access to the field names
        ResultSetMetaData metaData = results.getMetaData();

        //get the number of the rows returned
        int columnCount = metaData.getColumnCount();

        //this is looping over all the results from the DB
        while(results.next()){

            //loop over each column in the rwo and display the data
            for (int i = 1; i <= columnCount; i++) {
                //gets the column name for the current record
                String columnName = metaData.getColumnName(i);
                //get the current column value
                String value = results.getString(i);
                //print out the column name and column value
                System.out.println(columnName + ": " + value + " ");
            }

            System.out.println();

        }

    }

}
