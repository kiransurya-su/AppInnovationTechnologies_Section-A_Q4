    import java.io.BufferedReader;
    import java.io.FileReader;
    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.PreparedStatement;
    import java.sql.Statement;

    public class CSVToDatabaseDemo {
        public static void main(String[] args) {
            String dbName = "csv_demo_db";
            String dbUrl = "jdbc:mysql://localhost:3306/";
            String dbUrlWithName = dbUrl+dbName;
            String user = "root";
            String password = "";
            String csvFile = "data.csv";
            // handling the error
            try {
                // 1. connect to mysql server
                Connection conn = DriverManager.getConnection(dbUrl, user, password);
                Statement stmt = conn.createStatement();
                // create database if it does not exist
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
                System.out.println("Database checked/created successfully.");
                conn.close();
                // 2. connect to created database
                Connection dbConn = DriverManager.getConnection(dbUrlWithName, user, password);
                Statement tableStmt = dbConn.createStatement();
                // create table if it doesn't exist
                String createTable =
                        "CREATE TABLE IF NOT EXISTS users (" +
                                "id INT PRIMARY KEY," +
                                "name VARCHAR(100)," +
                                "email VARCHAR(100))";
                tableStmt.executeUpdate(createTable);
                System.out.println("Table checked/created successfully.");
                // 3. prepare insert query
                String insertQuery = "INSERT INTO users (id, name, email) VALUES (?, ?, ?)";
                PreparedStatement ps = dbConn.prepareStatement(insertQuery);
                BufferedReader reader = new BufferedReader(new FileReader(csvFile));
                // skip csv header
                reader.readLine();
                String line;
                int batchSize = 1000;
                int count = 0;
                dbConn.setAutoCommit(false);
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",");
                    int id = Integer.parseInt(parts[0].replace("\"", "").trim());
                    String name = parts[1].replace("\"", "").trim();
                    String email = parts[2].replace("\"", "").trim();
                    ps.setInt(1, id);
                    ps.setString(2, name);
                    ps.setString(3, email);
                    ps.addBatch();
                    count+=1;
                    if (count % batchSize == 0) {
                        ps.executeBatch();
                        dbConn.commit();
                    }
                }
                // insert remaining records
                ps.executeBatch();
                dbConn.commit();
                reader.close();
                ps.close();
                dbConn.close();
                System.out.println("CSV data inserted successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }