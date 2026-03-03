package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String URL = "jdbc:postgresql://localhost:5432/";
    private static final String DB_NAME = "todo_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "dat03122005"; // Thay bằng mật khẩu của bạn

    public static void initializeDatabase() {
        try {
            // Kết nối đến PostgreSQL server
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement stmt = conn.createStatement();

            // Kiểm tra và tạo database nếu chưa tồn tại
            String checkDbQuery = "SELECT 1 FROM pg_database WHERE datname = '" + DB_NAME + "'";
            var rs = stmt.executeQuery(checkDbQuery);

            if (!rs.next()) {
                System.out.println(" Đang tạo database: " + DB_NAME);
                stmt.executeUpdate("CREATE DATABASE " + DB_NAME);
                System.out.println(" Đã tạo database thành công!");
            } else {
                System.out.println("️ Database đã tồn tại!");
            }

            rs.close();
            stmt.close();
            conn.close();

            // Tạo bảng và stored procedure
            createTablesAndProcedures();

        } catch (SQLException e) {
            System.out.println(" Lỗi khi tạo database: " + e.getMessage());
        }
    }

    private static void createTablesAndProcedures() {
        String dbUrl = URL + DB_NAME;

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // Tạo bảng tasks
            String createTableSQL = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id SERIAL PRIMARY KEY,
                    task_name VARCHAR(255) NOT NULL,
                    status VARCHAR(20) NOT NULL CHECK (status IN ('chưa hoàn thành', 'đã hoàn thành'))
                )
            """;

            stmt.execute(createTableSQL);
            System.out.println(" Đã tạo bảng tasks thành công!");

            // Tạo stored procedure add_task
            String addTaskProc = """
                CREATE OR REPLACE PROCEDURE add_task(
                    p_task_name VARCHAR,
                    p_status VARCHAR
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    INSERT INTO tasks (task_name, status)
                    VALUES (p_task_name, p_status);
                END;
                $$
            """;
            stmt.execute(addTaskProc);
            System.out.println(" Đã tạo procedure add_task thành công!");

            // Tạo stored procedure list_tasks
            String listTasksProc = """
                CREATE OR REPLACE PROCEDURE list_tasks(
                    INOUT ref_cursor REFCURSOR
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    OPEN ref_cursor FOR
                    SELECT * FROM tasks ORDER BY id;
                END;
                $$
            """;
            stmt.execute(listTasksProc);
            System.out.println(" Đã tạo procedure list_tasks thành công!");

            // Tạo stored procedure update_task_status
            String updateTaskProc = """
                CREATE OR REPLACE PROCEDURE update_task_status(
                    p_id INTEGER,
                    p_status VARCHAR
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    UPDATE tasks
                    SET status = p_status
                    WHERE id = p_id;
                END;
                $$
            """;
            stmt.execute(updateTaskProc);
            System.out.println(" Đã tạo procedure update_task_status thành công!");

            // Tạo stored procedure delete_task
            String deleteTaskProc = """
                CREATE OR REPLACE PROCEDURE delete_task(
                    p_id INTEGER
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    DELETE FROM tasks WHERE id = p_id;
                END;
                $$
            """;
            stmt.execute(deleteTaskProc);
            System.out.println(" Đã tạo procedure delete_task thành công!");

            // Tạo stored procedure search_task_by_name
            String searchTaskProc = """
                CREATE OR REPLACE PROCEDURE search_task_by_name(
                    p_keyword VARCHAR,
                    INOUT ref_cursor REFCURSOR
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    OPEN ref_cursor FOR
                    SELECT * FROM tasks 
                    WHERE LOWER(task_name) LIKE LOWER('%' || p_keyword || '%')
                    ORDER BY id;
                END;
                $$
            """;
            stmt.execute(searchTaskProc);
            System.out.println(" Đã tạo procedure search_task_by_name thành công!");

            // Tạo stored procedure task_statistics
            String statisticsProc = """
                CREATE OR REPLACE PROCEDURE task_statistics(
                    INOUT ref_cursor REFCURSOR
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    OPEN ref_cursor FOR
                    SELECT 
                        COUNT(*) as total_tasks,
                        SUM(CASE WHEN status = 'đã hoàn thành' THEN 1 ELSE 0 END) as completed_tasks,
                        SUM(CASE WHEN status = 'chưa hoàn thành' THEN 1 ELSE 0 END) as pending_tasks
                    FROM tasks;
                END;
                $$
            """;
            stmt.execute(statisticsProc);
            System.out.println(" Đã tạo procedure task_statistics thành công!");

        } catch (SQLException e) {
            System.out.println(" Lỗi khi tạo bảng và procedure: " + e.getMessage());
        }
    }
}