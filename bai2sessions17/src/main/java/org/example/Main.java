package org.example;

import model.Task;
import model.TaskManagement;
import model.TaskStatistics;
import utils.DatabaseInitializer;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final TaskManagement taskManagement = new TaskManagement();

    public static void main(String[] args) {
        // Khởi tạo database khi chạy chương trình
        System.out.println("=== KHỞI TẠO HỆ THỐNG QUẢN LÝ CÔNG VIỆC ===");
        DatabaseInitializer.initializeDatabase();

        while (true) {
            displayMenu();
            int choice = getIntInput("Chọn chức năng: ", 0, 6);

            switch (choice) {
                case 1:
                    addTask();
                    break;
                case 2:
                    listTasks();
                    break;
                case 3:
                    updateTaskStatus();
                    break;
                case 4:
                    deleteTask();
                    break;
                case 5:
                    searchTask();
                    break;
                case 6:
                    showStatistics();
                    break;
                case 0:
                    System.out.println(" Cảm ơn bạn đã sử dụng chương trình! Tạm biệt!");
                    scanner.close();
                    System.exit(0);
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║       TO-DO LIST MANAGEMENT            ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║ 1. Thêm công việc mới                  ║");
        System.out.println("║ 2. Xem danh sách công việc             ║");
        System.out.println("║ 3. Cập nhật trạng thái công việc       ║");
        System.out.println("║ 4. Xóa công việc                       ║");
        System.out.println("║ 5. Tìm kiếm công việc                   ║");
        System.out.println("║ 6. Thống kê công việc                  ║");
        System.out.println("║ 0. Thoát                               ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    private static void addTask() {
        System.out.println("\n--- THÊM CÔNG VIỆC MỚI ---");

        try {
            String taskName = getNonEmptyInput("Nhập tên công việc: ");
            String status = getStatusInput("Nhập trạng thái (1 - chưa hoàn thành, 2 - đã hoàn thành): ");

            taskManagement.addTask(taskName, status);

        } catch (Exception e) {
            System.out.println(" Lỗi: " + e.getMessage());
        }
    }

    private static void listTasks() {
        System.out.println("\n--- DANH SÁCH CÔNG VIỆC ---");
        List<Task> tasks = taskManagement.listTasks();

        if (tasks.isEmpty()) {
            System.out.println(" Chưa có công việc nào trong danh sách!");
        } else {
            printTaskTable(tasks);
        }
    }

    private static void updateTaskStatus() {
        System.out.println("\n--- CẬP NHẬT TRẠNG THÁI CÔNG VIỆC ---");

        try {
            // Hiển thị danh sách công việc hiện tại
            List<Task> tasks = taskManagement.listTasks();
            if (tasks.isEmpty()) {
                System.out.println("Chưa có công việc nào để cập nhật!");
                return;
            }

            printTaskTable(tasks);

            int taskId = getIntInput("\nNhập ID công việc cần cập nhật: ", 1, Integer.MAX_VALUE);
            String newStatus = getStatusInput("Nhập trạng thái mới (1 - chưa hoàn thành, 2 - đã hoàn thành): ");

            taskManagement.updateTaskStatus(taskId, newStatus);

        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private static void deleteTask() {
        System.out.println("\n--- XÓA CÔNG VIỆC ---");

        try {
            // Hiển thị danh sách công việc hiện tại
            List<Task> tasks = taskManagement.listTasks();
            if (tasks.isEmpty()) {
                System.out.println("ℹ️ Chưa có công việc nào để xóa!");
                return;
            }

            printTaskTable(tasks);

            int taskId = getIntInput("\nNhập ID công việc cần xóa: ", 1, Integer.MAX_VALUE);

            System.out.print("Bạn có chắc chắn muốn xóa? (y/n): ");
            String confirm = scanner.nextLine();

            if (confirm.equalsIgnoreCase("y")) {
                taskManagement.deleteTask(taskId);
            } else {
                System.out.println("Đã hủy thao tác xóa!");
            }

        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private static void searchTask() {
        System.out.println("\n--- TÌM KIẾM CÔNG VIỆC ---");

        try {
            String keyword = getNonEmptyInput("Nhập từ khóa tìm kiếm: ");

            List<Task> results = taskManagement.searchTaskByName(keyword);

            if (results.isEmpty()) {
                System.out.println("ℹ️ Không tìm thấy công việc nào với từ khóa: \"" + keyword + "\"");
            } else {
                System.out.println("\n🔍 Kết quả tìm kiếm cho \"" + keyword + "\":");
                printTaskTable(results);
            }

        } catch (Exception e) {
            System.out.println(" Lỗi: " + e.getMessage());
        }
    }

    private static void showStatistics() {
        System.out.println("\n--- THỐNG KÊ CÔNG VIỆC ---");

        TaskStatistics stats = taskManagement.getTaskStatistics();

        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║            THỐNG KÊ                    ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║ Tổng số công việc: %-20d ║\n", stats.getTotalTasks());
        System.out.printf("║ Đã hoàn thành: %-23d ║\n", stats.getCompletedTasks());
        System.out.printf("║ Chưa hoàn thành: %-21d ║\n", stats.getPendingTasks());
        System.out.printf("║ Tỷ lệ hoàn thành: %-20.1f%% ║\n", stats.getCompletionRate());

        // Vẽ thanh tiến trình
        drawProgressBar(stats.getCompletionRate());

        System.out.println("╚════════════════════════════════════════╝");
    }

    // Helper methods for display
    private static void printTaskTable(List<Task> tasks) {
        System.out.println("+------+----------------------------------------------------+------------------------+");
        System.out.println("| ID   | Tên công việc                                      | Trạng thái             |");
        System.out.println("+------+----------------------------------------------------+------------------------+");

        for (Task task : tasks) {
            System.out.printf("| %-4d | %-50s | %-22s |\n",
                    task.getId(),
                    truncateString(task.getTaskName(), 50),
                    task.getStatus() + " " + task.getStatusIcon());
        }

        System.out.println("+------+----------------------------------------------------+------------------------+");
        System.out.println("Tổng số: " + tasks.size() + " công việc");
    }

    private static void drawProgressBar(double percentage) {
        int barLength = 30;
        int completedLength = (int) (percentage / 100 * barLength);

        StringBuilder bar = new StringBuilder("║ Tiến độ: [");
        for (int i = 0; i < barLength; i++) {
            if (i < completedLength) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        bar.append("] ");
        bar.append(String.format("%.1f%%", percentage));

        System.out.println(bar.toString());
    }

    private static String truncateString(String str, int length) {
        if (str.length() <= length) return str;
        return str.substring(0, length - 3) + "...";
    }

    // Helper methods for input validation
    private static String getNonEmptyInput(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println(" Dữ liệu không được để trống! Vui lòng nhập lại.");
            }
        } while (input.isEmpty());

        return input;
    }

    private static int getIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    throw new IllegalArgumentException("Dữ liệu không được để trống!");
                }

                int value = Integer.parseInt(input);

                if (value < min || value > max) {
                    throw new IllegalArgumentException("Giá trị phải từ " + min + " đến " + max + "!");
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println(" Vui lòng nhập số hợp lệ!");
            } catch (IllegalArgumentException e) {
                System.out.println(" " + e.getMessage());
            }
        }
    }

    private static String getStatusInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    throw new IllegalArgumentException("Dữ liệu không được để trống!");
                }

                if (input.equals("1")) {
                    return "chưa hoàn thành";
                } else if (input.equals("2")) {
                    return "đã hoàn thành";
                } else {
                    throw new IllegalArgumentException("Vui lòng chọn 1 hoặc 2!");
                }

            } catch (IllegalArgumentException e) {
                System.out.println(" " + e.getMessage());
            }
        }
    }
}